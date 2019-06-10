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

if [ -f "${FIRMWARE_PATH}" ]; then
    if [ $# -eq 3 ]; then
        RSSI=$3
        /usr/bin/upload -device "${DEVICE}" -file "${FIRMWARE_PATH}" -silent -delay 1 -noping -rssi "${RSSI}"
    else
        /usr/bin/upload -device "${DEVICE}" -file "${FIRMWARE_PATH}" -silent -delay 1 -noping
    fi

    result=$?
    if [ "${result}" -eq 0 ]; then
        echo "OK"
    else
        echo "Failure: ${result}"
    fi
else
    echo "File ${FIRMWARE_PATH} does not exist"
    exit 1
fi
