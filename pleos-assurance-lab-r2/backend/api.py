"""Local synthetic fixture API. No real vehicle or infrastructure connectivity."""
from pathlib import Path
from typing import Literal
import json
import math
import asyncio
import subprocess
from threading import BoundedSemaphore
from fastapi import FastAPI, HTTPException, Request as HttpRequest
from fastapi.exceptions import RequestValidationError
from fastapi.responses import JSONResponse
from pydantic import BaseModel, Field, ConfigDict, model_validator

Event = Literal['NORMAL','OCCUPIED','STALE','OFFLINE','MISSING','NO_FALLBACK','NO_LOCATION','CLOSED','FAULT','UNKNOWN','MIXED','FUTURE']
StationId = Literal['A','B','C','D','E']
Risk = Literal['LOW','MODERATE']
JAR = Path(__file__).resolve().parent / 'build' / 'mock-engine.jar'
SLOTS = BoundedSemaphore(2)
app = FastAPI(title='ChargeGuardian simulation API', version='0.4.0')

class StrictModel(BaseModel):
    model_config = ConfigDict(extra='forbid', strict=True, allow_inf_nan=False)

class Request(StrictModel):
    source: Literal['SIMULATION']
    soc: float = Field(ge=0,le=100)
    event: Event = 'NORMAL'

class Fallback(StrictModel):
    id: StationId
    arrival_soc: float = Field(ge=0,le=100)
    additional_km: float = Field(ge=0,le=10000)
    additional_minutes: int = Field(ge=0,le=1440)
    risk: Risk

class Candidate(StrictModel):
    id: StationId
    arrival_soc: float = Field(ge=0,le=100)
    risk: Risk
    reason: str = Field(min_length=1,max_length=512)
    score: float = Field(ge=0,le=26)
    fallback: Fallback | None

class Result(StrictModel):
    source: Literal['SIMULATION']
    ranked: list[Candidate] = Field(max_length=5)
    excluded: dict[StationId,str] = Field(max_length=5)
    warning: str | None = Field(max_length=512)
    event: Event

    @model_validator(mode='after')
    def validate_consistency(self):
        ids = [c.id for c in self.ranked]
        if len(set(ids)) != len(ids) or set(ids) & self.excluded.keys():
            raise ValueError('duplicate or conflicting station')
        if any(not reason or len(reason)>128 for reason in self.excluded.values()):
            raise ValueError('invalid exclusion reason')
        if self.event in {'OFFLINE','MISSING','NO_LOCATION'}:
            if self.ranked or self.excluded or not self.warning:
                raise ValueError('unexpected degraded fixture output')
        elif set(ids) | self.excluded.keys() != set('ABCDE'):
            raise ValueError('incomplete fixture accounting')
        ordering=lambda c:(c.fallback is None, c.risk!='LOW', c.score, c.id)
        if self.ranked != sorted(self.ranked,key=ordering):
            raise ValueError('invalid ranking order')
        if not self.ranked and not self.warning:
            raise ValueError('missing no-candidate warning')
        if self.ranked and ((self.ranked[0].fallback is None) != (self.warning is not None)):
            raise ValueError('inconsistent fallback warning')
        for c in self.ranked:
            if c.arrival_soc < 10-1e-9:
                raise ValueError('below fixture reserve')
            f=c.fallback
            if f is not None and (f.id == c.id or f.arrival_soc > c.arrival_soc+1e-9 or f.arrival_soc < 10-1e-9):
                raise ValueError('inconsistent fallback')
        return self

def validate_fixture_result(request: Request, payload: Result):
    """Independent contract invariants for the fixed A/B synthetic fixtures only.

    These are boundary checks, not a second production recommender.
    """
    if payload.event!=request.event:
        raise ValueError('Unexpected fixture event')
    if request.event in {'OFFLINE','MISSING','NO_LOCATION'}:
        return # Result validator has already checked the degraded shape.
    a_available=request.event not in {'OCCUPIED','STALE','CLOSED','FAULT','UNKNOWN','FUTURE'}
    offsets={'A':6.0,'B':8.0}
    expected={i for i,offset in offsets.items() if request.soc-offset>=10-1e-9 and (i!='A' or a_available)}
    if {c.id for c in payload.ranked}!=expected:
        raise ValueError('Unexpected eligible fixture IDs')
    for c in payload.ranked:
        arrival=request.soc-offsets[c.id]
        risk='MODERATE' if c.id=='A' and request.event=='MIXED' else 'LOW'
        minutes=22 if c.id=='A' else 28
        score=minutes/60.0+(100-arrival)/100.0+(0.25 if risk=='MODERATE' else 0.0)
        if not math.isclose(c.arrival_soc,arrival,rel_tol=0,abs_tol=1e-8) or c.risk!=risk or not math.isclose(c.score,score,rel_tol=0,abs_tol=1e-8):
            raise ValueError('Unexpected fixture energy or ranking fields')
        other='B' if c.id=='A' else 'A'
        needs_fallback=(request.event!='NO_FALLBACK' and (other!='A' or a_available) and arrival-4>=10-1e-9)
        if (c.fallback is not None)!=needs_fallback:
            raise ValueError('Unexpected fallback presence')
        f=c.fallback
        if f is not None and (f.id!=other or f.additional_km!=12.0 or f.additional_minutes!=15 or f.risk!='MODERATE' or not math.isclose(f.arrival_soc,arrival-4,rel_tol=0,abs_tol=1e-8)):
            raise ValueError('Unexpected fallback fixture fields')


def strict_json(data):
    def pairs(items):
        result={}
        for key,value in items:
            if key in result: raise ValueError('duplicate key')
            result[key]=value
        return result
    def reject_constant(value): raise ValueError('nonfinite JSON constant')
    def finite_float(value):
        number=float(value)
        if not math.isfinite(number): raise ValueError('nonfinite JSON number')
        return number
    if isinstance(data,(bytes,bytearray)):
        data=data.decode('utf-8',errors='strict')
    return json.loads(data,object_pairs_hook=pairs,parse_constant=reject_constant,parse_float=finite_float)

class BoundedFixtureBody:
    """Bound actual streamed body before parsing, not just Content-Length."""
    def __init__(self, app): self.app=app

    async def __call__(self, scope, receive, send):
        if scope['type']!='http' or scope['path']!='/api/v1/charging/recommend' or scope['method']!='POST':
            return await self.app(scope,receive,send)
        async def reject(status,detail):
            await JSONResponse({'detail':detail},status_code=status)(scope,receive,send)
        raw_headers=scope['headers']
        for field in (b'content-type', b'content-length', b'transfer-encoding'):
            if sum(key.lower()==field for key,_ in raw_headers)>1:
                return await reject(400,'Duplicate framing header')
        headers={key.lower():value for key,value in raw_headers}
        if b'content-length' in headers and b'transfer-encoding' in headers:
            return await reject(400,'Ambiguous request framing')
        if headers.get(b'content-type',b'').split(b';')[0].strip().lower()!=b'application/json':
            return await reject(415,'Expected application/json')
        length=headers.get(b'content-length')
        if length is not None:
            try:
                if not length.isdigit(): raise ValueError()
                if int(length)>4096: return await reject(413,'Fixture request too large')
            except ValueError:
                return await reject(400,'Invalid content length')
        body=bytearray()
        deadline=asyncio.get_running_loop().time()+5.0
        while True:
            try:
                remaining=deadline-asyncio.get_running_loop().time()
                if remaining<=0: return await reject(408,'Fixture request timeout')
                message=await asyncio.wait_for(receive(),timeout=remaining)
            except TimeoutError:
                return await reject(408,'Fixture request timeout')
            if message['type']=='http.disconnect': return
            if message['type']!='http.request': return await reject(400,'Invalid request framing')
            chunk=message.get('body',b'')
            if len(body)+len(chunk)>4096: return await reject(413,'Fixture request too large')
            body.extend(chunk)
            if not message.get('more_body',False): break
        if length is not None and len(body)!=int(length):
            return await reject(400,'Content length mismatch')
        try:
            parsed=strict_json(body)
            Request.model_validate(parsed)
        except (ValueError,UnicodeError,RecursionError):
            return await reject(422,'Invalid fixture JSON')
        replayed=False
        async def replay():
            nonlocal replayed
            if not replayed:
                replayed=True
                return {'type':'http.request','body':bytes(body),'more_body':False}
            return await receive()
        return await self.app(scope,replay,send)

app.add_middleware(BoundedFixtureBody)

@app.exception_handler(RequestValidationError)
async def invalid_request(request: HttpRequest, exc: RequestValidationError):
    return JSONResponse({'detail':'Invalid simulation request'},status_code=422)

@app.get('/health')
def health():
    return {'source':'SIMULATION','engine_present':JAR.is_file(),'live_services':False}

@app.post('/api/v1/charging/recommend', response_model=Result)
def recommend(request: Request):
    if not JAR.is_file():
        raise HTTPException(503,'Local mock engine is not built')
    if not SLOTS.acquire(blocking=False):
        raise HTTPException(503,'Local simulation capacity busy')
    try:
        p=subprocess.run(['java','-cp',str(JAR),'com.chargeguardian.core.MockCli',str(request.soc),request.event],capture_output=True,text=True,timeout=8,check=True)
        if len(p.stdout)>32768: raise ValueError('oversize engine response')
        payload=Result.model_validate(strict_json(p.stdout))
        validate_fixture_result(request,payload)
        return payload
    except (subprocess.SubprocessError,OSError,ValueError,RecursionError) as e:
        raise HTTPException(503,'Local mock engine unavailable') from e
    finally:
        SLOTS.release()
