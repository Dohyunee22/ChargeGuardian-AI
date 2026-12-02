# Assurance Lab r2 — bounded synthetic evidence

This extension is an offline engineering exercise. It does not change Android 0.4.0, the Kotlin recommendation engine, the FastAPI contract, or any real vehicle behavior. It is not a safety certification, production release or claim of novelty against an OEM's internal products.

## Problem and evidence model

r1 enumerated one primary failure and each single failure domain. r2 instead accepts a finite, explicit, nonempty suite of fictional cases. Each case may mark several domains, individual nodes, and an extra abstract resource cost. It does not infer failure likelihoods, correlations, or real infrastructure topology. Duplicate scenario semantics are rejected to prevent accidental double-counting. Unknown domain labels on a node exclude that node from audited alternatives; known-domain labels do not establish actual independence. The primary is assumed unavailable in every case. Only explicitly supplied directed edges are evaluated; intermediate nodes and path search are out of scope.

For primary i, target j, and scenario w, include j exactly when its labels are known, its ID and domains are not blocked, and its entry-independent directed edge cost plus i's entry cost, the scenario increment and reserve does not exceed the fictional budget. All arithmetic uses bounded nonnegative integers. A case retains a complete partition of each outgoing edge into a surviving candidate or a single deterministic exclusion reason. Reason precedence: UNKNOWN_DOMAIN, NODE_UNAVAILABLE, DOMAIN_UNAVAILABLE, RESOURCE_LIMIT. Excluded primaries are listed separately. Empty graphs produce an empty findings list, not a successful coverage claim.

## Requirements and acceptance evidence

| ID | Requirement | Acceptance evidence |
|---|---|---|
| AS-01 | Explicit nonempty scenario suite, bounded and validated | Invalid input and duplicate case tests |
| AS-02 | Compound domain and individual node loss | Compound and node failure tests |
| AS-03 | Exact abstract resource boundary | Boundary and seeded reference comparison |
| AS-04 | Explain all outgoing alternatives | Exclusion reason tests |
| AS-05 | No implicit reverse edges | Directionality test |
| AS-06 | Canonical fixture identity and deterministic output | Permutation and digest change tests |
| AS-07 | Stress fixture bounded | 100 nodes, 9,900 edges, 64 cases |
| AS-08 | Reject unsupported release claims | Gate fail-closed and scope tests |

The independent reference enumerates eligible primaries and candidates directly from the original edge list for 400 seeded fixtures including compound failure and increased resource costs. It checks complete survivor sets, not merely counts. The maximum stress fixture checks 633,600 candidate-case evaluations. No wall-clock SLA is claimed.

## Complexity and report contract

For V nodes, E edges, S explicit scenarios, and bounded domain labels, audit uses expected O(V log V + S log S + S E log V + S V + E) time (outgoing keys sorted for each case; average hash lookup). Space is O(V+E+S(V+E)) including the full witness report. The fixture digest uses sorted canonical JSON and SHA-256; it identifies content but is not a signature or trusted provenance proof. Report schema version 1 includes complete canonical fixture, excluded primaries, and each case's survivors and exclusion reasons. Coverage is the number of cases with at least one survivor; minimum options is the worst case count. Neither is a probability or guarantee. Scope is direct alternatives only; no recovery time, empirical failure distribution, or actual vehicle decision.

## Verification and release gates

From the repository root, with dependencies installed:

```bash
python3 -m unittest research.test_assurance research.test_release_gate -v
python3 -m research.assurance_lab
python3 scripts/release-gate.py
```

The last command checks the package manifest, then reruns all offline tests. Logs go to stderr and a structured gate result goes to stdout. Exit 0 denotes host-only checks passed; failure returns nonzero and skips dependent stages. Store redirected output outside the tracked archive. Android compile/lint must be independently run with the documented toolchain; Pleos emulator acceptance and OEM review remain separate. Never infer vehicle authorization from the host gate.

- [Example report](../validation/ASSURANCE_EXAMPLE.json)
- [New test results](../validation/ASSURANCE_RESULTS.txt)
- [Gate unit results](../validation/GATE_UNIT_RESULTS.txt)
- [Release readiness](RELEASE_READINESS.md)
