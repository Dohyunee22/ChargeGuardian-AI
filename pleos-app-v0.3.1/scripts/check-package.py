#!/usr/bin/env python3
"""Verify archived files, Python syntax, links and offline manifest policy.
Does not compile Android or validate dependency resolution.
"""
import ast
import sys
import hashlib
from pathlib import Path
import re
import xml.etree.ElementTree as ET

ROOT=Path(__file__).resolve().parents[1]
MANIFEST=ROOT/'validation/SOURCE_MANIFEST.sha256'
IGNORED={'.git','.gradle','.idea','.venv','build','__pycache__'}

def tracked_files():
    return {p.relative_to(ROOT).as_posix():p for p in ROOT.rglob('*')
            if p.is_file() and p!=MANIFEST and not any(x in IGNORED for x in p.relative_to(ROOT).parts)}

def main():
    if not __debug__:
        raise SystemExit('Refusing optimized Python: assertions must be active')
    for p in ROOT.rglob('*'):
        if not any(x in IGNORED for x in p.relative_to(ROOT).parts) and p.is_symlink():
            raise SystemExit(f'Symlink prohibited: {p.relative_to(ROOT)}')
    files=tracked_files()
    seen=set()
    for line in MANIFEST.read_text(encoding='utf-8').splitlines():
        digest,name=line.split('  ',1)
        assert name not in seen and name in files, f'Unexpected manifest path: {name}'
        assert re.fullmatch('[a-f0-9]{64}',digest), name
        assert hashlib.sha256(files[name].read_bytes()).hexdigest()==digest, name
        seen.add(name)
    assert seen==set(files),f'Unlisted files: {set(files)-seen}'
    links=0
    for name,p in files.items():
        assert p.suffix.lower() not in {'.pdf','.apk','.jar','.zip','.jks','.keystore','.pem','.key'},name
        assert not p.is_symlink(),name
        if p.suffix=='.py': ast.parse(p.read_text(encoding='utf-8'),filename=name)
        if p.suffix=='.md':
            for target in re.findall(r'\]\(([^)]+)\)',p.read_text(encoding='utf-8')):
                if target.startswith(('http://','https://','#','mailto:')): continue
                # Only actual Markdown links, not mathematical text in code.
                target=target.split('#')[0]
                if not target: continue
                dest=(p.parent/target).resolve()
                assert dest.is_relative_to(ROOT) and dest.exists(),f'Broken link: {name} -> {target}'
                links+=1
    manifest=ET.parse(ROOT/'app/src/main/AndroidManifest.xml').getroot()
    assert not manifest.findall('uses-permission'),'No permissions expected in offline lab'
    ns='{http://schemas.android.com/apk/res/android}'
    assert any(e.get(ns+'name')=='android.hardware.type.automotive' and e.get(ns+'required')=='true' for e in manifest.findall('uses-feature'))
    assert any(e.get(ns+'name')=='distractionOptimized' and e.get(ns+'value')=='false' for e in manifest.findall('.//meta-data'))
    ET.parse(ROOT/'app/src/main/res/values/styles.xml')
    for file in ['README.md','app/build.gradle.kts','app/src/main/java/com/chargeguardian/pleos/MainActivity.kt','backend/api.py']:
        assert '0.3.1' in (ROOT/file).read_text(encoding='utf-8'),f'Version mismatch: {file}'
    print(f'PASS: {len(seen)} SHA-256 entries, {links} local Markdown links, Python syntax, Android XML and offline manifest policy')
    print('PASS: source/UI/backend release version 0.3.1 consistent')
    print('NOTE: static package checks only; Android dependency resolution and compilation not tested')
if __name__=='__main__': main()
