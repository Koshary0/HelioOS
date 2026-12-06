# HelioOS

HelioOS is a custom Android distribution based on Android 16 and LineageOS 23.2. It is a device-agnostic project: any device with a LineageOS-compatible device tree, kernel source, and vendor blobs can be built with it.

> HelioOS is a working name and may change before the first stable release.

## Overview

HelioOS ships as a vendor layer (`vendor/helio`) that is merged into a LineageOS source tree at build time. The layer provides the project identity, branding, accent overlays, build properties, and OTA update configuration, while the Android platform itself comes from LineageOS.

| Item | Value |
|---|---|
| Android version | 16 |
| Base | LineageOS 23.2 |
| Vendor path | `vendor/helio` |
| Build properties | `ro.helio.*` |
| Accent palette | Violet `#7C3AED` to blue `#2563EB` on black |

## Repository Layout

| Path | Contents |
|---|---|
| `manifest/helio.xml` | Local manifest that adds `vendor/helio` to a LineageOS tree |
| `manifest/examples/` | Per-device local manifest examples and a generic template |
| `vendor/helio/config/` | Build, version, package, and OTA configuration |
| `vendor/helio/overlay/` | Framework resource overlays and the RRO accent overlay |
| `vendor/helio/bootanimation/` | Default boot animation (1080x2400, replaceable per device resolution) |
| `vendor/helio/branding/` | Project logo in color, white, and black variants |
| `products/templates/` | Generic product makefile template for new devices |
| `products/examples/` | Complete worked product example (rosemary) |
| `scripts/` | Environment setup, sync, build, signing key, and OTA tooling |
| `ota/examples/` | Example OTA metadata in LineageOS Updater format |

## Requirements

- 64-bit Linux (Ubuntu 22.04 or 24.04 recommended)
- At least 32 GB of RAM (64 GB recommended)
- At least 400 GB of free disk space
- A reliable internet connection for the initial source sync

## Getting Started

Sync the source tree with the provided script:

```bash
bash scripts/setup-env.sh
bash scripts/sync.sh
```

Or perform the same steps manually:

```bash
mkdir -p ~/android/helio
cd ~/android/helio
repo init -u https://github.com/LineageOS/android.git -b lineage-23.2 --git-lfs
mkdir -p .repo/local_manifests
cp manifest/helio.xml .repo/local_manifests/helio.xml
repo sync -c -j$(nproc --all)
```

The branch passed to `repo init` must match the branch of every device tree used in the build. When moving to a newer LineageOS branch, update the branch and every `revision` value in the manifest examples in the same change.

## Adding a Device

1. Copy `manifest/examples/TEMPLATE.xml` to `.repo/local_manifests/<device>.xml` and replace the `VENDOR`, `DEVICE`, `PLATFORM`, and `ORG` placeholders with the values of the device trees, or use a ready-made example from `manifest/examples/` when one exists.
2. Copy `products/templates/helio_device.mk.template` into the device tree as `helio_<device>.mk`, replace the placeholder values, and register it in the device tree `AndroidProducts.mk` as shown in `products/examples/`.
3. Build the device with `bash scripts/build.sh <device>`.

## Building

```bash
bash scripts/build.sh <device>
```

Or manually, from the root of the source tree:

```bash
source build/envsetup.sh
lunch helio_<device>-userdebug
mka bacon
```

The flashable ZIP is produced in `out/target/product/<device>/`.

## Signing Keys

```bash
bash scripts/generate-keys.sh ~/android/helio
```

Keys are generated in `~/.android-certs/helio/` and must never be committed to this repository. For official releases, set `PRODUCT_DEFAULT_DEV_CERTIFICATE` to the generated `releasekey`.

## OTA Updates

After building a ZIP for a device:

```bash
python3 scripts/ota.py out/target/product/<device>/<file>.zip <device>
```

This creates or updates `ota/<device>.json` in LineageOS Updater format. Upload the ZIP to the download location matching the `url` value in the generated file. The updater endpoint exposed to builds is configured through `ro.helio.updater.url` in `vendor/helio/config/ota.mk`.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) for contribution rules, commit conventions, and authorship requirements.

## License

See [NOTICE.md](NOTICE.md) for licensing, trademark, and credit requirements. Kernel sources for every supported device are licensed under GPLv2 and are published with each release.
