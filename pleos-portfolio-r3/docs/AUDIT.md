# Source review and engineering decisions

Review scope: functional requirements, earlier mock implementation, revision and state identity, observation freshness, interface behavior, and experimental validation. The earlier MVP manifest was verified before integration. Historical revisions outside the available review scope are not claimed to have been audited.

| Review finding | Original MVP | Engineering edition |
|---|---|---|
| A01 Alternative station evaluated from origin | Reused directly eligible station list | Separate B access/connector/status check at cumulative ETA and energy from A |
| A02 Station status conflated | Aggregated status/count | Explicit charger records; compatible available units counted independently |
| A03 Freshness | Single age field | Independent timestamps with chronology and future-time checks |
| A04 Operating schedule | Boolean access | Explicit simplified closes-in-minutes and estimated cumulative ETA check |
| A05 State continuity | UI directly recomputes | Revision-based reducer; duplicates, stale updates, conflicts and preview invalidation |
| A06 Replanning | Immediate ranking | Small-change proposal hysteresis; invalid candidate cannot be retained |
| A07 Input validation | Limited range checks | Finite inputs, explicit ranges, duplicate charger/route IDs, unknown source and topology checks |
| A08 UX | One dashboard and audit toggle | Separate pages, 3 palettes, explicit mock restriction test and 12 event cases |
| A09 Backend | Not implemented | Local FastAPI contract calling shared JVM engine, not Android network integration |
| A10 AI | Future plan only | Offline synthetic statistical comparison, no production predictions |

## Engineering principles and assumptions

The design separates requested actions from applied state, preserves independent degraded operation, and records verification evidence. Revision and payload identity are checked explicitly; observation time is distinguished from processing time. The interface labels simulated data and fault states. No physical hardware functions are implemented.

Experimental components are separated from application logic. Constraints are checked explicitly, and the statistical experiment uses a held-out chronological partition. Reproducibility and measured evaluation are required before interpreting a model result.

The scope and acceptance criteria are tracked in [requirements](REQUIREMENTS_TRACEABILITY.md). Score weights, 15-minute synthetic observation threshold, 30-minute qualitative ETA threshold, 0.10 score hysteresis, and fixture bounds are illustrative engineering choices. They are not empirically calibrated or actual operational thresholds. The 3rd-party SDK integration is intentionally absent because access/permissions and environment cannot be verified here.

## Review update 0.2.1

The local API now rejects malformed response envelopes (including JSON arrays and null), inconsistent source/event identities and missing ranked/excluded structures. Regression checks cover injected process timeouts, capacity exhaustion and recovery, directional fallback, invalid clock and route identity, and stale or incorrect preview requests. These tests concern the synthetic application only.
