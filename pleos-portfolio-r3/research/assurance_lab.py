"""Bounded offline fixture assurance. No real vehicle inputs or operational routing.
All costs are abstract integer resource units and all labels are fictional.
"""
from dataclasses import dataclass, asdict
import hashlib
import json
from research.resilience_lab import Node, Edge, valid_key, quantity

MAX_SCENARIOS = 64

@dataclass(frozen=True)
class Scenario:
    key: str
    failed_domains: tuple[str, ...] = ()
    failed_nodes: tuple[str, ...] = ()
    extra_cost: int = 0

@dataclass(frozen=True)
class Case:
    scenario: str
    survivors: tuple[str, ...]
    excluded: tuple[tuple[str, str], ...]

@dataclass(frozen=True)
class Audit:
    primary: str
    cases: tuple[Case, ...]

    @property
    def covered(self):
        return sum(bool(c.survivors) for c in self.cases)

    @property
    def minimum_options(self):
        return min(len(c.survivors) for c in self.cases)


def _labels(values, allowed, limit):
    return (type(values) is tuple and len(values) <= limit
            and all(valid_key(v) and v in allowed for v in values)
            and len(set(values)) == len(values))


def audit(nodes, edges, scenarios, budget, reserve):
    """For each eligible primary, audit direct outgoing alternatives under explicit cases.

    Cases always assume the primary is unavailable. Extra cost applies to each
    alternative edge only. No probability, independence or real-world safety claim.
    All graph and scenario data are validated before any results are constructed.
    """
    if not quantity(budget) or not quantity(reserve) or reserve > budget:
        raise ValueError('invalid fixture budget')
    if (type(nodes) not in (list, tuple) or len(nodes) > 100 or
        type(edges) not in (list, tuple) or len(edges) > 9900 or
        type(scenarios) not in (list, tuple) or not 1 <= len(scenarios) <= MAX_SCENARIOS):
        raise ValueError('invalid fixture cardinality')
    by_id = {}
    for n in nodes:
        if (type(n) is not Node or not valid_key(n.key) or n.key in by_id or
            not quantity(n.entry_cost) or type(n.domains) is not tuple or
            len(n.domains) > 8 or any(not valid_key(d) for d in n.domains) or
            len(set(n.domains)) != len(n.domains)):
            raise ValueError('invalid node')
        by_id[n.key] = n
    domains = {d for n in nodes for d in n.domains}
    if len(domains) > 32:
        raise ValueError('too many domains')
    outgoing = {k: {} for k in by_id}
    for e in edges:
        if (type(e) is not Edge or not valid_key(e.source) or not valid_key(e.target) or
            e.source not in by_id or e.target not in by_id or e.source == e.target or
            e.target in outgoing[e.source] or not quantity(e.cost)):
            raise ValueError('invalid edge')
        outgoing[e.source][e.target] = e.cost
    ids, signatures = set(), set()
    for s in scenarios:
        if (type(s) is not Scenario or not valid_key(s.key) or s.key in ids or
            not _labels(s.failed_domains, domains, 32) or
            not _labels(s.failed_nodes, by_id, 100) or not quantity(s.extra_cost)):
            raise ValueError('invalid scenario')
        signature = (frozenset(s.failed_domains), frozenset(s.failed_nodes), s.extra_cost)
        if signature in signatures:
            raise ValueError('duplicate scenario semantics')
        signatures.add(signature)
        ids.add(s.key)
    findings = []
    for key, node in sorted(by_id.items()):
        if not node.domains or node.entry_cost + reserve > budget:
            continue
        cases = []
        for s in sorted(scenarios, key=lambda s: s.key):
            blocked_domains, blocked_nodes = set(s.failed_domains), set(s.failed_nodes)
            survivors, excluded = [], []
            for target, cost in sorted(outgoing[key].items()):
                alt = by_id[target]
                if not alt.domains:
                    reason = 'UNKNOWN_DOMAIN'
                elif target in blocked_nodes:
                    reason = 'NODE_UNAVAILABLE'
                elif blocked_domains.intersection(alt.domains):
                    reason = 'DOMAIN_UNAVAILABLE'
                elif node.entry_cost + cost + s.extra_cost + reserve > budget:
                    reason = 'RESOURCE_LIMIT'
                else:
                    survivors.append(target)
                    continue
                excluded.append((target, reason))
            cases.append(Case(s.key, tuple(survivors), tuple(excluded)))
        findings.append(Audit(key, tuple(cases)))
    return tuple(findings)


def report(nodes, edges, scenarios, budget, reserve):
    """Return a canonical, content-addressed report, with complete fixture provenance."""
    results = audit(nodes, edges, scenarios, budget, reserve)
    fixture = {'nodes': [{'key': n.key, 'entry_cost': n.entry_cost, 'domains': sorted(n.domains)}
                         for n in sorted(nodes, key=lambda n: n.key)],
               'edges': [asdict(e) for e in sorted(edges, key=lambda e: (e.source, e.target))],
               'scenarios': [{'key': s.key, 'failed_domains': sorted(s.failed_domains),
                              'failed_nodes': sorted(s.failed_nodes), 'extra_cost': s.extra_cost}
                             for s in sorted(scenarios, key=lambda s: s.key)],
               'budget': budget, 'reserve': reserve}
    payload = json.dumps(fixture, sort_keys=True, separators=(',', ':'), allow_nan=False)
    included = {r.primary for r in results}
    return {'schema_version': 1, 'data_mode': 'SYNTHETIC_ONLY',
            'fixture_sha256': hashlib.sha256(payload.encode('utf-8')).hexdigest(),
            'fixture': fixture,
            'excluded_primaries': [{'key': n.key, 'reason': 'UNKNOWN_DOMAIN' if not n.domains else 'RESOURCE_LIMIT'}
                                   for n in sorted(nodes, key=lambda n: n.key) if n.key not in included],
            'findings': [{**asdict(r), 'covered': r.covered, 'total': len(r.cases),
                          'minimum_options': r.minimum_options} for r in results]}


def demo():
    nodes = [Node('A', 2, ('X',)), Node('B', 3, ('X','P')), Node('C', 4, ('Y',)), Node('D', 3, ())]
    edges = [Edge('A','B',2), Edge('A','C',3), Edge('A','D',1), Edge('B','C',2)]
    cases = [Scenario('primary-only'), Scenario('shared-X', ('X',)),
             Scenario('compound', ('X','Y')), Scenario('resource-stress', extra_cost=2),
             Scenario('node-loss', failed_nodes=('C',))]
    return report(nodes, edges, cases, 7, 1)

if __name__ == '__main__':
    print(json.dumps(demo(), indent=2, sort_keys=True, allow_nan=False))
