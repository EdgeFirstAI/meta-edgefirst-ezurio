FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

SRC_URI:append:mt8390 = " \
    file://0001-tungsten-mt8390-smarc-find-the-Ethernet-PHY-by-scann.patch \
    file://0002-tungsten-mt8390-smarc-enable-the-GPU-without-a-display.patch \
"
