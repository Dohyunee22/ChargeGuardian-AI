# Release readiness — evidence and remaining gates

| Gate | Scope | Status / required evidence |
|---|---|---|
| G0 | Package integrity | Manifest, syntax and link checks |
| G1 | Host regression | Kotlin CLI, JVM mock service, HTTP tests, research tests |
| G2 | Android build | Pending: pinned Gradle/JDK/SDK, debug APK and lint output |
| G3 | Stationary Pleos emulator | Pending: actual emulator/version/resolution and screen acceptance |
| G4 | Approved SDK / data integration | Dependency probe source only; actual resolution, capability, permission, source and failure behavior pending |
| G5 | Production release | Not authorized: independent product review, validation and applicable compliance |

No claim of ISO/SAE compliance, ASIL level, safety certification, OEM affiliation or production readiness. Host tests use fictional data only. Gate status must not be promoted merely because the code compiled.

## Residual issues

- Actual Android compile and lint unverified; wrapper not bundled.
- UI rendering, accessibility and platform restrictions are not validated on device.
- No approved Pleos SDK integration; no live charging infrastructure or real vehicle inputs.
- No real availability labels or real-data model calibration.
- Domain labels are hypothetical; coverage depends entirely on the explicit fixture suite.
- Package hash verifies consistency, not authorship, dependency security or authenticity.
- No remote CI run or independent third-party audit has been performed.

## Traceability

See [requirements traceability](REQUIREMENTS_TRACEABILITY.md) and [r2 assurance requirements](ASSURANCE_CASE.md). Existing release logs remain historical evidence; the r2 host rerun is stored separately in [baseline rerun](../validation/R2_BASELINE_RERUN.txt).

The host gate was executed successfully before its own result files were archived. See [structured gate result](../validation/R2_HOST_GATE.json) and [complete execution log](../validation/R2_HOST_GATE.txt). The final archive is checked separately after adding these evidence files; no recursive self-hash is claimed.

## r3 follow-up

See [r3 audit](R3_UI_SDK_AUDIT.md) and [host regression](../validation/R3_HOST_REGRESSION.txt). The old r2 evidence remains historical. No Android build or SDK permission has been verified in r3.
