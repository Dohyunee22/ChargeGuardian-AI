import random
import unittest
from research.resilience_lab import Node, Edge, evaluate

class ResilienceChecks(unittest.TestCase):
    def setUp(self):
        self.nodes = [Node('A',2,('X',)), Node('B',3,('X',)), Node('C',3,('Y',))]
        self.edges = [Edge('A','B',1), Edge('A','C',2)]
    def test_shared_domain(self):
        a = evaluate(self.nodes,self.edges[:1],6,1)[0]
        self.assertEqual(a.uncovered,('domain:X',))
    def test_independent_domains(self):
        a = evaluate(self.nodes,self.edges,6,1)[0]
        self.assertEqual((a.covered,a.total,a.minimum_options),(3,3,1))
    def test_unknown_domain(self):
        nodes = self.nodes[:1]+[Node('B',3,())]
        self.assertEqual(evaluate(nodes,self.edges[:1],6,1)[0].covered,0)
    def test_directionality(self):
        b = evaluate(self.nodes,self.edges,6,1)[1]
        self.assertEqual(b.covered,0)
    def test_budget_boundary(self):
        self.assertEqual(evaluate(self.nodes,self.edges,5,1)[0].covered,3)
        self.assertEqual(evaluate(self.nodes,self.edges,4,1)[0].uncovered,('domain:X',))
    def test_unreachable_primary(self):
        self.assertEqual(evaluate(self.nodes,self.edges,1,1),())
    def test_invalid_inputs(self):
        for budget,reserve in [(float('nan'),1),(True,0),(3,-1),(1,2),(10001,0)]:
            with self.subTest(budget=budget,reserve=reserve), self.assertRaises(ValueError): evaluate(self.nodes,self.edges,budget,reserve)
    def test_invalid_graph(self):
        for nodes,edges in [(self.nodes+[self.nodes[0]],self.edges),(self.nodes,self.edges+self.edges),(self.nodes,[Edge('A','Z',1)]),(self.nodes,[Edge('A','A',1)]),(self.nodes,[Edge('A','B',-1)]),([Node('A',1,('X','X'))],[])]:
            with self.subTest(nodes=nodes,edges=edges), self.assertRaises(ValueError): evaluate(nodes,edges,6,1)
    def test_empty(self): self.assertEqual(evaluate([],[],0,0),())
    def test_permutation_and_reference(self):
        rng=random.Random(42)
        for _ in range(300):
            nodes=[Node(str(i),rng.randrange(6),tuple(d for d in ('X','Y','Z') if rng.randrange(2))) for i in range(6)]
            edges=[Edge(a.key,b.key,rng.randrange(6)) for a in nodes for b in nodes if a!=b and rng.randrange(2)]
            budget=rng.randrange(12); reserve=rng.randrange(budget+1)
            actual=evaluate(nodes,edges,budget,reserve)
            self.assertEqual(actual,evaluate(list(reversed(nodes)),list(reversed(edges)),budget,reserve))
            domains=sorted({d for n in nodes for d in n.domains})
            for f in actual:
                primary=next(n for n in nodes if n.key==f.primary)
                counts=[sum(1 for b in nodes if b.key!=primary.key and b.domains and d not in b.domains and any(e.source==primary.key and e.target==b.key and primary.entry_cost+e.cost+reserve<=budget for e in edges)) for d in [None]+domains]
                self.assertEqual((f.covered,f.total,f.minimum_options),(sum(c>0 for c in counts),len(counts),min(counts)))
    def test_maximum_graph(self):
        nodes=[Node(str(i),1,('X' if i%2 else 'Y',)) for i in range(100)]
        edges=[Edge(a.key,b.key,1) for a in nodes for b in nodes if a!=b]
        self.assertEqual(len(edges),9900)
        result=evaluate(nodes,edges,3,1)
        self.assertEqual(len(result),100)
        self.assertTrue(all(f.covered==3 and f.minimum_options>=49 for f in result))

if __name__=='__main__': unittest.main()
