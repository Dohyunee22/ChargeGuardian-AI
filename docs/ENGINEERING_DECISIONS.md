# Engineering Decisions

## ADR-01: Eligibility Before Ranking

Mandatory compatibility and reachability
conditions are evaluated before ranking.

This prevents a favorable score from
overriding mandatory constraints.

## ADR-02: Fallback-aware Planning

The design evaluates the consequences
of an unsuccessful primary charging attempt.

This extends the recommendation problem
beyond the first destination.

## ADR-03: Distinct Observation Timestamps

Status-change time, retrieval time and
individual observation time are separated.

This avoids treating every successful
API response as globally current information.

## ADR-04: Rule-based MVP

The initial system uses explainable rules
before introducing statistical prediction.

A trained model requires suitable historical
data and independent validation.

## ADR-05: Adapter-based SDK Integration

Vehicle-specific operations are isolated
from business logic and presentation.

This reduces coupling to external SDK versions.

## ADR-06: Explicit Simulation Mode

Mock providers support development
without actual vehicle access.

Simulation data must never be represented
as verified real vehicle information.

## ADR-07: Unknown Data Handling

Missing waiting time, charging cost or
other measurements are not assigned
favorable default values.

## ADR-08: Replanning Stability

Meaningful change thresholds, hysteresis
and notification intervals are proposed
to reduce repetitive recommendations.

## ADR-09: Backend Credential Management

External infrastructure API credentials
are intended to remain on the backend.

## ADR-10: Validation Boundaries

Design examples, simulated observations,
SDK integration results and real vehicle
validation must be reported separately.
