DESCRIPTION = "Firmware images and update rules for the GARDENA smart system devices"
LICENSE = "CLOSED"

PV = "2022-07-25"
PR = "r0"

inherit allarch

FILES_${PN} += "                                        \
    ${libdir}/seluxit/otau                              \
    ${datadir}/gardena/firmware/otau                    \
"

SRC_URI = " \
  file://firmware/ \
  file://upgrade_otau.sh \
  file://fota-loop.sh \
"

S = "${WORKDIR}"

python do_install () {
    bb.build.exec_func('do_install_base', d)
    bb.build.exec_func('do_install_populate_updates', d)
}

do_install_base() {
    install -d ${D}${datadir}/gardena/firmware/otau/version
    install -d ${D}${datadir}/gardena/firmware/otau/version_loop
    cp -r firmware upgrade_otau.sh ${D}${datadir}/gardena/firmware/otau

    install -d ${D}${bindir}
    install -m 0755 fota-loop.sh ${D}${bindir}/fota-loop

    # Compatiblity: Make files available under path hard-coded in Shadoway
    # TODO: Remove symlink once SG-12422 is implemented
    install -d ${D}${libdir}/seluxit
    ln -s ${datadir}/gardena/firmware/otau ${D}${libdir}/seluxit/otau
}

python do_install_populate_updates() {
    populate_updates(d)
}

do_package_qa () {
    dead_symlinks="$(find ${D}${datadir} -xtype l)"
    if [ -n "${dead_symlinks}" ]; then
        bbfatal "Broken symlink(s) found:\n${dead_symlinks}"
    fi
}

def populate_updates(d):
    class Version:
        """
        Representing a firmware version for which we want to specify an update rule.

        Please note: Since we have, so far, the hardware version always hard-coded into the build, it is treated as part
        of the firmware version.
        """
        def __init__(self, device, hw, bl, stack, app):
            self.device = device
            self.hw = hw
            self.bl = bl
            self.stack = stack
            self.app = app

        def with_new_bootloader(self, bl):
            return Version(self.device, self.hw, bl, self.stack, self.app)

        def software(self, delimiter = '_'):
            return delimiter.join([self.bl, self.stack, self.app])

        def _tuple(self):
            return self.device, self.hw, self.bl, self.stack, self.app

        def __eq__(self, other):
            return self._tuple() == other._tuple()

        def __str__(self):
            return '{}-{}-{}-{}-{}'.format(self.device, self.hw, self.bl, self.stack, self.app)

        def __hash__(self):
            return hash(self._tuple())

    class UpdatePath:
        """
        Describe how it is possible to update to a certain version.
        """
        def __init__(self, version, filename, bootloader_restrictions=None, stack_restrictions=None):
            self.version = version
            self.filename = filename
            self.bootloader_restrictions = bootloader_restrictions
            self.stack_restrictions = stack_restrictions

        def __str__(self):
            return self.filename

        def is_updateable(self, from_version):
            if self.bootloader_restrictions is None and self.stack_restrictions is None:
                return True
            if self.stack_restrictions is None:
                return from_version.bl in self.bootloader_restrictions
            return from_version.stack in self.stack_restrictions

        @property
        def path_to_firmware(self):
            """ The inner most folder name gets used as version string by Shadoway """
            return '../../firmware/{}/{}/{}'.format(self.filename.split('-')[0],
                                                    self.version.software(),
                                                    self.filename)


    wc_versions = [
        Version('Gardena-1-DEVICE', '0.3.2', '2.4.7', '1.2.0-4349',          'ICD1.16_1.0.0.121'),
        Version('Gardena-1-DEVICE', '0.3.5', '2.5.0', '1.2.1-4674',          'ICD1.16_1.0.1.128'),
        Version('Gardena-1-DEVICE', '0.3.5', '2.5.0', '1.2.1-4674',          'ICD1.16_1.0.1.129'),
        Version('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.1-4706',          'ICD1.16_1.0.1.130'),
        Version('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.1-sg-4866',       'ICD1.17_1.0.1.154'),
        Version('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.1-sg-4917',       'ICD1.17_1.0.1.155'),
        Version('Gardena-1-DEVICE', '035',   '2.5.2', '1.2.1-5024',          'ICD1.17_1.0.3'),
        Version('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.1-5095',          'ICD1.17_1.0.4'),
        Version('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.1-5119',          'ICD1.17_1.0.6'),
        Version('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.1-5128',          'ICD1.17_1.0.8'),
        Version('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.1-5136',          'ICD1.17_1.0.9'),
        Version('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.1-5136',          'ICD1.17_1.0.10'),
        Version('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.1',               'ICD1.17_1.0.11'),
        Version('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.1',               'ICD1.17_1.0.12'),
        Version('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.1',               'ICD1.17_1.0.13'),
        Version('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.1-4593-MODIFIED', 'ICD1.17_1.0.14'),
        Version('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.1-4593-MODIFIED', 'ICD1.17_1.0.15'),
        Version('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.1-4593-MODIFIED', 'ICD1.17_1.0.16'),
        Version('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.3',               'ICD1.17_1.0.15'),
        Version('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.3',               'ICD1.17_1.0.16'),
        Version('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.4',               'ICD1.17_1.0.17'),
        Version('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.5',               'ICD1.17_1.0.20'),
        Version('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.5',               '1.1.0'),
        Version('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.5',               '1.1.1'),
        Version('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.5',               '1.1.2'),
        Version('Gardena-1-DEVICE', '0.3.5', '4.0.0', '1.4.2',               '2.1.1'),
        Version('Gardena-1-DEVICE', '0.3.5', '4.0.0', '1.4.2',               '2.2.0'),
        Version('Gardena-1-DEVICE', '0.3.5', '4.0.0', '1.5.2',               '2.3.0'),
        Version('Gardena-1-DEVICE', '0.3.5', '4.0.0', '1.5.2',               '2.3.1'),
        Version('Gardena-1-DEVICE', '0.3.5', '4.0.0', '1.5.2',               '2.4.0'),
        Version('Gardena-1-DEVICE', '0.3.5', '4.0.0', '1.5.3',               '2.4.1'),
    ]
    wc_update_paths = [
        UpdatePath(wc_versions[-1], 'watering_computer-2.4.1_fota_v4_a.lbfrm', ['4.0.0'], ['1.5.3']),
        UpdatePath(wc_versions[-1], 'watering_computer-2.4.1_fota_v4_sa.lbfrm', ['4.0.0']),
        UpdatePath(wc_versions[-1], 'watering_computer-2.4.1_fota_v2_bsa.lbfrm')
    ]
    populate_device_updates(d, wc_versions, wc_update_paths)

    populate_device_updates(
        d,
        [wc_versions[-1]],
        [UpdatePath(wc_versions[-2], 'watering_computer-2.4.0_fota_v4_sa.lbfrm', ['4.0.0'])],
        "version_loop")

    sensor_versions = [
        Version('Gardena-2-DEVICE', '1.0.3', '2.5.0', '1.2.1-4674',             'ICD1.16_1.0.1.291'),
        Version('Gardena-2-DEVICE', '1.0.3', '2.5.0', '1.2.1-4674',             'ICD1.16_1.0.1.294'),
        Version('Gardena-2-DEVICE', '1.0.3', '2.5.2', '1.2.1-4706',             'ICD1.16_1.0.1.294'),
        Version('Gardena-2-DEVICE', '1.0.3', '2.5.2', '1.2.1-sg-4866',          'ICD1.17_1.0.1.322'),
        Version('Gardena-2-DEVICE', '1.0.3', '2.5.2', '1.2.1-sg-4917',          'ICD1.17_1.0.1.323'),
        Version('Gardena-2-DEVICE', '103',   '2.5.2', '1.2.1-5024',             'ICD1.17_1.0.3'),
        Version('Gardena-2-DEVICE', '1.0.3', '2.5.2', '1.2.1-5095',             'ICD1.17_1.0.4'),
        Version('Gardena-2-DEVICE', '1.0.3', '2.5.2', '1.2.1-5119',             'ICD1.17_1.0.6'),
        Version('Gardena-2-DEVICE', '1.0.3', '2.5.2', '1.2.1-5119',             'ICD1.17_1.0.7'),
        Version('Gardena-2-DEVICE', '1.0.3', '2.5.2', '1.2.1-5128',             'ICD1.17_1.0.8'),
        Version('Gardena-2-DEVICE', '1.0.3', '2.5.2', '1.2.1-5136',             'ICD1.17_1.0.9'),
        Version('Gardena-2-DEVICE', '1.0.3', '2.5.2', '1.2.1-5136',             'ICD1.17_1.0.10'),
        Version('Gardena-2-DEVICE', '1.0.3', '2.5.2', '1.2.1',                  'ICD1.17_1.0.11'),
        Version('Gardena-2-DEVICE', '1.0.3', '2.5.2', '1.2.1',                  'ICD1.17_1.0.12'),
        Version('Gardena-2-DEVICE', '1.0.3', '2.5.2', '1.2.1',                  'ICD1.17_1.0.13'),
        Version('Gardena-2-DEVICE', '1.0.3', '2.5.2', '1.2.1-4593-MODIFIED',    'ICD1.17_1.0.14'),
        Version('Gardena-2-DEVICE', '1.0.3', '2.5.2', '1.2.1-4593-MODIFIED',    'ICD1.17_1.0.15'),
        Version('Gardena-2-DEVICE', '1.0.3', '2.5.2', '1.2.1-4593-MODIFIED',    'ICD1.17_1.0.16'),
        Version('Gardena-2-DEVICE', '1.0.3', '2.5.2', '1.2.4',                  'ICD1.17_1.0.17'),
        Version('Gardena-2-DEVICE', '1.0.3', '2.5.2', '1.2.5',                  'ICD1.17_1.0.18'),
        Version('Gardena-2-DEVICE', '1.0.3', '2.5.2', '1.2.6',                  'ICD1.17_1.1.0'),
        Version('Gardena-2-DEVICE', '1.0.3', '2.5.2', '1.2.6',                  'ICD1.17_1.1.1'),
        Version('Gardena-2-DEVICE', '1.0.3', '2.5.2', '1.2.6',                  'ICD1.17_1.1.2'),
        Version('Gardena-2-DEVICE', '1.0.3', '2.5.2', '1.2.5',                  '1.2.1'),
        Version('Gardena-2-DEVICE', '1.0.3', '2.5.2', '1.2.6',                  '1.3.0'),
        Version('Gardena-2-DEVICE', '1.0.3', '4.0.0', '1.4.2',                  '2.1.0'),
        Version('Gardena-2-DEVICE', '1.0.3', '4.0.0', '1.4.2',                  '2.1.1'),
        Version('Gardena-2-DEVICE', '1.0.3', '4.0.0', '1.4.2',                  '2.1.2'),
        Version('Gardena-2-DEVICE', '1.0.3', '4.0.0', '1.4.2',                  '2.1.3'),
        Version('Gardena-2-DEVICE', '1.0.3', '4.0.0', '1.5.2',                  '2.2.0'),
        Version('Gardena-2-DEVICE', '1.0.3', '4.0.0', '1.5.3',                  '2.2.1'),
        Version('Gardena-2-DEVICE', '1.0.3', '4.0.0', '1.5.3',                  '2.3.0'),
    ]
    sensor_update_paths = [
        UpdatePath(sensor_versions[-1], 'sensor-2.3.0_fota_v4_a.lbfrm', ['4.0.0'], ['1.5.3']),
        UpdatePath(sensor_versions[-1], 'sensor-2.3.0_fota_v4_sa.lbfrm', ['4.0.0']),
        UpdatePath(sensor_versions[-1], 'sensor-2.3.0_fota_v2_bsa.lbfrm'),
    ]
    populate_device_updates(d, sensor_versions, sensor_update_paths)

    # FOTA loop for sensor I not implemented, because after updating to 2.2.1, the GW can no longer
    # know which HW version the sensor is made of and therefore can not figure out the correct downgrade.

    mower_versions = [
        Version('Gardena-3-DEVICE', 'test',  '2.4.2', '1.2.0-4247',             'ICD1.16_0.0.0'),
        Version('Gardena-3-DEVICE', '3',     '2.4.7', '1.2.0-4380-MODIFIED',    'ICD1.16_1.2.0'),
        Version('Gardena-3-DEVICE', '3',     '2.5.2', '1.2.0-4380-MODIFIED',    'ICD1.16_1.2.0'),
        Version('Gardena-3-DEVICE', '3.0.0', '2.5.2', '1.2.1',                  'ICD1.17_1.4.0'),
        Version('Gardena-3-DEVICE', '3.0.0', '2.5.2', '1.2.1',                  'ICD1.17_1.4.1'),
        Version('Gardena-3-DEVICE', '3.0.0', '2.5.2', '1.2.3',                  'ICD1.17_1.4.2'),
        Version('Gardena-3-DEVICE', '3.0.0', '2.5.2', '1.2.5',                  'ICD1.17_1.4.3'),
        Version('Gardena-3-DEVICE', '3.0.0', '2.5.2', '1.2.5',                  'ICD1.17_1.4.4'),
        Version('Gardena-3-DEVICE', '3.0.0', '2.5.2', '1.2.5',                  'ICD1.17_1.04.05'),
        Version('Gardena-3-DEVICE', '3.0.0', '2.5.2', '1.2.5',                  'ICD1.17_1.4.6'),
        Version('Gardena-3-DEVICE', '3.0.0', '2.5.2', '1.2.6-TEST',             'ICD1.17_1.4.7'),
        Version('Gardena-3-DEVICE', '3.0.0', '2.5.2', '1.2.6-rc2',              'ICD1.17_1.4.8'),
        Version('Gardena-3-DEVICE', '3.0.0', '2.5.2', '1.2.6-rc2',              'ICD1.17_1.4.9'),
        Version('Gardena-3-DEVICE', '3.0.0', '2.5.2', '1.2.6-rc2',              'ICD1.17_1.5.0'),
        Version('Gardena-3-DEVICE', '3.0.0', '2.5.2', '1.2.6',                  '1.5.1'),
        Version('Gardena-3-DEVICE', '3.0.0', '2.5.2', '1.2.6',                  '1.5.2'),
        Version('Gardena-3-DEVICE', '3.0.0', '2.5.2', '1.2.6',                  '1.5.3'),
        Version('Gardena-3-DEVICE', '3.0.0', '2.5.2', '1.2.6',                  '1.7.0'),
        Version('Gardena-3-DEVICE', '3.0.0', '2.5.2', '1.2.6',                  '1.7.1'),
        Version('Gardena-3-DEVICE', '3.0.0', '4.0.0', '1.5.3',                  '2.0.1'),
        Version('Gardena-3-DEVICE', '3.0.0', '4.0.0', '1.5.3',                  '2.0.2'),
        Version('Gardena-3-DEVICE', '3.0.0', '4.0.0', '1.5.3',                  '2.1.0'),
        Version('Gardena-3-DEVICE', '3.0.0', '4.0.0', '1.5.3',                  '2.1.1'),
        Version('Gardena-3-DEVICE', '3.0.0', '4.0.0', '1.5.3',                  '2.1.3'),
        Version('Gardena-3-DEVICE', '3.0.0', '4.0.0', '1.5.3',                  '2.2.0'),
    ]

    mower_update_paths_to_171 = [
        UpdatePath(mower_versions[-7], 'mower-1.7.1_fota_a.bin', ['2.5.2'], ['1.2.6']),
        UpdatePath(mower_versions[-7], 'mower-1.7.1_fota_sa.bin', ['2.5.2']),
        UpdatePath(mower_versions[-7], 'mower-1.7.1_fota_bsa.bin'),
    ]

    mower_update_paths_to_220 = [
        UpdatePath(mower_versions[-1], 'mower_cbt2-2.2.0_fota_v4_a.lbfrm', ['4.0.0'], ['1.5.3']),
        UpdatePath(mower_versions[-1], 'mower_cbt2-2.2.0_fota_v4_sa.lbfrm', ['4.0.0']),
        UpdatePath(mower_versions[-1], 'mower_cbt2-2.2.0_fota_v2_bsa.lbfrm'),
    ]

    # Update path for 1.2.0 and lower to 1.7.1
    populate_device_updates(d, mower_versions[0:3], mower_update_paths_to_171)

    # Update path for >1.2.0 to 2.2.0
    populate_device_updates(d, mower_versions[3:], mower_update_paths_to_220)

    populate_device_updates(
        d,
        [mower_versions[-1]],
        [UpdatePath(mower_versions[-2], 'mower_cbt2-2.1.3_fota_v4_sa.lbfrm'), ['4.0.0']],
        "version_loop")

    epp_versions = [
        Version('Gardena-4-DEVICE', '0.0.1', '2.5.2', '1.2.1-sg-4917',          '0.0.1-44'),
        Version('Gardena-4-DEVICE', '0.0.6', '2.5.2', '1.2.1-4964',             '0.0.2'),
        Version('Gardena-4-DEVICE', '0.0.6', '2.5.2', '1.2.1-4964',             '0.1.0'),
        Version('Gardena-4-DEVICE', '0.0.6', '2.5.2', '1.2.1-5119',             '0.1.1'),
        Version('Gardena-4-DEVICE', '0.0.6', '2.5.2', '1.2.1-4593-MODIFIED',    'ICD1.17_1.0.1'),
        Version('Gardena-4-DEVICE', '0.0.6', '2.5.2', '1.2.1-4593-MODIFIED',    'ICD1.17_1.0.2'),
        Version('Gardena-4-DEVICE', '0.0.6', '2.5.2', '1.2.1-4593-MODIFIED',    'ICD1.17_1.0.3'),
        Version('Gardena-4-DEVICE', '0.0.6', '2.5.2', '1.2.1-5136',             'ICD1.17_0.1.5'),
        Version('Gardena-4-DEVICE', '0.0.6', '2.5.2', '1.2.1-5136',             'ICD1.17_0.2.0'),
        Version('Gardena-4-DEVICE', '0.0.6', '2.5.2', '1.2.1-5136',             'ICD1.17_0.2.1'),
        Version('Gardena-4-DEVICE', '0.0.6', '2.5.2', '1.2.1-5136',             'ICD1.17_0.2.2'),
        Version('Gardena-4-DEVICE', '0.0.6', '2.5.2', '1.2.1-sg-4917',          'ICD1.17_0.2.3'),
        Version('Gardena-4-DEVICE', '0.0.6', '2.5.2', '1.2.1-5347-MODIFIED',    'ICD1.17_0.2.4'),
        Version('Gardena-4-DEVICE', '0.0.6', '2.5.2', '1.2.1',                  'ICD1.17_0.2.5'),
        Version('Gardena-4-DEVICE', '0.0.6', '2.5.2', '1.2.1',                  'ICD1.17_0.2.6'),
        Version('Gardena-4-DEVICE', '0.0.6', '2.5.2', '1.2.1',                  'ICD1.17_0.2.7'),
        Version('Gardena-4-DEVICE', '0.0.6', '2.5.2', '1.2.1',                  'ICD1.17_0.2.8'),
        Version('Gardena-4-DEVICE', '0.0.6', '2.5.2', '1.2.1',                  'ICD1.17_1.0.0'),
        Version('Gardena-4-DEVICE', '0.0.6', '2.5.2', '1.2.4',                  'ICD1.17_1.0.4'),
        Version('Gardena-4-DEVICE', '0.0.6', '2.5.2', '1.2.5',                  'ICD1.17_1.0.5'),
        Version('Gardena-4-DEVICE', '0.0.6', '4.0.0', '1.5.2',                  '2.0.0'),
        Version('Gardena-4-DEVICE', '0.0.6', '4.0.0', '1.5.2',                  '2.0.1'),
        Version('Gardena-4-DEVICE', '0.0.6', '4.0.0', '1.5.2',                  '2.0.2'),
        Version('Gardena-4-DEVICE', '0.0.6', '4.0.0', '1.5.2',                  '2.0.3'),
        Version('Gardena-4-DEVICE', '0.0.6', '4.0.0', '1.5.3',                  '2.1.0'),
    ]
    epp_update_paths = [
        UpdatePath(epp_versions[-1], 'epp-2.1.0_fota_v4_a.lbfrm', ['4.0.0'], ['1.5.3']),
        UpdatePath(epp_versions[-1], 'epp-2.1.0_fota_v4_sa.lbfrm', ['4.0.0']),
        UpdatePath(epp_versions[-1], 'epp-2.1.0_fota_v2_bsa.lbfrm'),
    ]
    populate_device_updates(d, epp_versions, epp_update_paths)
    populate_device_updates(
        d,
        [epp_versions[-1]],
        [UpdatePath(epp_versions[-6], 'epp-release_ICD1.17_1.0.5_fota_bsa.bin')],
        "version_loop")

    battery_versions = [
        Version('Gardena-5-DEVICE', '0.0.1', '2.5.2', '1.2.6', 'ICD1.17_1.1.0'),
        Version('Gardena-5-DEVICE', '0.0.1', '2.5.2', '1.2.6', '1.1.0'),
        Version('Gardena-5-DEVICE', '0.0.1', '2.5.2', '1.2.6', '1.2.0'),
        Version('Gardena-5-DEVICE', '0.0.1', '2.5.2', '1.2.6', '1.2.1'),
        Version('Gardena-5-DEVICE', '0.0.1', '2.5.2', '1.2.6', '1.2.2'),
        Version('Gardena-5-DEVICE', '0.0.1', '2.5.2', '1.2.6', '1.2.3'),
        Version('Gardena-5-DEVICE', '0.0.1', '2.5.2', '1.2.6', '1.2.4'),
    ]
    battery_update_paths = [
        UpdatePath(battery_versions[-1], 'battery-1.2.4_fota_a.bin', ['2.5.2'], ['1.2.6']),
        UpdatePath(battery_versions[-1], 'battery-1.2.4_fota_sa.bin', ['2.5.2']),
        UpdatePath(battery_versions[-1], 'battery-1.2.4_fota_bsa.bin'),
    ]
    populate_device_updates(d, battery_versions, battery_update_paths)

    ic24_versions = [
        Version('Gardena-6-DEVICE', '0.0.0', '2.5.2', '1.2.5', 'ICD1.17_0.1.0'),
        Version('Gardena-6-DEVICE', '0.0.0', '2.5.2', '1.2.5', 'ICD1.17_0.2.0'),
        Version('Gardena-6-DEVICE', '0.0.0', '2.5.2', '1.2.5', 'ICD1.17_0.3.0'),
        Version('Gardena-6-DEVICE', '0.0.0', '2.5.2', '1.2.5', 'ICD1.17_0.4.0'),
        Version('Gardena-6-DEVICE', '0.0.0', '2.5.2', '1.2.5', 'ICD1.17_0.5.0'),
        Version('Gardena-6-DEVICE', '0.0.0', '2.5.2', '1.2.6', '0.8.0'),
        Version('Gardena-6-DEVICE', '0.0.0', '2.5.2', '1.2.6', '1.0.0'),
        Version('Gardena-6-DEVICE', '0.0.0', '2.5.2', '1.2.6', '1.0.1'),
        Version('Gardena-6-DEVICE', '0.0.0', '2.5.2', '1.2.6', '1.1.0'),
        Version('Gardena-6-DEVICE', '0.0.0', '2.5.2', '1.2.6', 'ICD1.17_0.7.0'),
        Version('Gardena-6-DEVICE', '0.0.0', '2.5.2', '1.2.6', 'ICD1.17_0.7.1'),
        Version('Gardena-6-DEVICE', '0.0.0', '2.5.2', '1.2.6', 'ICD1.17_0.8.0'),
        Version('Gardena-6-DEVICE', '0.0.0', '2.5.2', '1.2.6-rc2', 'ICD1.17_0.6.1'),
        Version('Gardena-6-DEVICE', '0.0.0', '2.5.2', '1.2.6-TEST', 'ICD1.17_0.1.0'),
        Version('Gardena-6-DEVICE', '0.0.0', '2.5.2', '1.2.6-TEST', 'ICD1.17_0.2.0'),
        Version('Gardena-6-DEVICE', '0.0.0', '2.5.2', '1.2.6-TEST', 'ICD1.17_0.3.0'),
        Version('Gardena-6-DEVICE', '0.0.0', '2.5.2', '1.2.6-TEST', 'ICD1.17_0.4.0'),
        Version('Gardena-6-DEVICE', '0.0.0', '2.5.2', '1.2.6-TEST', 'ICD1.17_0.5.0'),
        Version('Gardena-6-DEVICE', '0.0.0', '2.5.2', '1.2.6-TEST', 'ICD1.17_0.5.1'),
        Version('Gardena-6-DEVICE', '0.0.0', '4.0.0', '1.4.0', '2.1.3'),
        Version('Gardena-6-DEVICE', '0.0.0', '4.0.0', '1.4.0', '2.2.0'),
        Version('Gardena-6-DEVICE', '0.0.0', '4.0.0', '1.4.0', '2.2.1'),
        Version('Gardena-6-DEVICE', '0.0.0', '4.0.0', '1.4.0', '2.3.0'),
        Version('Gardena-6-DEVICE', '0.0.0', '4.0.0', '1.4.0', '2.3.1'),
        Version('Gardena-6-DEVICE', '0.0.0', '4.0.0', '1.5.2', '2.4.0'),
        Version('Gardena-6-DEVICE', '0.0.0', '4.0.0', '1.5.2', '2.4.1'),
        Version('Gardena-6-DEVICE', '0.0.0', '4.0.0', '1.5.3', '2.4.2'),
    ]
    ic24_update_paths = [
        UpdatePath(ic24_versions[-1], 'ic24-2.4.2_fota_v4_a.lbfrm', ['4.0.0'], ['1.5.3']),
        UpdatePath(ic24_versions[-1], 'ic24-2.4.2_fota_v4_sa.lbfrm', ['4.0.0']),
        UpdatePath(ic24_versions[-1], 'ic24-2.4.2_fota_v2_bsa.lbfrm'),
    ]
    populate_device_updates(d, ic24_versions, ic24_update_paths)
    populate_device_updates(
        d,
        [ic24_versions[-1]],
        [UpdatePath(ic24_versions[-2], 'ic24-2.4.1_fota_v4_sa.lbfrm', ['4.0.0'])],
        "version_loop")

    power_versions = [
        Version('Gardena-7-DEVICE', '0.0.1', '2.5.2', '1.2.5',      'ICD1.17_0.1.0'),
        Version('Gardena-7-DEVICE', '0.0.1', '2.5.2', '1.2.5',      'ICD1.17_0.2.0'),
        Version('Gardena-7-DEVICE', '0.0.1', '2.5.2', '1.2.6-TEST', 'ICD1.17_0.1.0'),
        Version('Gardena-7-DEVICE', '0.0.1', '2.5.2', '1.2.6-TEST', 'ICD1.17_0.2.0'),
        Version('Gardena-7-DEVICE', '0.0.1', '2.5.2', '1.2.6-TEST', 'ICD1.17_0.3.0'),
        Version('Gardena-7-DEVICE', '0.0.1', '2.5.2', '1.2.6-rc3',  'ICD1.17_0.3.1'),
        Version('Gardena-7-DEVICE', '0.0.1', '2.5.2', '1.2.6',      'ICD1.17_1.0.0'),
        Version('Gardena-7-DEVICE', '0.0.1', '2.5.2', '1.2.6',      'ICD1.17_1.0.1'),
        Version('Gardena-7-DEVICE', '0.0.1', '2.5.2', '1.2.6',      '1.1.0'),
        Version('Gardena-7-DEVICE', '0.0.1', '4.0.0', '1.4.2',      '2.2.0'),
        Version('Gardena-7-DEVICE', '0.0.1', '4.0.0', '1.5.2',      '2.3.0'),
        Version('Gardena-7-DEVICE', '0.0.1', '4.0.0', '1.5.2',      '2.3.1'),
        Version('Gardena-7-DEVICE', '0.0.1', '4.0.0', '1.5.2',      '2.3.2'),
        Version('Gardena-7-DEVICE', '0.0.1', '4.0.0', '1.5.3',      '2.3.3'),
        Version('Gardena-7-DEVICE', '0.0.1', '4.0.0', '1.5.3',      '3.0.0'),
        Version('Gardena-7-DEVICE', '0.0.1', '4.0.0', '1.5.3',      '3.0.2'),
        Version('Gardena-7-DEVICE', '0.0.1', '4.0.0', '1.5.3',      '3.0.3'),
    ]
    power_update_paths = [
        UpdatePath(power_versions[-1], 'power-3.0.3_fota_v4_a.lbfrm', ['4.0.0'], ['1.5.3']),
        UpdatePath(power_versions[-1], 'power-3.0.3_fota_v4_sa.lbfrm', ['4.0.0']),
        UpdatePath(power_versions[-1], 'power-3.0.3_fota_v2_bsa.lbfrm')
    ]
    populate_device_updates(d, power_versions, power_update_paths)
    populate_device_updates(
        d,
        [power_versions[-1]],
        [UpdatePath(power_versions[-2], 'power-3.0.2_fota_v4_a.lbfrm', ['4.0.0'], ['1.5.3'])],
        "version_loop")

    mower_cbtg_versions = [
        Version('Gardena-9-DEVICE', '1.0.0', '4.0.0', '1.4.1', '0.0.1'),
        Version('Gardena-9-DEVICE', '1.0.0', '4.0.0', '1.4.2', '0.1.0'),
        Version('Gardena-9-DEVICE', '1.0.0', '4.0.0', '1.4.2', '0.1.1'),
        Version('Gardena-9-DEVICE', '1.0.0', '4.0.0', '1.4.2', '0.2.0'),
        Version('Gardena-9-DEVICE', '1.0.0', '4.0.0', '1.4.2', '0.3.0'),
        Version('Gardena-9-DEVICE', '1.0.0', '4.0.0', '1.4.2', '0.4.0'),
        Version('Gardena-9-DEVICE', '1.0.0', '4.0.0', '1.4.2', '0.4.1'),
        Version('Gardena-9-DEVICE', '1.0.0', '4.0.0', '1.4.2', '0.4.2'),
        Version('Gardena-9-DEVICE', '1.0.0', '4.0.0', '1.4.2', '0.4.3'),
        Version('Gardena-9-DEVICE', '1.0.0', '4.0.0', '1.4.2', '1.0.0'),
        Version('Gardena-9-DEVICE', '1.0.0', '4.0.0', '1.4.2', '1.0.1'),
        Version('Gardena-9-DEVICE', '1.0.0', '4.0.0', '1.4.2', '1.1.0'),
        Version('Gardena-9-DEVICE', '1.0.0', '4.0.0', '1.5.2', '1.2.0'),
        Version('Gardena-9-DEVICE', '1.0.0', '4.0.0', '1.5.2', '1.3.0'),
        Version('Gardena-9-DEVICE', '1.0.0', '4.0.0', '1.5.3', '2.1.0'),
        Version('Gardena-9-DEVICE', '1.0.0', '4.0.0', '1.5.3', '2.1.1'),
        Version('Gardena-9-DEVICE', '1.0.0', '4.0.0', '1.5.3', '2.1.3'),
        Version('Gardena-9-DEVICE', '1.0.0', '4.0.0', '1.5.3', '2.2.0'),
    ]
    mower_cbtg_update_paths = [
        UpdatePath(mower_cbtg_versions[-1], 'mower_cbtg-2.2.0_fota_v4_a.lbfrm', ['4.0.0'], ['1.5.3']),
        UpdatePath(mower_cbtg_versions[-1], 'mower_cbtg-2.2.0_fota_v4_sa.lbfrm', ['4.0.0']),
    ]
    populate_device_updates(d, mower_cbtg_versions, mower_cbtg_update_paths)
    populate_device_updates(
        d,
        [mower_cbtg_versions[-1]],
        [UpdatePath(mower_cbtg_versions[-2], 'mower_cbtg-2.1.3_fota_v4_sa.lbfrm', ['4.0.0'])],
        "version_loop")

    capacitive_moisture_sensor_versions = [
        Version('Gardena-8-DEVICE', '0.0.1', '4.0.0', '1.5.2', '0.0.1'),
        Version('Gardena-8-DEVICE', '0.0.1', '4.0.0', '1.5.2', '0.0.2'),
        Version('Gardena-8-DEVICE', '0.0.1', '4.0.0', '1.5.2', '0.0.3'),
        Version('Gardena-8-DEVICE', '0.0.1', '4.0.0', '1.5.3', '0.1.0'),
        Version('Gardena-8-DEVICE', '0.0.1', '4.0.0', '1.5.3', '0.2.0'),
        Version('Gardena-8-DEVICE', '0.0.1', '4.0.0', '1.5.3', '1.0.0'),
        Version('Gardena-8-DEVICE', '0.0.1', '4.0.0', '1.5.3', '1.1.0'),
        Version('Gardena-8-DEVICE', '0.0.1', '4.0.0', '1.5.3', '1.1.1'),
        Version('Gardena-8-DEVICE', '0.0.1', '4.0.0', '1.5.3', '1.2.0'),
        Version('Gardena-8-DEVICE', '0.0.1', '4.0.0', '1.5.3', '1.2.2'),
    ]
    capacitive_moisture_sensor_update_paths = [
        UpdatePath(capacitive_moisture_sensor_versions[-1], 'capacitive_moisture_sensor-1.2.2_fota_v4_a.lbfrm', ['4.0.0'], ['1.5.3']),
        UpdatePath(capacitive_moisture_sensor_versions[-1], 'capacitive_moisture_sensor-1.2.2_fota_v4_sa.lbfrm', ['4.0.0']),
    ]
    populate_device_updates(d, capacitive_moisture_sensor_versions, capacitive_moisture_sensor_update_paths)
    populate_device_updates(
        d,
        [capacitive_moisture_sensor_versions[-1]],
        [UpdatePath(capacitive_moisture_sensor_versions[-3], 'capacitive_moisture_sensor-1.1.1_fota_v4_sa.lbfrm', ['4.0.0'])],
        "version_loop")

    mower_cbtl_versions = [
        Version('Gardena-10-DEVICE', '1.0.0', '4.0.0', '1.5.3', '0.2.3'),
        Version('Gardena-10-DEVICE', '1.0.0', '4.0.0', '1.5.3', '0.3.1'),
        Version('Gardena-10-DEVICE', '1.0.0', '4.0.0', '1.5.3', '0.4.0'),
        Version('Gardena-10-DEVICE', '1.0.0', '4.0.0', '1.5.3', '1.0.0'),
        Version('Gardena-10-DEVICE', '1.0.0', '4.0.0', '1.5.3', '2.0.0'),
        Version('Gardena-10-DEVICE', '1.0.0', '4.0.0', '1.5.3', '2.1.0'),
        Version('Gardena-10-DEVICE', '1.0.0', '4.0.0', '1.5.3', '2.2.1'),
        Version('Gardena-10-DEVICE', '1.0.0', '4.0.0', '1.5.3', '2.3.0'),
    ]
    mower_cbtl_update_paths = [
        UpdatePath(mower_cbtl_versions[-1], 'mower_cbtl-2.3.0_fota_v4_a.lbfrm', ['4.0.0'], ['1.5.3']),
    ]
    populate_device_updates(d, mower_cbtl_versions, mower_cbtl_update_paths)
    populate_device_updates(
        d,
        [mower_cbtl_versions[-1]],
        [UpdatePath(mower_cbtl_versions[-2], 'mower_cbtl-2.2.1_fota_v4_a.lbfrm', ['4.0.0'], ['1.5.3'])],
        "version_loop")

def populate_device_updates(d, versions, update_paths, version_dir="version"):
    """
    Create file structure as expected by Shadoway.

    :param d: Bitbake data object
    :param versions: All versions to be updated
    :param update_paths: Versions to update to. If multiple paths for a given version exist, the first one takes precedence.
    :return: None
    """
    
    def version_tuple(version):
        return tuple([int(n) for n in version.split('.')])
    
    def generate_post_downgrade_versions(real_versions):
        """
        While stack and application can be downgraded via FOTA, the bootloader refuses to downgrade itself. Therefore,
        it can happen that we end up with devices which have an old application and stack, but a new bootloader.

        Create a list of versions which are the result of a device being downgraded.

        :param real_versions: A list of versions we actually released
        :return:
        """
        post_downgrade_versions = []
        for bl in set(b.bl for b in real_versions):
            for real_version in real_versions:
                if version_tuple(real_version.bl) < version_tuple(bl):
                    post_downgrade_versions.append(real_version.with_new_bootloader(bl))
        return post_downgrade_versions

    all_possible_update_paths = {}
    for from_version in versions + generate_post_downgrade_versions(versions):
        for update_path in update_paths:
            if update_path.is_updateable(from_version):
                all_possible_update_paths[from_version] = update_path
                bb.debug(1, "Adding update path: {} -> {}".format(from_version, update_path.version))
                break
        if from_version not in all_possible_update_paths:
            bb.error("Failed to find an update path for {}".format(from_version))

    ver_dir = d.getVar('D',d,1) + d.getVar('datadir',d,1) + "/gardena/firmware/otau/" + version_dir
    for from_version, update_path in all_possible_update_paths.items():
        if from_version == update_path.version:
            continue
        os.mkdir('{}/{}'.format(ver_dir, from_version))
        os.symlink(update_path.path_to_firmware, '{}/{}/firmware.bin'.format(ver_dir, from_version))
        os.symlink(update_path.path_to_firmware + ".checksum", '{}/{}/firmware.bin.checksum'.format(ver_dir, from_version))
