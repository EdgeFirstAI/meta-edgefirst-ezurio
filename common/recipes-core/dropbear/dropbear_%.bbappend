FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

SRC_URI += " \
    file://dropbearkey-edgefirst-perm.conf \
    file://dropbear-edgefirst-perm.conf \
"

EDGEFIRST_DROPBEAR_FILES = "${@d.getVar('UNPACKDIR') or d.getVar('WORKDIR')}"

do_install:append() {
    install -D -m 0644 ${EDGEFIRST_DROPBEAR_FILES}/dropbearkey-edgefirst-perm.conf \
        ${D}${systemd_system_unitdir}/dropbearkey.service.d/edgefirst-perm.conf
    install -D -m 0644 ${EDGEFIRST_DROPBEAR_FILES}/dropbear-edgefirst-perm.conf \
        ${D}${systemd_system_unitdir}/dropbear@.service.d/edgefirst-perm.conf
}

FILES:${PN} += " \
    ${systemd_system_unitdir}/dropbearkey.service.d \
    ${systemd_system_unitdir}/dropbear@.service.d \
"
