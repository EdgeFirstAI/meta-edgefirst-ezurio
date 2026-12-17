SUMMARY = "EdgeFirst runtime for Ezurio Tungsten SMARC"
DESCRIPTION = "The EdgeFirst capability groups for the NPU, graphics and Weston, \
video codecs, camera, Studio agents and diagnostics, stable MAC addresses and \
the set-mode overlay selector. \
No GStreamer, NNStreamer or ONNX."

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
    edgefirst-stable-mac \
    summit-set-mode \
"
