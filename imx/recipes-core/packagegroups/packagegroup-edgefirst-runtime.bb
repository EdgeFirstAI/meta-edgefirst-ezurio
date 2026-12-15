SUMMARY = "EdgeFirst runtime for Ezurio Nitrogen SMARC"
DESCRIPTION = "The EdgeFirst capability groups for the NPU, graphics and Weston, \
video codecs, camera, Studio agents, diagnostics and the Ara-2 runtime, plus \
the Ezurio camera setup. No GStreamer, NNStreamer or ONNX."

LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

PACKAGE_ARCH = "${MACHINE_ARCH}"

inherit packagegroup

RDEPENDS:${PN} = " \
    packagegroup-edgefirst-npu \
    packagegroup-edgefirst-graphics \
    packagegroup-edgefirst-codec \
    packagegroup-edgefirst-studio \
    packagegroup-edgefirst-camera \
    packagegroup-edgefirst-diagnostics \
    packagegroup-edgefirst-ara2 \
    summit-camera-setup \
    summit-set-mode \
"

# The Arducam Pivariety driver from the Ezurio DVK group, and on i.MX 95 the
# VGEM render node for headless GPU use.
RDEPENDS:${PN}:append = " kernel-module-pivariety"
RDEPENDS:${PN}:append:mx9-generic-bsp = " edgefirst-headless-drm"

# The OpenVX EVIS kernel header is not part of the capability groups; the GPU
# and 2D blitter, NPU delegate, Neutron runtime, video codec userspace,
# libcamera ISP IPA and the client and profiler come from them.
RDEPENDS:${PN}:append:mx8mp-nxp-bsp = " imx-gpu-viv-vx-ext-header"
