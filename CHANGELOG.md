# Changelog

All notable changes to **an-sdk-android-demo** (AntiNude Android demo app)
are documented here.

Demo versions track the SDK release the demo is built against.

## [0.9.0] — 2026-05-25

### Changed
- JitPack coordinate pinned to
  `com.github.AntiNude:an-sdk-android:0.9.0` (was `main-SNAPSHOT`).
  Reproducible builds — Gradle no longer pulls whatever happens to be on
  `main` at the time of resolve.
- `versionCode` 2 → 9, `versionName` `0.2.0` → `0.9.0`, aligned with the
  SDK release.
- README: bump version refs, fix the `AN_BASE_URL` example
  (`api.antinude.com` → `antinude.site`), mention NudeNet 320n.

### Notes (history)
- **Pre-0.9** — demo tracked the SDK's `main` branch via JitPack
  `main-SNAPSHOT`. It functionally ran against the real NudeNet detector
  from the SDK's 0.3 milestone onward, but Gradle did not pin a specific
  tag.
