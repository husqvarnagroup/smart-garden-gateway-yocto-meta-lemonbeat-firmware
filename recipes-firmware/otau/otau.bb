DESCRIPTION = "Firmwares for the GARDENA smart system devices"
LICENSE = "CLOSED"

PV = "2018-11-23"
PR = "r1"

inherit allarch

FILES_${PN} = "                                         \
    ${libdir}/seluxit/otau                              \
"

S = "${WORKDIR}"

SRC_URI = " \
  file://firmware/ \
  file://version/ \
"

do_install() {
    install -d ${D}${libdir}/seluxit/otau
    cp -r firmware ${D}${libdir}/seluxit/otau
    cp -r version ${D}${libdir}/seluxit/otau
}
