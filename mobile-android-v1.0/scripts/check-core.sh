#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
TMP="$(mktemp -d)"; trap 'rm -rf "$TMP"' EXIT
kotlinc core/src/main/kotlin/com/chargeguardian/core/*.kt core/src/test/kotlin/com/chargeguardian/core/*.kt -include-runtime -d "$TMP/checks.jar"
java -cp "$TMP/checks.jar" com.chargeguardian.core.EngineChecksKt
java -cp "$TMP/checks.jar" com.chargeguardian.core.MobileChecksKt
