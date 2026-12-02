# r3 — Presentation assurance and Pleos dependency preparation

## Scope and findings

The r2 source archive was verified against its SHA-256 manifest before editing. Engine and HTTP recommendation logic are retained; r3 adds a presentation projection and isolated dependency-resolution project. This remains an independent, synthetic-data, parked-emulator educational research project, not a navigation or production safety product.

| Finding | Change | Evidence / remaining limitation |
|---|---|---|
| UI previously selected details from the stored result rather than one explicit view contract | `LabPresentation.project` requires accepted/duplicate event, matching revision and fixture, valid simulation result and consistent proposal identity; restricted and rejected states return null | Four new host regression groups; Compose runtime still unverified |
| Distance-only comparison was available as offline research but not a view | Compare nearest eligible and current fallback-aware proposal from the same accepted snapshot; hysteresis explicitly disclosed | Same eligibility; no new real-world performance claim |
| Previous selection could influence reset | Clear state before applying the reset example | UI source review; runtime acceptance pending |
| Narrow tabs and system insets | 2-column tab rows below 640dp, 48dp minimum tab/event target height, safe drawing padding | Screen rendering, talkback, font scaling and contrast need emulator review |
| Launcher identity | Original vector icon referenced by manifest; dark/white/contrast palettes retained | XML parsed; actual Android resource compile pending |
| SDK availability not established | Separate `sdk-probe` Gradle project uses official Maven group and pinned Vehicle SDK coordinate; no app dependency, SDK calls, vehicle permissions, real signals or navigation dispatch | Probe execution blocked here by missing Gradle; approval and emulator access still required |

## Official documentation (reviewed 2026-12-02)

- [Pleos Vehicle SDK setup](https://document.pleos.ai/docs/pleos-only/connect-sdk-pleos/Vehicle/project-setup) — use official setup and approved access.
- [Pleos SDK overview](https://document.pleos.ai/docs/pleos-only/connect-sdk-pleos/) — supported SDK families and platform.
- [Emulator installation](https://document.pleos.ai/docs/connect/guide/getting-started/application-development/setup-connect-sdk-emulator) — verify emulator and platform.
- [SDK API compatibility](https://document.pleos.ai/docs/pleos-only/vehicle-app-planning-guide/api-compatibility-availability) — confirm actual available API and permission requirements.
- [Driving restriction guide](https://document.pleos.ai/docs/pleos-only/vehicle-app-developer-guide/driving-restriction-development-guide) — real platform restriction state is distinct from mock UI restriction.

Documented dependency: `ai.pleos.playground:Vehicle:2.3.2`. Repository: `https://nexus-playground.pleos.ai/repository/maven-releases/`. The probe is not proof of SDK runtime integration. SDK API signatures for battery reading were not verified in this audit and are not guessed. The manifest continues to declare no permissions and `distractionOptimized=false`.

## Repeatable host verification

Run `bash scripts/check-all.sh` from the project root using the documented Kotlin/Python prerequisites. The archived [r3 host log](../validation/R3_HOST_REGRESSION.txt) records all 113 successful check groups/test methods, including the 60 Kotlin groups. Historical r2 logs are retained unchanged. This number is a sum of test groups/methods, not test coverage or a production reliability rate.

## Separate build and dependency gates

Run `bash scripts/check-android.sh` only in a suitable development environment with Gradle and Android SDK 34. Run `bash scripts/check-sdk-dependency.sh` separately with Gradle and official SDK access to resolve the documented artifact. Both are diagnostic gates. Do not treat a successful dependency download as API compatibility, permission, emulator or real-vehicle validation. The Android app does not use the resolved artifact. No credentials or proprietary SDK files are bundled.

See [environment preflight](../validation/R3_ENVIRONMENT_PREFLIGHT.txt) and [emulator acceptance checklist](UI_AND_PLEOS.md). Do not connect to or operate a real vehicle. The next engineering milestone is stationary emulator compilation, rendering and accessibility checks; actual platform API integration must be a separate approved and tested change.
