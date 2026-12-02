# ChargeGuardian AI — Pleos Connect Engineering Edition

**Fallback-aware EV charging decision-support research · Native Android laboratory prototype · Audited edition 0.4.0**

![Status](https://img.shields.io/badge/status-simulation_only-19766B) ![Kotlin](https://img.shields.io/badge/Kotlin-1.9.24-7455DD) ![Android](https://img.shields.io/badge/Android-minSDK_28-3DDC84)

> Independent, synthetic-data application for stationary emulator development only. Not an approved Pleos product, real driving aid, range estimator or charging availability guarantee. No real vehicle control, navigation dispatch, live station data, credentials or trained production prediction model.

## Portfolio and research overview

- [Full engineering portfolio and development rationale](docs/ENGINEERING_PORTFOLIO.md)
- [Korean project overview](docs/PORTFOLIO_KO.md)
- [OEM public feature review and references](docs/OEM_COMPARISON.md)

The Android/API baseline is 0.4.0; Assurance Lab r2 is an offline extension. The archived host gate passed 109 combined check groups/test methods. Android compilation, Pleos emulator and real-data validation remain pending. This consolidated documentation edition preserves executable source and previous test evidence.

## Overview

This edition develops the November 2026 ChargeGuardian AI proposal into a structured Android Automotive source project. The central design problem is not simply selecting the nearest charging station: a hypothetical first charging attempt may fail, so the research model evaluates a second leg and makes data uncertainty explicit. The original proposal is not an implementation result; this edition is a later software development milestone. Private competition forms and third-party project files are not included.

### What is implemented

| Layer | Current deliverable | Evidence |
|---|---|---|
| Domain | Kotlin mock-only recommendation engine, eligibility, energy, fallback, risk and reason codes | 56 host check groups |
| State | Immutable snapshots, revision guard, duplicate/stale/conflict rejection, proposal hysteresis, revision-bound preview | Host checks |
| Data | Per-charger status and three timestamp fields; directional fixture route legs | Host checks |
| UI | Native Compose source; overview/audit/system pages; 12 synthetic event modes; 3 palettes; mock restriction test | Source only, Android build pending |
| Local API | FastAPI mock contract with bounded JSON, strict response schema, shared Kotlin engine through JVM CLI | 27 HTTP contract tests |
| Research | Seeded synthetic transition-model example, chronological split and Brier score | Offline educational run |
| Integration | Pleos/AAOS adapter requirements and emulator acceptance plan | No approved SDK or real integration yet |

## Architecture

```mermaid
flowchart LR
    F[Synthetic fixture provider] --> K[Kotlin domain engine]
    K --> S[Revision-bound state reducer]
    S --> U[Compose overview / audit / system]
    H[Local HTTP mock request] --> C[JVM mock CLI]
    C --> K
    K --> C
    C --> H
    R[Offline synthetic research] -. separate experiment .-> D[Research results only]
```

The Android UI operates offline on the shared Kotlin module; it does not call the local Python server. The latter exercises the report's proposed API contract without introducing a second recommendation algorithm. No external service or network permission is required by the Android application.

## Core model

- Reject non-SIMULATION data, invalid vehicle parameters, duplicate identifiers, unknown location, failed network fixtures and malformed route fixtures.
- Evaluate compatible individual chargers, explicit access conditions, estimated arrival before closing, and observed status quality before ranking.
- Distinguish status_changed_at, fetched_at and last_observed_at. A recent fetch does not prove every charger was observed recently.
- Estimate energy using the report's simplified distance/efficiency equation; optional multiplier is an illustrative scenario parameter.
- Evaluate the alternative station at cumulative ETA and from the estimated remaining energy at A. The B leg does not depend on whether B was reachable directly from the starting point.
- Rank feasible candidates using fallback presence, qualitative risk, illustrative dimensionless cost and stable station ID. No waiting-time/cost data is invented.
- Bind preview to current revision. A new accepted snapshot clears the preview. No actual destination request is sent.

The report example is reproduced: synthetic SoC 32%, battery capacity 60 kWh, efficiency 5 km/kWh, first leg 18 km, additional leg 12 km. The model returns 26% at A and 22% at B. The 10% reserve is an assumption only, not a real-world safety recommendation.

## v0.4.0 engineering extension

Per-station evidence is computed once per snapshot. The directed fallback search now uses indexed outgoing edges and selects the best alternative in one pass instead of sorting every fallback list. Rejected revision updates invalidate selection previews; the simulated restricted screen clears its preview. The local API rejects ambiguous framing headers before reading the body. The offline comparison lab evaluates nearest *eligible* selection against fallback-aware selection using all 12 mock events and 101 integer SoC values. See [extension review](docs/EXTENSION_REVIEW.md) and [comparison output](validation/COMPARISON_RESULTS.txt). No new live connectivity was added.

## Resilience Lab r1 — differentiation research

The v0.4.0 Android and API baseline is preserved unchanged. The offline lab adds a fictional graph experiment for common-domain failure coverage, known-domain alternative evidence and explicit uncovered cases. Arrival SoC and reserve settings are already documented by Hyundai and are not claimed as novel. No new Android UI or live integration is implied.

- [Public feature comparison and research methodology](docs/RESILIENCE_RESEARCH.md)
- [Offline experiment source](research/resilience_lab.py)
- [Experiment tests](research/test_resilience.py)
- [Recorded test results](validation/RESILIENCE_RESULTS.txt)

## Assurance Lab r2 — explicit compound-case audit

A separate synthetic assurance module extends r1 with compound domain failures, individual node loss, bounded resource perturbations, complete per-case evidence, canonical fixture identity and fail-closed host verification. It leaves the Android 0.4.0 source, Kotlin engine and API unchanged. This is a research and QA artifact, not a deployed automotive feature.

- [Assurance methodology and requirements](docs/ASSURANCE_CASE.md)
- [Release readiness and residual limitations](docs/RELEASE_READINESS.md)
- [Deterministic example report](validation/ASSURANCE_EXAMPLE.json)
- [New test results](validation/ASSURANCE_RESULTS.txt)
- [Baseline rerun](validation/R2_BASELINE_RERUN.txt)

## Development and build

- JDK 17 recommended for Android build; Gradle 8.7; AGP 8.5.2; Kotlin 1.9.24; Compose compiler 1.5.14.
- compileSdk/targetSdk 34, minSdk 28. These are project configuration choices, not a compatibility certification.
- Pleos documentation checked on 2026-12-02 identifies emulator 2.1.0 and minSDK 28; actual emulator version/resolution used: **none yet**.
- Open this directory in Android Studio, install Android SDK 34, select a stationary Automotive emulator. Use an installed Gradle 8.7 distribution or generate a wrapper with `gradle wrapper --gradle-version 8.7`, then `./gradlew :app:assembleDebug`. The wrapper binary is not supplied. No APK is supplied.
- Do not deploy to a real vehicle. The manifest is not distraction-optimized and the mock restricted-state screen is not actual CarUxRestrictions integration.

## Reproduce local checks

```bash
bash scripts/check-core.sh
python3 -m venv .venv
source .venv/bin/activate
python -m pip install -r backend/requirements.txt
bash scripts/check-all.sh
```

Check the untouched archive before editing: `python3 scripts/check-package.py`. Android build and lint entry point: `bash scripts/check-android.sh` (requires Gradle 8.7, Android SDK 34 and JDK 17; not run successfully in the host audit). The core Gradle verification task includes the same CLI test harness; its Gradle integration is not verified here.

Core test script requires `kotlinc` and `java`. The checks in this archive ran with Kotlin CLI 1.9.0 and JDK 21; this is distinct from the intended Android Gradle environment. For the optional loopback-only local API, build the jar first and use `python -m uvicorn backend.api:app --host 127.0.0.1 --port 8000` (local synthetic test service only). See [API contract](docs/API_CONTRACT.md).

## Documentation

- [Architecture](docs/ARCHITECTURE.md)
- [v0.3.1 supplemental audit](docs/SUPPLEMENTAL_AUDIT.md)
- [Detailed source review and engineering decisions](docs/AUDIT.md)
- [Release 0.3.1 audit and residual risk register](docs/RELEASE_AUDIT.md)
- [Mathematical model and constraints](docs/ALGORITHMS.md)
- [Report requirements traceability](docs/REQUIREMENTS_TRACEABILITY.md)
- [API contract](docs/API_CONTRACT.md)
- [UI and acceptance plan](docs/UI_AND_PLEOS.md)
- [AI research plan](docs/AI_RESEARCH.md)
- [Validation](docs/VALIDATION.md)
- [Development history](docs/CHANGELOG.md)
- [Core results](validation/CORE_RESULTS.txt) · [API results](validation/API_RESULTS.txt) · [Synthetic research results](validation/SYNTHETIC_RESEARCH_RESULTS.txt)

## Project scope and limitations

This independent project extends the original personal technical proposal and the earlier mock MVP. The technical scope includes requirements, architecture, algorithm design, application source, API contracts, research methodology and host validation. Engineering practices are adapted from the Accessible Dial and QML examples without copying their hardware or model implementations. See [project scope](CONTRIBUTIONS.md). It does not establish real-world accuracy, safety, SDK certification, user adoption, competition awards or official affiliation. Publication should include only authorized materials. No repository upload was performed by the preparation environment.
