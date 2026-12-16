DESCRIPTION = "EdgeFirst image for Ezurio Nitrogen SMARC"

FILESEXTRAPATHS:prepend := "${SUMMIT_SOM_LAYERDIR}/recipes-summit/images/files/nomcu:${SUMMIT_SOM_LAYERDIR}/recipes-summit/images/files:"

inherit image-summitsom-gen image-summitsom-sd-gen image-summitsom-swu-gen

IMAGE_FEATURES += "splash hwcodecs weston"

inherit edgefirst-swupdate-signing

IMAGE_INSTALL += "\
    packagegroup-summit-basic \
    packagegroup-summit-diag \
    packagegroup-edgefirst-runtime \
    "

# The OpenVX runtime builds its EVIS kernels from this header at run time. The
# build fails if anything removes it from the root filesystem.
check_vx_ext_header () {
    if [ ! -f ${IMAGE_ROOTFS}${includedir}/CL/cl_viv_vx_ext.h ]; then
        bbfatal "${includedir}/CL/cl_viv_vx_ext.h is missing from the image; OpenVX cannot build its EVIS kernels"
    fi
}
ROOTFS_POSTPROCESS_COMMAND:append:mx8mp-nxp-bsp = " check_vx_ext_header;"
