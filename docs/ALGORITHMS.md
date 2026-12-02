# Mathematical Modeling and Recommendation Design

## 1. Model Variables

| Symbol | Meaning | Unit |
|---|---|---|
| s0 | Initial state of charge | % |
| d | Route distance | km |
| eta | Estimated efficiency | km/kWh |
| E_usable | Usable battery capacity | kWh |
| E_route | Estimated travel energy | kWh |
| s_arrival | Estimated arrival SoC | % |
| E_reserve | Assumed reserve energy | kWh |

## 2. Energy Estimation

    E_route = d / eta

    s_arrival = s0 - 100 * E_route / E_usable

The model uses estimated input quantities.

Actual energy consumption may vary with
temperature, HVAC, speed, slope and other
driving conditions.

## 3. Mandatory Eligibility

    Eligible_i = Compatibility_i
                 AND Access_i
                 AND Reachability_i

Mandatory constraints must be evaluated
before candidate ranking.

A high ranking score cannot compensate
for an incompatible charging connector.

## 4. Multi-objective Recommendation

Proposed extended objective:

    J_i = alpha * T_i
        + beta * W_i
        + gamma * D_i
        + delta * R_i
        + epsilon * C_i

Where:

- T_i: travel time.
- W_i: estimated waiting time.
- D_i: detour time.
- R_i: risk cost.
- C_i: charging cost.

Variables require normalization or conversion
into a consistent cost representation.

Weights are intended to be evaluated through
sensitivity analysis and user evaluation.

Unavailable measurements must not be
automatically replaced with zero.

## 5. Fallback-aware Constraint

    E_remaining_A >= E_A_to_B + E_reserve

The proposed engine considers the energy
remaining after arrival at the primary
charging station.

Alternative candidates must separately
satisfy compatibility and access conditions.

## 6. Illustrative Calculation

Assumed initial conditions:

    Initial SoC = 32%
    Usable capacity = 60 kWh
    Efficiency = 5 km/kWh
    Distance to A = 18 km
    Distance A to B = 12 km

Illustrative result:

    Energy to A = 18 / 5 = 3.6 kWh

    SoC at A = 32 - 100 * 3.6 / 60
             = 26%

    Energy A to B = 12 / 5 = 2.4 kWh

    SoC at B = 26 - 100 * 2.4 / 60
             = 22%

    Margin above assumed 10% reserve
             = 12 percentage points

All values are hypothetical.

## 7. Qualitative Risk

The initial design uses four categories:

- LOW
- MODERATE
- HIGH
- UNKNOWN

The categories are intended to reflect
observable conditions and explicit reason codes.

They are not calibrated probabilities.

## 8. Context Reassessment

The proposed design includes:

- Observation confirmation.
- Candidate reevaluation.
- Recommendation change thresholds.
- Hysteresis.
- Minimum notification intervals.
- Duplicate event suppression.

Navigation changes require applicable
platform permissions and user approval.
