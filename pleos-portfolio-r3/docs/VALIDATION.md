# Validation evidence and limits — v0.4.0

Current release: 56 core groups and 27 API tests passed. The v0.3.1 checks described below were retained and rerun. See [v0.4.0 extension review](EXTENSION_REVIEW.md) for the added groups and [comparison results](../validation/COMPARISON_RESULTS.txt).

Executed on the host using Kotlin CLI 1.9.0, OpenJDK 21 and Python 3.13. The intended Android target is Gradle 8.7, JDK 17 and Kotlin 1.9.24; this is a different, unverified build environment.

- 52 Kotlin core groups: all 49 v0.3.0 groups plus three new groups, including 600 independently enumerated integer synthetic fixtures, 250 seeded order-permutation comparisons, immutable state checks, invalid identifier, operating window, timestamp, and oversized fixture tests. Existing groups include 10,100 adjacent-distance comparisons and 1,212 event/SoC combinations. These iteration counts are not separate deployment trials or accuracy percentages.
- 26 FastAPI contract tests: all 21 v0.3.0 tests plus five additional groups. Includes all 12 event types, nested response corruption (14 mutations), malformed JSON, chunked-body limits, concurrent capacity contention with two actual held slots, process failure and recovery, and incomplete fixture accounting.
- Additional checks: 120 HTTP event/SoC threshold combinations, semantically corrupted fixture responses, strict UTF-8 and numeric overflow rejection, declared body length mismatch, injected body receive timeout, nonfinite vehicle fields, and revision exhaustion. The timeout test injects a timeout; it does not establish network latency or load performance.
- Synthetic research: deterministic chronological split and metric bounds; constructed dataset only.
- Static archive check: manifest, Markdown links, Python AST, Android XML, version consistency, no vehicle/network permissions and non-distraction-optimized manifest metadata. Not an Android build or security certification.

Raw evidence: [core](../validation/CORE_RESULTS.txt), [API](../validation/API_RESULTS.txt), [research](../validation/SYNTHETIC_RESEARCH_RESULTS.txt), [environment](../validation/TOOLCHAIN.txt), [Android preflight](../validation/ANDROID_PREFLIGHT.txt).

No Android SDK, Gradle distribution, APK, Pleos SDK, Pleos emulator, actual vehicle, or production service was available for runtime verification. No actual vehicle integration, certified UX, real-world battery range, reliability percentage or trained real-data AI result is claimed.
