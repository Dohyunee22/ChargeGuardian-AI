# Resilience Lab — public feature comparison

Research extension r1, 2026-12-02. Android and API remain v0.4.0. This is an offline synthetic experiment, not a driving tool.

## Public baseline

Hyundai's 2025-04-10 infotainment update documents configurable minimum arrival battery and route summaries with estimated arrival time and battery. Its EV manuals also document charging stop selection, battery conditioning and available charger information, subject to model/service. Tesla documents reactive rerouting after a Supercharger outage. These are baseline features, not claimed innovations.

Sources reviewed 2026-12-02:

- [Hyundai 2025 infotainment update](https://update.hyundai.com/KR/KO/updateNoticeView/MC6emE)
- [Hyundai EV menu](https://ownersmanual.hyundai.com/ivi/ccNC/AVNT/KOR/Korean/EV.html)
- [Hyundai EV features](https://ownersmanual.hyundai.com/full_webhelp/NE1/2027/ko_KR/id225JFA0005H.html)
- [Tesla navigation manual](https://service.tesla.com/docs/Public/OwnersManual/modely/ko_kr/GUID-01F1A582-99D1-4933-B5FB-B2F0203FFE6F.html)

An identical explicit failure-domain coverage audit was not confirmed in these reviewed sources. This is not proof of absence from any manufacturer's internal development or all products, and no patent novelty or official affiliation is claimed.

## Model

A fictional directed graph has nodes with integer entry cost and abstract failure-domain labels. An edge carries integer resource cost. For each primary node enumerate failure of the primary alone and failure of the primary plus each single domain. Count remaining known-domain outgoing alternatives satisfying the abstract resource constraint. Missing domain labels cannot count as verified independent evidence. Labels and costs are invented, not real infrastructure observations.

Outputs: number of covered cases, total cases, minimum surviving alternative count and uncovered case labels. Coverage is not a probability; no likelihood or independence assumption is used. The denominator is global to the fixture. No real range, route or safety calculation is performed.

Complexity: O(V log V + E + D log D + D(V+E)) expected time and O(V+E+VD+D) space including output, with bounded labels and average hash lookup. D is bounded to 32. Input limits: 100 nodes, 9,900 directed edges, integer resource units 0–10,000. Multiple simultaneous domain failures, recovery time, incomplete topology and actual correlations are not modeled.

## Reproduction

```bash
python3 -m unittest research.test_resilience -v
python3 research/resilience_lab.py
```

[Recorded results](../validation/RESILIENCE_RESULTS.txt). Eleven test methods include 300 seeded reference/permutation fixtures and a 100-node, 9,900-edge case. The reference enumerates survivors directly from the original edge list. These tests do not validate real infrastructure or Android execution. The experiment is separate from the Android recommendation engine and local API. No runtime behavior changes are implied.
