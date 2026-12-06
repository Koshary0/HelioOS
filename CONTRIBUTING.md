# Contributing to HelioOS

## Ground Rules

- All code, documentation, commit messages, and discussions in this project are in English.
- Keep files functional. Do not add explanatory comments that restate what the code already says.
- Every change must build, or must be clearly marked as a work in progress in the pull request description.

## Authorship

- Never rewrite the authorship of code taken from another project.
- Cherry-picks must preserve the original author and commit message, with changes noted in the commit body.
- Every file taken from AOSP, LineageOS, or any other project keeps its original license header and notices.

## Commit Conventions

- One logical change per commit.
- Commit subjects use the format `<area>: <imperative summary>`, for example `vendor: add OTA configuration` or `manifest: track lineage-23.2`.
- Commit bodies explain why the change is needed, not what the diff already shows.

## Device Support

- A device becomes official only when its full source set (device tree, kernel, vendor) is publicly available and linked from the release notes.
- Kernel source must be published with every build, as required by GPLv2.
- Maintainers are responsible for testing boot, telephony, camera, and OTA updates before a release is marked stable.

## Pull Requests

- Target the `main` branch.
- Describe what was tested and on which device, or state explicitly that the change is untested.
- Do not include signing keys, certificates, or any private credentials.

## Overlays

- Static values that must be applied at build time live under
  `vendor/helio/overlay/common/`, in the path of their target package.
- Values that must not be packaged as runtime resource overlays belong
  in a dedicated non-RRO location; ask in the pull request if unsure.
- Runtime resource overlays for HelioOS features are separate packages
  under `vendor/helio/overlay/rro/`, one package per feature.

## SELinux

- Never add a permissive domain and never work around a neverallow.
- New access goes to the narrowest domain and type that implements the
  feature; prefer a dedicated domain over widening `system_app`.
- Every policy change must name the denial or the documented platform
  behavior it addresses.
