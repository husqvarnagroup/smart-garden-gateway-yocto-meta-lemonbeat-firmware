#!/bin/sh
# Author: 2018 Andrej Gessel <andrej.gessel@husqvarnagroup.com>
set -euo

REPEAT_COUNT=5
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

call_checked() {
	status=0
	"$@" || status=$?
	if [ $status -ne 0 ]; then
		echo "error with $1" >&2
	fi
	return $status
}

# $1 count
# $2 command
# return 0 if ok
call_repeated() {
	count=$1
	shift
	for _ in $(seq 0 "$count")
	do
		status=0
		call_checked "$@" || status=$?
		if [ $status -eq 0 ]; then
			return 0
		fi
	done
	return 1
}

reset_rm() {
    fct-tool --reset-rm
}

stop_ppp() {
	call_repeated $REPEAT_COUNT systemctl stop ppp
	call_repeated $REPEAT_COUNT systemctl disable ppp
}

start_ppp() {
	call_repeated $REPEAT_COUNT systemctl enable ppp
	call_repeated $REPEAT_COUNT systemctl start ppp
}

dump_firmware() {
	call_repeated $REPEAT_COUNT openocd -f board/gardena_radio.cfg -c "init; flash read_bank 0 $FIRMWARE_PATH$FIRMWARE_DUMP; exit"
}

flash_firmware() {
	filename=$FIRMWARE_PATH$1
	if [ ! -s "$filename" ]; then
		printf "File '%s' doesn't exist or is empty." "$filename"
		return 1
	fi
	call_repeated $REPEAT_COUNT openocd -f board/gardena_radio.cfg -c "program $filename; exit"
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
    *) printf "Unknown option %s\n" "$1"
        ;;
    esac
done
