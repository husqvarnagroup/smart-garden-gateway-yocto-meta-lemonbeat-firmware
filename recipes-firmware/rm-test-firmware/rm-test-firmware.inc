SUMMARY = "Radio Module Test Firmware"
LICENSE = "CLOSED"

inherit systemd allarch

SRC_URI = "\
    file://rm-test-firmware.bin \
    file://rm-test-firmware.service \
"

RDEPENDS:${PN} = "openocd manufacturing-tools"

INC_PR = "r3"

do_install () {
    install -d ${D}${datadir}/gardena/firmware/
    install -m 0755 ${UNPACKDIR}/rm-test-firmware.bin ${D}${datadir}/gardena/firmware/rm-test.bin

    install -d ${D}${systemd_unitdir}/system
    install -m 0644 ${UNPACKDIR}/rm-test-firmware.service ${D}${systemd_unitdir}/system
}

FILES:${PN} += "\
    ${datadir}/gardena/firmware/rm-test.bin \
"

SYSTEMD_SERVICE:${PN} += "rm-test-firmware.service"
