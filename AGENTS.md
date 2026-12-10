# AGENTS.md

Veil — GPLv3 fork of Purrfect (SnapEnhance lineage): an Xposed/LSPatch module for Snapchat
on Android, working on non-rooted devices via LSPatch embedded-module patching.

## Identifiers
- applicationId / package base: `io.github.praynikita.veil`
- App label / brand: `Veil`
- Feature "VeilAura" (formerly PurrAura) = internal `test_mode`.
- Attribution chain (must stay intact): SnapEnhance -> Purrfect -> Veil. License: GPLv3.

## Build (Windows + WSL)
- Requirements: JDK 21, Android SDK (compileSdk 36), NDK `28.2.13676358`, Rust `stable`,
  WSL bash at `C:\Windows\System32\bash.exe`.
- Gradle (example):
  `gradlew.bat :app:assembleArmv8Debug -PpurrfectBuildScratchDir=C:/Users/Public/purrfect-build/scratch-v176`
- Output: `app/build/outputs/apk/armv8/debug/*.apk`.
- Native is built by `native/build-native.sh` through WSL. First build needs network
  (rustup toolchain/target + omvll). Later builds may still contact rustup unless offline.
- The Snapchat target APK is intentionally NOT committed (see `.gitignore`, GitHub 100 MB limit).
  For the bundling variant place it at `app/src/main/assets/snapchat/snapchat.apk`.

## Testing / verification
- No unit-test suite is wired up. Verify by building the APK and, if a device is attached,
  installing and checking `logcat` for `PurrfectNative`/`VeilNative` init lines and crashes.
- Reliable launch: `adb shell am start -n com.snapchat.android/com.snap.mushroom.MainActivity`.

## Conventions / gotchas
- Module namespaces are derived from `applicationId` in `build.gradle.kts` (`rootProject.ext`).
- Native Rust JNI class/signature strings use the slash form of the package base
  (`io/github/praynikita/veil/nativelib/...`); keep them in sync with the Kotlin package.
- Debug flags are system properties `debug.veil.<name>` (cache + getprop/file fallback, logged
  as `VeilDebug`). `setprop` from adb; clear with value `0`.
- The native `unary_call_hook` is disabled by default (heap corruption / SIGSEGV in
  `ContentManagerDependencyInjection_init` on 14.x). Request interception still happens via the
  Kotlin `UnifiedGrpcService.unaryCall` hook. Opt in only for debugging.
- Never commit APKs, keystores intended to stay private, secrets, or build outputs.
- Keep `local.properties` out of git (contains machine paths).
