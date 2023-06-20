require gateway-firmware.inc

FIRMWARE_BOOTLOADER_FILE = "bootloader.prod.sggw_sgrmt1_platform.bin"

PR = "${INC_PR}.1"

# Satisfy other packages dependencies
RPROVIDES:${PN} += "gateway-firmware"
