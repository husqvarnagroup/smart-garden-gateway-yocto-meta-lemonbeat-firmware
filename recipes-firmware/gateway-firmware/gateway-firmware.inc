SUMMARY = "Lemonbeat gateway firmware for the radio module"
LICENSE = "CLOSED"

inherit allarch

SRC_URI = "\
    file://gateway.sggw_sgrmt1_platform.bin \
    file://production.bootloader.sggw_sgrmt1_platform.bin \
"

PR = "r0"

RDEPENDS_${PN} = "openocd fct-tool"

do_install () {
    install -d ${D}${datadir}/gardena/firmware/${PV}
    install -m 0755 ${WORKDIR}/gateway.sggw_sgrmt1_platform.bin ${D}${datadir}/gardena/firmware/${PV}/gateway.sggw_sgrmt1_platform.bin
    install -m 0755 ${WORKDIR}/production.bootloader.sggw_sgrmt1_platform.bin ${D}${datadir}/gardena/firmware/${PV}/production.bootloader.sggw_sgrmt1_platform.bin

    cd ${D}${datadir}/gardena/firmware/
    rm -f current
    ln -s ${PV} current
}

FILES_${PN} += "\
    ${datadir}/gardena/firmware/${PV}/gateway.sggw_sgrmt1_platform.bin \
    ${datadir}/gardena/firmware/${PV}/production.bootloader.sggw_sgrmt1_platform.bin \
    ${datadir}/gardena/firmware/current \
"
