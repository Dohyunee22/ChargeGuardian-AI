# Source review and engineering decisions

Reviewed material: ChargeGuardian AI 20-page technical plan (2026-11-15), 25-page entry/application document, prior ChargeGuardian Pleos MVP, Accessible Dial 10-page plan, AccessibleDial Bauhaus White Edition System Audited ZIP (audit report, state_contract, session_guard, sample_guard and white UI notes), and QML_Test(2).py. The original documents and source ZIPs are not redistributed. The available earlier MVP manifest was verified before copying. Not all historical code from other conversations is present; no claim of reviewing every historical revision.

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

## Reference practices

Accessible Dial plan sections 1.3, 3.2, 7 and 9.4 distinguish applied state from commands, independent degraded operation, tests and evidence. The ZIP's state contract and session guard explicitly compare revisions and identities; its sample guard distinguishes source sampling from processing time. This edition adapts these principles, not ESP32 drivers, hardware controls, MQTT credentials or code. White edition notes inform palette and fault/data labeling. No physical hardware functions are reused.

QML_Test(2).py separates the classical feature extractor, quantum circuit, resource assertions and training loop. Its test subset is constructed but not evaluated; the model is unrelated to charging. This edition borrows modularity, explicit constraints and reproducible evaluation, not Fashion-MNIST weights, labels or quantum gates. The statistical experiment has a held-out chronological partition. It does not claim quantum acceleration.

The original ChargeGuardian plan (sections 2–10) drives scope and acceptance criteria. Added score weights, 15-minute synthetic observation threshold, 30-minute qualitative ETA threshold, 0.10 score hysteresis, and fixture bounds are illustrative engineering choices. They are not empirically calibrated or actual operational thresholds. The 3rd-party SDK integration is intentionally absent because access/permissions and environment cannot be verified here.

## Review update 0.2.1

The local API now rejects malformed response envelopes (including JSON arrays and null), inconsistent source/event identities and missing ranked/excluded structures. Regression checks cover injected process timeouts, capacity exhaustion and recovery, directional fallback, invalid clock and route identity, and stale or incorrect preview requests. These tests concern the synthetic application only.
