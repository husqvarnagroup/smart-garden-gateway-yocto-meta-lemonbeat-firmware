DESCRIPTION = "Firmwares for the GARDENA smart system devices"
LICENSE = "CLOSED"

PV = "2018-11-23"
PR = "r2"

inherit allarch

FILES_${PN} = "                                         \
    ${libdir}/seluxit/otau                              \
    ${datadir}/gardena/firmware/otau                    \
"

S = "${WORKDIR}"

SRC_URI = " \
  file://firmware/ \
  file://version/ \
"

do_install() {
    install -d ${D}${datadir}/gardena/firmware/otau
    cp -r firmware version ${D}${datadir}/gardena/firmware/otau

    # Compatiblity: Make files available under path hard-coded in Shadoway
    # TODO: Remove symlink once SG-12422 is implemented
    install -d ${D}${libdir}/seluxit
    ln -s ${datadir}/gardena/firmware/otau ${D}${libdir}/seluxit/otau
}
