# ChargeGuardian AI — Pleos Connect Edition

**Independent Android Automotive mock-only prototype | v0.1.0**

A native Kotlin/Jetpack Compose demonstration derived from the November 2026 ChargeGuardian AI technical design. The core engine models synthetic EV charging candidates, evaluates eligibility and energy constraints, and exposes decision reasons and fallback availability. This is an educational simulator, not a real driving, charging or navigation tool. No official affiliation or platform approval is claimed.

## What is implemented

- Native adaptive dashboard with simulated SoC, station candidates, qualitative risk, fallback and decision audit.
- Six mock scenario modes: normal, occupied primary, stale data, API outage, unavailable vehicle data, and no fallback.
- Pure Kotlin recommendation engine with independent provider interface, conservative unknown-data handling, deterministic ordering, and synthetic route-leg energy model.
- 14 executable core check groups; see `validation/CORE_RESULTS.txt`.

## Architecture

```mermaid
flowchart LR
    A[Mock Scenario Provider] --> B[Eligibility Filter]
    B --> C[Energy Model]
    C --> D[Risk and Fallback Evaluation]
    D --> E[Deterministic Ranking]
    E --> F[Compose Dashboard]
    E --> G[Decision Audit]
```

## Android build environment

- Android Studio; JDK 17; Android SDK platform 34.
- Gradle 8.7; Android Gradle Plugin 8.5.2; Kotlin 1.9.24; Compose compiler 1.5.14; Compose BOM 2024.06.00.
- minSdk 28, targetSdk 34. The manifest targets automotive hardware and does not claim distraction optimization.
- Target: Pleos Connect emulator 2.1.0 (documented target, not tested here). Actual screen resolution and emulator build: not measured. UI adapts at 720 dp.

This package does not contain a Gradle wrapper binary. From Android Studio, open this directory as a Gradle project and configure Gradle 8.7 with JDK 17, or generate a wrapper using an installed Gradle 8.7:

```sh
gradle wrapper --gradle-version 8.7
./gradlew :app:assembleDebug
```

The expected debug APK path after a successful build is `app/build/outputs/apk/debug/app-debug.apk`. No APK is supplied; the Android build has not been run in the authoring environment. Run only in a parked emulator simulation. The app has no network, location, navigation, or vehicle-control permissions. See the [official Pleos setup guide](https://document.pleos.ai/docs/pleos-only/getting-started) for emulator installation and [SDK access](https://document.pleos.ai/docs/pleos-only/create-my-project) for separate integration requirements.

## Core checks

Requires a Kotlin command-line compiler and Java:

```sh
bash scripts/check-core.sh
```

## Verification status

| Scope | Evidence |
|---|---|
| Kotlin core compilation and execution | 14 check groups passed |
| Android app assembly | Not run |
| Pleos emulator display/interaction | Not run |
| Actual SDK access, public charger API | Not integrated |
| Real vehicle / driving safety | Not evaluated; excluded |
| Trained AI model | Not implemented |

The MVP uses qualitative rules rather than probability predictions. Freshness cutoff (15 minutes), reserve (10%), risk ordering and synthetic station values are demo defaults, not validated real-world policies. The original design's example is reproduced: 32% initial → 26% at A → 22% at B under assumed inputs. No claim of actual charging success is made.

## Documentation

- [Design and integration boundaries](docs/ARCHITECTURE.md)
- [Validation scope](docs/VALIDATION.md)
- [Development and attribution](docs/CHANGELOG.md)
