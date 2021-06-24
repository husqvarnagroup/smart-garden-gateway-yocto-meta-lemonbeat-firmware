SUMMARY = "Lemonbeat CUI test for the smart Gateway"
LICENSE = "CLOSED"

inherit allarch

SRC_URI = "git://stash.dss.husqvarnagroup.com:7999/sg/smart-garden-lemonbeat-cuitest.git;protocol=ssh \
           file://cuitest-tool.sh"

PR = "r4"

RDEPENDS_${PN} = "openocd"

PV = "1.3.99-5626"
SRCREV = "072666494bf7467eaf535aa033389d154184d8aa"

S = "${WORKDIR}/git"

do_install () {
    install -d ${D}${datadir}/gardena/firmware/
    install -m 0755 ${S}/bin/sggw_sgrmt1_platform_combined_${PV}.bin ${D}${datadir}/gardena/firmware/gateway_cui.bin
    install -d ${D}${bindir}
    install -m 0755 ${WORKDIR}/cuitest-tool.sh ${D}${bindir}/cuitest-tool
}

FILES_${PN} += "${datadir}/gardena/firmware/gateway_cui.bin \
                ${bindir}/cuitest-tool"
