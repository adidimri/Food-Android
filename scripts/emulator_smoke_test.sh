#!/usr/bin/env bash
# Installs the debug APK on a running emulator, launches it, visits every tab and fails if
# the app crashes or MainActivity is not in the foreground. Used by the "Android 9 emulator"
# CI job. CI has no Spoonacular key, so the Recipes tab shows the "no API key" state; the
# point is that the real app starts and navigates on a real Android 9 system image.
set -euo pipefail

PACKAGE=com.adidimri.foody
APK=app/build/outputs/apk/debug/app-debug.apk
OUT=emulator-output
mkdir -p "$OUT"

adb install -r "$APK"
adb logcat -c
adb shell input keyevent KEYCODE_WAKEUP || true
adb shell am start -W -n "$PACKAGE/.MainActivity"
sleep 8
adb exec-out screencap -p > "$OUT/1-recipes.png"

# Taps the centre of the first on-screen element whose text is exactly "$1", found through
# the accessibility tree (Compose exposes it to uiautomator). Fixed coordinates are not used
# because the system navigation bar height differs between devices.
tap_text() {
  adb shell uiautomator dump /sdcard/ui.xml >/dev/null
  local bounds
  bounds=$(adb exec-out cat /sdcard/ui.xml | tr '>' '\n' | grep -m1 "text=\"$1\"" | sed -E 's/.*bounds="\[([0-9]+),([0-9]+)\]\[([0-9]+),([0-9]+)\]".*/\1 \2 \3 \4/')
  if [ -z "$bounds" ]; then
    echo "Could not find \"$1\" on screen"
    adb exec-out cat /sdcard/ui.xml > "$OUT/ui-missing-$1.xml"
    exit 1
  fi
  read -r x1 y1 x2 y2 <<< "$bounds"
  adb shell input tap $(((x1 + x2) / 2)) $(((y1 + y2) / 2))
  sleep 3
}

tap_text "Favorites"
adb exec-out screencap -p > "$OUT/2-favorites.png"
tap_text "Joke"
adb exec-out screencap -p > "$OUT/3-joke.png"
tap_text "Recipes"

adb logcat -d > "$OUT/logcat.txt"

if grep -q "Process: $PACKAGE, PID" "$OUT/logcat.txt"; then
  echo "App crashed on the emulator:"
  grep -A 30 "FATAL EXCEPTION" "$OUT/logcat.txt" || true
  exit 1
fi

if ! adb shell dumpsys activity activities | grep -E "(mResumedActivity|topResumedActivity).*$PACKAGE/.MainActivity"; then
  echo "MainActivity is not in the foreground"
  exit 1
fi

echo "App launched and navigated all tabs without crashing."
