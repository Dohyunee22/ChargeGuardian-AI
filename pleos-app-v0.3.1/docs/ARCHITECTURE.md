# Architecture and data ownership

## Independent layers

`core/Engine.kt`: domain entities Vehicle, Station, Charger, Leg, Scenario; mock provider; deterministic evaluation. The `Station` aggregate status/count fields remain for compatibility with the prior MVP but never establish an available charger; only explicit charger records are evaluated. Synthetic time is integer seconds, not a claim of actual timestamp. All decisions are computed from one fixture snapshot.

`core/DecisionState.kt`: a session-local monotonic revision contract. Same revision/same payload is duplicate, same revision/different payload is conflict, smaller revision is stale. A higher revision validates collection bounds and makes unmodifiable defensive copies of station, charger and leg lists and evaluates the current input. Proposal and user preview are distinct; the reducer only records a simulated preview. The retained proposal must remain eligible, share risk/fallback class and have less than 0.10 score penalty compared with the best candidate. Results are also immutable collections. No cross-session persistence; a new Activity reconstructs state, so an earlier hysteresis choice is not persisted. A rejected stale/conflicting event does not apply a new snapshot. Consumers must check revision/payload identity.

`app/MainActivity.kt`: Compose presentation using `rememberSaveable` for user lab settings and `LaunchedEffect` to commit revisions. The presentation suppresses any mismatched snapshot rather than displaying old results under new inputs. The audit lists every ranked candidate and exclusion, plus charger-level source timestamps. Dark, white, contrast palette options are visual settings; accessibility compliance remains untested.

`core/MockCli.kt` and `backend/api.py`: local HTTP contract for fixed synthetic scenarios; Kotlin is the single calculation source. The API accepts explicit SIMULATION and rejects unsupported events, invalid inputs and extra fields. JVM child execution is bounded by timeout and two concurrent slots. A 4 KiB request cap, strict response models and nested output invariants reject malformed fixture traffic. There is no arbitrary command construction, remote provider or real location. No persistent server database exists yet.

`research/synthetic_availability.py`: separate offline educational experiment. Its probabilities never feed the app or API. It does not train on real station data.

## Intended future interfaces (not implemented)

VehicleDataProvider, LocationProvider, StationProvider and NavigationAdapter should be implemented only with verified SDK support, authorization and approval. The current ScenarioProvider is a single mock seam, not those four implemented adapters. Keep external credential handling server-side, separate actual and simulated provenance, and avoid automatic fallback to fake values when a live provider fails. A real database must use station/charger composite identity, deduplicate updates and store changed/fetched/observed times independently. Real data integration, privacy review and vehicle UX review are outside this archive.
