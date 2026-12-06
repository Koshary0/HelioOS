# HelioOS

HelioOS is a custom Android distribution based on Android 16. It is a fork of AxionOS (itself based on LineageOS 23.2): the AxionOS source is forked, modified directly, and extended with HelioOS features. It is a device-agnostic project: any device with a compatible device tree, kernel source, and vendor blobs can be built with it.

> HelioOS is a working name and may change before the first stable release.

## Overview

HelioOS is built from its own forks of the AxionOS source tree. The manifest lives in `Koshary0/android` (a fork of `AxionAOSP/android`): the projects HelioOS modifies directly point at HelioOS forks, everything else tracks AxionOS upstream, and the HelioOS additions (this repository, checked out at `vendor/helio`) are added by the manifest's `snippets/helio.xml`. Feature work happens in the forked source itself, not in an overlay layer.

| Item | Value |
|---|---|
| Android version | 16 |
| Base | AxionOS (LineageOS 23.2), forked |
| Vendor path | `vendor/helio` |
| Build properties | `ro.helio.*` |
| Accent palette | Violet `#7C3AED` to blue `#2563EB` on black |

## Repository Layout

| Path | Contents |
|---|---|
| `manifest/default.xml` | Project manifest entry point (remotes and snippet includes) |
| `manifest/snippets/helio.xml` | HelioOS snippet: project additions and future fork replacements |
| `manifest/helio.xml` | Local manifest shortcut that adds `vendor/helio` to a stock LineageOS tree |
| `manifest/examples/` | Per-device local manifest examples and a generic template |
| `vendor/helio/config/` | Build, version, package, and OTA configuration |
| `vendor/helio/build/` | In-tree build front-end (`helio` envsetup function) |
| `vendor/helio/prebuilt/` | Files copied verbatim into builds (addon.d backup script, bundled apps) |
| `vendor/helio/packages/` | HelioOS app sources (HelioParts, the Personalize settings hub) |
| `vendor/helio/sepolicy/` | HelioOS SELinux policy (dedicated `helio_parts` domain) |
| `vendor/helio/overlay/` | Framework resource overlays and the RRO accent overlay |
| `vendor/helio/bootanimation/` | Default boot animation (1080x2400, replaceable per device resolution) |
| `vendor/helio/branding/` | Project logo in color, white, and black variants |
| `products/templates/` | Generic product makefile template for new devices |
| `products/examples/` | Complete worked product example (rosemary) |
| `scripts/` | Environment setup, sync, build, signing key, and OTA tooling |
| `ota/` | Per-device OTA metadata (`<codename>.json`), served to the Updater |
| `ota/examples/` | Example OTA metadata and per-device changelog files |
| `devices.json` | Machine-readable roster of officially supported devices |
| `DEVICES.md` | Human-readable roster of officially supported devices |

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
repo init -u https://github.com/Koshary0/android.git -b lineage-23.2 --git-lfs
repo sync -c -j$(nproc --all)
```

The branch passed to `repo init` must match the branch of every device tree used in the build. No local manifest is needed: the HelioOS manifest fork already carries the HelioOS snippet.

## Adding a Device

1. Copy `manifest/examples/TEMPLATE.xml` to `.repo/local_manifests/<device>.xml` and replace the `VENDOR`, `DEVICE`, `PLATFORM`, and `ORG` placeholders with the values of the device trees, or use a ready-made example from `manifest/examples/` when one exists.
2. Copy `products/templates/helio_device.mk.template` into the device tree as `helio_<device>.mk`, replace the placeholder values, and register it in the device tree `AndroidProducts.mk` as shown in `products/examples/`.
3. Build the device with `bash scripts/build.sh <device>`.

## Personalize Hub

HelioParts (`vendor/helio/packages/HelioParts`) is a small privileged app
that adds a top-level **Personalize** entry to the Settings homepage,
using the same Settings homepage injection mechanism as LineageParts.
It collects the HelioOS-only surface in one place: HelioOS version,
device and build type read live from the `ro.helio.*` properties, call
recording (BCR), system updates (Updater), wallpaper and accents, and
the project page.

The hub mirrors the category layout users expect from a ROM
personalization menu: Themes, Lockscreen, UI Features (status bar and
network traffic), Sound and AudioFX, Gestures, Buttons and power menu,
Routines (LineageOS system profiles), Performance (charging control),
Battery, Multitasking (launcher and recents), Display Engine
(LiveDisplay), Diagnostics, and Trust. Each entry opens the real
LineageOS or AOSP settings screen that implements the feature, resolved
through the official LineageParts settings actions, with a graceful
fallback message on devices where a screen is unavailable.

Its Device IDs screen shows the current Android ID and every installed
app's per-app Android ID (SSAID), and can randomize or set a custom ID
for a single app or for all apps at once. The original SSAID store is
backed up automatically before the first change, named profiles of the
full ID set can be saved and re-applied, and changes take full effect
after a reboot. HelioParts runs as the system user to access the SSAID
store at `/data/system/users/0/settings_ssaid.xml`. Because it is a separate app, HelioOS does not fork
the LineageOS Settings app, which keeps rebasing onto new LineageOS
versions simple.

## Sandbox (AxionOS, as-is)

At the project owner's direction, HelioOS ships the AxionOS Sandbox
**unchanged**: the AxSandbox app (`com.android.axion.sandbox`), the
AppLocker app, and the axion_sdk libraries are synced from AxionAOSP
at their `lineage-23.2` branches, and the Personalize hub links to the
app as-is.

This has one structural consequence, which is deliberate and
documented here: the sandbox's core services run inside
system_server, so the manifest replaces `frameworks/base` with
AxionAOSP's fork of the LineageOS 23.2 frameworks/base (the same way
AxionOS's own manifest does it, and the same implementation crDroid
ships). HelioOS therefore tracks Axion's framework fork, including
its other framework-level changes, instead of the stock LineageOS
frameworks/base. LineageOS framework updates reach HelioOS through
Axion's merges of the lineage-23.2 branch.

HelioOS's own managed-profile sandbox (HelioSandbox) was removed when
this port was adopted, so the ROM ships exactly one sandbox.

## AxionParts and QuickLook

The Essentials and Performance screens from AxionOS come with the
base: **AxionParts** (`com.android.axion.axionparts`) syncs from the
HelioOS fork of AxionParts, so it can be modified directly, and the
**AxQuickLook** service syncs from AxionAOSP. Both are
gated by `TARGET_HELIO_EXCLUDE_AXIONPARTS`. They build on the
axion_sdk libraries and the Axion frameworks/base fork that HelioOS
already syncs, and they keep their own Settings entry next to
HelioParts' Personalize hub, which remains the home of the
HelioOS-specific features (Device IDs, Sandbox and Dolby links,
version info).

What this brings: QuickLook, GameSpace (also in the product package
list), App Spoofing, Ignore Window Secure, No storage restrict,
App optimisation (dexopt), Background Manager, Kernel Manager, and
RAM Plus. Kernel Manager and RAM Plus only take effect on devices
whose kernel and zram configuration support them.

Two AxionParts entries need a note: TrickyStore and Play Integrity
Fix are management screens for external components. HelioOS ships
the screens with AxionParts, unchanged, but ships no keybox and no
integrity module; those remain the device owner's own addition.

## Adopted From Other ROMs

HelioOS is continuously studied against other ROM projects (research
notes are kept with the project). Adopted so far, all from sources
already trusted by this tree:

- **AxThemePicker, AxWallpaperEffects, AxDiagnostics, GameSpace**
  (AxionAOSP, `lineage-23.2`): the hub's Themes entry opens
  AxThemePicker and its Diagnostics entry opens AxDiagnostics.
- **Performance configuration** in the style shared by LineageOS,
  Evolution X, and DerpFest: `Settings` and HelioParts join the
  dexpreopt speed-apps list, and the default dexpreopt compiler
  filter is pinned to `speed-profile`. There are no scrolling or
  fling "tweak" properties; every studied ROM gets its smoothness
  from dexpreopt and compiler filters, and so does HelioOS.
- **Package removal by Soong `overrides`**: the mechanism DerpFest
  and PixelOS use (no studied ROM uses a package-removal list).
  `HelioRemovePackages` evicts AudioFX whenever Dolby is included,
  the same replacement PixelOS's Dolby performs.
- **Per-feature opt-out gates** in the crDroid style:
  `TARGET_HELIO_EXCLUDE_DOLBY`, `TARGET_HELIO_EXCLUDE_BCR`, and
  `TARGET_HELIO_EXCLUDE_SANDBOX` let a device tree drop a feature
  cleanly at build time.

## Design Principle

HelioOS does not design its own UI or UX. The look and feel is the
stock experience, exactly as in any other ROM: LineageOS/AOSP
defaults plus the adopted apps as they ship upstream. This project
only adds and modifies apps, features, and settings.

## Look and Theming

HelioOS does not fork the Settings app. The settings experience is the
stock Android 16 design that ships with LineageOS 23.2: grouped,
rounded category cards on the homepage, with the Personalize entry
injected by HelioParts as a regular homepage entry.

Theming is Material You dynamic color, driven by the wallpaper:

- No HelioOS overlay overrides the system accent or background colors
  anymore. Earlier static accent overlays were removed on purpose so
  nothing fights the dynamic palette.
- The default wallpaper is the HelioOS orbit artwork, so a fresh
  install derives a purple/blue dynamic palette from it and still
  looks branded out of the box.
- Changing the wallpaper re-derives the whole system palette,
  including the Settings background tint and HelioParts, which uses
  the device-default settings theme and follows dynamic color like
  the rest of the system.
- Users who prefer a fixed color can pick a preset in Wallpaper &
  style; dynamic color then follows that choice instead.

## SELinux Policy

HelioOS ships its own SELinux policy in `vendor/helio/sepolicy/`,
registered through `SYSTEM_EXT_PRIVATE_SEPOLICY_DIRS`. The policy is
enforcing-only: HelioOS never sets permissive domains and never
weakens platform neverallow rules.

- HelioParts runs in a dedicated domain, `helio_parts`, assigned by
  package name and platform signature in `seapp_contexts`, instead of
  the shared `system_app` domain.
- The only data access the domain receives is read/write on
  `system_data_file` files, which is what the Device IDs feature needs
  to reach the SSAID store (`settings_ssaid.xml`). Directory traversal
  is already granted to all domains by the platform policy.
- The SSAID store is deliberately not relabeled: it is owned and
  rewritten by the SettingsProvider inside `system_server`, and a
  custom label would not survive file recreation without type
  transition rules. Access is granted to the domain, not by moving
  the file.
- BCR runs in the stock `priv_app` domain; it needs no extra policy.

## Dolby Atmos

Dolby Atmos is integrated through the `hardware/dolby` tree (added by
the HelioOS manifest snippet), which provides the LunarisDolby control
app (`org.lunaris.dolby`), the DAX3 software processing libraries, the
Dolby DMS HAL service, and Dolby Codec2 decoders for AC-3, E-AC-3, and
AC-4. `vendor/helio/config/dolby.mk` inherits the tree's product
configuration when the tree is present. Software DAP is the default;
set `USE_HWDAP := true` before the HelioOS config is included to use
hardware DAP on devices that provide it.

Device maintainers must complete three device-side steps, which cannot
live in this generic layer:

1. Add `<Include href="media_codecs_dolby_audio.xml" />` to the
   device's vendor media codecs configuration.
2. Register the Dolby DAP effect (`libswdap`, or `libhwdap` for
   hardware DAP) in the device's `audio_effects.xml`.
3. On MediaTek devices, allow the DMS HAL to read MediaTek audio
   properties in the device sepolicy (`hal_dms_default.te`):
   `get_prop(hal_dms_default, vendor_mtk_audio_prop)`

## Call Recording

HelioOS builds are vanilla and use the AOSP Dialer, which never plays a
recording announcement to the other party (that announcement is a Google
Dialer behavior). Two silent recording paths are provided:

- The Dialer's built-in recorder is enabled for all regions through a
  resource overlay (`call_recording_enabled`), using the `VOICE_CALL`
  audio source so both sides of the call are captured where the device
  audio HAL supports it.
- [BCR](https://github.com/chenxiaolong/BCR) 3.12 by chenxiaolong is
  bundled as a privileged system app with its official privileged
  permissions, for automatic recording of every call. BCR has no network
  permission and stores recordings locally. Call recording laws differ by
  country; the user of the device is responsible for complying with them.

## Base: An AxionOS Fork

HelioOS is a fork of AxionOS, not a vendor layer over a stock tree.
The fork set is deliberately small and grows only when a project
needs direct modification:

| Fork (Koshary0) | Upstream (AxionAOSP) | Role |
|---|---|---|
| `android` | `android` | Manifest: repoints the forks below and adds the HelioOS snippet |
| `android_vendor_lineage` | `android_vendor_lineage` | ROM vendor configuration; includes `vendor/helio/config/common.mk` |
| `android_frameworks_base` | `android_frameworks_base` | Framework features |
| `android_packages_apps_AxionParts` | `android_packages_apps_AxionParts` | Essentials and Performance screens |
| `android_device_axion_common` | `android_device_axion_common` | Common device configuration |
| `android_axion_sdk` | `android_axion_sdk` | Axion SDK libraries |

Every other project tracks AxionOS upstream unchanged. Keeping the
fork set small keeps upstream merges cheap: AxionOS and LineageOS
updates flow in through the unmodified projects, and only the forks
above need a merge when their upstream moves.

This repository (`vendor/helio`) holds the HelioOS additions that do
not belong in an AxionOS project: HelioParts with the Device IDs
feature, BCR call recording, the Dolby configuration, OTA data, the
device roster, and the build and release scripts.

## Live UI Preview Without a Full Build

The parts of HelioOS whose interface anyone ever sees live in apps,
so the interface can be exercised live without building or flashing
the whole ROM:

- **App-level builds.** After a source sync, build only the UI apps
  and install them on a running device or emulator:

  ```bash
  bash scripts/preview.sh lineage_rosemary-userdebug
  ```

  This builds HelioParts, AxionParts, and AxQuickLook in minutes
  instead of hours. On an emulator image you control, the APKs can
  also be pushed into the system image for full privileged behavior.
  On a phone already running AxionOS, AxionParts cannot be replaced
  in place (signature mismatch with the installed copy), but new
  packages such as HelioParts install normally for a UI walkthrough;
  privileged actions stay inactive there.
- **Waydroid (PC).** Waydroid runs a real Android userspace
  (LineageOS-based) in a Linux container and boots in seconds;
  `waydroid app install <apk>` runs the built apps live on the
  desktop. The Android version differs from HelioOS, so it previews
  app interfaces, not the Android 16 system UI.
- **DSU (device).** Once a GSI build exists, Dynamic System Updates
  boots it as a temporary guest system on the device itself: the
  full HelioOS interface runs live, and a reboot returns to the
  installed system untouched. DSU Sideloader provides a guided flow.

System-level surfaces (SystemUI, the framework) are not apps and
cannot be previewed this way; they need a GSI boot via DSU or a
flashed build.

## GSI Build for Live Testing

HelioOS can be built as a Generic System Image so the full interface
can be tried live on a device before any device-specific build:

```bash
bash scripts/build-gsi.sh
```

The script generates a minimal GSI product (`helio_gsi_arm64`, under
`device/helio/gsi` in the source tree) that inherits the AxionOS
product configuration, builds `system.img`, and prints the DSU
instructions: install DSU Sideloader on the device, pick the image,
and reboot into the temporary DSU session; a normal reboot returns
to the installed system untouched.

Two honest limits: neither AxionOS nor LineageOS ships a GSI product
in-tree, so this product definition is HelioOS's own and is
unverified until the first build runs; and a GSI runs on the
device's existing vendor, so it is an interface and feature test
bed, not a daily-driver build (radio, camera, and other
hardware paths depend on the device vendor and kernel).

## Building

```bash
bash scripts/build.sh <device>
```

Inside a synced tree, the build front-end provides the same flow:

```bash
source build/envsetup.sh
source vendor/helio/build/envsetup.sh
helio <device> userdebug
```

Build type defaults to `UNOFFICIAL` and is a make variable
(`HELIO_BUILD_TYPE`) that a device product file or the environment may
override; it is stamped into the build properties and the version display
string. All HelioOS builds are vanilla: no Google apps or Google services
are included, and there is no GMS variant.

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

Keys are generated in `vendor/helio-priv/keys/` inside the source tree.
That directory is git-ignored and its contents must never be committed.
The key set is `releasekey`, `platform`, `shared`, `media`,
`networkstack`, `verity`, `otakey`, `testkey`, `sdk_sandbox`,
`bluetooth`, and `nfc`. Verify a key directory at any time:

```bash
python3 scripts/check_keys.py vendor/helio-priv/keys
```

For official releases, set `PRODUCT_DEFAULT_DEV_CERTIFICATE` to the
generated `releasekey`.

## OTA Updates

After building a ZIP for a device, assemble the release metadata:

```bash
python3 scripts/release.py out/target/product/<device>/<file>.zip <device> --maintainer "<name>" --oem "<oem>" --device-name "<device name>"
```

This updates `ota/<device>.json` in LineageOS Updater format (extended
with maintainer, OEM, device name, and build type fields) and creates a
changelog stub when none exists. Per-device changelogs follow the
`ota/examples/changelog_<device>.txt` format. Upload the ZIP to the
download location matching the `url` value in the generated file. The
updater endpoint exposed to builds is configured through
`ro.helio.updater.url` in `vendor/helio/config/ota.mk`, which resolves to
`ota/<codename>.json` in this repository. A device becomes official when
its entry is added to `devices.json` and `DEVICES.md` together with its
OTA metadata.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) for contribution rules, commit conventions, and authorship requirements.

## License

See [NOTICE.md](NOTICE.md) for licensing, trademark, and credit requirements. Kernel sources for every supported device are licensed under GPLv2 and are published with each release.
