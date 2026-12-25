#!/usr/bin/env bash
# Per-API emulator evidence: install, cold start x3, memory, CPU, jank, crash, airplane-mode offline run, online data use.
# Emulator evidence only; it does NOT replace the real-device protocol in docs/PRE_RELEASE_AUDIT_2026-12-19.md §8.
set -u
ANDROID="$1"; API="$2"
OUT=emulator_evidence; mkdir -p "$OUT"
PKG=com.mathmvp.riazi_yar.debug
ACT=$PKG/com.mathmvp.riazi_yar.MainActivity
adb shell settings put global hide_error_dialogs 1
adb shell wm dismiss-keyguard; adb shell input keyevent KEYCODE_WAKEUP
{ echo "android=$ANDROID api=$API"; adb shell getprop ro.build.version.release; adb shell getprop ro.product.model; } > $OUT/device_info.txt
adb logcat -c
adb install -r app/build/outputs/apk/offline/debug/app-offline-debug.apk
# Airplane mode: no network for the offline edition
adb shell svc wifi disable; adb shell svc data disable
adb shell cmd connectivity airplane-mode enable 2>/dev/null || adb shell settings put global airplane_mode_on 1
for i in 1 2 3; do adb shell am force-stop $PKG; sleep 1; adb shell am start -W -n $ACT | grep -E "TotalTime|WaitTime" >> $OUT/startup_offline.txt; sleep 4; done
adb exec-out screencap -p > $OUT/01_offline_airplane_home.png
adb shell dumpsys meminfo $PKG > $OUT/meminfo_offline.txt
adb shell top -b -n 1 | grep -i riazi > $OUT/cpu_offline.txt || true
adb shell dumpsys gfxinfo $PKG > $OUT/gfxinfo_offline.txt
STATUS=0
./gradlew --no-daemon connectedOfflineDebugAndroidTest || STATUS=1
adb exec-out screencap -p > $OUT/02_after_instrumented_tests.png
# Navigation screenshots written by MainNavigationUiTest (nav_*.png) and the audio diagnostics it logged
mkdir -p $OUT/nav_shots
for f in $(adb shell ls /data/local/tmp/ 2>/dev/null | tr -d '\r' | grep '^nav_.*\.png$'); do adb pull /data/local/tmp/$f $OUT/nav_shots/ >/dev/null 2>&1; done
adb logcat -d -s RiaziAudio:V > $OUT/audio_log.txt 2>/dev/null || true
adb shell cmd package query-services -a android.intent.action.TTS_SERVICE > $OUT/tts_engines.txt 2>/dev/null || true
adb shell cmd connectivity airplane-mode disable 2>/dev/null || adb shell settings put global airplane_mode_on 0
adb shell svc wifi enable; adb shell svc data enable
# Online edition: data used on first start (content manifest + delta)
adb install -r app/build/outputs/apk/online/debug/app-online-debug.apk
OUID=$(adb shell dumpsys package com.mathmvp.riazi_yar.online.debug 2>/dev/null | grep -m1 userId= | sed 's/.*userId=//;s/ .*//')
adb shell dumpsys netstats detail > $OUT/netstats_before.txt
adb shell monkey -p com.mathmvp.riazi_yar.online.debug -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1 || true
sleep 25
adb shell dumpsys netstats detail > $OUT/netstats_after.txt
echo "online_uid=$OUID" >> $OUT/device_info.txt
adb logcat -b crash -d > $OUT/crash_log.txt
adb logcat -d -t 400 > $OUT/logcat_tail.txt
python3 tools/ci/summarize_emulator.py "$OUT" "$ANDROID" "$API" || true
exit $STATUS
