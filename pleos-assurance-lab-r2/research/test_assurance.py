import random
import unittest
from research.assurance_lab import Node, Edge, Scenario, audit, report, demo

class AssuranceChecks(unittest.TestCase):
    def setUp(self):
        self.nodes = [Node('A',2,('X',)), Node('B',3,('X',)), Node('C',4,('Y',)), Node('D',1,())]
        self.edges = [Edge('A','B',1), Edge('A','C',2), Edge('A','D',0)]
        self.cases = [Scenario('base'), Scenario('compound',('X','Y')), Scenario('stress',extra_cost=2)]

    def test_compound_failure(self):
        a = audit(self.nodes,self.edges,self.cases,5,1)[0]
        self.assertEqual(a.cases[0].survivors,('B','C'))
        self.assertEqual(a.cases[1].survivors,())
        self.assertEqual(a.covered,1)
        self.assertEqual(a.minimum_options,0)

    def test_exclusion_reasons(self):
        a = audit(self.nodes,self.edges,self.cases,5,1)[0]
        self.assertEqual(dict(a.cases[0].excluded),{'D':'UNKNOWN_DOMAIN'})
        self.assertEqual(dict(a.cases[1].excluded)['B'],'DOMAIN_UNAVAILABLE')
        self.assertEqual(dict(a.cases[2].excluded)['C'],'RESOURCE_LIMIT')

    def test_node_failure(self):
        a = audit(self.nodes,self.edges,[Scenario('loss',failed_nodes=('B',))],5,1)[0]
        self.assertEqual(a.cases[0].survivors,('C',))
        self.assertEqual(dict(a.cases[0].excluded)['B'],'NODE_UNAVAILABLE')

    def test_exact_boundary(self):
        for budget, expected in [(4,('B',)),(5,('B','C'))]:
            self.assertEqual(audit(self.nodes,self.edges,[Scenario('base')],budget,1)[0].cases[0].survivors,expected)

    def test_no_reverse_inference(self):
        self.assertEqual(audit(self.nodes,self.edges,self.cases,5,1)[1].covered,0)

    def test_excluded_primary(self):
        r = report(self.nodes,self.edges,self.cases,3,1)
        self.assertEqual({x['key']:x['reason'] for x in r['excluded_primaries']},{'B':'RESOURCE_LIMIT','C':'RESOURCE_LIMIT','D':'UNKNOWN_DOMAIN'})

    def test_invalid_scenarios(self):
        for scenarios in [[],[Scenario('a'),Scenario('a',extra_cost=1)],
                          [Scenario('a'),Scenario('b')],[Scenario('a',('Z',))],
                          [Scenario('a',('X','X'))],[Scenario('a',failed_nodes=('Z',))],
                          [Scenario('a',extra_cost=True)],[Scenario('a',extra_cost=-1)],
                          [Scenario(str(i),extra_cost=i) for i in range(65)]]:
            with self.subTest(scenarios=scenarios), self.assertRaises(ValueError):
                audit(self.nodes,self.edges,scenarios,5,1)

    def test_invalid_graph(self):
        for nodes,edges,budget,reserve in [(self.nodes+self.nodes,self.edges,5,1),
            (self.nodes,self.edges+self.edges,5,1),(self.nodes,[Edge('A','Q',1)],5,1),
            (self.nodes,[Edge('A','B',True)],5,1),(self.nodes,self.edges,True,1),
            (self.nodes,self.edges,5,6),([Node('A',1,('X','X'))],[],5,1)]:
            with self.subTest(nodes=nodes,edges=edges), self.assertRaises(ValueError):
                audit(nodes,edges,[Scenario('base')],budget,reserve)

    def test_report_determinism_and_identity(self):
        r = report(self.nodes,self.edges,self.cases,5,1)
        self.assertEqual(r,report(self.nodes[::-1],self.edges[::-1],self.cases[::-1],5,1))
        self.assertNotEqual(r['fixture_sha256'],report(self.nodes,self.edges,self.cases,6,1)['fixture_sha256'])
        self.assertEqual(r['data_mode'],'SYNTHETIC_ONLY')

    def test_independent_reference_and_monotonicity(self):
        rng = random.Random(20261202)
        for _ in range(400):
            nodes = [Node(str(i),rng.randrange(6),tuple(d for d in ('X','Y') if rng.randrange(2))) for i in range(6)]
            edges = [Edge(a.key,b.key,rng.randrange(6)) for a in nodes for b in nodes if a!=b and rng.randrange(2)]
            domains = sorted({d for n in nodes for d in n.domains})
            cases = [Scenario('base'),Scenario('stress',extra_cost=2),
                     Scenario('compound',tuple(domains),failed_nodes=('1',),extra_cost=1)]
            budget, reserve = rng.randrange(1,15), 1
            expected = {}
            for a in nodes:
                if a.domains and a.entry_cost+reserve <= budget:
                    expected[a.key] = {s.key:tuple(sorted(b.key for b in nodes if b.domains and b.key not in s.failed_nodes and not any(d in b.domains for d in s.failed_domains) and any(e.source==a.key and e.target==b.key and a.entry_cost+e.cost+s.extra_cost+reserve<=budget for e in edges))) for s in cases}
            actual = audit(nodes,edges,cases,budget,reserve)
            self.assertEqual({a.primary:{c.scenario:c.survivors for c in a.cases} for a in actual},expected)
            for a in actual:
                self.assertTrue(all(set(c.survivors)<=set(a.cases[0].survivors) for c in a.cases[1:]))

    def test_maximum_graph(self):
        nodes = [Node(str(i),1,('X' if i%2 else 'Y',)) for i in range(100)]
        edges = [Edge(a.key,b.key,1) for a in nodes for b in nodes if a!=b]
        cases = [Scenario(str(i),extra_cost=i) for i in range(64)]
        result = audit(nodes,edges,cases,100,1)
        self.assertEqual(len(result),100)
        self.assertTrue(all(a.covered==64 and a.minimum_options==99 for a in result))

    def test_demo(self):
        self.assertEqual(demo(),demo())

if __name__ == '__main__': unittest.main()
