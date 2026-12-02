# Requirement traceability — original technical plan §§2, 10

| ID | Report requirement | Evidence in edition | Remaining |
|---|---|---|---|
| FR-01 | Vehicle SoC and source | MockProvider, synthetic UI, host tests | SDK acquisition |
| FR-02 | Current location | Synthetic known/missing flag | Real coordinates, manual region selection |
| FR-03 | Charger data | Per-charger fixtures and timestamps | Public API collection/normalization and persistence |
| FR-04 | Compatibility and access | Engine eligibility and closure tests | Full connector taxonomy, operating schedule |
| FR-05 | Energy reachability | Formula and regression tests | Real route, vehicle consumption validation |
| FR-06 | Recommendation and explanation | Primary/fallback, excluded reason and audit | UI/emulator acceptance |
| FR-07 | Status change | 12 mock events, revision reducer | Real asynchronous refresh and cooldown |
| FR-08 | Navigation | Revision-bound mock preview only | Approved NaviHelper SDK and error callbacks |
| FR-09 | Driving restrictions | Non-DO manifest, mock hidden-detail state | Actual CarUxRestrictions and platform approval |
| FR-10 | Communication errors | Mock offline, local API 503 and invalid input | Live API/SDK failures and cache |
| FR-11 | Availability prediction | Separate synthetic statistical experiment | Historical data, calibration, validated model |
| FR-12 | Actual charging success | Explicitly not claimed | Consented real session outcomes and evaluation |

## Original 12 test scenarios

| ID | Intended test | Current verification |
|---|---|---|
| TC-01 | Normal SoC/location | Core example, HTTP contract; UI pending |
| TC-02 | Connector mismatch | Core pass |
| TC-03 | Below reserve | Core pass |
| TC-04 | Primary state changes | Core and HTTP mock pass |
| TC-05 | Insufficient fallback energy | Core no-fallback and invariant tests; synthetic only |
| TC-06 | API timeout | Mock outage, unavailable-engine contract, injected subprocess timeout; no live infrastructure timeout test |
| TC-07 | Missing location | Core and HTTP fixture pass |
| TC-08 | Vehicle unsupported | Missing vehicle core fixture pass |
| TC-09 | Driving restrictions | Mock UI source only, platform test pending |
| TC-10 | Navigation failure | No actual SDK; stale preview tests only |
| TC-11 | Simulation label | Core source rejection, HTTP contract; UI pending |
| TC-12 | Repeatability | Core ordering and revision tests |

These statuses distinguish code/host/API evidence from Android/emulator/vehicle evidence. They do not claim the original 12 system-level tests passed. Nonfunctional requirements: deterministic core, bounded local mock API, no private fields or API keys, and explicit reasons are implemented; production security, accessibility, performance, reliability, and real vehicle compliance are not validated.
