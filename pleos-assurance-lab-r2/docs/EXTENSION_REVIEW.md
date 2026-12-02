# v0.4.0 — Graph-indexed simulation and comparative validation

## Scope

This release extends v0.3.1 without changing the original design proposal, actual vehicle integration status or the fixed HTTP request schema. It remains stationary, synthetic-only research software. No external credentials, vehicle APIs, physical controls or navigation dispatch were added. Core and local API checks were rerun. Compose changes are source-reviewed, not Android-runtime verified.

## Review findings and changes

| Finding | Change | Evidence |
|---|---|---|
| The fallback search scanned every station for each eligible station, even when the graph was sparse. | Group directed edges by origin and index stations by ID. Only existing outgoing legs are evaluated. | 600 independent reference comparisons, permutation checks and dense fixture |
| Finding the best fallback sorted every feasible alternative. | Use minWithOrNull with the same risk/time/remaining-energy/ID comparator. | Same deterministic reference checks |
| The same charger observations were validated repeatedly. | Aggregate per-station evidence once per immutable scenario; evaluate operating-window conditions separately at each cumulative ETA. Preserve exclusion precedence. | Existing status, freshness, eligibility, and ETA checks |
| Rejected revision events left a preview available. | Clear preview on stale/conflict/invalid events and prevent creating a new preview until an accepted or duplicate snapshot. Keep the prior result for audit. | New reducer checks |
| The mock restricted UI hid but retained a preview. | Clear preview on entry and guard preview actions with the restriction flag. | Source review; emulator test pending |
| Headers were collapsed to a dictionary before duplicate inspection. | Reject duplicate Content-Type, Content-Length, Transfer-Encoding and simultaneous Content-Length/Transfer-Encoding; accept only decimal digit length. | Direct ASGI middleware tests |
| No runnable fixed-fixture comparative experiment. | Add ComparisonLab, with a nearest-eligible baseline and explicit asymmetric counterexample. | Deterministic comparison group and recorded output |

## Algorithm complexity

Let V be stations, E directed legs, C total chargers, and K eligible primary candidates. Expected hash-map cost is assumed. Station validation and observation aggregation cost O(V+C); graph indexing costs O(V+E); fallback examination costs O(E) in the worst case; primary sorting costs O(K log K). Thus the main search is expected O(V+C+E+K log K), excluding string-length bounds and immutable-copy constants. Memory is O(V+C+E+K). Previously, station scanning, repeated charger inspections, and per-primary fallback sorting added work. This is an algorithmic bound, not a measured speedup or deployment benchmark.

The 200-station, 39,800-directed-edge synthetic case was checked twice with reversed station/edge order. The existing maximum-size policy remains 200 stations, 40,000 legs and 100 chargers per station. The existing reserve tolerance of 1e-9 percentage points remains in the synthetic numeric contract; the earlier threshold and nonfinite tests still pass. No physical range or safety inference follows from these checks.

## Comparison protocol

All 12 fixed events are crossed with integer mock SoC 0 through 100. Both selection methods share exactly the same eligibility filtering, fallback calculations and available candidates; the baseline chooses minimum direct distance, then station ID. The fallback-aware method uses the existing ranking. This isolates selection policy rather than comparing different filtering rules.

| Metric | Nearest eligible | Fallback-aware |
|---|---:|---:|
| Fixture cases | 1212 | 1212 |
| Selected candidate | 753 | 753 |
| Selected candidate with a fallback | 162 | 162 |
| No candidate | 459 | 459 |

The selected station differs in 81 cases. The fixed grid does not show improved fallback coverage. A separately constructed directed graph with only B→A as a fallback leg demonstrates the policy distinction: nearest selects A without a fallback; fallback-aware selects B with A as fallback. This deliberately constructed example is not evidence of average improvement. No actual charging outcomes, performance guarantees or field data are used.

## Verification and remaining work

- Core: 56 check groups; API: 27 tests. These are host-side checks, not independent field trials.
- Retain the previous 600 reference comparisons, 120 HTTP threshold combinations and synthetic transition research.
- Actual Android build/lint, screen-size acceptance, SDK permission/capability checks, Pleos emulator validation, actual driving-state restrictions and real data collection are still unverified or unimplemented.
- The local API is a loopback-only development service; ASGI header validation is not a production network security certification.
- This research prototype is not suitable for real charging decisions or vehicle operation.
