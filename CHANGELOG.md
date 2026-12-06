# Changelog

## Unreleased

- Initial project skeleton: vendor layer, branding, overlays, manifests, build and OTA tooling.
- Base updated to Android 16 (LineageOS 23.2).
- Project documentation standardized in English.
- Manifest restructured to `default.xml` plus `snippets/helio.xml`.
- Added `common_full_phone.mk` entry point.
- Builds are permanently vanilla: the GMS variant option and `gms.mk` were removed.
- Added a GSI build path for live whole-system testing: scripts/build-gsi.sh generates the helio_gsi_arm64 product (no GSI product exists in AxionOS or LineageOS in-tree) and builds system.img for a DSU boot; documented as unverified until the first build and as a test bed, not a daily driver.
- Added a live UI preview path that needs no full build: scripts/preview.sh builds only HelioParts, AxionParts and AxQuickLook and installs them on a device or emulator, and the README documents the app-level, Waydroid and DSU preview methods with their limits.
- Radical base change: HelioOS is now a fork of AxionOS. Six AxionAOSP repositories were forked to Koshary0 (android manifest, android_vendor_lineage, android_frameworks_base, android_packages_apps_AxionParts, android_device_axion_common, android_axion_sdk); the forked manifest repoints those projects to the forks, adds the HelioOS snippet (vendor/helio + hardware/dolby), and tracks AxionOS upstream for everything else. The forked vendor includes vendor/helio/config/common.mk, and sync.sh now initializes from Koshary0/android. Features are from now on added and modified directly in the forked source.
- Adopted AxionParts and the AxQuickLook service as-is from AxionAOSP (Essentials and Performance screens: QuickLook, App Spoofing, Ignore Window Secure, No storage restrict, App optimisation, Background Manager, Kernel Manager, RAM Plus), gated by TARGET_HELIO_EXCLUDE_AXIONPARTS. HelioOS ships no keybox or integrity module for the TrickyStore / Play Integrity Fix screens.
- Applied the cross-ROM study (LineageOS, crDroid, Evolution X, PixelOS, DerpFest, AlphaDroid, Infinity X, AxionOS): adopted AxThemePicker, AxWallpaperEffects, AxDiagnostics and GameSpace from AxionAOSP; added a performance config (dexpreopt speed-apps for Settings and HelioParts, speed-profile default compiler filter); AudioFX is now evicted by the Soong overrides pattern whenever Dolby is included; feature opt-out gates TARGET_HELIO_EXCLUDE_DOLBY/_BCR/_SANDBOX added.
- Adopted the AxionOS Sandbox as-is at the owner's direction: the manifest now syncs AxionAOSP's AxSandbox, AppLocker, and axion_sdk, and replaces frameworks/base with AxionAOSP's LineageOS 23.2 framework fork, which hosts the sandbox services in system_server. The hub's Sandbox entry opens the Axion app.
- Removed HelioSandbox, the managed-profile sandbox built into HelioParts, superseded by the AxionOS port; HelioParts' permission allowlist is trimmed back to the Device IDs requirements.
- Theming is now Material You dynamic color: removed the static HelioAccentOverlay RRO and the framework accent/background overrides so the system palette (including the Settings background) is derived from the wallpaper. The default orbit wallpaper yields the purple/blue brand palette on first boot.
- Added HelioSandbox: HelioOS's own managed-profile sandbox inside HelioParts (profile-owner provisioning, app cloning, launch, removal, and full profile removal), with its privileged-permission allowlist. Researched against the AxionOS/crDroid implementation, which requires frameworks/base forks and is therefore not used.
- Added Dolby Atmos through the hardware/dolby tree (LunarisDolby app, DAX3 libraries, DMS HAL service, Dolby Codec2 decoders), inherited from the HelioOS product config and linked from the Personalize hub. Device-side audio configuration steps are documented in the README.
- Added the HelioOS SELinux policy: HelioParts runs in a dedicated `helio_parts` domain (seapp_contexts by package and platform signature) whose only data grant is read/write on `system_data_file` for the SSAID store. Enforcing only, no permissive domains, no neverallow changes.
- Fixed the Device IDs store handling for Android Binary XML (ABX): Android 12+ writes settings files in ABX, so the SSAID store is now read and rewritten in whichever format the build actually uses, with byte-exact backup and restore.
- HelioParts hub expanded with the full personalization category set (Themes, Lockscreen, UI Features, Sound, AudioFX, Gestures, Buttons and power menu, Routines via system profiles, Performance, Battery, Multitasking, Display Engine via LiveDisplay, Diagnostics, Trust), each opening the corresponding LineageOS or AOSP settings screen.
- HelioParts gained a Device IDs screen: view the current Android ID and per-app SSAIDs, randomize or set custom IDs per app or device-wide, automatic backup of the original ID store, and named save/restore profiles.
- Added HelioParts: a top-level Personalize entry on the Settings homepage collecting HelioOS version info, call recording, updates, and wallpaper and accents.
- Silent call recording: the AOSP Dialer recorder is enabled for all regions via overlay (VOICE_CALL source, no announcement), and BCR 3.12 is bundled as a privileged system app for automatic recording.
- Boot animation is now selected by screen width with a 1080 fallback.
- Added the official device roster (`devices.json`, `DEVICES.md`), release tooling (`scripts/release.py`), key verification (`scripts/check_keys.py`), the `helio` build front-end, addon.d support, and GitHub issue and pull request templates.
