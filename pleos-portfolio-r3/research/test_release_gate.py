import importlib.util
from pathlib import Path
import unittest

spec = importlib.util.spec_from_file_location('release_gate', Path(__file__).resolve().parents[1] / 'scripts/release-gate.py')
module = importlib.util.module_from_spec(spec)
spec.loader.exec_module(module)

class GateChecks(unittest.TestCase):
    def test_pass_is_host_only(self):
        r = module.gate(lambda label, *_: {'stage':label,'status':'PASS'})
        self.assertEqual(r['host_gate'],'PASS')
        self.assertEqual(r['vehicle_release'],'NOT_AUTHORIZED')
        self.assertEqual(r['android_build'],'NOT_VERIFIED_BY_GATE')
    def test_fail_closed(self):
        called=[]
        def fail(label,*_):
            called.append(label)
            return {'stage':label,'status':'FAIL'}
        r=module.gate(fail)
        self.assertEqual(called,['package'])
        self.assertEqual(r['host_gate'],'FAIL')
        self.assertEqual(r['stages'][1]['status'],'SKIPPED')
    def test_regression_failure(self):
        r=module.gate(lambda label,*_: {'stage':label,'status':'PASS' if label=='package' else 'FAIL'})
        self.assertEqual(r['host_gate'],'FAIL')
        self.assertEqual(r['vehicle_release'],'NOT_AUTHORIZED')
