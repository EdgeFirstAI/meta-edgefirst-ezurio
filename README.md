# meta-edgefirst-ezurio

EdgeFirst changes for Ezurio boards, one layer per silicon family. It sits on top of [meta-edgefirst](https://github.com/EdgeFirstAI/meta-edgefirst) and the silicon repository for the board, and is built through the [EdgeFirstAI/yocto](https://github.com/EdgeFirstAI/yocto) branches for Ezurio. Ezurio's own layers are used unmodified.

| Layer | Collection | Depends on | Series | Boards |
|-------|------------|------------|--------|--------|
| `common/` | `edgefirst-ezurio-common` | `edgefirst-foundation` | scarthgap, walnascar | all |
| `imx/` | `edgefirst-ezurio-imx` | `edgefirst-ezurio-common`, `edgefirst-imx`, `edgefirst-imx-ara2`, `summit-som` | walnascar | Nitrogen SMARC i.MX 8M Plus and i.MX 95 (`edgefirst-ezurio-6.16.0.27`) |
| `mediatek/` | `edgefirst-ezurio-mediatek` | `edgefirst-ezurio-common`, `edgefirst-mediatek`, `boundary-layer` | scarthgap | Tungsten700 SMARC, MediaTek Genio 700 (`edgefirst-ezurio-tungsten-v25.1`) |

## common/

SWUpdate signing shared by every Ezurio board:

- The signing variables: `EDGEFIRST_CERT_PATH` (the EdgeFirst CA directory the image trusts), `EDGEFIRST_SIGNING_CERT_PATH` (where the `.swu` signing material comes from; defaults to the same directory), `EDGEFIRST_SIGNING_VENDOR ?= "ezurio"` and `EDGEFIRST_SIGNING_LEAF`. With `EDGEFIRST_CERT_PATH` empty the build is an unsigned development image.
- `edgefirst-swupdate-signing.bbclass`: an image inherits it to sign its `.swu` with the vendor leaf.
- A `swupdate` append that builds signature checking in for signed builds, under `dynamic-layers/swupdate/` so the layer also parses where `meta-swupdate` is not in the build.

## imx/

`image-edgefirst` follows Ezurio's `image-summitsom-weston` and produces the same outputs (`.wic.bz2`, `.wic.bmap`, `.swu`) with the same A/B SWUpdate layout. It replaces `packagegroup-summit-camera` (which pulls in all of GStreamer) with `packagegroup-edgefirst-runtime`: TFLite with the VX (i.MX 8M Plus) or Neutron (i.MX 95) delegate, V4L2 and libcamera, the Ara-2 runtime, `edgefirst-client` and `edgefirst-profiler`. GStreamer, NNStreamer and ONNX are not installed, and NXP's TFLite Python binding is left out.

| Change | Reason |
|---|---|
| `0001-…-imx8mp-enable-gpu-npu-nodes.patch` | The GPU, VPU and NPU device-tree nodes are `disabled` in the default Nitrogen i.MX 8M Plus device tree, so `galcore` finds no device |
| `0002-…-imx95-enable-neutron-npu.patch` | The Neutron nodes are `disabled` in the default Nitrogen i.MX 95 device tree |
| `0071-…-enable-device-tree-links.patch` | Ezurio's CSI-2 receiver patch leaves the sensor link disabled, so no camera can stream |
| `edgefirst-headless-drm.cfg` on i.MX 95 | VGEM gives the Mali userspace a render node on a headless unit |
| `FIT_KERNEL_COMP_ALG = "none"` on i.MX 8M Plus | The deployed bootloader may lack ZSTD support |
| `KERNEL_DEVICETREE:remove` of the Neutron overlay on i.MX 95 | The nodes are enabled in the base device tree instead |

The device-tree patches are applied by `do_patch:append`, because Ezurio copies its device trees over the kernel tree after the normal patch step. The Neutron driver patches come from `meta-edgefirst-imx`, selected by kernel version.

`summit-update` installs the EdgeFirst root certificate for SWUpdate on signed builds, and `os-release` names the image as an EdgeFirst build through Ezurio's machine overrides.

## mediatek/

Two U-Boot appends drop `gpu-mali.dtbo` from the Tungsten700 boot: Boundary's `boot.cmd` and `KERNEL_DEVICETREE_OVERLAYS_AUTOLOAD` ask for it, but MediaTek only builds that overlay for mt8365, and the GPU is enabled in the base device tree.

## Publishing

`scripts/publish-release.sh` publishes a signed Nitrogen release to `repo.edgefirst.ai/ezurio`.
