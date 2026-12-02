# ChargeGuardian AI — v0.3.0 release audit

## Decision and scope

This is a stationary-emulator educational simulation. The 20-page ChargeGuardian technical proposal and 25-page application define the intended architecture, not prior completed vehicle functionality. The existing v0.2.1 source was re-reviewed and preserved separately. The Accessible Dial state-contract/sample-freshness patterns and QML modular experiment design informed the review; their unrelated hardware and model code is not copied. No personal application forms, contact details, vehicle identifiers, confidential SDK artifacts or original PDFs are packaged.

## Defect register

| Finding | Consequence before change | Correction | Evidence |
|---|---|---|---|
| R01 Nested engine output only checked at envelope level | Invalid arrival, fallback or score could pass API | Strict Pydantic models and cross-field checks | Corruption injection |
| R02 Unbounded request JSON and duplicate keys | Ambiguous values or excessive request parsing | 4096-byte streaming cap, strict JSON parser, 413/415/422 | Body/framing tests |
| R03 Missing or contradictory candidate accounting | Incomplete decision audit | Verify partition and warning; degraded events must return empty sets | Mutation and all-event tests |
| R04 Stale/conflicting or forged preview | Old proposal might appear under a changed selection | Require exact snapshot identity at preview, invalidate on accepted revisions | Prior and expanded reducer groups; UI static |
| R05 Mutable collections in snapshots/results | External alias can modify an accepted decision | Defensive copies and unmodifiable collections | Mutation tests |
| R06 Oversized state copied before bounds check | Avoidable allocation | Bounds check before copying | 201-station test |
| R07 Invalid identity / name / connector / operating offset | Ambiguous audit or impossible operating window | Bounded IDs, names and time offsets | Invalid fixture tests |
| R08 Unchecked public timestamp helper clock | Out-of-domain fixture time accepted | Explicit fixture-clock bound | Boundary tests |
| R09 Version mismatch | UI/API and archive inconsistent | 0.3.0 throughout | Static version check |
| R10 Limited reference coverage | Unit tests could repeat same reasoning error | Separate integer reference enumerator over 600 seeded fixtures | Kotlin host results |
| R11 Capacity only mocked | Semaphore contention not exercised | Hold two actual slots, reject third, then recover | Concurrent TestClient test |
| R12 Partial jar output during rebuild | Local API could read incomplete jar | Build temporary jar then atomically replace | Script review; build executed |
| R13 Gradle check did not execute main-based core test harness | Standard check could omit regression tests | Register hostChecks under :core:check | Gradle configuration static only |
| R14 Packaging not independently checked | Missing links, unlisted files, inconsistent metadata | Package validator and SHA-256 inventory | Static check executed |

## Scope of independent reference check

Default synthetic vehicle capacity and efficiency imply 3 km per SoC percentage point. Random routes use integer multiples of 3 km; the independent test uses integer arithmetic and enumerates available directed edges to compare candidate identity, rank, fallback identity, risk, arrival and excluded set. This complements, but does not replace, continuous-input boundary tests. It is not a real-world estimator validation.

## Verification gates still open

| Gate | Status | Acceptance needed |
|---|---|---|
| Android dependency sync / compilation | BLOCKED in host | Build and lint in configured environment |
| Gradle hostChecks task | Configured, not run | Execute :core:check |
| Emulator UI / recreation / focus | Not run | Stationary test emulator; record resolution and version |
| Actual Pleos SDK, capability and UX policy | Not implemented | Separate authorized integration and review |
| External charger API / route service | Not implemented | Data contracts, credentials, privacy and provider validation |
| Actual availability model | Not implemented | Historical observations, time split and calibration |
| Real charging outcomes | Not measured | Appropriate real-data study |
| Production security / load / accessibility | Not certified | Dedicated external evaluation |

The synthetic rule-based grade is not a forecast. The app cannot control a vehicle or charging equipment and must not be used for actual driving decisions. No assertion of zero defects or complete deployment is made. UI remains a source-level deliverable until the Android toolchain and emulator gate pass.

## Build-version evidence

The configured Compose compiler 1.5.14 and Kotlin 1.9.24 pairing is consistent with the [official compatibility map](https://developer.android.com/jetpack/androidx/releases/compose-kotlin). This is documentation-level compatibility evidence only, not a successful project build.
