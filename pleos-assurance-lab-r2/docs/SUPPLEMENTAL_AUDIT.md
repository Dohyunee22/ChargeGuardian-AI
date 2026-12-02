# v0.3.1 — Supplemental source audit

## Basis and scope

The input archive was v0.3.0. Its 42 SHA-256 entries and 20 local links passed before changes. This revision preserves the original recommendation engine and mock data; new host tests cover boundary values and revision exhaustion. No external SDK, private competition form, or other project code is included. The original proposal sections 2, 4–6, 8 and 10 remain the design basis; traceability is in [requirements](REQUIREMENTS_TRACEABILITY.md).

## Findings and resolution

| ID | Finding | Change | Evidence |
|---|---|---|---|
| S01 | Structurally valid response could misstate energy, eligible IDs, score or fallback | Independent fixed-fixture semantic checks | HTTP mutation and 120 threshold combinations |
| S02 | JSON parser could accept alternative encodings and overflowing exponents | Strict UTF-8 and finite float parsing; typed request validation before replay | HTTP invalid input tests |
| S03 | Declared body length not compared to actual body | Reject length mismatch | HTTP tests |
| S04 | Body receive could wait indefinitely | Total five-second receive deadline | Injected timeout test; actual transport not timed |
| S05 | Additional floating-point and revision edge cases absent | Added three Kotlin test groups | Host execution |
| S06 | Invalid restored UI values could reach slider and page rendering | Normalize finite SoC and page index in render | Source only, Android compilation pending |
| S07 | Optimized Python could disable package assertions; symlink directories not explicitly rejected | Refuse optimized mode; reject symlinks before manifest traversal | Static package checks |

## Remaining gates and known limitations

- Android Gradle dependency resolution, compile, lint and stationary Pleos emulator execution are blocked by missing toolchain. No APK or screenshots of a running Android app.
- Actual vehicle data, location, charger provider, navigation, driving restriction integration and production model are absent. The lab has no network permission or vehicle control. Mock UI restrictions are not real platform signals.
- The API contract oracle is intentionally coupled to the fixed synthetic A/B fixtures; update it alongside any fixture changes. It is not a replacement for testing arbitrary domain scenarios.
- Child stdout is bounded after capture, not during streaming. Loopback only; no public deployment or security/load certification. Response reason text is explanatory, not independently derived by the contract checker.
- Snapshot immutability assumes callers do not mutate collections concurrently during ingestion. No real asynchronous provider or durable state storage is implemented.
- Qualitative risk is not calibrated arrival availability, and the synthetic research dataset does not support real-world inference.
- UI recreation, accessibility, focus, font scaling and landscape behavior require actual emulator checks. A restored session recalculates its recommendation and clears preview; no persistence of actual navigation state.

See [validation evidence](VALIDATION.md) for raw logs. The release is a hardened synthetic laboratory source project, not a zero-defect or production-ready claim.
