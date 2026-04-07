#!/usr/bin/env bash
# Run an instrumentation test WITHOUT letting AGP wipe the AFA app's dvr.db.
#
# Why this exists:
#   AGP 8.x's `connectedAndroidTest` task calls device.uninstallPackages() in
#   its finally block — this uninstalls remote.iWatchDVR.AFA after the run,
#   wiping /data/data/.../databases/dvr.db. There is no built-in flag to
#   disable this. So we go around it: install the two APKs ourselves, run
#   `am instrument` directly, and never call connectedAndroidTest.
#
# Usage:
#   scripts/run-instr-test.sh com.icatchinc.dvr.SmokeTest
#   scripts/run-instr-test.sh com.icatchinc.dvr.PlaybackFlowTest#openPlaybackAndShowCalendar

set -euo pipefail

PKG="remote.iWatchDVR.AFA"
TEST_PKG="${PKG}.test"
RUNNER="androidx.test.runner.AndroidJUnitRunner"

if [ $# -lt 1 ]; then
  echo "Usage: $0 <test-class-or-class#method>" >&2
  exit 2
fi
TEST_TARGET="$1"

cd "$(dirname "$0")/.."

echo "==> Pre-run backup of dvr.db + shared_prefs"
scripts/dvr-backup.sh backup

echo "==> Build app + androidTest APKs"
./gradlew :app:assembleAfaDebug :app:assembleAfaDebugAndroidTest -q

APP_APK=$(ls -t app/build/outputs/apk/afa/debug/*.apk | head -1)
TEST_APK=$(ls -t app/build/outputs/apk/androidTest/afa/debug/*.apk | head -1)
echo "  app:  $APP_APK"
echo "  test: $TEST_APK"

echo "==> Install (-r -g preserves data, grants runtime permissions)"
adb install -r -g "$APP_APK"
adb install -r -g "$TEST_APK"

echo "==> Verify dvr.db is still non-empty after install"
DB_BYTES=$(adb shell "run-as ${PKG} stat -c %s databases/dvr.db 2>/dev/null" | tr -d '\r')
echo "  dvr.db = ${DB_BYTES} bytes"
if [ -z "${DB_BYTES}" ] || [ "${DB_BYTES}" -lt 4096 ]; then
  echo "  WARN: dvr.db looks empty/missing — restoring from backup"
  scripts/dvr-backup.sh restore
fi

echo "==> Run instrumentation: ${TEST_TARGET}"
adb shell am instrument -w -r \
  -e class "${TEST_TARGET}" \
  "${TEST_PKG}/${RUNNER}"

echo "==> Post-run check: dvr.db still healthy?"
DB_BYTES_AFTER=$(adb shell "run-as ${PKG} stat -c %s databases/dvr.db 2>/dev/null" | tr -d '\r')
echo "  dvr.db = ${DB_BYTES_AFTER} bytes"
if [ -z "${DB_BYTES_AFTER}" ] || [ "${DB_BYTES_AFTER}" -lt 4096 ]; then
  echo "  WARN: dvr.db got nuked during the test run — restoring"
  scripts/dvr-backup.sh restore
else
  echo "  OK"
fi
