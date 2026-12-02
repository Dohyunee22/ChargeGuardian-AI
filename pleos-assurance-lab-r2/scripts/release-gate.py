#!/usr/bin/env python3
"""Local host gate; intentionally cannot certify a vehicle or emulator release."""
import json
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def run(label, args, timeout):
    try:
        proc = subprocess.run(args, cwd=ROOT, timeout=timeout, check=False,
                              stdout=sys.stderr, stderr=sys.stderr)
        return {'stage': label, 'status': 'PASS' if proc.returncode == 0 else 'FAIL',
                'exit_code': proc.returncode}
    except (OSError, subprocess.TimeoutExpired) as exc:
        return {'stage': label, 'status': 'FAIL', 'error': type(exc).__name__}


def gate(execute=run):
    stages = []
    for label, command, timeout in [
        ('package', [sys.executable, 'scripts/check-package.py'], 60),
        ('host_regression', ['bash', 'scripts/check-all.sh'], 600),
    ]:
        if stages and stages[-1]['status'] != 'PASS':
            stages.append({'stage': label, 'status': 'SKIPPED'})
        else:
            stages.append(execute(label, command, timeout))
    return {'schema_version': 1, 'scope': 'OFFLINE_SYNTHETIC_HOST_ONLY',
            'host_gate': 'PASS' if all(x['status']=='PASS' for x in stages) else 'FAIL',
            'stages': stages,
            'android_build': 'NOT_VERIFIED_BY_GATE',
            'pleos_emulator': 'NOT_VERIFIED_BY_GATE',
            'vehicle_release': 'NOT_AUTHORIZED'}


if __name__ == '__main__':
    if not __debug__:
        raise SystemExit('Optimized Python is not allowed')
    result = gate()
    print(json.dumps(result, sort_keys=True, indent=2))
    sys.exit(0 if result['host_gate']=='PASS' else 1)
