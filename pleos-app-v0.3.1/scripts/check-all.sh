#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
bash scripts/check-core.sh
bash scripts/build-mock-api.sh
python3 -m unittest backend.test_api -v
python3 research/synthetic_availability.py
