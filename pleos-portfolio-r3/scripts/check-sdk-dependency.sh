#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
if ! command -v gradle >/dev/null 2>&1; then
    echo 'BLOCKED: installed Gradle 8.7 required for independent SDK probe.' >&2
    exit 2
fi
gradle --no-daemon -p sdk-probe resolveVehicleSdk
