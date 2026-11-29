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

# The bottom navigation bar has three equal tabs: Recipes, Favorites, Joke.
read -r WIDTH HEIGHT < <(adb shell wm size | sed -E 's/.*: ([0-9]+)x([0-9]+).*/\1 \2/')
TAB_Y=$((HEIGHT - HEIGHT / 18))
adb shell input tap $((WIDTH / 2)) "$TAB_Y"
sleep 3
adb exec-out screencap -p > "$OUT/2-favorites.png"
adb shell input tap $((WIDTH - WIDTH / 6)) "$TAB_Y"
sleep 3
adb exec-out screencap -p > "$OUT/3-joke.png"
adb shell input tap $((WIDTH / 6)) "$TAB_Y"
sleep 3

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
