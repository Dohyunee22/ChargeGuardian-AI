# AI Model Development Strategy

## Phase 1: Rule-based Recommendation

Use observable infrastructure status,
vehicle compatibility, estimated energy,
data freshness and fallback conditions.

The initial design does not require
a trained machine-learning model.

## Phase 2: Arrival Availability Prediction

Proposed prediction target:

    P(S(t + delta_t) = Available | X(t))

The target represents charger availability
at a future observation time.

## Proposed Features

| Feature | Interpretation |
|---|---|
| Current status | Latest observed charger condition |
| State duration | Time in the current state |
| Day of week | Weekly usage patterns |
| Time of day | Daily usage patterns |
| Charger power | Infrastructure characteristics |
| Station size | Number of chargers |
| Data freshness | Observation quality |
| Arrival horizon | Time until expected arrival |

## Baseline Model

A simple state-transition probability model
is proposed as the initial statistical baseline.

## Candidate Model

LightGBM may be evaluated after sufficient
historical observations become available.

## Validation Strategy

- Chronological training and validation.
- Prevention of future-information leakage.
- Comparison with statistical baselines.
- Probability calibration assessment.
- Brier score for probability quality.
- Documentation of dataset size and period.

## Target Definition

Observed charger availability is not
equivalent to charging session success.

Actual charging success requires separate,
appropriately collected session outcome labels.

## Current Status

Model objectives, features and evaluation
methodology are defined.

Training, calibration and measured model
performance have not been established.
