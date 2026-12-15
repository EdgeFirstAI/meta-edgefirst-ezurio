# Drops gpu-mali.dtbo from the overlays loaded at boot; the GPU is enabled in the base device tree.
KERNEL_DEVICETREE_OVERLAYS_AUTOLOAD:remove = "gpu-mali.dtbo"
