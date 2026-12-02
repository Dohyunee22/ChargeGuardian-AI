#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
TMP="$(mktemp -d)"; trap 'rm -rf "$TMP"' EXIT
kotlinc core/src/main/kotlin/com/chargeguardian/core/Engine.kt core/src/test/kotlin/com/chargeguardian/core/EngineChecks.kt -include-runtime -d "$TMP/checks.jar"
java -jar "$TMP/checks.jar"
