DESCRIPTION = "EdgeFirst image for Ezurio SMARC modules"

FILESEXTRAPATHS:prepend := "${SUMMIT_SOM_LAYERDIR}/recipes-summit/images/files/nomcu:${SUMMIT_SOM_LAYERDIR}/recipes-summit/images/files:"

inherit image-summitsom-gen ${@oe.utils.ifelse('mtk' in (d.getVar('OVERRIDES') or '').split(':'), '', 'image-summitsom-sd-gen')} image-summitsom-swu-gen

IMAGE_FEATURES += "splash hwcodecs weston"

inherit edgefirst-swupdate-signing

IMAGE_INSTALL += "\
    packagegroup-summit-basic \
    packagegroup-summit-diag \
    packagegroup-edgefirst-runtime \
    edgefirst-persist-root \
    bash \
    git \
    ldd \
    ldconfig \
    "
