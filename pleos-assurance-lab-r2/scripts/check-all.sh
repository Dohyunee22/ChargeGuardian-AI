#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
bash scripts/check-core.sh
bash scripts/build-mock-api.sh
python3 -m unittest backend.test_api -v
python3 research/synthetic_availability.py
java -cp backend/build/mock-engine.jar com.chargeguardian.core.ComparisonLab

python3 -m unittest research.test_resilience -v
python3 research/resilience_lab.py
python3 -m unittest research.test_assurance research.test_release_gate -v
