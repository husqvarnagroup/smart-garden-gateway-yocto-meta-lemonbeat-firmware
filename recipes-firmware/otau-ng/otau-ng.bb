DESCRIPTION = "Firmwares for the GARDENA smart system devices"
LICENSE = "CLOSED"

PV = "2019-05-16"
PR = "r0"

inherit allarch

FILES_${PN} = "                                         \
    ${libdir}/seluxit/otau                              \
    ${datadir}/gardena/firmware/otau                    \
"

SRC_URI = " \
  file://firmware/ \
  file://upgrade_otau.sh \
"

S = "${WORKDIR}"

python do_install () {
    bb.build.exec_func('do_install_base', d)
    bb.build.exec_func('do_install_populate_updates', d)
    bb.build.exec_func('do_install_check_dead_links', d)
}

do_install_base() {
    install -d ${D}${datadir}/gardena/firmware/otau/version
    cp -r firmware upgrade_otau.sh ${D}${datadir}/gardena/firmware/otau

    # Compatiblity: Make files available under path hard-coded in Shadoway
    # TODO: Remove symlink once SG-12422 is implemented
    install -d ${D}${libdir}/seluxit
    ln -s ${datadir}/gardena/firmware/otau ${D}${libdir}/seluxit/otau
}

python do_install_populate_updates() {
    populate_updates(d)
}

do_install_check_dead_links() {
    dead_symlinks="$(find ${D}${datadir} -xtype l)"
    if [ -n "${dead_symlinks}" ]; then
        bbfatal "Broken symlink(s) found:\n${dead_symlinks}"
    fi
}

def populate_updates(d):
    class Build:
        def __init__(self, device, hw, bl, stack, app):
            self.device = device
            self.hw = hw
            self.bl = bl
            self.stack = stack
            self.app = app

        def with_new_bootloader(self, bl):
            return Build(self.device, self.hw, bl, self.stack, self.app)

        def _tuple(self):
            return (self.device, self.hw, self.bl, self.stack, self.app)

        def __eq__(self, other):
            return self._tuple() == other._tuple()

        def __str__(self):
            return '{}-{}-{}-{}-{}'.format(self.device,
                                           self.hw,
                                           self.bl,
                                           self.stack,
                                           self.app)

        def __hash__(self):
            return hash(self._tuple())

    class Image:
        def __init__(self, build, filename, bootloaders=None, stacks=None):
            self.build = build
            self.filename = filename
            self.bootloaders = bootloaders
            self.stacks = stacks

        def __str__(self):
            return self.filename

    wc_builds = [
        Build('Gardena-1-DEVICE', '0.3.5', '2.5.0', '1.2.1-4674',          'ICD1.16_1.0.1.128'),
        Build('Gardena-1-DEVICE', '0.3.5', '2.5.0', '1.2.1-4674',          'ICD1.16_1.0.1.129'),
        Build('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.1-4593-MODIFIED', 'ICD1.17_1.0.14'),
        Build('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.1-4593-MODIFIED', 'ICD1.17_1.0.15'),
        Build('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.1-4593-MODIFIED', 'ICD1.17_1.0.16'),
        Build('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.1-4706',          'ICD1.16_1.0.1.130'),
        Build('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.1-sg-4866',       'ICD1.17_1.0.1.154'),
        Build('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.1-sg-4917',       'ICD1.17_1.0.1.155'),
        Build('Gardena-1-DEVICE', '035',   '2.5.2', '1.2.1-5024',          'ICD1.17_1.0.3'),
        Build('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.1-5095',          'ICD1.17_1.0.4'),
        Build('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.1-5119',          'ICD1.17_1.0.6'),
        Build('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.1-5128',          'ICD1.17_1.0.8'),
        Build('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.1-5136',          'ICD1.17_1.0.9'),
        Build('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.1-5136',          'ICD1.17_1.0.10'),
        Build('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.1',               'ICD1.17_1.0.11'),
        Build('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.1',               'ICD1.17_1.0.12'),
        Build('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.1',               'ICD1.17_1.0.13'),
        Build('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.3',               'ICD1.17_1.0.15'),
        Build('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.3',               'ICD1.17_1.0.16'),
        Build('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.4',               'ICD1.17_1.0.17'),
        Build('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.5',               'ICD1.17_1.0.20'),
        Build('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.5',               '1.1.0'),
        Build('Gardena-1-DEVICE', '0.3.5', '2.5.2', '1.2.5',               '1.1.1'),
        Build('Gardena-1-DEVICE', '0.3.5', '4.0.0', '1.4.0',               '2.0.0'),
        Build('Gardena-1-DEVICE', '0.3.5', '4.0.0', '1.4.0',               '2.0.1'),
    ]

    wc_builds_input = {
        'Gardena-1-DEVICE': {
            '0.3.5': {
                '2.5.0': {
                    '1.2.1-4674': [
                        'ICD1.16_1.0.1.128',
                        'ICD1.16_1.0.1.129',
                     ],
                },
                '2.5.2': {
                    '1.2.1-4593-MODIFIED': [
                        'ICD1.17_1.0.14',
                        'ICD1.17_1.0.15',
                        'ICD1.17_1.0.16',
                    ],
                    '1.2.1-4706': ['ICD1.16_1.0.1.130'],
                    '1.2.1-sg-4866': ['ICD1.17_1.0.1.154'],
                    '1.2.1-sg-4917': ['ICD1.17_1.0.1.155'],
                    '1.2.1-5095': ['ICD1.17_1.0.4'],
                    '1.2.1-5119': ['ICD1.17_1.0.6'],
                    '1.2.1-5128': ['ICD1.17_1.0.8'],
                    '1.2.1-5136': [
                        'ICD1.17_1.0.9',
                        'ICD1.17_1.0.9',
                    ],
                    '1.2.1': [
                        'ICD1.17_1.0.11',
                        'ICD1.17_1.0.12',
                        'ICD1.17_1.0.13',
                    ],
                    '1.2.3': [
                        'ICD1.17_1.0.15',
                        'ICD1.17_1.0.16',
                    ],
                    '1.2.4': ['ICD1.17_1.0.17'],
                    '1.2.5': [
                        'ICD1.17_1.0.20',
                        '1.1.0',
                        '1.1.1',
                    ],
                },
                '4.0.0': {
                    '1.4.0': ['2.0.0', '2.0.1'],
                },
            },
            '035': {
                '2.5.2': {
                    '1.2.1-5024': ['ICD1.17_1.0.3'],
                },
            },
        },
    }
    wc_images = [
        Image(wc_builds[-1], "watering_computer-2.0.1_fota_v4_a.lbfrm", ['4.0.0'], ['1.4.0']),
        Image(wc_builds[-1], "watering_computer-2.0.1_fota_v4_sa.lbfrm", ['4.0.0']),
        Image(wc_builds[-1], "watering_computer-2.0.1_fota_v2_bsa.lbfrm"),
    ]

    populate_device_updates(d, wc_builds, wc_images)

def populate_device_updates(d, builds, images):
    
    def version_tuple(version):
        return tuple([int(n) for n in version.split('.')])
    
    def generate_zombie_builds(real_builds, bootloaders):
        zombie_builds = []
        for bl in bootloaders:
            for real_build in real_builds:
                if version_tuple(real_build.bl) < version_tuple(bl):
                    zombie_builds.append(real_build.with_new_bootloader(bl))
        return zombie_builds

    builds += generate_zombie_builds(builds, set(b.bl for b in builds))

    def is_upgradeable(image, build):
        if image.bootloaders is None and image.stacks is None:
          return True
        elif image.stacks is None: 
          return build.bl in image.bootloaders
        return build.stack in image.stacks

    upgrade_paths = {}
    for build in builds:
        for image in images:
            if is_upgradeable(image, build):
              upgrade_paths[build] = image
              break;
        if build not in upgrade_paths:
            bb.error("Failed to find an upgrade path for {}".format(build))

    ver_dir = d.getVar('D',d,1) + d.getVar('datadir',d,1) + "/gardena/firmware/otau/version"
    for build, image in upgrade_paths.items():
        if build == image.build:
            continue
        os.mkdir('{}/{}'.format(ver_dir, build))
        os.symlink('../../firmware/{}'.format(image), '{}/{}/firmware.bin'.format(ver_dir, build))
        os.symlink('../../firmware/{}.checksum'.format(image), '{}/{}/firmware.bin.checksum'.format(ver_dir, build))
