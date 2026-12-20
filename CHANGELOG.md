# Changelog

## [Unreleased]

- On the Tungsten700 SMARC the GPU is enabled without a display, and `publish-release.sh` refuses to publish a version that already exists.
- `image-edgefirst` is in `common/` and builds for the Tungsten700 SMARC: the NPU and video codecs are on by default, Ethernet comes back after a reboot, the SoC Ethernet port has a stable MAC address, and there is no wic image.
- On every Ezurio board, `/root` survives updates and SWUpdate verifies packages with CMS only.
- On every Ezurio board the SSH host key survives updates, and the image has `bash`, `git`, `ldd` and `ldconfig`.
- The repository holds one layer per silicon family: `common/` (`edgefirst-ezurio-common`, SWUpdate signing), `imx/` (`edgefirst-ezurio-imx`, the Nitrogen SMARC content) and `mediatek/` (`edgefirst-ezurio-mediatek`, the Tungsten700 SMARC on EZ BSP 5.0.107.1). The `edgefirst-ezurio` collection is gone.
- The `imx/` layer depends on `meta-edgefirst-imx/ara2`, which provides NXP's Ara-2 runtime 3.0 that the image installs.
- The image signing settings are in `edgefirst-swupdate-signing.bbclass`.
- The Neutron rproc and mailbox patches come from `meta-edgefirst-imx`; the headless DRM recipe and kernel fragment, the OpenVX header packaging and the `kernel-module-imx-gpu-viv` QA change moved there too.
- `/etc/os-release` takes the EdgeFirst release fields from `meta-edgefirst`.
- `packagegroup-edgefirst-runtime` installs NXP's Ara-2 runtime 3.0 and `edgefirst-ara2`.
- On the i.MX 8M Plus, `image-edgefirst` no longer installs `kernel-module-imx-gpu-viv` or copies its `galcore.ko` into the root filesystem: the kernel has the same `galcore` driver built in.
- Initial layer: `image-edgefirst`, `packagegroup-edgefirst-runtime`, GPU/NPU device-tree enablement for Nitrogen SMARC i.MX 8M Plus and i.MX 95 and the Neutron probe fix.
- The `common/`, `imx/` and `mediatek/` layers depend on version 1 or newer of the EdgeFirst layers they need.
