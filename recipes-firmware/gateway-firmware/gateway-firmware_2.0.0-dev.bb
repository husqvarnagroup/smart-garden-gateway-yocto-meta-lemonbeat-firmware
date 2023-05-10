include gateway-firmware.inc

PR = "${INC_PR}.0"

# Satisfy other packages dependencies
RPROVIDES_${PN} += "gateway-firmware"
