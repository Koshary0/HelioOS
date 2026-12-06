# Changelog

## Unreleased

- Initial project skeleton: vendor layer, branding, overlays, manifests, build and OTA tooling.
- Base updated to Android 16 (LineageOS 23.2).
- Project documentation standardized in English.
- Manifest restructured to `default.xml` plus `snippets/helio.xml`.
- Added `common_full_phone.mk` entry point.
- Builds are permanently vanilla: the GMS variant option and `gms.mk` were removed.
- Boot animation is now selected by screen width with a 1080 fallback.
- Added the official device roster (`devices.json`, `DEVICES.md`), release tooling (`scripts/release.py`), key verification (`scripts/check_keys.py`), the `helio` build front-end, addon.d support, and GitHub issue and pull request templates.
