# Software Architecture

## Architectural Layers

1. Automotive application layer.
2. Vehicle and infrastructure adapters.
3. Data validation and normalization.
4. Recommendation and risk evaluation.
5. Observation and audit storage.

## Module Responsibilities

| Module | Responsibility |
|---|---|
| vehicle_provider | Obtain normalized vehicle information |
| station_provider | Retrieve charging infrastructure data |
| energy_estimator | Estimate travel energy and arrival SoC |
| eligibility_filter | Evaluate mandatory conditions |
| risk_engine | Evaluate observed risk and data quality |
| recommendation_engine | Rank eligible candidates |
| navigation_adapter | Manage supported navigation requests |
| ui_state_manager | Maintain presentation and error states |

## Provider Abstraction

Real and simulated data providers are designed
to share normalized interfaces.

This allows the recommendation engine to be
developed independently of vehicle SDK availability.

## Backend

The proposed FastAPI backend handles external
data integration, validation, recommendation
requests and audit information.

External service credentials are intended
to remain on the backend.

## Dependency Boundaries

Recommendation algorithms should not directly
depend on Android UI components.

SDK-specific operations are isolated inside
adapter implementations.

## API Design

Proposed application-owned endpoint:

    POST /api/v1/charging/recommend

The endpoint is a design contract, not an
implemented or official Pleos API.

Expected request categories:

- Battery state and usable capacity.
- Estimated energy efficiency.
- Connector compatibility information.
- Vehicle location or simulation context.
- Assumed reserve settings.

Expected response categories:

- Primary recommendation.
- Alternative recommendation.
- Estimated arrival SoC.
- Qualitative risk classification.
- Data provenance and explanation.
- Missing data and error conditions.
