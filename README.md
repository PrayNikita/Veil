<div align="center">

<div align="center">
  <img src="https://github.com/PrayNikita/Veil/raw/main/banner.jpg" alt="Veil" width="100%"/>
</div>



# Veil

### An Xposed module meant to redefine your Snapchat experience! Works on both non-rooted and rooted devices!

<br>

[![Release](https://img.shields.io/badge/Release-Veil-cba6f7?style=for-the-badge&labelColor=1e1e2e)](https://github.com/PrayNikita/Veil/releases/latest)
[![Downloads](https://img.shields.io/badge/Downloads-Veil-f5bde6?style=for-the-badge&labelColor=1e1e2e)](https://github.com/PrayNikita/Veil/releases)
[![License](https://img.shields.io/badge/License-GPL_3.0-f5a97f?style=for-the-badge&labelColor=1e1e2e)](https://github.com/PrayNikita/Veil/blob/main/LICENSE)

[Installation](#installation) • [Features](#features) • [Build](#build-from-source) • [Community](#community)

</div>

<br>

---

## What's new in 1.7.7

- **Repatch hint:** if your installed Snapchat still runs an older Veil module, the update dialog now offers to repatch it right away - no manual setup walkthrough needed.
- **Bring your own Snapchat APK:** nothing is bundled anymore; setup patches an APK you pick or copies your installed Snapchat.
- **What's New dialog:** shows the highlights after each update.
- **VeilPulse toggle**, replayable setup and a cleaner Aphelion manager.

## Overview

Veil is a fork of the Purrfect project, which is itself built on the foundation of SnapEnhance, pushing boundaries with innovative features and a refined user experience. This isn't just another fork; it's a complete reimagining of what's possible.

We're committed to active development, bringing you powerful tools that actually matter. Every feature is designed with real users in mind, not just for the sake of adding to a feature list.

<br>

## Philosophy

This project exists because we believe in continuous innovation. We're grateful to the original SnapEnhance team for their groundbreaking work, and we're building on that legacy by exploring new possibilities and listening to what the community actually wants.

No aggressive donation requests. No minimal changes disguised as “major updates.” Just genuine development driven by a passion for creating something exceptional.

<br>

## Features

Veil offers deep control across media, privacy, automation, and UI:designed for both casual users and power users.

<table>
<tr>
<td width="50%">

### Media Downloader
Advanced media management with extensive customization options for downloading and organizing content.

**Core Capabilities**
- Custom save locations and path formatting
- Automatic downloads from selected sources
- Profile picture downloads
- Voice note capture with format control
- FFmpeg integration for advanced processing

**Smart Features**
- Duplicate prevention with override option
- Overlay merging for combined content
- Custom logging for tracking downloads
- Context menu integration

</td>
<td width="50%">

### User Interface
Complete control over your interface with deep customization options.

**Visual Customization**
- Custom themes including AMOLED mode
- Configurable icon styles
- Message preview customization
- Bootstrap override for default tabs

**Interface Control**
- Hide unwanted UI components
- Enhanced friend map nametags
- Snap preview options
- Streak expiration info display
- Vertical story viewer
- Message indicators and stealth mode display

</td>
</tr>
<tr>
<td width="50%">

### Messaging
Privacy-focused messaging features with advanced control over your conversations.

**Privacy Tools**
- Screenshot bypass
- Anonymous story viewing
- Hide typing notifications
- Hide Bitmoji presence
- Prevent story rewatch indicators

**Enhanced Features**
- Unlimited snap view time
- Auto mark as read
- Conversation pinning (unlimited)
- Message logger with whitelist/blacklist
- Better notifications with blacklist support
- Double tap actions and reactions
- Message retention policy bypass

</td>
<td width="50%">

### Global Settings
System-wide enhancements that improve your overall experience.

**Performance**
- Better location handling
- Media upload quality control
- Custom video playback rates
- Default volume controls

**Optimization**
- Ad blocking
- Metrics disabling
- Story section control
- Video length restriction bypass
- Snap splitting disable
- Telecom framework control

</td>
</tr>
<tr>
<td width="50%">

### Camera
Professional-grade camera controls for content creation.

**Recording Options**
- Custom frame rates (front/back)
- HEVC recording support
- Custom resolution override
- Force camera source encoding

**Creative Control**
- Immersive preview mode
- Black photo option
- Startup default camera selection

</td>
<td width="50%">

### Rules Engine
Automation system for complex workflows.

- Stealth mode rules
- Auto download conditions
- Auto save parameters
- Auto open snap rules
- Unsaveable message settings

</td>
</tr>
<tr>
<td width="50%">

### Experimental
Cutting-edge features for power users.

**Advanced Tools**
- Native hooks for deep customization
- Spoofing capabilities
- Story logger
- Call recorder
- Account switcher
- App lock
- End-to-end encryption
- My Eyes Only passcode bypass

**Developer Features**
- Better transcript
- Friend notes
- COF experiments
- Custom streaks format
- Prevent forced logout

</td>
<td width="50%">

### Scripting
Extensibility through custom scripts.

- Developer mode
- Module folder management
- Auto reload capability
- Integrated UI
- Log control options
- Optimization toggles

</td>
</tr>
</table>

<br>

**Additional Features**

> **Streaks Reminder** — Configurable interval notifications with remaining time display and group notification support

> **Friend Tracker** — Event recording with background operation and automatic purge management

<br>

> ⚠️Some features are intended for educational, recovery, or accessibility purposes. Misuse may violate Snapchat’s terms of service. 
> **We are not affiliated with Snap Inc. and are not responsible for any violations by the user. Our sole purpose is for education purposes only!**

<br>

---

<br>

## Download

[**Latest release**](https://github.com/PrayNikita/Veil/releases/latest)

| File | Use this if |
| --- | --- |
| `veil_<version>-armv8Release.apk` | Almost every phone from the last ~8 years (64-bit, arm64-v8a) |
| `veil_<version>-armv7Release.apk` | Old 32-bit devices only (armeabi-v7a) |

Both APKs are signed with the same release key, so updates install over each other.

<br>

## Screenshots

<div align="center">
  <img src="https://github.com/PrayNikita/Veil/raw/main/docs/screenshots/manager-home.png" width="30%"/>
  <img src="https://github.com/PrayNikita/Veil/raw/main/docs/screenshots/repatch-dialog.png" width="30%"/>
  <img src="https://github.com/PrayNikita/Veil/raw/main/docs/screenshots/repatch-setup.png" width="30%"/>
</div>

<br>

## Installation

1. Download the APK that matches your device (see above) and install it.
2. Open Veil - the setup walks you through everything (no root required).
3. On non-rooted devices Veil patches Snapchat with LSPatch for you: pick your Snapchat APK or copy the installed app, then install the patched result.
4. Rooted devices can use the Xposed/LSPosed path instead.

**After a Veil update:** open Veil once. If the installed Snapchat still uses an older Veil module, the What's New dialog shows a **Repatch Snapchat** button - tap it, choose **Use installed Snapchat**, patch and install. Your Snapchat login and data stay intact.

> Tip: turn off auto-updates for Snapchat in the Play Store. A Snapchat update replaces the patched app, so you have to repatch it.

<br>

## FAQ

**Do I need root?** No. Veil works on non-rooted devices through LSPatch, and on rooted devices through Xposed/LSPosed.

**Does Veil collect data?** No. Veil does not collect any user information.

**Why does Veil patch Snapchat?** The module has to run inside Snapchat, so setup builds a patched copy of the app signed with Veil's key. Nothing is uploaded anywhere.

**Snapchat says "App not installed"?** Uninstall the old patched Snapchat first, or make sure you are installing with the same signing key as before.

**Is my account at risk?** Veil is an unofficial third-party mod and not affiliated with Snapchat. Using it may violate Snapchat's terms - use at your own risk.

<br>

---

<br>

## Community

Questions, ideas, bug reports or feature requests:

- [GitHub Discussions](https://github.com/PrayNikita/Veil/discussions) - help, ideas, show your setup
- [Issues](https://github.com/PrayNikita/Veil/issues) - bug reports and feature requests
- [Releases](https://github.com/PrayNikita/Veil/releases) - downloads and changelogs

<br>

---

<br>

## Build from Source

We welcome contributions from developers who share our vision. Whether it's code, documentation, etc., contributions are always appreciated. Feel free to open a PR :)

### 1) Fork

1. Fork this repository on GitHub.

### 2) Generate a Release Keystore (Certificate)

Create a signing keystore (`.jks`) and keep it secure:

```bash
keytool -genkeypair -v \
  -keystore veil-release.keystore \
  -storetype JKS \
  -alias veil \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000
```

Optional local placement for Gradle signing:

```bash
mkdir -p ~/.android
cp veil-release.keystore ~/.android/veil-release.keystore
```

### 3) Convert Keystore to Base64

For GitHub Actions secret `PS_BASE_64`:

Linux/macOS:

```bash
base64 -w 0 veil-release.keystore > keystore.base64
```

PowerShell (Windows):

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("veil-release.keystore")) | Set-Content -NoNewline keystore.base64
```

### 4) Add Required GitHub Secrets (Your Fork)

Go to:
`Settings -> Secrets and variables -> Actions -> New repository secret`

Create these exact secrets (from `.github/workflows/release.yml`):

- `PS_BASE_64` = contents of `keystore.base64`
- `PS_RELEASE_KEY_ALIAS` = `veil` (or your chosen alias)
- `PS_RELEASE_KEY_PASSWORD` = key password from `keytool`
- `PS_RELEASE_STORE_PASSWORD` = keystore password from `keytool`

### 5) Run Release Workflow

1. Open `Actions` in your fork.
2. Run `Veil Release CI` (`workflow_dispatch`).
3. Workflow builds and signs:
   - `armv8` release APK
   - `armv7` release APK
4. Workflow creates a GitHub Release and uploads APK assets.

### Notes

- CI uses `JDK 21 (Temurin)`.
- Signing requires all four secrets above.
- Keep keystore and passwords private. Rotate immediately if exposed.


## Disclaimer

Veil is an unofficial community project, not affiliated with, endorsed by or connected to Snapchat. It modifies the Snapchat app and may violate Snapchat's Terms of Service. Using it can lead to account restrictions or bans - you use it at your own risk. The authors take no responsibility for any damage, data loss or account action. Only install builds from this repository.

<br>

---

<br>

## Credits

Veil is built with exceptional open source tools. We do not collect any user information. However, please be aware that third-party libraries may collect data as described in their respective privacy policies.

**Core Dependencies**
- [SnapEnhance](https://github.com/rhunk/SnapEnhance) — The foundation
- [YukiHook](https://github.com/HighCapable/YukiHookAPI) — Framework integration
- [Jingmatrix Lspatch](https://github.com/JingMatrix/LSPatch) — Auto Patcher
- [Dobby](https://github.com/jmpews/Dobby) — Native hooking
- [O‑MVLL](https://github.com/open-obfuscator/o-mvll) — Obfuscation
- [hiddenapibypass](https://github.com/LSPosed/HiddenApiBypass) — Hidden API access
- [dexlib2 (smali)](https://github.com/JesusFreke/smali) — Dex parsing
- [Bouncy Castle](https://www.bouncycastle.org/) — Cryptography
- [apksig](https://android.googlesource.com/platform/tools/apksig/) — APK signing tools
- [Rust Android Gradle Plugin](https://github.com/mozilla/rust-android-gradle) — Native build tooling
- [Android Gradle Plugin](https://developer.android.com/build) — Build system
- [Kotlin](https://kotlinlang.org/) — Language
- [Compose Compiler](https://developer.android.com/jetpack/compose/compiler) — Compose compiler

**Media Processing**
- [ffmpeg-kit-full-gpl](https://github.com/arthenica/ffmpeg-kit) — Media manipulation
- [coil](https://github.com/coil-kt/coil) — Image loading
- [smart-exception-java](https://github.com/arthenica/ffmpeg-kit) — ffmpeg-kit support lib

**Scripting Engine**
- [rhino](https://github.com/mozilla/rhino) — JavaScript runtime
- [rhino-android](https://github.com/F43nd1r/rhino-android) — Android integration

**Utilities**
- [osmdroid](https://github.com/osmdroid/osmdroid) — Map functionality
- [libsu](https://github.com/topjohnwu/libsu) — Root operations
- [colorpicker-compose](https://github.com/skydoves/colorpicker-compose) — Color selection
- [OkHttp](https://github.com/square/okhttp) — Networking
- [Gson](https://github.com/google/gson) — JSON parsing
- [jsoup](https://github.com/jhy/jsoup) — HTML parsing
- [Fetch](https://github.com/tonyofrancis/Fetch) — Download manager
- [WorkManager](https://developer.android.com/jetpack/androidx/releases/work) — Background tasks
- [Accompanist](https://github.com/google/accompanist) — Compose utilities
- [Guava](https://github.com/google/guava) — Core utilities
- [Kotlin Coroutines](https://github.com/Kotlin/kotlinx.coroutines) — Async
- [AndroidX DocumentFile](https://developer.android.com/reference/androidx/documentfile/provider/DocumentFile) — File access
- [AndroidX RecyclerView](https://developer.android.com/jetpack/androidx/releases/recyclerview) — Lists
- [AndroidX Navigation Compose](https://developer.android.com/jetpack/androidx/releases/navigation) — Navigation
- [Jetpack Compose / Material3](https://developer.android.com/jetpack/compose) — UI toolkit
- [AndroidX Activity KTX](https://developer.android.com/jetpack/androidx/releases/activity) — Activity helpers
- [Compose BOM](https://developer.android.com/jetpack/compose/bom) — Compose version alignment
- [Material Icons (Compose)](https://developer.android.com/jetpack/compose/designsystems/material#icons) — Icons

<br>

---

<div align="center">

<br>

Built with care, maintained with passion ❤️
Open source under GPL-3.0, Apache-2.0
<br>
<br>

</div>
