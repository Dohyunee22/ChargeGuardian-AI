# OEM public feature review — differentiation boundary

Reviewed 2026-12-02. This is a selective review of public product documentation, not a comprehensive product teardown or patent search. Availability differs by region, model, software version and subscription. OEM names identify reference sources only.

| Manufacturer / source | Documented capability | Project decision |
|---|---|---|
| Hyundai ccNC, 2025-04-10 update | Minimum arrival battery settings and ETA/remaining-battery route summaries | Baseline; not claimed as novel |
| Tesla Model Y owner manual | Estimated destination energy, charging-stop planning and reactive rerouting after a Supercharger outage | Reactive rerouting is not a differentiator |
| Mercedes-Benz EQA technical release | Energy and environmental factors in route calculation; stop selection based on total journey time | Time optimization is an established baseline; no proprietary implementation copied |
| BMW summer 2024 update and iX4 announcement | Arrival-charge preferences, charging-route planning; iX4 announcement describes estimating charger reliability from previous charging sessions | Generic reliability scoring and preferences are not claimed as unique |
| Volkswagen ID. software 3.0 | Dynamic multi-stop route calculation using charging-station output | Charging-power/time optimization is an established baseline |

## Research scope

The implemented offline experiment evaluates explicitly supplied common-domain and compound failures on a fictional directed graph, stores a complete witness of surviving/excluded alternatives, and supports deterministic reproduction. It does not infer live failure correlations, replicate an OEM route planner, estimate empirical reliability, or modify vehicle navigation. An equivalent public feature was not established by the selected sources; this is not proof of absence. See [r1 research](RESILIENCE_RESEARCH.md) and [r2 methodology](ASSURANCE_CASE.md).

## Public references

- Hyundai, [2025 first infotainment update](https://update.hyundai.com/KR/KO/updateNoticeView/MC6emE), 2025-04-10.
- Tesla, [Model Y Maps and Navigation](https://www.tesla.com/ownersmanual/2020_2024_modely/en_kr/GUID-01F1A582-99D1-4933-B5FB-B2F0203FFE6F.html).
- Mercedes-Benz Media, [The technology of the new EQA](https://media.mercedes-benz.com/en/article/3ba19c89-566c-45ae-aba7-971d5ed2362d).
- BMW Group PressClub, [BMW model update measures for summer 2024](https://www.press.bmwgroup.com/global/article/detail/T0449130EN/bmw-model-update-measures-for-summer-2024).
- BMW Group PressClub, [The new BMW iX4](https://www.press.bmwgroup.com/canada/article/detail/T0461518EN/the-new-bmw-ix4?language=en).
- Volkswagen Newsroom, [ID. software generation 3.0](https://www.volkswagen-newsroom.com/en/press-releases/cloud-based-and-with-swarm-intelligence-new-software-generation-30-with-additional-innovative-boost-for-the-id-family-7813).
