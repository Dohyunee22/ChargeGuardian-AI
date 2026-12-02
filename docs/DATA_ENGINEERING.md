# Data Engineering

## 1. Proposed External Data Source

Korea Environment Corporation EV charging
infrastructure OpenAPI.

The design considers location, connector
information, operating conditions, charger
status and observation timestamps.

Actual API contracts and permissions
must be verified during implementation.

## 2. Data Pipeline

```mermaid
flowchart LR
    A[External Data] --> B[Response Validation]
    B --> C[Normalization]
    C --> D[Observation Storage]
    D --> E[Recommendation Engine]
    B --> F[Error Classification]
```

## 3. Data Model

| Entity | Proposed Fields |
|---|---|
| stations | station_id, name, lat, lon, hours, access |
| chargers | station_id, charger_id, connector_type, power_kw |
| status_observations | station_id, charger_id, stat, status_changed_at, fetched_at |
| recommendation_audit | request_id, model_version, chosen_station, reason_code, data_mode |

An individual charger is identified using
station and charger identifiers together.

## 4. Timestamp Semantics

### status_changed_at

Time of the latest recorded status change.

### fetched_at

Time of the successful data retrieval.

### last_observed_at

Time of the last available observation
for an individual charger.

These timestamps have different meanings.

An old status-change timestamp does not
necessarily imply that the status is invalid.

A successful request does not establish that
all charger observations are current.

## 5. Data Quality

The proposed validation process covers:

- Missing identifiers.
- Unknown status values.
- Timestamp parsing errors.
- Duplicate observations.
- Inconsistent source data.
- Partial responses.
- Stale observations.
- Failed external requests.

## 6. Storage Strategy

Initial development:

- JSON fixtures.
- SQLite.

Extended development:

- PostgreSQL.
- Time indexes.
- Composite identifiers.
- Observation deduplication.
- Retention policies.

## 7. Privacy and Security

- Minimize collection of vehicle identifiers.
- Avoid unnecessary long-term location storage.
- Store external credentials on the server.
- Exclude credentials from logs and repositories.
- Clearly identify mock and real observations.
