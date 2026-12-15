#!/usr/bin/env bash
# QA throwaway: release-candidate checks on the API 35 emulator.
set +e
OUT=release-e2e
mkdir -p "$OUT"
PKG=com.unlock.docs.unlockdocs
REL=$(ls app/build/outputs/apk/release/*.apk | head -1)
echo "release apk: $REL" | tee "$OUT/steps.txt"
adb shell getprop ro.build.version.sdk | tee -a "$OUT/steps.txt"

# Install over a prior build: debug first, then release with -r
adb install -r app/build/outputs/apk/debug/app-debug.apk > "$OUT/install-debug.txt" 2>&1
adb shell dumpsys package $PKG | grep -E 'versionName|versionCode' | head -2 | tee -a "$OUT/steps.txt"
adb install -r "$REL" > "$OUT/install-upgrade.txt" 2>&1
cat "$OUT/install-upgrade.txt" | tee -a "$OUT/steps.txt"
# Clean install
adb uninstall $PKG > /dev/null 2>&1
adb install "$REL" > "$OUT/install-clean.txt" 2>&1
cat "$OUT/install-clean.txt" | tee -a "$OUT/steps.txt"
adb shell dumpsys package $PKG | grep -E 'versionName|versionCode|targetSdk' | head -3 | tee -a "$OUT/steps.txt"

# Fixtures into Download
adb shell mkdir -p /sdcard/Download
for f in qa-release/fixtures/*; do adb push "$f" /sdcard/Download/ > /dev/null; done
adb shell ls -la /sdcard/Download | tee "$OUT/download-listing.txt"

adb logcat -c
python3 qa-release/scenarios.py "$OUT" 2>&1 | tee "$OUT/scenarios-stdout.txt"
adb logcat -d > "$OUT/logcat-1.txt"
python3 qa-release/scenarios2.py "$OUT" 2>&1 | tee "$OUT/scenarios2-stdout.txt"
python3 qa-release/scenarios3.py "$OUT" 2>&1 | tee "$OUT/scenarios3-stdout.txt"
adb logcat -d > "$OUT/logcat-unlocks.txt"
grep -nE 'ClassNotFoundException|NoSuchMethodError|NoClassDefFoundError|FATAL EXCEPTION|AndroidRuntime|ServiceLoader|bouncycastle|NoSuchProvider|MissingResource|Resources\$NotFound|VerifyError|IllegalAccessError|AbstractMethodError' "$OUT/logcat-unlocks.txt" > "$OUT/logcat-problems.txt"
wc -l "$OUT/logcat-problems.txt"

# Launcher icon on the release build
adb shell am force-stop $PKG
adb shell input keyevent 3
sleep 2
adb exec-out screencap -p > "$OUT/launcher-home.png"
adb shell input swipe 540 1800 540 400 300
sleep 2
adb exec-out screencap -p > "$OUT/launcher-drawer.png"

ls -la "$OUT"
exit 0
