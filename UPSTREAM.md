# Upstream Maintenance Runbook

Operational notes for keeping this fork in sync with [`plainhub/plain-app`][upstream]
and cutting releases. Not user documentation — for what this fork *is*, see
[README.md](README.md).

[upstream]: https://github.com/plainhub/plain-app

## Remotes

| Remote | URL | Push? |
|---|---|---|
| `origin` | `git@github.com:GitHubonline1396529:plain-app-md3.git` | yes — this fork |
| `upstream` | `git@github.com:plainhub/plain-app.git` | no — never push here |

Both are configured. `upstream` is read-only by convention.

## Base policy: newest upstream *tag*

**This fork is based on upstream's newest release tag, not on `upstream/main`.**

Current base: **`v4.0.17`** (`acae934d8`), the newest tagged release. See
[Why the tag, not main](#why-the-tag-not-main) for the reasoning.

Everything that tracks the base follows from this:

- `upstream-drift.yml` compares `main` against the newest upstream tag, not `main`
- `scripts/sync-upstream.ps1` resolves the newest tag automatically
- The base only moves when upstream cuts a **new tag**. A busy upstream `main`
  is not a trigger.

## Why the tag, not main

Upstream's `main` carries work that has never been in a release and is not
guaranteed shippable. Riding on unreleased `main` would mean shipping other
people's unfinished work as this fork's release. The newest tag is the
version users can actually install.

So the rule is objective and cheap to check:

```bash
git tag --list | grep -E '^v[0-9]+\.[0-9]+\.[0-9]+$' | sort -V | tail -1
```

When that output changes to a newer tag, move the base forward.

## Moving the base forward

The fork delta is kept small so base moves stay cheap. For small upstream
changes, the existing fork commits can be replayed onto the new tag; for a
large refactor (as in `v3.3.25 → v4.0.17`, where preferences moved into the
Rust core and the theme moved into `plain-common`), start a branch at the tag
and port the delta onto the new structure in logical commits instead.

v4.0.17 sync (done on branch `sync/v4.0.17`, then `main` fast-forwarded):

```powershell
git fetch upstream --prune --tags
git switch -c sync/v4.0.17 v4.0.17
# port the fork delta described below
git push --force-with-lease origin main
```

For routine base moves, `scripts/sync-upstream.ps1 -Base <tag>` reports drift
and `-Merge` applies it; always review the result and prefer replaying fork
commits cleanly. Never merge upstream in a way that accumulates merge commits.

After pushing, watch **Build Check**, **UI policy and host tests**, and
**CodeQL** — they are the automated gates. Then install the release APK to
check runtime behavior (see [What CI does not cover](#what-ci-does-not-cover)).

## Scope of this fork

**Material Design 3 / Material You only.** Material 3 is the sole theme: there is
no dynamic-color/MD3 switch and no second hand-maintained brand palette.

- Android 12+ always uses Material You wallpaper-based dynamic color.
- Android 9–11, and the unshipped iOS sources, fall back to the stock Material 3
  `lightColorScheme()` / `darkColorScheme()` baseline schemes.
- Custom palette helpers and fork-only tokens that mapped to Material 3 roles
  are removed; components use standard Material 3 roles and component defaults.
- Material 3 has no `success` or `warning` roles, so only those two fixed
  semantic color families remain as extensions; errors use the scheme `error`.
- Dark theme and AMOLED dark theme (which keeps a true-black background) remain.

Everything else is inherited from `v4.0.17`. Upstream's launch-shortcut
release crash (`keep.xml` missing `shortcut_*`) is fixed in `v4.0.17`: the keep
list now retains the shortcut drawables and strings, and `build-apk.sh` runs
`scripts/tests/check-launcher-shortcuts-apk.sh` against both release APKs.

The iOS source stays in the tree (see [Why iOS stays](#why-ios-stays)) but is
neither built nor shipped; the fork publishes Android builds only.

### v4.0.17 architecture notes

- Preferences are owned by the Rust core (`plain-core`) and exposed through
  `Prefs` / `PrefKeys`. `plain-core` rejects unknown preference keys, and it is
  an external dependency this fork does not edit. The MD3-only fork adds no
  theme preference, so no separate preference bridge is needed.
- The theme moved from `shared` to `plain-common`
  (`plain-common/src/commonMain/.../ui/theme/Theme.kt`), so `DynamicColor.*` and
  the Material You scheme also live there. `Theme.kt` resolves the active
  scheme, applies AMOLED black on the neutral ramp bottoms, and keeps only the
  fixed `success`/`warning` semantic extensions. `ColorSchemes.kt` was deleted.
- Update-check URLs live in
  `shared/src/androidMain/.../platform/system/SystemProperties.android.kt`
  (Rust `StartupUpdateSource`) and `shared/.../ui/home/UpdateBanner.kt`. Both
  point at this fork's own GitHub releases so users are never offered an
  upstream APK signed with a different key.
- The `strings_settings.xml` files are localized for 18 locales and stay
  identical to upstream; the fork no longer adds dynamic-color labels.

## What CI does not cover

- `build-check.yml` runs `:app:compileGithubDebugKotlin` and
  `:app:assembleFdroidDebug`. Both are **debug** variants, so
  `isShrinkResources` and `isMinifyEnabled` are both `false`.
- `fdroid` flavour also swaps MediaPipe and LiteRT for `project(":litert-stubs")`,
  so the `github` flavour's real native libraries are never exercised.
- Consequence: `assembleGithubRelease` is built **only during an actual
  release**, and a green CI run says nothing about whether the release variant
  works at runtime. Always install the draft APK before publishing.

## The README merge driver

`.gitattributes` declares `merge=ours` on `README.md` and `README.zh-CN.md` so
that upstream's constant README rewriting never produces a conflict. **`ours`
is not a built-in git driver**, so that declaration does nothing until the driver is declared, and
the declaration lives in `.git/config` where it cannot be committed:

```bash
git config merge.ours.driver true
```

`./scripts/sync-upstream.ps1` sets this for you on every run and tells you when
it does. If you ever merge by hand without having run the script, README.md will
conflict like any other file.

## Fork-only files

The complete delta against upstream `v4.0.17`. Anything not on this list should
come from upstream verbatim. Keep it that way — every extra file is a future
conflict.

| File | What the fork changes here |
|---|---|
| `.github/workflows/build-check.yml` | fork-only CI gate (compile + F-Droid debug APK) |
| `.github/workflows/play-internal.yml` | Play job gated behind `ENABLE_PLAY_PUBLISH` |
| `.gitattributes` | forces `merge=ours` on `README.md` and `README.zh-CN.md` |
| `.github/workflows/upstream-drift.yml` | drift check against the newest upstream tag |
| `.github/workflows/release.yml` | fork release pipeline: builds APKs via `build-apk.sh`, SLSA provenance, draft release, auto-changelog, Play gated |
| `UPSTREAM.md` | this file |
| `scripts/sync-upstream.ps1` | base-move helper; resolves the newest upstream tag |
| `scripts/pre-release-check.ps1` | dry-run check of the signing path before a release |
| `scripts/tests/test_android_release_version.py` | checks the fork version scheme and release workflow |
| `README.md` | fork description; upstream's README is the source of truth |
| `README.zh-CN.md` | synchronized Chinese fork description |
| `.github/workflows/releases-to-discord.yml` | **deleted** — pointed at upstream's Discord |
| `.github/workflows/ios-testflight.yml` | **deleted** — needs an Apple Developer account |
| `scripts/build-ios-release.sh` | **deleted** — same |
| `app/build.gradle.kts` | fork versionName (`4.0.17-md3.1`) and bumped vCode (`760`) |
| `plain-common/src/commonMain/.../ui/theme/DynamicColor.kt` | `expect` bridge for the platform dynamic scheme |
| `plain-common/src/androidMain/.../ui/theme/DynamicColor.android.kt` | Android `actual`: always dynamic on API 31+, null below |
| `plain-common/src/iosMain/.../ui/theme/DynamicColor.ios.kt` | iOS `actual` stub (always null) |
| `plain-common/src/commonMain/.../ui/theme/Theme.kt` | MD3-only scheme resolution, AMOLED black overrides, fixed `success`/`warning` extensions, content masks |
| `plain-common/src/commonMain/.../ui/theme/ThemeLocals.kt` | `LocalDarkTheme` only |
| `plain-common/src/commonMain/.../ui/theme/ColorSchemes.kt` | **deleted** — no custom brand palette |
| `plain-common/src/commonMain/.../ui/**`, `shared/src/commonMain/.../ui/**` | components migrated from removed custom color tokens to Material 3 roles/defaults; `PToast`, `MarkdownTheme`, search highlight, playlist cover fallback, navigation, notifications and Pomodoro cleaned up |
| `shared/src/commonMain/.../ui/audio/components/AudioHomeGradient.kt` | **deleted** — playlist fallback uses `primaryContainer`/`onPrimaryContainer` |
| `shared/src/commonMain/.../ui/settings/ShowcaseColors.kt` | shows Material 3 roles and the fixed semantic extensions only |
| `shared/src/commonMain/.../ui/home/UpdateBanner.kt` | fork release URL |
| `shared/src/androidMain/.../platform/system/SystemProperties.android.kt` | fork `StartupUpdateSource` URL |
| `shared/src/androidMain/.../ui/platform/notifications/NotificationHelper.kt` | notification accent uses system accent (API 31+) or baseline primary |
| `shared/src/androidMain/.../ui/platform/media/Pomodoro.android.kt` | same notification accent |
| `app/src/main/res/values/colors.xml`, `values-night/colors.xml`, `shared/src/androidMain/res/values*/colors.xml` | pre-API 31 splash/launcher/chrome colors aligned to the M3 baseline |
| `app/src/main/res/values-v31/colors.xml` | dynamic colour resource overlay |
| `app/src/main/res/values-v31/themes.xml` | dynamic splash / window background |
| `app/src/main/res/values-night-v31/colors.xml` | dynamic colour resource overlay |
| `app/src/main/res/values-night-v31/themes.xml` | dynamic splash / window background |

Signing and flavours in `app/build.gradle.kts` are inherited verbatim. Only the
two version lines are forked. The remaining UI edits are token migrations from
the removed custom palette to standard Material 3 roles, not new features.

### Conflict hotspots

Ranked by how often upstream touches each file, cross-referenced with whether
the fork edits it. Check these first on a sync:

| File | Risk |
|---|---|
| `README.md`, `README.zh-CN.md` | neutralised by the merge driver (see above) |
| `plain-common/.../ui/theme/Theme.kt` | **high** — upstream evolves the palette and `AppTheme` signature |
| `shared/src/commonMain/.../ui/**`, `plain-common/src/commonMain/.../ui/**` | **medium/high** — token migration touches many UI files |
| `plain-common/.../ui/theme/DynamicColor.*` | low — fork-only scheme bridge; keep Android/iOS `actual`s in sync |
| `values-v31*/` | low — small resource overlays |

When a conflict lands, these are the things that break silently:

- `Theme.kt` — dropping the dynamic scheme call compiles fine but the Material You behavior dies
- `DynamicColor*.kt` — `expect`/`actual` mismatch is a compile error, so this one is loud
- `Theme.kt` / `ColorSchemes.kt` — reintroducing a custom palette would silently bypass Material 3 roles; `ColorSchemes.kt` must stay deleted
- `strings_settings*.xml` — keep all 18 locales aligned; the fork no longer adds dynamic-color strings

## Releasing

Version and signing live in `app/build.gradle.kts`, inherited from upstream and
hand-edited:

```kotlin
val vCode = 760          // upstream v4.0.17 is 757; +3 for the fork release
versionName = "4.0.17-md3.1"
```

`versionCode` is derived: `vCode - singleAbiNum`, so at `vCode = 760` it is
**759 for arm64-v8a** and **758 for armeabi-v7a**. Bump `vCode` above
upstream's current value and `versionName` together on every release.

> Do not add a comment containing the word `versionName` above line 49.
> `build-apk.sh` greps the first match of `versionName` in that file to name
> the release, and a stray earlier match will silently mislabel the release.

### Version scheme

`<upstream-tag>-md3.<n>`, for example `4.0.17-md3.1`. It is valid semver, it
records which upstream release the build is based on, and it matches the
[base policy](#base-policy-newest-upstream-tag). The resulting tag is
`v4.0.17-md3.1`.

The workflow finds the previous fork release by looking for tags matching
`v*-md3.*`, so this scheme is what makes the auto-changelog work. Note the drift
detector's tag filter (`^v[0-9]+\.[0-9]+\.[0-9]+$`) deliberately excludes
`-md3.N` tags so fork releases never look like upstream ones.

### Release workflow

The fork keeps control of `release.yml` (manual `workflow_dispatch` only) on
top of upstream's `build-apk.sh`:

1. `apk` installs the pinned Rust toolchain, builds the two release APKs
   (arm64-v8a and armeabi-v7a), verifies ABI contents and launcher-shortcut
   resources (`build-apk.sh`), hashes them, uploads artifacts, and optionally
   mirrors the recommended APK to R2 (`continue-on-error`).
2. `play` is gated off unless the repository variable `ENABLE_PLAY_PUBLISH=true`.
3. `provenance` generates SLSA Level 3 provenance for the two APKs.
4. `release` writes the changelog (`v*-md3.*` base, `changelog_base` override
   or last 40 commits), creates a **draft** GitHub Release with both APKs,
   provenance and mapping.
5. `virustotal` scans asynchronously and appends the table to the draft body.

`.github/workflows/play-internal.yml` (upstream Play publishing) is gated behind
the same `ENABLE_PLAY_PUBLISH` variable. `build-apk-release.yml` is kept from
upstream but not called by the fork workflow (it requires a manifest-signing key
the fork does not use).

### Procedure

0. **Do this first, every time:**
   ```powershell
   ./scripts/pre-release-check.ps1
   ```
   Verifies the keystore, the three secrets, the `keystore.properties` wiring and
   the Play gate — without building. Exits non-zero if anything is wrong, so a
   release run should never fail on setup.

1. Make sure the base is current (above). Never release on a stale base.
2. Set `versionName = <upstream-tag>-md3.<n>` and bump `vCode`.
3. Commit and push. `build-check.yml`, `ui-policy.yml` (host tests + UI policy)
   and CodeQL run on `main`.
4. Actions → **Release** → *Run workflow*.
   - `changelog_base` — leave empty to diff from the previous fork release.
     Set it to sync upstream's changelog attribution explicitly.
   - `skip_play` — only needed if `ENABLE_PLAY_PUBLISH` is on.
5. Wait for the draft. Verify `body` is non-empty — a silent empty body was
   caused by a misspelled action input once already.
6. **Install the APK and confirm it launches** before publishing. See
   [What CI does not cover](#what-ci-does-not-cover); this step is not optional
   and not automatable.
7. Publish the draft. The VirusTotal job appends its table either before or
   shortly after; refresh the page.

### Building locally is not an option

The wrapper cannot download the Gradle distribution (network), and this fork
does not ship a local JDK/Rust/NDK toolchain. **CI is the only build gate.** Use
a branch and let `build-check.yml` / `ui-policy.yml` report.

### Repository configuration

Secrets — required:

| Secret | Notes |
|---|---|
| `ANDROID_STORE_PASSWORD` | goes into `keystore.properties` via `build-apk.sh` |
| `ANDROID_KEY_PASSWORD` | same value — the keystore is PKCS12, one password for both |
| `KEYSTORE_B64` | base64 of `app/release.jks`; expect 5776 characters |
| `VIRUSTOTAL_API_KEY` | optional; scan rows render as `⬜ N/A` without it |

First-time setup, and the traps in it:

```powershell
# 1. One-time. -alias release is mandatory: build-apk.sh hardcodes it.
keytool -genkeypair -v -keystore app/release.jks -alias release `
        -keyalg RSA -keysize 4096 -validity 36500 `
        -dname "CN=PlainApp MD3, O=GitHubonline1396529, C=CN"
```

- `-dname` skips the interactive DN prompts. Without it the final prompt shows
  `[否 ]` as the default, and answering 是 does nothing — a localisation bug in
  the JDK. If you get that prompt, press Ctrl+C and rerun with `-dname`.
- Modern JDKs default to PKCS12, where keytool asks for **one** password that
  serves as both store and key password. Hence two secrets, one value.
- **Back up `app/release.jks` outside the repo.** It is gitignored, and the
  GitHub copy is write-only. Lose it and no future build can ever update an
  already-installed app again.
- The certificate's DN is public — it ships inside every APK and any installed
  app can read it. Keep it free of private details.
- Encode for the secret:
  ```powershell
  [Convert]::ToBase64String([IO.File]::ReadAllBytes("app/release.jks")) | Set-Clipboard
  ```

Variables — all optional:

| Variable | Notes |
|---|---|
| `ENABLE_PLAY_PUBLISH` | must be `true` for either Play job to run at all. Left unset here: this fork ships via GitHub Releases only. |
| `R2_ACCESS_KEY_ID`, `R2_SECRET_ACCESS_KEY` | Cloudflare R2 mirror; `continue-on-error` |
| `R2_ENDPOINT_URL`, `R2_BUCKET` | validated when present; `continue-on-error` |
| `R2_PREFIX` | **not validated.** If unset the APK lands at the bucket root. Set it. |

GitHub Actions permissions must allow `contents: write` (release creation, the
VirusTotal body edit) and `id-token: write` (SLSA provenance OIDC).

### Known fork caveats

- **`applicationId` is `com.ismartcoding.plain`, same as upstream, but signed
  with a different key.** Anyone who already has the upstream app installed must
  uninstall it first; an in-place upgrade fails with
  `INSTALL_FAILED_UPDATE_INCOMPATIBLE`. This is intentional — keeping the id
  identical means zero build-script divergence from upstream.
- **That mismatch is a one-way door per user.** Once someone installs a fork
  build they can no longer install any upstream build, because the package id
  matches and the signature does not. They must uninstall the fork first.
- **The in-app update check points at this fork's releases** (`SystemProperties.android.kt`
  and `UpdateBanner.kt`). Upstream's URL would offer an APK that cannot install
  over a fork build — a large download followed by a failed install.
- **The `-md3.N` suffix defeats upstream's version parser** (which expects
  numeric `X.Y.Z`). The updater therefore never nags about later `-md3.N`
  releases; check the fork's releases page manually. Nothing else misreports:
  the settings screen shows the raw `versionName (versionCode)`.
- **APK filenames are not renamed.** `release.yml` and `build-apk.sh` hardcode
  `PlainApp-<version>-64bit-Recommended.apk` / `-Old-32bit.apk`. Fork identity
  is carried by `versionName`, not the filename.
- **`releases-to-discord.yml` was removed.** It pointed at upstream's Discord
  server and upstream's icon. Recreate it against your own webhook if wanted.
- **Release is `workflow_dispatch` only, and creates a *draft*.** Nothing is
  public until a human publishes it.

## Why iOS stays

iOS is roughly 11k lines across `iosApp/` and the `iosMain` source sets. It is
kept, not cut, because deleting it makes this fork *harder* to maintain:

- The fork touches **none** of the four Gradle files that declare iOS targets.
- Upstream keeps iOS alive, so keeping it means those fixes arrive for free and
  the `DynamicColor.ios.kt` stub stays aligned with the Android side.
- `plain-common` publishes iOS klibs and declares them in its Gradle module
  metadata. Dropping the targets breaks resolution for anyone consuming the
  artifact and leaves stale binaries under `maven/`.

What is disabled is only the iOS *release* path, since it can never run without
an Apple Developer account:

- `.github/workflows/ios-testflight.yml` — deleted
- `scripts/build-ios-release.sh` — deleted

The iOS source is intact, so the target can be re-enabled by restoring those two
paths from git history.

## Adding a fork change

1. Keep it inside the delta table above. A new file outside it is a new
   permanent conflict.
2. If it touches `expect`/`actual`, add the iOS `actual` too — it keeps the KMP
   build valid.
3. Bump `vCode` if it affects the shipped APK.
4. Run the same gates as CI (`bash scripts/check-ci.sh` on a Linux runner or
   push a branch and dispatch `build-check.yml`).
