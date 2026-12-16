SUMMARY = "Persistent /root for Ezurio SMARC images"
DESCRIPTION = "Bind-mounts /perm/root over root's home directory at boot, so \
it survives updates. The first time, the home directory of the slot that \
was running before the update is copied there."
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = " \
    file://edgefirst-persist-root \
    file://edgefirst-persist-root.service \
"

S = "${@d.getVar('UNPACKDIR') or d.getVar('WORKDIR')}"

inherit allarch systemd

SYSTEMD_SERVICE:${PN} = "edgefirst-persist-root.service"

do_install() {
    install -D -m 0755 ${S}/edgefirst-persist-root ${D}${sbindir}/edgefirst-persist-root
    sed -i 's|@ROOT_HOME@|${ROOT_HOME}|' ${D}${sbindir}/edgefirst-persist-root
    install -D -m 0644 ${S}/edgefirst-persist-root.service ${D}${systemd_system_unitdir}/edgefirst-persist-root.service
}

RDEPENDS:${PN} = "util-linux-mount coreutils"
