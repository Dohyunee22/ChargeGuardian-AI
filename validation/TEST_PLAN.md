# Functional Validation Plan

## Planned Test Scenarios

| ID | Scenario | Expected Behavior | Status |
|---|---|---|---|
| TC-01 | Valid SoC and location | Display recommendation | Planned |
| TC-02 | Incompatible connector | Exclude candidate | Planned |
| TC-03 | Arrival SoC below reserve | Exclude candidate | Planned |
| TC-04 | Primary charger status changes | Reassess recommendation | Planned |
| TC-05 | Insufficient fallback energy | Report no verified fallback | Planned |
| TC-06 | Public API timeout | Display degraded data state | Planned |
| TC-07 | Missing location | Display unavailable location | Planned |
| TC-08 | Unsupported vehicle SDK | Restrict dependent features | Planned |
| TC-09 | Active driving restrictions | Apply permitted UI policy | Planned |
| TC-10 | Navigation request failure | Preserve valid state and report error | Planned |
| TC-11 | Simulation input | Display simulation label | Planned |
| TC-12 | Repeated identical request | Reproduce recommendation and reasons | Planned |

## Planned Evaluation Methods

- Unit testing.
- Fixed simulation scenarios.
- Error injection.
- Callback failure testing.
- UI state inspection.
- Recommendation regression testing.
- Data provenance verification.

## Comparative Baseline

The proposed evaluation compares the
recommendation design with a simple
nearest-station selection baseline.

Candidate evaluation metrics include:

- Fallback availability.
- Estimated additional travel distance.
- Recommendation consistency.
- Future availability probability calibration.
- Actual charging success, when outcome data exists.

## Evidence Status

The twelve scenarios are a test plan.

No completed test pass count, measured
reliability, live vehicle experiment or
model accuracy is claimed.
