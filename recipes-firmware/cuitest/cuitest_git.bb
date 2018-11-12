SUMMARY = "Lemonbeat GUI test for the smart Gateway"
LICENSE = "CLOSED"

inherit allarch

SRC_URI = "git://stash.dss.husqvarnagroup.com/scm/sg/smart-garden-lemonbeat-cuitest.git;protocol=https \
           file://cuitest-tool.sh"

PR = "r1"

RDEPENDS_${PN} = "openocd fct-tool"

PV = "git${SRCPV}"
SRCREV = "f661b15a08fdcfc7a6c9a7346aa33cc787dcf25e"

S = "${WORKDIR}/git"

do_install () {
	install -d ${D}${datadir}/gardena/firmware/
	install -m 0755 ${S}/bin/gateway_cui.bin ${D}${datadir}/gardena/firmware/
	install -d ${D}${bindir}
	install -m 0755 ${WORKDIR}/cuitest-tool.sh ${D}${bindir}/
}

FILES_${PN} += "${datadir}/gardena/firmware/gateway_cui.bin \
                ${bindir}/cuitest-tool.sh"
