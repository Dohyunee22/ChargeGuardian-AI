# Vehicle SDK Integration Design

## Target Platform

Pleos Connect automotive application environment.

## Proposed SDK Responsibilities

| SDK | Intended Use |
|---|---|
| Vehicle | Battery and supported efficiency information |
| FusedLocation | Vehicle location observations |
| NaviHelper | Supported destination and navigation requests |
| TextToSpeech | Permitted concise guidance |

SDK features, versions, permissions and
vehicle capabilities require verification.

## Adapter Architecture

- VehicleAdapter
- LocationAdapter
- NavigationAdapter

These adapters are intended to isolate
platform-specific implementation details.

## Data Provider Strategy

- Pleos vehicle provider.
- Mock vehicle provider.
- Public API charger provider.
- Mock charger provider.

Real and simulated sources must be
distinguishable in the application state.

## Failure Handling

Unsupported capabilities and denied
permissions must not silently create
fictional real-vehicle values.

Simulation mode must be explicitly identified.

## Navigation

Destination requests are intended to use
supported platform interfaces.

Actual navigation operations require
confirmed SDK capabilities and adherence
to platform restrictions.

## Excluded Scope

- Steering control.
- Braking control.
- Propulsion control.
- Physical charging equipment control.
- Automated charging payment.
- Unverified automatic destination changes.

No actual SDK integration or vehicle
validation is claimed in this repository.
