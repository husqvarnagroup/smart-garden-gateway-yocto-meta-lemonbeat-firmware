DESCRIPTION = "Firmwares for the GARDENA smart system devices"
LICENSE = "CLOSED"

PV = "2019-05-15-4"
PR = "r0"

inherit allarch

FILES_${PN} = "                                         \
    ${libdir}/seluxit/otau                              \
    ${datadir}/gardena/firmware/otau                    \
"

SRC_URI = " \
  file://firmware/ \
  file://version/ \
  file://upgrade_otau.sh \
"

S = "${WORKDIR}"

do_install() {
    install -d ${D}${datadir}/gardena/firmware/otau
    cp -r firmware version upgrade_otau.sh ${D}${datadir}/gardena/firmware/otau

    # Compatiblity: Make files available under path hard-coded in Shadoway
    # TODO: Remove symlink once SG-12422 is implemented
    install -d ${D}${libdir}/seluxit
    ln -s ${datadir}/gardena/firmware/otau ${D}${libdir}/seluxit/otau
}
