#!/bin/sh
#
# Wrapper for /usr/bin/upload, implementing the interface expected by Shadoway
#
# Usage:
# ./upgrade_otau.sh <device> <version> [rssi]

set -eu -o pipefail

DEVICE=$1
VERSION=$2
FIRMWARE_PATH="/usr/share/gardena/firmware/otau/version/${VERSION}/firmware.bin"
PID_FILE="/run/otau_upload.pid"
PROGRESS_FILE="/run/shadoway/interface.lua"

upload() {
    /usr/bin/upload -device "${DEVICE}" -file "${FIRMWARE_PATH}" -silent -delay 1 -noping -pid-file "${PID_FILE}" -progress-file "${PROGRESS_FILE}" "$@" 2>&1 | logger -t otau -p user.warning
}

if [ -f "${FIRMWARE_PATH}" ]; then
    result=0

    if [ $# -eq 3 ]; then
        RSSI=$3
        upload -rssi "${RSSI}"
    else
        upload
    fi || result=$?

    if [ "${result}" -eq 0 ]; then
        echo "OK"
    else
        echo "Failure: ${result}"
        exit "${result}"
    fi
else
    echo "File ${FIRMWARE_PATH} does not exist"
    exit 1
fi
