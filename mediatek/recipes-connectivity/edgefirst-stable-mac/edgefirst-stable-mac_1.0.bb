SUMMARY = "Stable MAC addresses for interfaces without a programmed address"
DESCRIPTION = "Gives each network interface whose address the kernel chose at \
random a stable, locally administered address derived from the eMMC CID. \
The SoC Ethernet port's link file keeps systemd from assigning its own \
address first."
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = " \
    file://edgefirst-stable-mac \
    file://90-edgefirst-stable-mac.rules \
    file://10-edgefirst-soc-ethernet.link \
"

S = "${@d.getVar('UNPACKDIR') or d.getVar('WORKDIR')}"

inherit allarch

do_install() {
    install -D -m 0755 ${S}/edgefirst-stable-mac ${D}${sbindir}/edgefirst-stable-mac
    install -D -m 0644 ${S}/90-edgefirst-stable-mac.rules ${D}${nonarch_base_libdir}/udev/rules.d/90-edgefirst-stable-mac.rules
    install -D -m 0644 ${S}/10-edgefirst-soc-ethernet.link ${D}${nonarch_base_libdir}/systemd/network/10-edgefirst-soc-ethernet.link
}

FILES:${PN} += "${nonarch_base_libdir}/udev/rules.d ${nonarch_base_libdir}/systemd/network"
RDEPENDS:${PN} = "iproute2 coreutils"
