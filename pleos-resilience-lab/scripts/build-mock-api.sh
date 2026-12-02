#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p backend/build
TMP="$(mktemp -d backend/build/.compile.XXXXXX)"
trap 'rm -rf "$TMP"' EXIT
kotlinc core/src/main/kotlin/com/chargeguardian/core/*.kt -include-runtime -d "$TMP/mock-engine.jar"
mv -f "$TMP/mock-engine.jar" backend/build/mock-engine.jar
