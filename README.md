# PlainApp MD3

English · [简体中文](README.zh-CN.md)

An unofficial fork of [PlainApp](https://github.com/plainhub/plain-app) focused on a consistent **Material Design 3 / Material You** experience.

Everything outside the color system is inherited from upstream **v4.0.17**; the [upstream README](https://github.com/plainhub/plain-app#readme) is the reference for everything this fork does not touch. All credit belongs to the original author.

- **Base version:** upstream **v4.0.17**, its newest tagged release. The fork moves to a newer base only when upstream cuts a new tag — not when `main` changes. Maintenance details in [UPSTREAM.md](UPSTREAM.md).
- **Color system — Material 3 only:** Material 3 is always on; there is no separate dynamic-color/MD3 switch.
  - Android 12+ uses Material You wallpaper-based dynamic color automatically.
  - Android 9–11, and the unshipped iOS sources, fall back to the stock Material 3 light/dark baseline scheme instead of a hand-maintained brand palette.
  - Upstream v4.0.17 introduced many more hand-maintained brand-color helpers than v3.3.25. This fork removes them rather than keeping a second palette in sync: screens follow Material 3 color roles and component defaults.
  - Material 3 has no `success` or `warning` roles, so those two semantic color families are the only fixed extended colors kept by the fork; `error` uses the Material 3 scheme. Other UI colors no longer contain hard-coded values. New UI should follow the same rule — media overlays, syntax highlighting, and illustrations are the only content-level exceptions.
  - The Dark theme and AMOLED dark theme switches remain.
  - **What dynamic color covers:** the Compose UI and, on Android 12+, the splash screen. It does **not** recolor the launcher icon — Android provides no API for that, so the icon keeps upstream's own colors. On Android 13+ launchers that offer themed icons, the icon's monochrome layer is tinted by the launcher instead.
- **Version naming:** `<upstream-tag>-md3.<n>`, for example `4.0.17-md3.1`.
- **Installing:** this build is signed with a different key than upstream's releases while using the same application id, so **uninstall the upstream app first**. Installing over it fails with `INSTALL_FAILED_UPDATE_INCOMPATIBLE`. Once installed, later fork releases upgrade normally.
- **Updates:** the in-app update check reads this fork's own releases, so it will not offer you an upstream APK — those cannot install over this build. It also will not announce later `-md3.N` releases automatically; check [releases](https://github.com/GitHubonline1396529/plain-app-md3/releases) instead.
- **Platform:** Android 9 or later (upstream v4.0.17 minimum). iOS source stays in the tree but is neither built nor shipped.
- **License:** AGPL-3.0, same as upstream.

## Release cadence

This fork is maintained in spare time on a best-effort basis. I try to keep it based on upstream's newest tag and to publish releases promptly, but sometimes work or life gets busy — an upstream update may be missed for a long time, or a release may sit as an unpublished **draft** without me noticing. A draft is not public until it is published.

If the [Releases](https://github.com/GitHubonline1396529/plain-app-md3/releases) page looks stale and you need the newest build, please poke me instead of assuming the project is abandoned: [open an issue](https://github.com/GitHubonline1396529/plain-app-md3/issues) or email the address shown on my [GitHub profile](https://github.com/GitHubonline1396529). A short reminder is usually enough to get a draft published.

Fork repository: [GitHubonline1396529](https://github.com/GitHubonline1396529)/[plain-app-md3](https://github.com/GitHubonline1396529/plain-app-md3).
