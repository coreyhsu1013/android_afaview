#!/usr/bin/env bash
# Backup / restore the AFA app's DVR database and shared_prefs from a USB-attached
# device, so a `connectedAndroidTest` (or any other) wipe doesn't lose the
# user-entered DVR list again.
#
# Usage:
#   scripts/dvr-backup.sh backup
#   scripts/dvr-backup.sh restore
#   scripts/dvr-backup.sh status

set -euo pipefail

PKG="remote.iWatchDVR.AFA"
BACKUP_DIR="$(cd "$(dirname "$0")/.." && pwd)/.local-backup/${PKG}"

cmd="${1:-status}"

require_device() {
  local n
  n=$(adb devices | awk 'NR>1 && $2=="device"' | wc -l | tr -d ' ')
  if [ "$n" = "0" ]; then
    echo "ERR: no adb device attached" >&2
    exit 1
  fi
  if ! adb shell "pm list packages | grep -q ${PKG}"; then
    echo "ERR: ${PKG} not installed on device" >&2
    exit 1
  fi
}

case "$cmd" in
  backup)
    require_device
    mkdir -p "${BACKUP_DIR}/databases" "${BACKUP_DIR}/shared_prefs"

    # databases
    for f in $(adb shell "run-as ${PKG} ls databases/ 2>/dev/null"); do
      f=$(echo "$f" | tr -d '\r')
      [ -z "$f" ] && continue
      adb shell "run-as ${PKG} cat databases/$f" > "${BACKUP_DIR}/databases/$f" 2>/dev/null || true
    done

    # shared_prefs
    for f in $(adb shell "run-as ${PKG} ls shared_prefs/ 2>/dev/null"); do
      f=$(echo "$f" | tr -d '\r')
      [ -z "$f" ] && continue
      adb shell "run-as ${PKG} cat shared_prefs/$f" > "${BACKUP_DIR}/shared_prefs/$f" 2>/dev/null || true
    done

    echo "Backed up to ${BACKUP_DIR}"
    ls -la "${BACKUP_DIR}/databases" "${BACKUP_DIR}/shared_prefs"
    ;;

  restore)
    require_device
    if [ ! -d "${BACKUP_DIR}" ]; then
      echo "ERR: no backup at ${BACKUP_DIR}" >&2
      exit 1
    fi

    # Stop app first to avoid file lock
    adb shell "am force-stop ${PKG}" || true

    for sub in databases shared_prefs; do
      [ -d "${BACKUP_DIR}/${sub}" ] || continue
      for f in "${BACKUP_DIR}/${sub}"/*; do
        [ -f "$f" ] || continue
        bn=$(basename "$f")
        # push to /sdcard then run-as cp into the private dir
        adb push "$f" "/sdcard/${bn}.tmp" >/dev/null
        adb shell "run-as ${PKG} sh -c 'mkdir -p ${sub}; cp /sdcard/${bn}.tmp ${sub}/${bn}; chmod 660 ${sub}/${bn}'"
        adb shell "rm /sdcard/${bn}.tmp"
        echo "  restored ${sub}/${bn}"
      done
    done
    echo "Restore done."
    ;;

  status)
    require_device
    echo "Device files:"
    adb shell "run-as ${PKG} ls -la databases shared_prefs 2>&1" || true
    echo
    echo "Local backup at ${BACKUP_DIR}:"
    if [ -d "${BACKUP_DIR}" ]; then
      ls -la "${BACKUP_DIR}/databases" "${BACKUP_DIR}/shared_prefs" 2>/dev/null || true
    else
      echo "  (none yet)"
    fi
    ;;

  *)
    echo "Usage: $0 {backup|restore|status}" >&2
    exit 2
    ;;
esac
