# AGENTS.md

Veil — GPLv3 fork of the **Purrfect** project (SnapEnhance lineage): an Xposed/LSPatch module
for Snapchat on Android, working on non-rooted devices via LSPatch embedded-module patching.

## Identifiers
- applicationId / package base: `io.github.praynikita.veil`
- App label / brand: `Veil`
- Feature "VeilAura" (formerly **PurrAura**) = internal `test_mode`.
- Attribution chain (must stay intact): SnapEnhance -> Purrfect -> Veil. License: GPLv3.

## Repository
- Remote `veil` = `https://github.com/PrayNikita/Veil.git`
- Branches: `main` (default/stable) and `dev` (mirror used by runtime raw-content URLs such as
  announcements/changelogs). Base tag: `v1.7.6` (upstream Purrfect base).
- Push both, e.g. `git push veil main` and `git push veil main:dev`; never store the token in
  `.git/config`.

## Branching
- Name branches with a type prefix: `feature/<slug>` (new functionality), `fix/<slug>` (bug
  fixes), `refactor/<slug>` (restructuring without behavior change), `docs/<slug>`, or
  `chore/<slug>` (tooling, dependencies, housekeeping).
- `main` is stable, `dev` is the integration branch. Open PRs against `dev`, never `main`, and
  keep each PR scoped to a single prefix/theme.

## Build (Windows + WSL)
- Requirements: JDK 21, Android SDK (compileSdk 36), NDK `28.2.13676358`, Rust `stable`,
  WSL bash at `C:\Windows\System32\bash.exe`.
- Gradle (example):
  `gradlew.bat :app:assembleArmv8Debug -PveilBuildScratchDir=C:/Users/Public/purrfect-build/scratch-v176`
- Output: `app/build/outputs/apk/armv8/debug/veil_*-armv8Debug.apk`.
- Native is built by `native/build-native.sh` through WSL. First build needs network
  (rustup toolchain/target + omvll). The Gradle scratch dir is separate from the repo.
- The Snapchat target APK is intentionally NOT committed (see `.gitignore`, GitHub 100 MB limit).
  For the bundling variant place it at `app/src/main/assets/snapchat/snapchat.apk`
  (currently Snapchat `14.23.0.54`, versionCode `313722`).

## Testing / verification
- No unit-test suite is wired up. Verify by building the APK, then install on a device or on the
  `Medium_Phone` AVD (x86_64 image lists `arm64-v8a`, so the arm64 APK runs via ARM translation).
- `adb install -r -d app/build/outputs/apk/armv8/debug/veil_*-armv8Debug.apk`
- Manager launch: `adb shell am start -n io.github.praynikita.veil/.ui.manager.MainActivity`
- Patched Snapchat launch: `adb shell am start -n com.snapchat.android/com.snap.mushroom.MainActivity`
- Check `logcat` for `VeilCommon`/`VeilNative`/`VeilDebug` and `FATAL EXCEPTION`.

## Version gate
- `MOD_DETECTION_VERSION_CHECK` in `common/.../config/ConfigConstants.kt` must cover the bundled
  Snapchat version (`checkVersion` uses `>=`; equality passes). Current: `14.23.0.54` / `313723`.

## Conventions / gotchas
- Module namespaces are derived from `applicationId` in `build.gradle.kts` (`rootProject.ext`).
- Native Rust JNI class/signature strings use the slash form of the package base
  (`io/github/praynikita/veil/nativelib/...`); keep them in sync with the Kotlin package.
- Debug flags are system properties `debug.veil.<name>` (cache + getprop/file fallback, logged
  as `VeilDebug`). `setprop` from adb; clear with value `0`.
- The native `unary_call_hook` is disabled by default (heap corruption / SIGSEGV in
  `ContentManagerDependencyInjection_init` on 14.x). Request interception still happens via the
  Kotlin `UnifiedGrpcService.unaryCall` hook. Opt in only for debugging
  (`debug.veil.enablenativeunary=1`).
- Branding assets: `logo.png`, `banner.jpg`, `fastlane/.../images/{icon,featureGraphic}.png`,
  and `app/src/main/res/mipmap-*/ic_launcher*.png` are generated "Veil" art. If regenerated, keep
  adaptive foreground (transparent) and monochrome (single-color) variants.
- Never commit APKs, private keystores/secrets, or build outputs; keep `local.properties` out of git.
