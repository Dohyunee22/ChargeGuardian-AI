import unittest
import subprocess
import copy
import json
import threading
from concurrent.futures import ThreadPoolExecutor
from fastapi.testclient import TestClient
from unittest.mock import patch
from .api import app

class ContractChecks(unittest.TestCase):
    def setUp(self): self.client=TestClient(app)
    def call(self, **kw): return self.client.post('/api/v1/charging/recommend',json={'source':'SIMULATION','soc':32,**kw})
    def test_health(self): self.assertTrue(self.client.get('/health').json()['engine_present'])
    def test_example(self):
        r=self.call(); self.assertEqual(r.status_code,200); d=r.json(); self.assertEqual(d['source'],'SIMULATION'); self.assertEqual(d['ranked'][0]['id'],'A'); self.assertAlmostEqual(d['ranked'][0]['arrival_soc'],26); self.assertAlmostEqual(d['ranked'][0]['fallback']['arrival_soc'],22)
    def test_outage(self): self.assertEqual(self.call(event='OFFLINE').json()['ranked'],[])
    def test_missing_location(self): self.assertEqual(self.call(event='NO_LOCATION').json()['ranked'],[])
    def test_occupied(self): self.assertEqual(self.call(event='OCCUPIED').json()['ranked'][0]['id'],'B')
    def test_invalid_source(self): self.assertEqual(self.call(source='LIVE').status_code,422)
    def test_range(self): self.assertEqual(self.call(soc=101).status_code,422)
    def test_strict_inputs(self):
        for value in [True,"32",None]: self.assertEqual(self.call(soc=value).status_code,422)
        self.assertEqual(self.call(extra_field="x").status_code,422)
    def test_event(self): self.assertEqual(self.call(event='UNSUPPORTED').status_code,422)
    def test_unavailable(self):
        with patch('backend.api.JAR') as jar:
            jar.is_file.return_value=False
            self.assertEqual(self.call().status_code,503)
    def test_timeout_releases_slot(self):
        with patch('backend.api.subprocess.run', side_effect=subprocess.TimeoutExpired('java', 8)):
            for _ in range(3): self.assertEqual(self.call().status_code,503)
        self.assertEqual(self.call().status_code,200)
    def test_invalid_engine_payload(self):
        for payload in ['null','[]','not-json','{"source":"LIVE"}','{"source":"SIMULATION","event":"OCCUPIED","ranked":[],"excluded":{}}']:
            with patch('backend.api.subprocess.run',return_value=subprocess.CompletedProcess([],0,stdout=payload)):
                self.assertEqual(self.call().status_code,503)
    def test_busy(self):
        with patch('backend.api.SLOTS') as slots:
            slots.acquire.return_value=False
            self.assertEqual(self.call().status_code,503)
            slots.release.assert_not_called()
    def test_invalid_nested_engine_result(self):
        good=self.call().json()
        mutations=[
            lambda d:d['ranked'][0].update(arrival_soc=101),
            lambda d:d['ranked'][0].update(arrival_soc=33),
            lambda d:d['ranked'][0].update(score=float('nan')),
            lambda d:d['ranked'][0].update(risk='HIGH'),
            lambda d:d['ranked'][0]['fallback'].update(id='A'),
            lambda d:d['ranked'][0]['fallback'].update(arrival_soc=27),
            lambda d:d['ranked'][0]['fallback'].update(additional_minutes=-1),
            lambda d:d['ranked'].append(copy.deepcopy(d['ranked'][0])),
            lambda d:d['excluded'].update(A='CONFLICT'),
            lambda d:d.update(warning='Unexpected warning'),
            lambda d:d['ranked'][0].update(unexpected='field'),
            lambda d:d['ranked'][0].update(arrival_soc=True),
            lambda d:d['ranked'].reverse(),
            lambda d:d['excluded'].pop('E'),
        ]
        for mutate in mutations:
            d=copy.deepcopy(good); mutate(d)
            with patch('backend.api.subprocess.run',return_value=subprocess.CompletedProcess([],0,stdout=json.dumps(d))):
                self.assertEqual(self.call().status_code,503)
        self.assertEqual(self.call().status_code,200)
    def test_raw_invalid_json(self):
        for body in [b'{', b'{"source":"SIMULATION","soc":NaN}', b'{"source":"SIMULATION","soc":32,"soc":33}', b'['*2000+b']'*2000, bytes([255])]:
            r=self.client.post('/api/v1/charging/recommend',content=body,headers={'content-type':'application/json'})
            self.assertEqual(r.status_code,422)
    def test_body_limit_and_media_type(self):
        path='/api/v1/charging/recommend'
        self.assertEqual(self.client.post(path,content=b'x'*4097,headers={'content-type':'application/json'}).status_code,413)
        self.assertEqual(self.client.post(path,content=b'{}',headers={'content-type':'text/plain'}).status_code,415)
        self.assertEqual(self.call().status_code,200)
    def test_all_events(self):
        from typing import get_args
        from .api import Event
        for event in get_args(Event):
            r=self.call(event=event)
            self.assertEqual(r.status_code,200,(event,r.text))
            self.assertEqual(r.json()['event'],event)
    def test_process_failure_and_duplicate_response_key(self):
        for exc in [OSError('missing java'),subprocess.CalledProcessError(1,'java')]:
            with patch('backend.api.subprocess.run',side_effect=exc): self.assertEqual(self.call().status_code,503)
        with patch('backend.api.subprocess.run',return_value=subprocess.CompletedProcess([],0,stdout='{"source":"SIMULATION","source":"SIMULATION"}')):
            self.assertEqual(self.call().status_code,503)
        self.assertEqual(self.call().status_code,200)
    def test_real_capacity_contention_and_recovery(self):
        # Hold two actual semaphore slots; third request must fail promptly.
        original=subprocess.run
        with ThreadPoolExecutor(max_workers=2) as pool:
            ready=threading.Barrier(3)
            release=threading.Event()
            def slow(*args,**kwargs):
                ready.wait(timeout=5)
                if not release.wait(timeout=5): raise subprocess.TimeoutExpired('java',5)
                return original(*args,**kwargs)
            def invoke():
                with TestClient(app) as c:
                    return c.post('/api/v1/charging/recommend',json={'source':'SIMULATION','soc':32}).status_code
            with patch('backend.api.subprocess.run',side_effect=slow):
                a=pool.submit(invoke); b=pool.submit(invoke)
                try:
                    ready.wait(timeout=5)
                    self.assertEqual(self.call().status_code,503)
                finally: release.set()
                self.assertEqual(a.result(timeout=10),200)
                self.assertEqual(b.result(timeout=10),200)
        self.assertEqual(self.call().status_code,200)
    def test_chunked_limit(self):
        path='/api/v1/charging/recommend'
        chunks=iter([b'x'*2048,b'y'*2048,b'z'])
        self.assertEqual(self.client.post(path,content=chunks,headers={'content-type':'application/json'}).status_code,413)
    def test_invalid_empty_fixture_accounting(self):
        for event in ['NORMAL','OFFLINE']:
            payload={'source':'SIMULATION','event':event,'ranked':[],'excluded':{'A':'x'},'warning':'warning'}
            with patch('backend.api.subprocess.run',return_value=subprocess.CompletedProcess([],0,stdout=json.dumps(payload))):
                self.assertEqual(self.call(event=event).status_code,503)
    def test_contract_semantic_corruption(self):
        good=self.call().json()
        mutations=[
            lambda d:d['ranked'][0].update(arrival_soc=25),
            lambda d:d['ranked'][0].update(score=0.0),
            lambda d:d['ranked'][0]['fallback'].update(additional_km=1.0),
            lambda d:d['ranked'][0]['fallback'].update(arrival_soc=21.0),
            lambda d:d['ranked'][0]['fallback'].update(risk='LOW'),
            lambda d:(d['ranked'].clear(),d['excluded'].update(A='x',B='x'),d.update(warning='none')),
        ]
        for mutation in mutations:
            payload=copy.deepcopy(good); mutation(payload)
            with patch('backend.api.subprocess.run',return_value=subprocess.CompletedProcess([],0,stdout=json.dumps(payload))):
                self.assertEqual(self.call().status_code,503)
    def test_utf8_and_overflow_inputs(self):
        path='/api/v1/charging/recommend'
        for body in ['{"source":"SIMULATION","soc":32}'.encode('utf-16'), b'{"source":"SIMULATION","soc":1e999}', b'{"source":"SIMULATION","soc":'+b'9'*1000+b'}']:
            self.assertEqual(self.client.post(path,content=body,headers={'content-type':'application/json'}).status_code,422)
    def test_declared_body_length(self):
        path='/api/v1/charging/recommend'
        body=b'{"source":"SIMULATION","soc":32}'
        for size in [len(body)-1,len(body)+1]:
            self.assertEqual(self.client.post(path,content=body,headers={'content-type':'application/json','content-length':str(size)}).status_code,400)
    def test_thresholds_all_events(self):
        from typing import get_args
        from .api import Event
        for event in get_args(Event):
            for soc in [0,15.999,16,17.999,18,19.999,20,21.999,22,100]:
                r=self.call(event=event,soc=soc)
                self.assertEqual(r.status_code,200,(event,soc,r.text))
    def test_receive_timeout(self):
        import asyncio
        from .api import BoundedFixtureBody
        messages=[]
        async def run():
            async def receive(): raise TimeoutError()
            async def send(message): messages.append(message)
            async def unexpected(*args): self.fail('Timeout reached application')
            await BoundedFixtureBody(unexpected)({'type':'http','path':'/api/v1/charging/recommend','method':'POST','headers':[(b'content-type',b'application/json')]},receive,send)
        asyncio.run(run())
        self.assertEqual(messages[0]['status'],408)
    def test_ambiguous_framing(self):
        import asyncio
        from .api import BoundedFixtureBody
        for headers in [
            [(b'content-type',b'application/json'),(b'content-length',b'2'),(b'content-length',b'3')],
            [(b'content-type',b'application/json'),(b'content-length',b'2'),(b'transfer-encoding',b'chunked')],
            [(b'content-type',b'application/json'),(b'content-type',b'text/plain')],
            [(b'content-type',b'application/json'),(b'content-length',b'+2')],
        ]:
            messages=[]
            async def run():
                async def receive(): self.fail('Invalid framing reached body read')
                async def send(message): messages.append(message)
                async def unexpected(*args): self.fail('Invalid framing reached app')
                await BoundedFixtureBody(unexpected)({'type':'http','path':'/api/v1/charging/recommend','method':'POST','headers':headers},receive,send)
            asyncio.run(run())
            self.assertEqual(messages[0]['status'],400)
if __name__=='__main__': unittest.main()
