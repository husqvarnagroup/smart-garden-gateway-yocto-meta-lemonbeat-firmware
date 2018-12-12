SUMMARY = "Lemonbeat gateway firmware for the radio module"
LICENSE = "CLOSED"

inherit allarch

SRC_URI = "file://gateway-firmware-combined-dump.bin"

PR = "r1"

RDEPENDS_${PN} = "openocd fct-tool"

PV = "0.1"

# TODO
# this is just an ugly hack, using a complete, combined firmware image which was dumped from a gateway; we should
# - program bootloader, stack & MAC adress / keys separately
# - adapt the FCT tool accordingly
# - have properly versioned binaries
# on the plus side:
# - this should work and allow MP gateways to start pppd and use shadoway
# - this will use the same time (actually a bit more) than the final process at ELRAD, so they will not be surprised when we do SOP

do_install () {
	install -d ${D}${datadir}/gardena/firmware/
	install -m 0755 ${WORKDIR}/gateway-firmware-combined-dump.bin ${D}${datadir}/gardena/firmware/gateway-rm-firmware.bin
}

FILES_${PN} += "${datadir}/gardena/firmware/gateway-rm-firmware.bin"
