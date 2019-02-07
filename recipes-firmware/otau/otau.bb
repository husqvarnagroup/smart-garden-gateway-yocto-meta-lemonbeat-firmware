# Copyright (C) 2015 Andreas Bomholtz <andreas@seluxit.com>
# Released under the MIT license (see COPYING.MIT for the terms)

DESCRIPTION = "Scripts to do OTAU update on the gateway"
HOMEPAGE = "http://seluxit.com"
LICENSE = "GPLv2"

LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/GPL-2.0;md5=801f80980d171dd6425610833a22dbe6"
# Match the version to Gardena's system release
PV = "18.15.0"
PR = "r0"

RDEPENDS_${PN} = "                      \
         perl                           \
         perl-module-posix              \
         perl-module-io-socket          \
         perl-module-getopt-long        \
         perl-module-overloading        \
         perl-module-base               \
         libio-socket-inet6-perl        \
         libsocket6-perl                \
         xml-converter                  \
         libnet-ip-perl                 \
         "

FILES_${PN} = "                                         \
    ${libdir}/seluxit/otau                              \
    ${libdir}/seluxit/otau/version                      \
    ${libdir}/seluxit/otau/firmware                     \
    ${libdir}/seluxit/otau/firmware/gardena-wc          \
    ${libdir}/seluxit/otau/firmware/gardena-rh          \
    ${libdir}/seluxit/otau/firmware/gardena-mower       \
"

S = "${WORKDIR}"

### Files
SRC_URI = "file://upload.pl                                             \
           file://check_otau_upgrade.sh                                 \
           file://upgrade_otau.sh                                       \
           "

### Mower firmware
SRC_URI +="file://firmware//${NEWEST_MOWER_VERSION_BSA}                     \
           file://firmware//${NEWEST_MOWER_VERSION_BSA}.checksum            \
           file://firmware//${NEWEST_MOWER_VERSION_SA}                      \
           file://firmware//${NEWEST_MOWER_VERSION_SA}.checksum             \
           file://firmware//${NEWEST_MOWER_VERSION_A}                       \
           file://firmware//${NEWEST_MOWER_VERSION_A}.checksum              \
           "

### Sensor firmware
SRC_URI +="file://firmware//${NEWEST_SENSOR_VERSION_BSA}                    \
           file://firmware//${NEWEST_SENSOR_VERSION_BSA}.checksum           \
           file://firmware//${NEWEST_SENSOR_VERSION_SA}                     \
           file://firmware//${NEWEST_SENSOR_VERSION_SA}.checksum            \
           file://firmware//${NEWEST_SENSOR_VERSION_A}                      \
           file://firmware//${NEWEST_SENSOR_VERSION_A}.checksum             \
           file://firmware//${SENSOR_VERSION_1_2_1_BSA}                    \
           file://firmware//${SENSOR_VERSION_1_2_1_BSA}.checksum           \
           file://firmware//${SENSOR_VERSION_1_2_1_SA}                     \
           file://firmware//${SENSOR_VERSION_1_2_1_SA}.checksum            \
           file://firmware//${SENSOR_VERSION_1_2_1_A}                      \
           file://firmware//${SENSOR_VERSION_1_2_1_A}.checksum             \
           "

### WC firmware
SRC_URI +="file://firmware//${NEWEST_WC_VERSION_BSA}                        \
           file://firmware//${NEWEST_WC_VERSION_BSA}.checksum               \
           file://firmware//${NEWEST_WC_VERSION_SA}                         \
           file://firmware//${NEWEST_WC_VERSION_SA}.checksum                \
           file://firmware//${NEWEST_WC_VERSION_A}                          \
           file://firmware//${NEWEST_WC_VERSION_A}.checksum                 \
           "

### EPP firmware
SRC_URI +="file://firmware//${NEWEST_EPP_VERSION_BSA}                       \
           file://firmware//${NEWEST_EPP_VERSION_BSA}.checksum              \
           file://firmware//${NEWEST_EPP_VERSION_SA}                        \
           file://firmware//${NEWEST_EPP_VERSION_SA}.checksum               \
           file://firmware//${NEWEST_EPP_VERSION_A}                         \
           file://firmware//${NEWEST_EPP_VERSION_A}.checksum                \
           "

### Battery firmware
SRC_URI +="file://firmware//${NEWEST_BATTERY_VERSION_BSA}                    \
           file://firmware//${NEWEST_BATTERY_VERSION_BSA}.checksum           \
           file://firmware//${NEWEST_BATTERY_VERSION_SA}                     \
           file://firmware//${NEWEST_BATTERY_VERSION_SA}.checksum            \
           file://firmware//${NEWEST_BATTERY_VERSION_A}                      \
           file://firmware//${NEWEST_BATTERY_VERSION_A}.checksum             \
           "

### IC24 firmware
SRC_URI +="file://firmware//${NEWEST_IC24_VERSION_BSA}                       \
           file://firmware//${NEWEST_IC24_VERSION_BSA}.checksum              \
           file://firmware//${NEWEST_IC24_VERSION_SA}                        \
           file://firmware//${NEWEST_IC24_VERSION_SA}.checksum               \
           file://firmware//${NEWEST_IC24_VERSION_A}                         \
           file://firmware//${NEWEST_IC24_VERSION_A}.checksum                \
           "

### Smart Power firmware
SRC_URI +="file://firmware//${NEWEST_POWER_VERSION_BSA}                       \
           file://firmware//${NEWEST_POWER_VERSION_BSA}.checksum              \
           file://firmware//${NEWEST_POWER_VERSION_SA}                        \
           file://firmware//${NEWEST_POWER_VERSION_SA}.checksum               \
           file://firmware//${NEWEST_POWER_VERSION_A}                         \
           file://firmware//${NEWEST_POWER_VERSION_A}.checksum                \
           "

NEWEST_WC_VERSION_BSA="gardena-wc/2.5.2_1.2.5_1.1.1/watering_computer-1.1.1_fota_bsa.bin"
NEWEST_WC_VERSION_SA="gardena-wc/2.5.2_1.2.5_1.1.1/watering_computer-1.1.1_fota_sa.bin"
NEWEST_WC_VERSION_A="gardena-wc/2.5.2_1.2.5_1.1.1/watering_computer-1.1.1_fota_a.bin"

NEWEST_SENSOR_VERSION_BSA="gardena-rh/2.5.2_1.2.6_1.3.0/sensor-1.3.0_fota_bsa.bin"
NEWEST_SENSOR_VERSION_SA="gardena-rh/2.5.2_1.2.6_1.3.0/sensor-1.3.0_fota_sa.bin"
NEWEST_SENSOR_VERSION_A="gardena-rh/2.5.2_1.2.6_1.3.0/sensor-1.3.0_fota_a.bin"

# Special version
SENSOR_VERSION_1_2_1_BSA="gardena-rh/2.5.2_1.2.5_1.2.1/sensor-1.2.1_fota_bsa.bin"
SENSOR_VERSION_1_2_1_SA="gardena-rh/2.5.2_1.2.5_1.2.1/sensor-1.2.1_fota_sa.bin"
SENSOR_VERSION_1_2_1_A="gardena-rh/2.5.2_1.2.5_1.2.1/sensor-1.2.1_fota_a.bin"

NEWEST_MOWER_VERSION_BSA="gardena-mower/2.5.2_1.2.6_1.5.2/mower-1.5.2_fota_bsa.bin"
NEWEST_MOWER_VERSION_SA="gardena-mower/2.5.2_1.2.6_1.5.2/mower-1.5.2_fota_sa.bin"
NEWEST_MOWER_VERSION_A="gardena-mower/2.5.2_1.2.6_1.5.2/mower-1.5.2_fota_a.bin"

NEWEST_EPP_VERSION_BSA="gardena-epp/2.5.2-1.2.5-ICD1.17_1.0.5/epp_release_ICD1.17_1.0.5_fota_bsa.bin"
NEWEST_EPP_VERSION_SA="gardena-epp/2.5.2-1.2.5-ICD1.17_1.0.5/epp_release_ICD1.17_1.0.5_fota_sa.bin"
NEWEST_EPP_VERSION_A="gardena-epp/2.5.2-1.2.5-ICD1.17_1.0.5/epp_release_ICD1.17_1.0.5_fota_a.bin"

NEWEST_BATTERY_VERSION_BSA="gardena-battery/2.5.2_1.2.6_1.2.4/battery-1.2.4_fota_bsa.bin"
NEWEST_BATTERY_VERSION_SA="gardena-battery/2.5.2_1.2.6_1.2.4/battery-1.2.4_fota_sa.bin"
NEWEST_BATTERY_VERSION_A="gardena-battery/2.5.2_1.2.6_1.2.4/battery-1.2.4_fota_a.bin"

NEWEST_IC24_VERSION_BSA="gardena-ic24/2.5.2_1.2.6_1.1.0/ic24-1.1.0_fota_bsa.bin"
NEWEST_IC24_VERSION_SA="gardena-ic24/2.5.2_1.2.6_1.1.0/ic24-1.1.0_fota_sa.bin"
NEWEST_IC24_VERSION_A="gardena-ic24/2.5.2_1.2.6_1.1.0/ic24-1.1.0_fota_a.bin"

NEWEST_POWER_VERSION_BSA="gardena-power/2.5.2_1.2.6_1.1.0/power-1.1.0_fota_bsa.bin"
NEWEST_POWER_VERSION_SA="gardena-power/2.5.2_1.2.6_1.1.0/power-1.1.0_fota_sa.bin"
NEWEST_POWER_VERSION_A="gardena-power/2.5.2_1.2.6_1.1.0/power-1.1.0_fota_a.bin"

OTAU_DIR     = "${D}${libdir}/seluxit/otau"
FIRMWARE_DIR = "${OTAU_DIR}/firmware"
VERSION_DIR  = "${OTAU_DIR}/version"
LINK_DIR     = "${libdir}/seluxit/otau/firmware"

do_install() {
    install -d ${D}${libdir}/seluxit/otau

    install -m 700 ${WORKDIR}/upload.pl             ${OTAU_DIR}
    install -m 700 ${WORKDIR}/check_otau_upgrade.sh ${OTAU_DIR}
    install -m 700 ${WORKDIR}/upgrade_otau.sh       ${OTAU_DIR}

    #Helper function to install the firmware
    install_fw(){
      #First argument is the combined version string
      FROM=$1
      #Second argument is the firmware to update to
      TO=$2

      install -d ${VERSION_DIR}/${FROM}
      ln -s ${LINK_DIR}/${TO} \
            ${VERSION_DIR}/${FROM}/firmware.bin
      ln -s ${LINK_DIR}/${TO}.checksum \
            ${VERSION_DIR}/${FROM}/firmware.bin.checksum
    }

    ### Firmwares
    install -d ${FIRMWARE_DIR}

    ### Gardena WC 1-DEVICE
    install -d ${FIRMWARE_DIR}/gardena-wc
    VERSION=${@bb.data.getVar('NEWEST_WC_VERSION_BSA',d,1).rsplit('/',2)[1]}
    install -d ${FIRMWARE_DIR}/gardena-wc/${VERSION}
    cp ${WORKDIR}/firmware/gardena-wc/${VERSION}/* ${FIRMWARE_DIR}/gardena-wc/${VERSION}

    ### Gardena RH 2-DEVICE
    install -d ${FIRMWARE_DIR}/gardena-rh
    VERSION=${@bb.data.getVar('NEWEST_SENSOR_VERSION_BSA',d,1).rsplit('/',2)[1]}
    install -d ${FIRMWARE_DIR}/gardena-rh/${VERSION}
    cp ${WORKDIR}/firmware/gardena-rh/${VERSION}/* ${FIRMWARE_DIR}/gardena-rh/${VERSION}

    ### Gardena RH 2-DEVICE Special version
    install -d ${FIRMWARE_DIR}/gardena-rh
    VERSION=${@bb.data.getVar('SENSOR_VERSION_1_2_1_BSA',d,1).rsplit('/',2)[1]}
    install -d ${FIRMWARE_DIR}/gardena-rh/${VERSION}
    cp ${WORKDIR}/firmware/gardena-rh/${VERSION}/* ${FIRMWARE_DIR}/gardena-rh/${VERSION}

    ### Gardena Mower 3-DEVICE
    install -d ${FIRMWARE_DIR}/gardena-mower
    VERSION=${@bb.data.getVar('NEWEST_MOWER_VERSION_BSA',d,1).rsplit('/',2)[1]}
    install -d ${FIRMWARE_DIR}/gardena-mower/${VERSION}
    cp ${WORKDIR}/firmware/gardena-mower/${VERSION}/* ${FIRMWARE_DIR}/gardena-mower/${VERSION}

    ### Gardena EPP 4-DEVICE
    install -d ${FIRMWARE_DIR}/gardena-epp
    VERSION=${@bb.data.getVar('NEWEST_EPP_VERSION_BSA',d,1).rsplit('/',2)[1]}
    install -d ${FIRMWARE_DIR}/gardena-epp/${VERSION}
    cp ${WORKDIR}/firmware/gardena-epp/${VERSION}/* ${FIRMWARE_DIR}/gardena-epp/${VERSION}

    ### Gardena Smart Battery 5-DEVICE
    install -d ${FIRMWARE_DIR}/gardena-battery
    VERSION=${@bb.data.getVar('NEWEST_BATTERY_VERSION_BSA',d,1).rsplit('/',2)[1]}
    install -d ${FIRMWARE_DIR}/gardena-battery/${VERSION}
    cp ${WORKDIR}/firmware/gardena-battery/${VERSION}/* ${FIRMWARE_DIR}/gardena-battery/${VERSION}

    ### Gardena IC24 6-DEVICE
    install -d ${FIRMWARE_DIR}/gardena-ic24
    VERSION=${@bb.data.getVar('NEWEST_IC24_VERSION_BSA',d,1).rsplit('/',2)[1]}
    install -d ${FIRMWARE_DIR}/gardena-ic24/${VERSION}
    cp ${WORKDIR}/firmware/gardena-ic24/${VERSION}/* ${FIRMWARE_DIR}/gardena-ic24/${VERSION}

    ### Gardena Smart Power 7-DEVICE
    install -d ${FIRMWARE_DIR}/gardena-power
    VERSION=${@bb.data.getVar('NEWEST_POWER_VERSION_BSA',d,1).rsplit('/',2)[1]}
    install -d ${FIRMWARE_DIR}/gardena-power/${VERSION}
    cp ${WORKDIR}/firmware/gardena-power/${VERSION}/* ${FIRMWARE_DIR}/gardena-power/${VERSION}


    ### VERSIONS

    ##########################################################################################################
    # Watering computer 1-DEVICE
    ##########################################################################################################

    ### Gardena-1-DEVICE-0.3.5-2.5.0-1.2.1-4674-ICD1.16_1.0.1.128
    install_fw "Gardena-1-DEVICE-0.3.5-2.5.0-1.2.1-4674-ICD1.16_1.0.1.128" ${NEWEST_WC_VERSION_BSA}

    ### Gardena-1-DEVICE-0.3.5-2.5.0-1.2.1-4674-ICD1.16_1.0.1.129
    install_fw "Gardena-1-DEVICE-0.3.5-2.5.0-1.2.1-4674-ICD1.16_1.0.1.129" ${NEWEST_WC_VERSION_BSA}

    ### Gardena-1-DEVICE-0.3.5-2.5.2-1.2.1-4706-ICD1.16_1.0.1.130
    install_fw "Gardena-1-DEVICE-0.3.5-2.5.2-1.2.1-4706-ICD1.16_1.0.1.130" ${NEWEST_WC_VERSION_BSA}

    ### Gardena-1-DEVICE-0.3.5-2.5.2-1.2.1-sg-4866-ICD1.17_1.0.1.154
    install_fw "Gardena-1-DEVICE-0.3.5-2.5.2-1.2.1-sg-4866-ICD1.17_1.0.1.154" ${NEWEST_WC_VERSION_BSA}

    ### Gardena-1-DEVICE-0.3.5-2.5.2-1.2.1-sg-4917-ICD1.17_1.0.1.155
    install_fw "Gardena-1-DEVICE-0.3.5-2.5.2-1.2.1-sg-4917-ICD1.17_1.0.1.155" ${NEWEST_WC_VERSION_BSA}

    ### Gardena-1-DEVICE-035-2.5.2-1.2.1-5024-ICD1.17_1.0.3
    install_fw "Gardena-1-DEVICE-035-2.5.2-1.2.1-5024-ICD1.17_1.0.3" ${NEWEST_WC_VERSION_BSA}

    ### Gardena-1-DEVICE-0.3.5-2.5.2-1.2.1-5095-ICD1.17_1.0.4
    install_fw "Gardena-1-DEVICE-0.3.5-2.5.2-1.2.1-5095-ICD1.17_1.0.4" ${NEWEST_WC_VERSION_BSA}

    ### Gardena-1-DEVICE-0.3.5-2.5.2-1.2.1-5119-ICD1.17_1.0.6
    install_fw "Gardena-1-DEVICE-0.3.5-2.5.2-1.2.1-5119-ICD1.17_1.0.6" ${NEWEST_WC_VERSION_BSA}

    ### Gardena-1-DEVICE-0.3.5-2.5.2-1.2.1-5128-ICD1.17_1.0.8
    install_fw "Gardena-1-DEVICE-0.3.5-2.5.2-1.2.1-5128-ICD1.17_1.0.8" ${NEWEST_WC_VERSION_BSA}

    ### Gardena-1-DEVICE-0.3.5-2.5.2-1.2.1-5136-ICD1.17_1.0.9
    install_fw "Gardena-1-DEVICE-0.3.5-2.5.2-1.2.1-5136-ICD1.17_1.0.9" ${NEWEST_WC_VERSION_BSA}

    ### Gardena-1-DEVICE-0.3.5-2.5.2-1.2.1-5136-ICD1.17_1.0.10
    install_fw "Gardena-1-DEVICE-0.3.5-2.5.2-1.2.1-5136-ICD1.17_1.0.10" ${NEWEST_WC_VERSION_BSA}

    ### Gardena-1-DEVICE-0.3.5-2.5.2-1.2.1-ICD1.17_1.0.11
    install_fw "Gardena-1-DEVICE-0.3.5-2.5.2-1.2.1-ICD1.17_1.0.11" ${NEWEST_WC_VERSION_BSA}

    ### Gardena-1-DEVICE-0.3.5-2.5.2-1.2.1-ICD1.17_1.0.12
    install_fw "Gardena-1-DEVICE-0.3.5-2.5.2-1.2.1-ICD1.17_1.0.12" ${NEWEST_WC_VERSION_BSA}

    ### Gardena-1-DEVICE-0.3.5-2.5.2-1.2.1-ICD1.17_1.0.13
    install_fw "Gardena-1-DEVICE-0.3.5-2.5.2-1.2.1-ICD1.17_1.0.13" ${NEWEST_WC_VERSION_BSA}

    ### Gardena-1-DEVICE-0.3.5-2.5.2-1.2.1-4593-MODIFIED-ICD1.17_1.0.14
    install_fw "Gardena-1-DEVICE-0.3.5-2.5.2-1.2.1-4593-MODIFIED-ICD1.17_1.0.14" ${NEWEST_WC_VERSION_BSA}

    ### Gardena-1-DEVICE-0.3.5-2.5.2-1.2.1-4593-MODIFIED-ICD1.17_1.0.15
    install_fw "Gardena-1-DEVICE-0.3.5-2.5.2-1.2.1-4593-MODIFIED-ICD1.17_1.0.15" ${NEWEST_WC_VERSION_BSA}

    ### Gardena-1-DEVICE-0.3.5-2.5.2-1.2.3-ICD1.17_1.0.15
    install_fw "Gardena-1-DEVICE-0.3.5-2.5.2-1.2.3-ICD1.17_1.0.15" ${NEWEST_WC_VERSION_BSA}

    ### Gardena-1-DEVICE-0.3.5-2.5.2-1.2.1-4593-MODIFIED-ICD1.17_1.0.16
    install_fw "Gardena-1-DEVICE-0.3.5-2.5.2-1.2.1-4593-MODIFIED-ICD1.17_1.0.16" ${NEWEST_WC_VERSION_BSA}

    ### Gardena-1-DEVICE-0.3.5-2.5.2-1.2.3-ICD1.17_1.0.16
    install_fw "Gardena-1-DEVICE-0.3.5-2.5.2-1.2.3-ICD1.17_1.0.16" ${NEWEST_WC_VERSION_BSA}

    ### Gardena-1-DEVICE-0.3.5-2.5.2-1.2.3-ICD1.17_1.0.17
    install_fw "Gardena-1-DEVICE-0.3.5-2.5.2-1.2.4-ICD1.17_1.0.17" ${NEWEST_WC_VERSION_BSA}

    ### Gardena-1-DEVICE-0.3.5-2.5.2-1.2.5-ICD1.17_1.0.20
    install_fw "Gardena-1-DEVICE-0.3.5-2.5.2-1.2.5-ICD1.17_1.0.20" ${NEWEST_WC_VERSION_A}

    ### Gardena-1-DEVICE-0.3.5-2.5.2-1.2.5-1.1.0
    install_fw "Gardena-1-DEVICE-0.3.5-2.5.2-1.2.5-1.1.0" ${NEWEST_WC_VERSION_A}


    ##########################################################################################################
    # Sensor 2-DEVICE
    ##########################################################################################################

    ### Gardena-2-DEVICE-1.0.3-2.5.0-1.2.1-4674-ICD1.16_1.0.1.291
    install_fw "Gardena-2-DEVICE-1.0.3-2.5.0-1.2.1-4674-ICD1.16_1.0.1.291" ${NEWEST_SENSOR_VERSION_BSA}

    ### Gardena-2-DEVICE-1.0.3-2.5.0-1.2.1-4674-ICD1.16_1.0.1.294
    install_fw "Gardena-2-DEVICE-1.0.3-2.5.0-1.2.1-4674-ICD1.16_1.0.1.294" ${NEWEST_SENSOR_VERSION_BSA}

    ### Gardena-2-DEVICE-1.0.3-2.5.2-1.2.1-4706-ICD1.16_1.0.1.294
    install_fw "Gardena-2-DEVICE-1.0.3-2.5.2-1.2.1-4706-ICD1.16_1.0.1.294" ${NEWEST_SENSOR_VERSION_BSA}

    ### Gardena-2-DEVICE-1.0.3-2.5.2-1.2.1-sg-4866-ICD1.17_1.0.1.322
    install_fw "Gardena-2-DEVICE-1.0.3-2.5.2-1.2.1-sg-4866-ICD1.17_1.0.1.322" ${NEWEST_SENSOR_VERSION_BSA}

    ### Gardena-2-DEVICE-1.0.3-2.5.2-1.2.1-sg-4917-ICD1.17_1.0.1.323
    install_fw "Gardena-2-DEVICE-1.0.3-2.5.2-1.2.1-sg-4917-ICD1.17_1.0.1.323" ${NEWEST_SENSOR_VERSION_BSA}

    ### Gardena-2-DEVICE-103-2.5.2-1.2.1-5024-ICD1.17_1.0.3
    install_fw "Gardena-2-DEVICE-103-2.5.2-1.2.1-5024-ICD1.17_1.0.3" ${NEWEST_SENSOR_VERSION_BSA}

    ### Gardena-2-DEVICE-1.0.3-2.5.2-1.2.1-5095-ICD1.17_1.0.4
    install_fw "Gardena-2-DEVICE-1.0.3-2.5.2-1.2.1-5095-ICD1.17_1.0.4" ${NEWEST_SENSOR_VERSION_BSA}

    ### Gardena-2-DEVICE-1.0.3-2.5.2-1.2.1-5119-ICD1.17_1.0.6
    install_fw "Gardena-2-DEVICE-1.0.3-2.5.2-1.2.1-5119-ICD1.17_1.0.6" ${NEWEST_SENSOR_VERSION_BSA}

    ### Gardena-2-DEVICE-1.0.3-2.5.2-1.2.1-5119-ICD1.17_1.0.7
    install_fw "Gardena-2-DEVICE-1.0.3-2.5.2-1.2.1-5119-ICD1.17_1.0.7" ${NEWEST_SENSOR_VERSION_BSA}

    ### Gardena-2-DEVICE-1.0.3-2.5.2-1.2.1-5128-ICD1.17_1.0.8
    install_fw "Gardena-2-DEVICE-1.0.3-2.5.2-1.2.1-5128-ICD1.17_1.0.8" ${NEWEST_SENSOR_VERSION_BSA}

    ### Gardena-2-DEVICE-1.0.3-2.5.2-1.2.1-5136-ICD1.17_1.0.9
    install_fw "Gardena-2-DEVICE-1.0.3-2.5.2-1.2.1-5136-ICD1.17_1.0.9" ${NEWEST_SENSOR_VERSION_BSA}

    ### Gardena-2-DEVICE-1.0.3-2.5.2-1.2.1-5136-ICD1.17_1.0.10
    install_fw "Gardena-2-DEVICE-1.0.3-2.5.2-1.2.1-5136-ICD1.17_1.0.10" ${NEWEST_SENSOR_VERSION_BSA}

    ### Gardena-2-DEVICE-1.0.3-2.5.2-1.2.1-ICD1.17_1.0.11
    install_fw "Gardena-2-DEVICE-1.0.3-2.5.2-1.2.1-ICD1.17_1.0.11" ${NEWEST_SENSOR_VERSION_BSA}

    ### Gardena-2-DEVICE-1.0.3-2.5.2-1.2.1-ICD1.17_1.0.12
    install_fw "Gardena-2-DEVICE-1.0.3-2.5.2-1.2.1-ICD1.17_1.0.12" ${NEWEST_SENSOR_VERSION_BSA}

    ### Gardena-2-DEVICE-1.0.3-2.5.2-1.2.1-ICD1.17_1.0.13
    install_fw "Gardena-2-DEVICE-1.0.3-2.5.2-1.2.1-ICD1.17_1.0.13" ${NEWEST_SENSOR_VERSION_BSA}

    ### Gardena-2-DEVICE-1.0.3-2.5.2-1.2.1-4593-MODIFIED-ICD1.17_1.0.14
    install_fw "Gardena-2-DEVICE-1.0.3-2.5.2-1.2.1-4593-MODIFIED-ICD1.17_1.0.14" ${NEWEST_SENSOR_VERSION_BSA}

    ### Gardena-2-DEVICE-1.0.3-2.5.2-1.2.1-4593-MODIFIED-ICD1.17_1.0.15
    install_fw "Gardena-2-DEVICE-1.0.3-2.5.2-1.2.1-4593-MODIFIED-ICD1.17_1.0.15" ${NEWEST_SENSOR_VERSION_BSA}

    ### Gardena-2-DEVICE-1.0.3-2.5.2-1.2.1-4593-MODIFIED-ICD1.17_1.0.16
    install_fw "Gardena-2-DEVICE-1.0.3-2.5.2-1.2.1-4593-MODIFIED-ICD1.17_1.0.16" ${NEWEST_SENSOR_VERSION_BSA}

    ### Gardena-2-DEVICE-1.0.3-2.5.2-1.2.4-ICD1.17_1.0.17
    install_fw "Gardena-2-DEVICE-1.0.3-2.5.2-1.2.4-ICD1.17_1.0.17" ${NEWEST_SENSOR_VERSION_BSA}

    ### Gardena-2-DEVICE-1.0.3-2.5.2-1.2.5-ICD1.17_1.0.18
    install_fw "Gardena-2-DEVICE-1.0.3-2.5.2-1.2.5-ICD1.17_1.0.18" ${SENSOR_VERSION_1_2_1_A}

    ### Gardena-2-DEVICE-1.0.3-2.5.2-1.2.6-1.1.0
    install_fw "Gardena-2-DEVICE-1.0.3-2.5.2-1.2.6-1.1.0" ${NEWEST_SENSOR_VERSION_A}

    ### Gardena-2-DEVICE-1.0.3-2.5.2-1.2.6-1.1.1
    install_fw "Gardena-2-DEVICE-1.0.3-2.5.2-1.2.6-1.1.1" ${NEWEST_SENSOR_VERSION_A}


    ##########################################################################################################
    # Mower 3-DEVICE
    ##########################################################################################################

    ### Gardena-3-DEVICE-test-2.4.2-1.2.0-4247-ICD1.16_0.0.0
    install_fw "Gardena-3-DEVICE-test-2.4.2-1.2.0-4247-ICD1.16_0.0.0" ${NEWEST_MOWER_VERSION_BSA}

    ### Gardena-3-DEVICE-3-2.4.7-1.2.0-4380-MODIFIED-ICD1.16_1.2.0
    install_fw "Gardena-3-DEVICE-3-2.4.7-1.2.0-4380-MODIFIED-ICD1.16_1.2.0" ${NEWEST_MOWER_VERSION_BSA}

    ### Gardena-3-DEVICE-3-2.5.2-1.2.0-4380-MODIFIED-ICD1.16_1.2.0
    install_fw "Gardena-3-DEVICE-3-2.5.2-1.2.0-4380-MODIFIED-ICD1.16_1.2.0" ${NEWEST_MOWER_VERSION_BSA}

    ### Gardena-3-DEVICE-3.0.0-2.5.2-1.2.1-ICD1.17_1.4.0
    install_fw "Gardena-3-DEVICE-3.0.0-2.5.2-1.2.1-ICD1.17_1.4.0" ${NEWEST_MOWER_VERSION_BSA}

    ### Gardena-3-DEVICE-3.0.0-2.5.2-1.2.1-ICD1.17_1.4.1
    install_fw "Gardena-3-DEVICE-3.0.0-2.5.2-1.2.1-ICD1.17_1.4.1" ${NEWEST_MOWER_VERSION_BSA}

    ### Gardena-3-DEVICE-3.0.0-2.5.2-1.2.3-ICD1.17_1.4.2
    install_fw "Gardena-3-DEVICE-3.0.0-2.5.2-1.2.3-ICD1.17_1.4.2" ${NEWEST_MOWER_VERSION_BSA}

    ### Gardena-3-DEVICE-3.0.0-2.5.2-1.2.5-ICD1.17_1.4.3
    install_fw "Gardena-3-DEVICE-3.0.0-2.5.2-1.2.5-ICD1.17_1.4.3" ${NEWEST_MOWER_VERSION_BSA}

    ### Gardena-3-DEVICE-3.0.0-2.5.2-1.2.5-ICD1.17_1.4.4
    install_fw "Gardena-3-DEVICE-3.0.0-2.5.2-1.2.5-ICD1.17_1.4.4" ${NEWEST_MOWER_VERSION_BSA}

    ### Gardena-3-DEVICE-3.0.0-2.5.2-1.2.5-ICD1.17_1.04.05
    install_fw "Gardena-3-DEVICE-3.0.0-2.5.2-1.2.5-ICD1.17_1.04.05" ${NEWEST_MOWER_VERSION_BSA}

    ### Gardena-3-DEVICE-3.0.0-2.5.2-1.2.5-ICD1.17_1.4.6
    install_fw "Gardena-3-DEVICE-3.0.0-2.5.2-1.2.5-ICD1.17_1.4.6" ${NEWEST_MOWER_VERSION_BSA}

    ### Gardena-3-DEVICE-3.0.0-2.5.2-1.2.6-TEST-ICD1.17_1.4.7
    install_fw "Gardena-3-DEVICE-3.0.0-2.5.2-1.2.6-TEST-ICD1.17_1.4.7" ${NEWEST_MOWER_VERSION_BSA}

    ### Gardena-3-DEVICE-3.0.0-2.5.2-1.2.6-rc2-ICD1.17_1.4.8
    install_fw "Gardena-3-DEVICE-3.0.0-2.5.2-1.2.6-rc2-ICD1.17_1.4.8" ${NEWEST_MOWER_VERSION_BSA}

    ### Gardena-3-DEVICE-3.0.0-2.5.2-1.2.6-rc2-ICD1.17_1.4.9
    install_fw "Gardena-3-DEVICE-3.0.0-2.5.2-1.2.6-rc2-ICD1.17_1.4.9" ${NEWEST_MOWER_VERSION_BSA}

    ### Gardena-3-DEVICE-3.0.0-2.5.2-1.2.6-rc2-ICD1.17_1.5.0
    install_fw "Gardena-3-DEVICE-3.0.0-2.5.2-1.2.6-rc2-ICD1.17_1.5.0" ${NEWEST_MOWER_VERSION_BSA}

    ### Gardena-3-DEVICE-3.0.0-2.5.2-1.2.6-1.5.1
    install_fw "Gardena-3-DEVICE-3.0.0-2.5.2-1.2.6-1.5.1" ${NEWEST_MOWER_VERSION_A}


    ##########################################################################################################
    # EPP 4-DEVICE
    ##########################################################################################################

    ### Gardena-4-DEVICE-0.0.1-2.5.2-1.2.1-sg-4917-0.0.1-44
    install_fw "Gardena-4-DEVICE-0.0.1-2.5.2-1.2.1-sg-4917-0.0.1-44" ${NEWEST_EPP_VERSION_BSA}

    ### Gardena-4-DEVICE-0.0.6-2.5.2-1.2.1-4964-0.0.2
    install_fw "Gardena-4-DEVICE-0.0.6-2.5.2-1.2.1-4964-0.0.2" ${NEWEST_EPP_VERSION_BSA}

    ### Gardena-4-DEVICE-0.0.6-2.5.2-1.2.1-4964-0.1.0
    install_fw "Gardena-4-DEVICE-0.0.6-2.5.2-1.2.1-4964-0.1.0" ${NEWEST_EPP_VERSION_BSA}

    ### Gardena-4-DEVICE-0.0.6-2.5.2-1.2.1-5119-0.1.1
    install_fw "Gardena-4-DEVICE-0.0.6-2.5.2-1.2.1-5119-0.1.1" ${NEWEST_EPP_VERSION_BSA}

    ### Gardena-4-DEVICE-0.0.6-2.5.2-1.2.1-5136-ICD1.17_0.1.5
    install_fw "Gardena-4-DEVICE-0.0.6-2.5.2-1.2.1-5136-ICD1.17_0.1.5" ${NEWEST_EPP_VERSION_BSA}

    ### Gardena-4-DEVICE-0.0.6-2.5.2-1.2.1-5136-ICD1.17_0.2.0
    install_fw "Gardena-4-DEVICE-0.0.6-2.5.2-1.2.1-5136-ICD1.17_0.2.0" ${NEWEST_EPP_VERSION_BSA}

    ### Gardena-4-DEVICE-0.0.6-2.5.2-1.2.1-5136-ICD1.17_0.2.1
    install_fw "Gardena-4-DEVICE-0.0.6-2.5.2-1.2.1-5136-ICD1.17_0.2.1" ${NEWEST_EPP_VERSION_BSA}

    ### Gardena-4-DEVICE-0.0.6-2.5.2-1.2.1-5136-ICD1.17_0.2.2
    install_fw "Gardena-4-DEVICE-0.0.6-2.5.2-1.2.1-5136-ICD1.17_0.2.2" ${NEWEST_EPP_VERSION_BSA}

    ### Gardena-4-DEVICE-0.0.6-2.5.2-1.2.1-sg-4917-ICD1.17_0.2.3
    install_fw "Gardena-4-DEVICE-0.0.6-2.5.2-1.2.1-sg-4917-ICD1.17_0.2.3" ${NEWEST_EPP_VERSION_BSA}

    ### Gardena-4-DEVICE-0.0.6-2.5.2-1.2.1-5347-MODIFIED-ICD1.17_0.2.4
    install_fw "Gardena-4-DEVICE-0.0.6-2.5.2-1.2.1-5347-MODIFIED-ICD1.17_0.2.4" ${NEWEST_EPP_VERSION_BSA}

    ### Gardena-4-DEVICE-0.0.6-2.5.2-1.2.1-ICD1.17_0.2.5
    install_fw "Gardena-4-DEVICE-0.0.6-2.5.2-1.2.1-ICD1.17_0.2.5" ${NEWEST_EPP_VERSION_BSA}

    ### Gardena-4-DEVICE-0.0.6-2.5.2-1.2.1-ICD1.17_0.2.6
    install_fw "Gardena-4-DEVICE-0.0.6-2.5.2-1.2.1-ICD1.17_0.2.6" ${NEWEST_EPP_VERSION_BSA}

    ### Gardena-4-DEVICE-0.0.6-2.5.2-1.2.1-ICD1.17_0.2.7
    install_fw "Gardena-4-DEVICE-0.0.6-2.5.2-1.2.1-ICD1.17_0.2.7" ${NEWEST_EPP_VERSION_BSA}

    ### Gardena-4-DEVICE-0.0.6-2.5.2-1.2.1-ICD1.17_0.2.8
    install_fw "Gardena-4-DEVICE-0.0.6-2.5.2-1.2.1-ICD1.17_0.2.8" ${NEWEST_EPP_VERSION_BSA}

    ### Gardena-4-DEVICE-0.0.6-2.5.2-1.2.1-ICD1.17_1.0.0
    install_fw "Gardena-4-DEVICE-0.0.6-2.5.2-1.2.1-ICD1.17_1.0.0" ${NEWEST_EPP_VERSION_BSA}

    ### Gardena-4-DEVICE-0.0.6-2.5.2-1.2.1-4593-MODIFIED-ICD1.17_1.0.1
    install_fw "Gardena-4-DEVICE-0.0.6-2.5.2-1.2.1-4593-MODIFIED-ICD1.17_1.0.1" ${NEWEST_EPP_VERSION_BSA}

    ### Gardena-4-DEVICE-0.0.6-2.5.2-1.2.1-4593-MODIFIED-ICD1.17_1.0.2
    install_fw "Gardena-4-DEVICE-0.0.6-2.5.2-1.2.1-4593-MODIFIED-ICD1.17_1.0.2" ${NEWEST_EPP_VERSION_BSA}

    ### Gardena-4-DEVICE-0.0.6-2.5.2-1.2.1-4593-MODIFIED-ICD1.17_1.0.3
    install_fw "Gardena-4-DEVICE-0.0.6-2.5.2-1.2.1-4593-MODIFIED-ICD1.17_1.0.3" ${NEWEST_EPP_VERSION_BSA}

    ### Gardena-4-DEVICE-0.0.6-2.5.2-1.2.4-ICD1.17_1.0.5
    install_fw "Gardena-4-DEVICE-0.0.6-2.5.2-1.2.4-ICD1.17_1.0.4" ${NEWEST_EPP_VERSION_BSA}


    ##########################################################################################################
    # Smart Battery 5-DEVICE
    ##########################################################################################################

    ### Gardena-5-DEVICE-0.0.1-2.5.2-1.2.6-ICD1.17_1.1.0
    install_fw "Gardena-5-DEVICE-0.0.1-2.5.2-1.2.6-ICD1.17_1.1.0" ${NEWEST_BATTERY_VERSION_A}

    ### Gardena-5-DEVICE-0.0.1-2.5.2-1.2.6-1.1.0
    install_fw "Gardena-5-DEVICE-0.0.1-2.5.2-1.2.6-1.1.0" ${NEWEST_BATTERY_VERSION_A}

    ### Gardena-5-DEVICE-0.0.1-2.5.2-1.2.6-1.2.0
    install_fw "Gardena-5-DEVICE-0.0.1-2.5.2-1.2.6-1.2.0" ${NEWEST_BATTERY_VERSION_A}

    ### Gardena-5-DEVICE-0.0.1-2.5.2-1.2.6-1.2.1
    install_fw "Gardena-5-DEVICE-0.0.1-2.5.2-1.2.6-1.2.1" ${NEWEST_BATTERY_VERSION_A}

    ### Gardena-5-DEVICE-0.0.1-2.5.2-1.2.6-1.2.2
    install_fw "Gardena-5-DEVICE-0.0.1-2.5.2-1.2.6-1.2.2" ${NEWEST_BATTERY_VERSION_A}

    ### Gardena-5-DEVICE-0.0.1-2.5.2-1.2.6-1.2.3
    install_fw "Gardena-5-DEVICE-0.0.1-2.5.2-1.2.6-1.2.3" ${NEWEST_BATTERY_VERSION_A}


    ##########################################################################################################
    # IC24 6-DEVICE
    ##########################################################################################################

    ### Gardena-6-DEVICE-0.0.0-2.5.2-1.2.5-ICD1.17_0.1.0
    install_fw "Gardena-6-DEVICE-0.0.0-2.5.2-1.2.5-ICD1.17_0.1.0" ${NEWEST_IC24_VERSION_BSA}

    ### Gardena-6-DEVICE-0.0.0-2.5.2-1.2.5-ICD1.17_0.2.0
    install_fw "Gardena-6-DEVICE-0.0.0-2.5.2-1.2.5-ICD1.17_0.2.0" ${NEWEST_IC24_VERSION_BSA}

    ### Gardena-6-DEVICE-0.0.0-2.5.2-1.2.5-ICD1.17_0.3.0
    install_fw "Gardena-6-DEVICE-0.0.0-2.5.2-1.2.5-ICD1.17_0.3.0" ${NEWEST_IC24_VERSION_BSA}

    ### Gardena-6-DEVICE-0.0.0-2.5.2-1.2.5-ICD1.17_0.4.0
    install_fw "Gardena-6-DEVICE-0.0.0-2.5.2-1.2.5-ICD1.17_0.4.0" ${NEWEST_IC24_VERSION_BSA}

    ### Gardena-6-DEVICE-0.0.0-2.5.2-1.2.5-ICD1.17_0.5.0
    install_fw "Gardena-6-DEVICE-0.0.0-2.5.2-1.2.5-ICD1.17_0.5.0" ${NEWEST_IC24_VERSION_BSA}

    ### Gardena-6-DEVICE-0.0.0-2.5.2-1.2.6-TEST-ICD1.17_0.1.0
    install_fw "Gardena-6-DEVICE-0.0.0-2.5.2-1.2.6-TEST-ICD1.17_0.1.0" ${NEWEST_IC24_VERSION_BSA}

    ### Gardena-6-DEVICE-0.0.0-2.5.2-1.2.6-TEST-ICD1.17_0.2.0
    install_fw "Gardena-6-DEVICE-0.0.0-2.5.2-1.2.6-TEST-ICD1.17_0.2.0" ${NEWEST_IC24_VERSION_BSA}

    ### Gardena-6-DEVICE-0.0.0-2.5.2-1.2.6-TEST-ICD1.17_0.3.0
    install_fw "Gardena-6-DEVICE-0.0.0-2.5.2-1.2.6-TEST-ICD1.17_0.3.0" ${NEWEST_IC24_VERSION_BSA}

    ### Gardena-6-DEVICE-0.0.0-2.5.2-1.2.6-TEST-ICD1.17_0.4.0
    install_fw "Gardena-6-DEVICE-0.0.0-2.5.2-1.2.6-TEST-ICD1.17_0.4.0" ${NEWEST_IC24_VERSION_BSA}

    ### Gardena-6-DEVICE-0.0.0-2.5.2-1.2.6-TEST-ICD1.17_0.5.0
    install_fw "Gardena-6-DEVICE-0.0.0-2.5.2-1.2.6-TEST-ICD1.17_0.5.0" ${NEWEST_IC24_VERSION_BSA}

    ### Gardena-6-DEVICE-0.0.0-2.5.2-1.2.6-TEST-ICD1.17_0.5.1
    install_fw "Gardena-6-DEVICE-0.0.0-2.5.2-1.2.6-TEST-ICD1.17_0.5.1" ${NEWEST_IC24_VERSION_BSA}

    ### Gardena-6-DEVICE-0.0.0-2.5.2-1.2.6-rc2-ICD1.17_0.6.1
    install_fw "Gardena-6-DEVICE-0.0.0-2.5.2-1.2.6-rc2-ICD1.17_0.6.1" ${NEWEST_IC24_VERSION_BSA}

    ### Gardena-6-DEVICE-0.0.0-2.5.2-1.2.6-ICD1.17_0.7.0
    install_fw "Gardena-6-DEVICE-0.0.0-2.5.2-1.2.6-ICD1.17_0.7.0" ${NEWEST_IC24_VERSION_A}

    ### Gardena-6-DEVICE-0.0.0-2.5.2-1.2.6-ICD1.17_0.7.1
    install_fw "Gardena-6-DEVICE-0.0.0-2.5.2-1.2.6-ICD1.17_0.7.1" ${NEWEST_IC24_VERSION_A}

    ### Gardena-6-DEVICE-0.0.0-2.5.2-1.2.6-ICD1.17_0.8.0
    install_fw "Gardena-6-DEVICE-0.0.0-2.5.2-1.2.6-ICD1.17_0.8.0" ${NEWEST_IC24_VERSION_A}

    ### Gardena-6-DEVICE-0.0.0-2.5.2-1.2.6-0.8.0
    install_fw "Gardena-6-DEVICE-0.0.0-2.5.2-1.2.6-0.8.0" ${NEWEST_IC24_VERSION_A}

    ### Gardena-6-DEVICE-0.0.0-2.5.2-1.2.6-1.0.0
    install_fw "Gardena-6-DEVICE-0.0.0-2.5.2-1.2.6-1.0.0" ${NEWEST_IC24_VERSION_A}

    ### Gardena-6-DEVICE-0.0.0-2.5.2-1.2.6-1.0.1
    install_fw "Gardena-6-DEVICE-0.0.0-2.5.2-1.2.6-1.0.1" ${NEWEST_IC24_VERSION_A}

    ##########################################################################################################
    # Smart Power 7-DEVICE
    ##########################################################################################################

    ### Gardena-7-DEVICE-0.0.1-2.5.2-1.2.5-ICD1.17_0.1.0
    install_fw "Gardena-7-DEVICE-0.0.1-2.5.2-1.2.5-ICD1.17_0.1.0" ${NEWEST_POWER_VERSION_BSA}

    ### Gardena-7-DEVICE-0.0.1-2.5.2-1.2.5-ICD1.17_0.2.0
    install_fw "Gardena-7-DEVICE-0.0.1-2.5.2-1.2.5-ICD1.17_0.2.0" ${NEWEST_POWER_VERSION_BSA}

    ### Gardena-7-DEVICE-0.0.1-2.5.2-1.2.6-TEST-ICD1.17_0.1.0
    install_fw "Gardena-7-DEVICE-0.0.1-2.5.2-1.2.6-TEST-ICD1.17_0.1.0" ${NEWEST_POWER_VERSION_BSA}

    ### Gardena-7-DEVICE-0.0.1-2.5.2-1.2.6-TEST-ICD1.17_0.2.0
    install_fw "Gardena-7-DEVICE-0.0.1-2.5.2-1.2.6-TEST-ICD1.17_0.2.0" ${NEWEST_POWER_VERSION_BSA}

    ### Gardena-7-DEVICE-0.0.1-2.5.2-1.2.6-TEST-ICD1.17_0.3.0
    install_fw "Gardena-7-DEVICE-0.0.1-2.5.2-1.2.6-TEST-ICD1.17_0.3.0" ${NEWEST_POWER_VERSION_BSA}

    ### Gardena-7-DEVICE-0.0.1-2.5.2-1.2.6-rc3-ICD1.17_0.3.1
    install_fw "Gardena-7-DEVICE-0.0.1-2.5.2-1.2.6-rc3-ICD1.17_0.3.1" ${NEWEST_POWER_VERSION_BSA}

    ### Gardena-7-DEVICE-0.0.1-2.5.2-1.2.6-ICD1.17_1.0.0
    install_fw "Gardena-7-DEVICE-0.0.1-2.5.2-1.2.6-ICD1.17_1.0.0" ${NEWEST_POWER_VERSION_A}

    ### Gardena-7-DEVICE-0.0.1-2.5.2-1.2.6-ICD1.17_1.0.1
    install_fw "Gardena-7-DEVICE-0.0.1-2.5.2-1.2.6-ICD1.17_1.0.1" ${NEWEST_POWER_VERSION_A}
}

INHIBIT_PACKAGE_DEBUG_SPLIT = "1"
INHIBIT_PACKAGE_STRIP = "1"
PACKAGES = "${PN}"
