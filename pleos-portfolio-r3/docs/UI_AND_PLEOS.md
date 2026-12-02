# Automotive UI and Pleos verification plan

## Current UI source

Overview: synthetic SoC, event selection, primary and fallback cards, revision-bound preview. Evidence: ranked/excluded entries, qualitative risk, illustrative cost, three charger timestamps. Compare: nearest eligible and current fallback-aware proposal for the same accepted synthetic fixture. System: dark, white and high-contrast palettes, mock restricted screen. Wide layout breakpoint 720dp; narrow layout stacks cards. Tabs wrap at 640dp, navigation and event targets have a 48dp minimum height, and system insets are reserved. The app has an original vector launcher icon. Large numerical information, text labels instead of color-only communication, and explicit SIMULATION labels establish a clear visual information hierarchy. Actual contrast ratio, focus order, font scaling, truncation and accessibility are not independently verified.

## SDK and emulator

Official documentation checked 2026-12-02: [emulator installation](https://document.pleos.ai/docs/connect/guide/getting-started/application-development/setup-connect-sdk-emulator), [SDK overview](https://document.pleos.ai/docs/pleos-only/connect-sdk-pleos/), [API compatibility](https://document.pleos.ai/docs/pleos-only/vehicle-app-planning-guide/api-compatibility-availability), [driving restriction guide](https://document.pleos.ai/docs/pleos-only/vehicle-app-developer-guide/driving-restriction-development-guide). Emulator 2.1.0 is documented; no actual emulator has been run. Screen resolution used in testing: not applicable yet. Android minSDK 28 is configured.

## Acceptance checklist (not executed)

1. Sync Gradle dependencies and build debug APK using configured AGP/Kotlin/JDK.
2. Install and launch only in a stationary Automotive/Pleos test emulator. Record emulator version, resolution, density and APK hash.
3. Validate 12 mock events and 32→26→22 example on screen.
4. Rotate/recreate Activity, verify label/state and no stale proposal exposure.
5. Inspect narrow/wide layout, large font sizes, screen-reader focus, and palette contrast.
6. Confirm mock restriction hides controls and details; distinguish test toggle from actual platform restriction signal.
7. Review app permission manifest and verify no network/vehicle control access. See the [r3 audit](R3_UI_SDK_AUDIT.md) for the separate dependency probe. Actual SDK authorization and capability checks must be independently completed before a future integration branch is considered. The current app is non-distraction-optimized.

No steps involve real driving or real vehicle control. No SDK credentials or proprietary artifacts are included. Navigation and vehicle SDK integrations are deliberately not simulated as successful actual calls.
