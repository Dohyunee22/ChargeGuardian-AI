"""Offline graph resilience experiment. All identifiers and resource units are fictional.
No vehicle input, real routes, availability probabilities or navigation decisions.
"""
from dataclasses import dataclass

@dataclass(frozen=True)
class Node:
    key: str
    entry_cost: int
    domains: tuple[str, ...]

@dataclass(frozen=True)
class Edge:
    source: str
    target: str
    cost: int

@dataclass(frozen=True)
class Finding:
    primary: str
    covered: int
    total: int
    minimum_options: int
    uncovered: tuple[str, ...]


def valid_key(value):
    return isinstance(value, str) and 1 <= len(value) <= 32 and value.isascii() and all(c.isalnum() or c in '-_' for c in value)


def quantity(value):
    return type(value) is int and 0 <= value <= 10000


def evaluate(nodes, edges, budget, reserve):
    """Enumerate primary-only failure and primary + one known shared-domain outage.
    Coverage is a count of artificial scenarios, NOT a probability. Missing domain
    information excludes a node from the audited recovery set.
    """
    if not quantity(budget) or not quantity(reserve) or reserve > budget:
        raise ValueError('invalid fictional resource budget')
    if not isinstance(nodes, (list, tuple)) or not isinstance(edges, (list, tuple)) or len(nodes) > 100 or len(edges) > 9900:
        raise ValueError('invalid fixture size')
    by_id = {}
    domains = set()
    for n in nodes:
        if not isinstance(n, Node) or not valid_key(n.key) or n.key in by_id or not quantity(n.entry_cost) or not isinstance(n.domains, tuple) or len(n.domains) > 8 or any(not valid_key(d) for d in n.domains) or len(set(n.domains)) != len(n.domains):
            raise ValueError('invalid fictional node')
        by_id[n.key] = n
        domains.update(n.domains)
    if len(domains) > 32:
        raise ValueError('too many failure domains')
    outgoing = {k: {} for k in by_id}
    for e in edges:
        if not isinstance(e, Edge) or not valid_key(e.source) or not valid_key(e.target) or e.source not in by_id or e.target not in by_id or e.source == e.target or e.target in outgoing[e.source] or not quantity(e.cost):
            raise ValueError('invalid or duplicate directed edge')
        outgoing[e.source][e.target] = e.cost
    findings = []
    failures = [("primary-only", None)] + [(f"domain:{d}", d) for d in sorted(domains)]
    for key, node in sorted(by_id.items()):
        if not node.domains or node.entry_cost + reserve > budget:
            continue
        possible = [by_id[target] for target, cost in outgoing[key].items()
                    if by_id[target].domains and node.entry_cost + cost + reserve <= budget]
        counts = []
        for label, domain in failures:
            counts.append((label, sum(domain is None or domain not in alt.domains for alt in possible)))
        uncovered = tuple(label for label, count in counts if count == 0)
        findings.append(Finding(key, len(counts)-len(uncovered), len(counts), min(count for _, count in counts), uncovered))
    return tuple(findings)


def demo():
    nodes = [Node('A', 2, ('network-x', 'site-a')), Node('B', 3, ('network-x', 'site-b')),
             Node('C', 4, ('network-y', 'site-c')), Node('D', 5, ())]
    edges = [Edge('A','B',2), Edge('A','C',4), Edge('A','D',1), Edge('B','A',2), Edge('C','A',3)]
    print('SYNTHETIC RESILIENCE LAB — abstract resource units, not a driving tool')
    for f in evaluate(nodes, edges, 8, 2):
        print(f'{f.primary}: {f.covered}/{f.total} enumerated cases; min alternatives={f.minimum_options}; uncovered={f.uncovered}')
    print('Coverage is not a probability or a measured reliability rate.')

if __name__ == '__main__':
    demo()
