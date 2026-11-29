#!/usr/bin/env bash
# Regenerates docs/screenshots/*.png and docs/demo.gif from the real UI with live Spoonacular data.
# Uses the real Spoonacular API: needs SPOONACULAR_API_KEY in local.properties or the env.
set -euo pipefail
cd "$(dirname "$0")/.."

rm -rf app/build/demo-frames
./gradlew :app:recordRoborazziDebug --tests '*.screenshots.Live*' -PliveScreenshots "$@"
python3 scripts/make_demo_gif.py
