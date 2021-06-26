#!/bin/sh
# Author: 2018 Andrej Gessel <andrej.gessel@husqvarnagroup.com>

# shellcheck disable=SC2039
set -eu -o pipefail

FIRMWARE_PATH="/usr/share/gardena/firmware/"
FIRMWARE="gateway_cui.bin"
FIRMWARE_DUMP="gateway_dump.bin"

help() {
    printf "Usage: %s <option>\\n" "$0"
    printf "Options:\\n"
    printf "\\t--setup\\tSetup cui test firmware. ppp will be stopped, \\n"
    printf "\\t\\tcurrent radio module firmware dumped amd cui test firmware\\n"
    printf "\\t\\tflashed.\\n"
    printf "\\t--teardown\\tTear down cui testing. Flashing dumped firmware to\\n"
    printf "\\t\\tradio module and reenable ppp daemon.\\n"
    printf "\\t--help\\tPrint this help message.\\n"
    printf "If something went wrong, you can repeat single commands:\\n"
    printf "\\t--dump\\tDump current firmware from module into file\\n"
    printf "\\t\\t%s.\\n" "$FIRMWARE_PATH$FIRMWARE_DUMP"
    printf "\\t--flash-dump\\tFlash dumped firmware, if exists.\\n"
    printf "\\t--flash-cuitest\\tFlash cui test firmware: %s\\n" "$FIRMWARE_PATH$FIRMWARE"
    printf "\\t--ppp-start\\tStart ppp daemon\\n"
    printf "\\t--ppp-stop\\tStop ppp daemon\\n"
}

reset_rm() {
    reset-rm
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

dump_firmware() {
    openocd -f board/gardena_radio.cfg -c "init; flash read_bank 0 $FIRMWARE_PATH$FIRMWARE_DUMP; exit"
}

flash_firmware() {
    filename=$FIRMWARE_PATH$1
    if [ ! -s "$filename" ]; then
        printf "File '%s' doesn't exist or is empty." "$filename"
        return 1
    fi
    openocd -f board/gardena_radio.cfg -c "program $filename; exit"
    reset_rm
}

setup() {
    stop_ppp
    dump_firmware $FIRMWARE_DUMP
    flash_firmware $FIRMWARE
}

teardown() {
    flash_firmware $FIRMWARE_DUMP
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
    -d|--dump)
        dump_firmware
        ;;
    -fd|--flash-dump)
        flash_firmware $FIRMWARE_DUMP
        ;;
    -fc|--flash-cuitest)
        flash_firmware $FIRMWARE
        ;;
    -p|--ppp-start)
        start_ppp
        ;;
    -o|--ppp-stop)
        stop_ppp
        ;;
    *) printf "Unknown option %s\\n" "$1"
        ;;
    esac
done
