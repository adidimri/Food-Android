#!/usr/bin/env bash
# Regenerates docs/screenshots/*.png and docs/demo.gif from the real UI with sample data.
# No API key or emulator needed: everything renders on the JVM with Robolectric + Roborazzi.
set -euo pipefail
cd "$(dirname "$0")/.."

rm -rf app/build/demo-frames
./gradlew :app:recordRoborazziDebug --tests '*.screenshots.*' "$@"
python3 scripts/make_demo_gif.py
