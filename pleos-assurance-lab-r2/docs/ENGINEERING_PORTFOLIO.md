# ChargeGuardian AI — Engineering Portfolio

**Automotive intelligence · fallback-aware decision research · graph algorithms · software assurance**

This document consolidates the November 15, 2026 technical proposal and subsequent software milestones. The project is independently planned and maintained; it is not a Hyundai, Pleos or other OEM product. All executable decision and resilience examples are fictional, stationary-lab simulations. No real route guidance, safety claim, or vehicle integration is authorized. The original competition submission and private source materials are not distributed.

## 1. Problem definition and design intent

An apparently available charger may no longer be available at arrival. Distance alone does not resolve compatibility, access, energy uncertainty or the possibility that a first choice fails. The original proposal therefore defines four complementary concepts: arrival-aware availability, fallback-aware routing, context-aware replanning and evidence-aware explanation. Mandatory constraints precede ranking; uncertain information is not silently converted into certainty. The research asks how a proposed decision can be explained and evaluated under specified hypothetical failures, rather than replacing an OEM's navigation system.

The intended long-term architecture separates vehicle, location and charger data providers, normalization, a decision engine, storage, a UI state layer and SDK adapters. The implemented scope is narrower: an offline Kotlin engine and native Compose source, a local API contract that invokes the same JVM engine, and independent Python experiments. The Android application does not call the Python server. See [architecture](ARCHITECTURE.md), [requirements](REQUIREMENTS_TRACEABILITY.md) and [UI plan](UI_AND_PLEOS.md).

## 2. Development evolution

| Milestone | Design change | Evidence / boundary |
|---|---|---|
| 2026-11-15 proposal | Problem definition, 12 functional requirements, energy and multi-objective modeling, proposed Pleos integration | Design, not implementation |
| MVP 0.1.0 | Kotlin mock engine and Compose source | 14 historical host groups |
| Engineering 0.2.0 / 0.2.1 | Per-charger observations, directional fallback, revision state, API contract and regression checks | Historical host evidence; UI build not established |
| Audited 0.3.0 | Defensive snapshots, bounded contracts, reference enumeration and contention checks | 49 core groups, 21 API tests |
| Supplemental 0.3.1 | Independent fixture-response arithmetic, strict UTF-8 and numeric validation, bounded receive time, UI restore guards | 52 core groups, 26 API tests |
| GraphLab 0.4.0 | Indexed directed routes, precomputed evidence, one-pass fallback selection, stale preview handling, HTTP framing validation, comparator experiment | 56 core groups, 27 API tests |
| Resilience Lab r1 | Explicit single-domain failure coverage, known-domain alternatives | 11 tests, 300 reference cases |
| Assurance Lab r2 | Compound failures, complete witnesses, canonical input identity and fail-closed host gate | 12 assurance tests, 3 gate tests; full host rerun |

The application/API version remains 0.4.0; r1 and r2 are offline research extensions, not new deployed Android releases. See [changelog](CHANGELOG.md) for precise release notes. Earlier source snapshots are not duplicated in this consolidated tree.

## 3. Implemented decision architecture

```mermaid
flowchart LR
    M[Mock snapshot] --> V[Validate source and structure]
    V --> E[Eligibility and observations]
    E --> G[Directed fallback evaluation]
    G --> R[Deterministic ranking]
    R --> S[Revision-bound UI state]
    S --> U[Compose presentation]
    H[Local HTTP contract] --> J[JVM CLI]
    J --> V
    L[Offline resilience fixtures] --> A[Compound case audit]
    A --> W[Witness report and input digest]
```

The offline labs are not dependencies of the Android decision path. No vendor SDK or competitor source code is included. The original mathematical objective combined travel time, waiting time, detour, risk and cost; that objective remains a research proposal. The implemented synthetic score uses available fixture variables only. The model computes an illustrative arrival energy estimate and checks a directed second leg at cumulative ETA. An unknown observation, incompatible connector, missing edge, closed access, invalid numeric input or inadequate modeled reserve cannot be promoted into an eligible candidate by a favorable score. The design does not guarantee real-world reachability or availability.

GraphLab indexes outgoing legs, uses a station identifier map, and computes evidence once per snapshot. Expected complexity under average hash lookup is O(V + C + E + K log K) for indexed candidate evaluation and final ranking, where V is stations, C is total charger records, E is directed legs and K is ranked candidates. This is a structural estimate, not a measured speedup or a full bound for all validation and sorting operations. See [algorithms](ALGORITHMS.md) for equations and [GraphLab review](EXTENSION_REVIEW.md) for the current complexity discussion.

## 4. State, data and reliability

- Separate last status change, retrieval time and per-charger observation time. A fresh retrieval does not establish that all charger observations are fresh.
- Preserve provenance; reject non-simulation data in the implemented engine and API. Missing or invalid data has explicit reason codes.
- Guard revision transitions and reject stale, duplicate-conflicting and malformed updates; bind previews to the current revision and invalidate them on rejected updates or restriction-state entry.
- Reuse one Kotlin engine for the local HTTP contract; validate response fields and fixed-fixture arithmetic independently. Bound input size, receiving time, subprocess time and concurrency. Do not expose the developer-only API to public networks.
- Use deterministic fixtures and seeded reference enumerations, while keeping research evidence separate from app behavior.

The Accessible Dial work informed state consistency, failure handling and regression methodology. The QML example informed experiment organization and reproducibility; neither its hardware implementation nor quantum classifier is included in this project. See [release audit](RELEASE_AUDIT.md), [supplemental audit](SUPPLEMENTAL_AUDIT.md) and [API contract](API_CONTRACT.md).

## 5. Comparative research and negative results

The nearest-eligible baseline and fallback-aware policy share the same eligibility constraints. Across 12 fixed mock events and 101 integer SoC values (1,212 cases), both selected a candidate in 753 cases, retained a modeled fallback in 162 and found no candidate in 459. The selected station changed in 81 cases. An additional constructed asymmetric graph illustrates a policy difference. This is not empirical evidence of superior real-world reliability. See [comparison output](../validation/COMPARISON_RESULTS.txt).

The offline availability experiment is a seeded synthetic transition model with a chronological split and a one-row embargo. It uses 1,399 training rows and 600 evaluation rows. Persistence: Brier 0.32, accuracy 0.68; conditional transition baseline: Brier approximately 0.2017, accuracy approximately 0.6983. These values measure only the invented sequence. No trained production model is exported, and observed availability is not the same outcome as a successful charging session. See [research plan](AI_RESEARCH.md) and [experiment output](../validation/SYNTHETIC_RESEARCH_RESULTS.txt).

## 6. OEM feature baseline and differentiation

The project treats already documented production features as baseline requirements, not original inventions. Reviewed public sources describe estimated arrival charge and configurable reserve (Hyundai), outage-triggered replanning (Tesla), total-journey-time optimization (Mercedes-Benz and Volkswagen), and individual arrival-charge preferences (BMW). A more recent BMW iX4 announcement also describes estimates informed by past charging sessions, including charger reliability. The narrower research direction is therefore explicit, reproducible *compound-case coverage with complete candidate exclusion evidence*, not generic reliability prediction or rerouting. See [OEM comparison and references](OEM_COMPARISON.md). Lack of confirmation in the reviewed documents does not prove that a feature is absent from any OEM's products or internal research. No patent novelty is claimed.

## 7. Resilience and assurance experiments

The r1 fictional graph enumerates primary loss and single-domain failures; r2 accepts an explicit finite suite of compound domain failures, node loss and additional abstract resource cost. Unknown domain membership does not count as independent evidence. A candidate's outgoing edge is partitioned into a surviving option or one deterministic exclusion reason: UNKNOWN_DOMAIN, NODE_UNAVAILABLE, DOMAIN_UNAVAILABLE or RESOURCE_LIMIT. Reported coverage is a count over the supplied scenarios, not a probability. No failure rates, real infrastructure relationships or independent failure assumptions are inferred.

The r2 audit records the canonical fixture, a SHA-256 content digest, excluded primaries, surviving candidates and per-case exclusion reasons. The digest supports repeatability, not authentication, certification or authorship. The stress fixture has 100 nodes, 9,900 directed edges and 64 scenarios (633,600 candidate-case evaluations). See [r1 methodology](RESILIENCE_RESEARCH.md), [r2 assurance case](ASSURANCE_CASE.md), and [example witness report](../validation/ASSURANCE_EXAMPLE.json).

## 8. Verification evidence and release boundaries

| Check | Recorded result | Evidence |
|---|---:|---|
| Kotlin host groups | 56/56 | [core log](../validation/CORE_RESULTS.txt) |
| FastAPI tests | 27/27 | [API log](../validation/API_RESULTS.txt) |
| r1 research methods | 11/11 | [r1 log](../validation/RESILIENCE_RESULTS.txt) |
| r2 research methods | 12/12 | [r2 log](../validation/ASSURANCE_RESULTS.txt) |
| Gate tests | 3/3 | [gate unit log](../validation/GATE_UNIT_RESULTS.txt) |
| Aggregate host groups/methods | 109/109 | [full archived rerun](../validation/R2_HOST_GATE.txt) |

The aggregate mixes different types of checks and is not a statistical reliability measure. The r2 host gate result is archival evidence, not a new CI run or an independent third-party audit. Core reference comparisons (600), r1 reference fixtures (300), and r2 reference fixtures (400) are nested checks, not additional independent top-level tests. The 200-node/39,800-edge core stress fixture and the r2 stress fixture establish bounded synthetic functional behavior, not a latency SLA.

Release gates: G0 static package integrity; G1 host regression; G2 Android compilation/lint; G3 stationary emulator acceptance; G4 approved SDK and data integration; G5 independent production release review. G2–G5 are pending or not authorized. See [release readiness](RELEASE_READINESS.md) and [host result](../validation/R2_HOST_GATE.json). No claim of ISO 26262, ASIL, Automotive SPICE assessment, OEM approval, competition award or production readiness is made.

## 9. Next engineering milestones

The priority is closing existing validation gaps, not accumulating features: resolve reproducible Android dependencies and build/lint; validate stationary emulator screens and accessibility; verify authorized SDK capability and data provenance; obtain suitable historical observations before predictive-model evaluation; define independent acceptance criteria and record residual risks. Keep real vehicle control, automatic navigation dispatch and production deployment outside the current release.

## 10. Reproduction and project responsibility

Use the [release README](../README.md), [validation guide](VALIDATION.md) and [traceability table](REQUIREMENTS_TRACEABILITY.md) for execution requirements. The personal project scope includes planning, architecture, algorithm design, implementation direction, research and maintenance; see [contribution scope](../CONTRIBUTIONS.md). The public portfolio does not claim exclusive unaided authorship or completed validation that is not supported by evidence.
