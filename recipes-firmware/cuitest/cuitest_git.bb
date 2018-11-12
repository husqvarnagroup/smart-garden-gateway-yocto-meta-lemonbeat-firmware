SUMMARY = "Lemonbeat GUI test for the smart Gateway"
LICENSE = "CLOSED"

inherit allarch

SRC_URI = "git://stash.dss.husqvarnagroup.com/scm/sg/smart-garden-lemonbeat-cuitest.git;protocol=https"

PR = "r1"

RDEPENDS_${PN} = "openocd"

PV = "git${SRCPV}"
SRCREV = "f661b15a08fdcfc7a6c9a7346aa33cc787dcf25e"

S = "${WORKDIR}/git"

do_install () {
	install -d ${D}${datadir}/cuitest
	install -m 0755 ${S}/bin/gateway_cui.bin ${D}${datadir}/cuitest/
}
