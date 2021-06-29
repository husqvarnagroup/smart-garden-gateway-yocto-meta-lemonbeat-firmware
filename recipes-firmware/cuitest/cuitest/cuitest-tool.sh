#!/bin/sh
# Author: 2018 Andrej Gessel <andrej.gessel@husqvarnagroup.com>

# shellcheck disable=SC2039
set -eu -o pipefail

FIRMWARE_PATH="/usr/share/gardena/firmware/"
FIRMWARE="gateway_cui.bin"

help() {
    printf "Usage: $0 <option>
Options:
  --setup Stop PPP daemon and flash CUI test firmware.
  --teardown Flash productive dongle firmware and restart PPP daemon.
  --help Print this help message.
"
}

stop_ppp() {
    journalctl --rotate
    journalctl --vacuum-size=1
    systemctl stop ppp
    systemctl disable ppp
}

start_ppp() {
    journalctl --rotate
    journalctl --vacuum-size=1
    systemctl enable ppp
    systemctl start ppp
}

flash_firmware() {
    filename=$FIRMWARE_PATH$1
    if [ ! -s "$filename" ]; then
        printf "File '%s' doesn't exist or is empty." "$filename"
        return 1
    fi
    # Ensure productive firmware will be flashed during next startup
    rm -f /etc/rm-firmware-version
    openocd -f board/gardena_radio.cfg -c "program $filename; exit"
    reset-rm
}

setup() {
    stop_ppp
    flash_firmware $FIRMWARE
}

teardown() {
    rm-flashing
    start_ppp
}

if [ $# -eq 0 ]; then
    help
    exit 1
fi

for arg in "$@"; do
    case "$arg" in
    -h|--help)
        help
        exit 0
        ;;
    -s|--setup)
        setup
        ;;
    -t|--teardown)
        teardown
        ;;
    *) printf "Unknown option %s\\n" "$1"
        ;;
    esac
done
