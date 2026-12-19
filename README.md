# meta-edgefirst-ezurio

EdgeFirst changes for Ezurio boards, one layer per silicon family. It sits on top of [meta-edgefirst](https://github.com/EdgeFirstAI/meta-edgefirst) and the silicon repository for the board, and is built through the [EdgeFirstAI/yocto](https://github.com/EdgeFirstAI/yocto) branches for Ezurio. Ezurio's own layers are used unmodified.

| Layer | Collection | Depends on | Series | Boards |
|-------|------------|------------|--------|--------|
| `common/` | `edgefirst-ezurio-common` | `edgefirst-foundation`, `summit-som` | scarthgap, walnascar | all |
| `imx/` | `edgefirst-ezurio-imx` | `edgefirst-ezurio-common`, `edgefirst-imx`, `edgefirst-imx-ara2`, `summit-som` | walnascar | Nitrogen SMARC i.MX 8M Plus and i.MX 95 (`edgefirst-ezurio-6.16.0.27`) |
| `mediatek/` | `edgefirst-ezurio-mediatek` | `edgefirst-ezurio-common`, `edgefirst-mediatek`, `summit-som` | scarthgap | Tungsten700 SMARC, MediaTek Genio 700 (`edgefirst-ezurio-5.0.107.1`) |

## common/

The image, release identity and SWUpdate signing shared by every Ezurio board.

`image-edgefirst` follows Ezurio's `image-summitsom-weston` and produces the same outputs with the same A/B SWUpdate layout: a `.swu` on every board, and on the i.MX boards also `.wic.bz2` and `.wic.bmap`. It replaces `packagegroup-summit-dvk` and `packagegroup-summit-camera` (which pull in all of GStreamer) with `packagegroup-edgefirst-runtime`, which each family layer defines. GStreamer, NNStreamer and ONNX are not installed.

`edgefirst-persist-root` bind-mounts `/perm/root` over root's home directory at boot, so it survives updates, including `~/.ssh/authorized_keys`; an update otherwise resets everything under `/rw`. The first boot of an image with it copies the current home directory to `/perm/root`, so the home directory from before the update that introduces it is not carried over. If that copy fails, root's home stays in `/rw` for that boot and the copy is tried again on the next boot.

The `dropbear` append keeps the SSH host key in `/perm/etc/dropbear`, so SSH clients see the same key after an update. The first boot of an image with it creates a new key there.

`image-edgefirst` also installs `bash`, `git`, `ldd` and `ldconfig`.

`summit-update` installs the EdgeFirst root certificate for SWUpdate on signed builds, and `os-release` names the image as an EdgeFirst build through Ezurio's machine overrides.

Signing:

- The signing variables: `EDGEFIRST_CERT_PATH` (the EdgeFirst CA directory the image trusts), `EDGEFIRST_SIGNING_CERT_PATH` (where the `.swu` signing material comes from; defaults to the same directory), `EDGEFIRST_SIGNING_VENDOR ?= "ezurio"` and `EDGEFIRST_SIGNING_LEAF`. With `EDGEFIRST_CERT_PATH` empty the build is an unsigned development image.
- `edgefirst-swupdate-signing.bbclass`: an image inherits it to sign its `.swu` with the vendor leaf.
- A `swupdate` append that builds signature checking in for signed builds, with CMS as the only signature algorithm, under `dynamic-layers/swupdate/` so the layer also parses where `meta-swupdate` is not in the build.

## imx/

`packagegroup-edgefirst-runtime` for the Nitrogen SMARC boards: TFLite with the VX (i.MX 8M Plus) or Neutron (i.MX 95) delegate, V4L2 and libcamera, the Ara-2 runtime, `edgefirst-client` and `edgefirst-profiler`. NXP's TFLite Python binding is left out. An `image-edgefirst` append fails the i.MX 8M Plus build if the OpenVX EVIS kernel header is missing from the root filesystem.

| Change | Reason |
|---|---|
| `0001-…-imx8mp-enable-gpu-npu-nodes.patch` | The GPU, VPU and NPU device-tree nodes are `disabled` in the default Nitrogen i.MX 8M Plus device tree, so `galcore` finds no device |
| `0002-…-imx95-enable-neutron-npu.patch` | The Neutron nodes are `disabled` in the default Nitrogen i.MX 95 device tree |
| `0071-…-enable-device-tree-links.patch` | Ezurio's CSI-2 receiver patch leaves the sensor link disabled, so no camera can stream |
| `edgefirst-headless-drm.cfg` on i.MX 95 | VGEM gives the Mali userspace a render node on a headless unit |
| `FIT_KERNEL_COMP_ALG = "none"` on i.MX 8M Plus | The deployed bootloader may lack ZSTD support |
| `KERNEL_DEVICETREE:remove` of the Neutron overlay on i.MX 95 | The nodes are enabled in the base device tree instead |

The device-tree patches are applied by `do_patch:append`, because Ezurio copies its device trees over the kernel tree after the normal patch step. The Neutron driver patches come from `meta-edgefirst-imx`, selected by kernel version.

## mediatek/

`packagegroup-edgefirst-runtime` for the Tungsten SMARC boards: TFLite with the Neuron delegate and the NeuroPilot runtime, the Mali GPU with OpenCL, the MediaTek video codecs and camera ISP, `edgefirst-client` and `edgefirst-profiler`.

| Change | Reason |
|---|---|
| `edgefirst-stable-mac` | A unit without a MAC address in its e-fuse gets a random address for the SoC Ethernet port from the kernel on every boot. A udev rule gives that port a stable, locally administered address derived from the eMMC CID and the port's device path, which survives updates and reinstalls; an e-fuse address is used unchanged. `10-edgefirst-soc-ethernet.link` matches only that port and sets `MACAddressPolicy=none`, because systemd's `persistent` policy in Ezurio's `99-default.link` would otherwise assign an address from the machine ID first, and the machine ID is regenerated when the board is reinstalled. Other interfaces keep Ezurio's policy; the carrier's USB Ethernet adapter reports its random address as permanent and gets a new one on every boot |
| Ethernet PHY node without `reg` (`summit-device-trees`) | The KSZ9031 answers at MDIO address 7 after a power-on and at address 5 after a warm reset; with a fixed address the Ethernet port stays down after every reboot, including the one that ends an update. Without `reg`, the kernel scans the bus and binds the node to the PHY it finds |
| GPU node enabled (`summit-device-trees`) | Ezurio disables the Mali GPU in the module device tree and enables it only in the display overlays (`hdmi`, `dp`, `edp`, `dsi0-7`, `dsi0-10`). The module device tree enables it instead, so the GPU works on a board without a display whatever `conf` lists |
| `conf` in the U-Boot environment (`u-boot-summit-mt83xx`) | Ezurio ships the APUSYS and video codec nodes as overlays that U-Boot applies only when they are listed in `conf`. The default environment lists the DVK configuration with the `apusys` and `video` overlays. An update writes this default environment and then carries the running `conf` over, so a board keeps its selection and a board without one gets this default |
| `summit-set-mode` | Ezurio's overlay selector, which `packagegroup-summit-dvk` would bring in. `set-mode +hdmi` adds an overlay and `set-mode -hdmi` removes one, then reboots. `set-mode default` and `set-mode <overlay>` replace the whole list, which also drops `apusys` and `video` and with them the NPU and the hardware codecs. With no overlay selected, `set-mode` stores the DVK configuration alone rather than an empty `conf`, so an update keeps that selection too |
| `mt320-sdio-firmware` removed from Ezurio's combo radio packages | Ezurio's connectivity release 14.56.0.3 does not publish it, so the build cannot fetch it |

## Publishing

`scripts/publish-release.sh` publishes a signed release to `repo.edgefirst.ai/ezurio`.
