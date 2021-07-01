SUMMARY = "Lemonbeat CUI test for the smart Gateway"
LICENSE = "CLOSED"

inherit allarch

SRC_URI = " \
    file://cuitest-tool.sh \
    file://cuitest.sgrmt1_demo_platform.bin \
    file://sgrmt1_bootloader.bin \
"

PR = "r3"

RDEPENDS_${PN} = " \
    gateway-firmware \
    openocd \
"

do_install () {
    install -d ${D}${datadir}/gardena/firmware/
    dd if=${WORKDIR}/sgrmt1_bootloader.bin of=${D}${datadir}/gardena/firmware/gateway_cui.bin
    # Generate image with application starting at offset 0x2000
    dd if=${WORKDIR}/cuitest.sgrmt1_demo_platform.bin of=${D}${datadir}/gardena/firmware/gateway_cui.bin bs=1024 seek=8
    install -d ${D}${bindir}
    install -m 0755 ${WORKDIR}/cuitest-tool.sh ${D}${bindir}/cuitest-tool
}

FILES_${PN} += "${datadir}/gardena/firmware/gateway_cui.bin \
                ${bindir}/cuitest-tool"
