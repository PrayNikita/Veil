# AGENT_LOG

## Session 2026-12-12 — Autonomous run

### Environment / blockers
- GitHub auth: `GH_TOKEN` supplied per command works (user PrayNikita, admin/push). `gh auth login --with-token` fails with missing `read:org`, so no `gh auth setup-git`; pass the env var per command. Old PAT from chat must be revoked.
- Upstream `purrfectgit.com` requires sign-in -> upstream issues unreadable without an account. Fork tracker has 0 issues/PRs, Discussions disabled.
- adb: both `emulator-5554` and physical `1983d743` attached. Always target the emulator.
- Emulator display wedged once (black screencaps even on launcher); fixed by `emu kill` + cold start (`-gpu swiftshader_indirect -no-snapshot-save`).
  IMPORTANT: starting with only `-no-snapshot-save` restores a snapshot and REVERTS installed APKs. Always reinstall after any emulator restart, or cold boot with `-no-snapshot-load`.
- Build file lock on `common/.../classes.jar` resolved by `gradlew --stop`.
- Build command that works: set JAVA_HOME/ANDROID_HOME/BASH_PATH/PATH, `gradlew :app:assembleArmv8Debug -PveilBuildScratchDir=... --console=plain`. ~9-13 min.

### Step 1 — Redesign (nearly done)
Done:
- Type system Space Grotesk + Instrument Sans, WEIGHTS NOW STATIC via fonttools instances (variable font defaulted to wght 300, so all weights rendered Light before). Files: `common/src/main/res/font/space_grotesk_{regular,medium,semibold,bold}.ttf`, `instrument_sans_{regular,medium,semibold,bold}.ttf`. Variable TTFs removed.
- Umbra skin graphite+violet, shapes 10/14/18/24/30, chip-free chrome, typography wired globally.
- Chrome: floating top bar, bottom bar (opaque slab now), dialogs, empty states, setup cards.
- Setup: forced dark, Skip = ghost hairline, Next/Finish = solid violet with `primaryButtonText`, header/top bar hairline instead of glow, theme chip neutral.
- Home: Quick Actions compact row (icon, title, subtitle, Add chip) instead of giant gradient card.
- Scripts: folder CTA is now a violet pill button; fixed raw `scripts_tab` key -> `installed_scripts_tab`.
- Verified screenshots: Home dark, Settings dark, Lumina LIGHT Settings/Tasks/Features/Scripts, Quick Actions compact, font weights correct.

Open visual debt (non-blocking):
- Hero still nested card-in-card (aura/about card + social card).
- Top shortcut chips row still outlined pills.
- Scripts empty card has literal `scripts_tab` fixed but double-border card remains.
- Feature list icon tiles are pastel monochrome; acceptable.
- No contentDescriptions on several icon-only controls.

### Next
- PLAN.md v2 approved by subagent review (round 3: OK). Begin Workstream A (setup theme correctness) -> build -> install -> verify onboarding Umbra + Lumina.

### Plan status
- Step 2 sources: fork has no issues/PRs; upstream login-gated; local TODOs only in vendored code.
- Step 3 wishes: Reddit r/SnapEnhanceApp -> dark/AMOLED, theming, bottom-bar customization, install friction.
- Step 4: PLAN.md written + reviewed (3 rounds) -> OK. Commit `e9ef4e96` on `ui-redesign`.

## Session 2026-12-13 — A1-A5 verification

### Environment
- APK `veil_1.7.6-armv8Debug.apk` (built 12:32) newer than source edits (12:18), installed on `emulator-5554` (`install -r -d`, Success).
- Emulator: 1080x2400 / 420dpi (411dp wide), font_scale 1.0, system light theme. `adb root` NOT possible (production build); app is not debuggable -> prefs not reachable.

### Verified (screenshots in C:\Users\Public\purrfect-build\screens)
- `s04_umbra_dark.png`: onboarding step 1 with Umbra. Dark surface, white status/nav icons, `Continue` solid violet with dark `primaryButtonText`, `Skip Theme` ghost hairline. Theme chip neutral.
- `s07_lumina_light.png`: Lumina + LIGHT. Light surface, dark status/nav icons, sapphire Continue, LIGHT chip outlined. A1/A2 confirmed (mode drives AppMaterialTheme + system bars follow `!skin.isDark`).
- `s08_lumina_dark.png`: Lumina + DARK. Dark surface, white system-bar icons -> mode switch works live.
- `s09_step2_lang.png` .. `s18_step6_perms.png`: steps 2-6 under Lumina LIGHT. Skip/Next consistent, disabled Continue legible.
- `s16_patch_result3.png`: post-patch screen; `Install patched Snapchat` primary + equal secondary cards `Facing issues?` / `Already Installed?`.
- `s17_already_installed.png`: fallback selection -> `Snapchat installed` + Continue enabled (A5 acceptance met).
- `s20_step7_folder.png`, `s21_step8_mappings_error.png`: save folder + mappings error dialog (valid: Snapchat not installed after fallback).
- No `FATAL EXCEPTION` in logcat after any scenario.

### Findings
- ABI warning dialog cannot be reproduced on emulator: x86_64 image lists arm64-v8a, armv8 APK native dir contains arm64 -> `shouldShowAbiWarning` false. Needs an x86_64 build or physical arm64 device; code path is a simple AestheticDialog with `skin.textSecondary`.
- Onboarding cannot reach `Finish setup`: mappings requires a real/patched Snapchat package; fallback "Already Installed?" does not install one. Environmental, not a UI defect.
- Visual defect found: step meta chip truncates long titles, e.g. `Complete these essentials to ...` at 411dp (`s18`). Shorten meta titles / allow wrap.
- Default skin on fresh install is LUMINA (`Global.kt` `aphelion_skin` default), not Umbra. Umbra is picked manually (verified).

## Session 2026-12-13 - B/C/D verification (manager UI)

### Commits
- 84f393ef build(verification): add verifyTranslations Gradle task
- c11e6db0 a11y(chrome): 48dp targets, two-line labels and localized icon descriptions
- 40a44d1e feat(ui): flatten home hero links and scripts empty states

### Verified (screenshots v5-v11)
- v5: manager Home, Lumina light. Hero links now FlowRow + divider (no nested card), About/chips 44dp visual with 48dp touch targets, bottom bar labels one line.
- v6/v7: Scripts warning dialog then Installed empty state: single hairline card, violet Choose Folder pill (C1 installed ok).
- v8: Catalog empty state now borderless/centered (double border removed).
- v9: Home Lumina AUTO dark: black bg, Site solid light on dark, GitHub outlined, Telegram circular.
- v10: font_scale 2.0: hero actions stack, bottom labels wrap to 2 lines (Features/Scripts), header chip clipped -> fixed with ellipsis + widthIn(96dp) (needs next build).
- v11: Home dark scrolled state; bottom bar stays opaque. No FATAL in logcat/crash buffer.
- C2: `:app:verifyTranslations` passes; reports 30 pre-existing literal keys missing from en_US (scoped categories; warn-only to avoid blocking legacy debt).

### Notes
- Fresh `pm clear` makes manager unreachable without Snapchat (onboarding requires it). For UI verification a temporary `checkForRequirements` DEBUG bypass was used and reverted before commit; APK installed still contains the bypass.
- Small visual debt: at font 2.0 tab labels render 2 lines but slightly touch slab bottom edge; bar height not font-aware.
- `GH_TOKEN` not available in this shell -> no push/PR; commits are local on `ui-redesign`.

## Session 2026-12-14 - E1/E2 + setup blocker

- E1: version 1.7.7 (332) in `gradle.properties` + `build.gradle.kts` fallbacks; stable changelog entry added (no BOM).
- E2: 6 new phone screenshots at 1080x1920 (dark Lumina) replacing old jpgs in `fastlane/metadata/android/en-US/images/phoneScreenshots`.
- E4 blocked: no `GH_TOKEN` in this shell; commits are local. Branches: `ui-redesign` (A-D), `release/1.7.7` (E1/E2).
- Manager UI still unreachable on emulator after `pm clear`: `setup_in_progress` stays true and mappings require Snapchat. Debug intents (`--ez skip_requirements`) and a pref-based bypass did not stop SetupActivity from launching (BridgeService path); all bypass edits were reverted.
- Not yet visually confirmed: top-bar chip ellipsis at font 2.0 (compiled only).

## Session 2026-12-14 (2) - qol/polish

- Removed website (veilsnap.me) and Telegram entry points; all repo links now always PrayNikita/Veil (no curious-freak fallback, no reachability probe).
- AestheticDialog: outer column capped at 560dp and scrollable; inner text box no longer uses weight (invalid inside a scrollable column) -> no clipping at font_scale 2.0 (verified on emulator, step 4 dialog).
- Navigation bar: height grows by up to 28dp at font_scale 2.0 *while labels are visible* so 2-line labels no longer overhang the slab (compile-verified only; manager UI unreachable on emulator).
- Setup step 3/4 content clipping at font 2.0 is plain viewport scroll, not a layout bug.

## Session 2026-12-14 (3) - release readiness

- verifyTranslations: 0 missing en_US keys now (added 30 manager keys, English fallback covers all locales).
- Setup skin cards scale with font scale (verified 1.0/2.0 on emulator; 2.0 no longer clips the name vertically).
- fastlane assets verified: featureGraphic 1024x500, icon 512x512.
- Push/PR blocked: git now demands credentials (no GH_TOKEN, gh not logged in); branches committed locally only.


## Session 2026-12-15 - Fix batch 2 (theme/overlay/i18n/about/replay)

- Theme bridge: AphelionSkinProviderInternal now derives the Material colorScheme from the active skin (fixes unreadable Lux/Umbra text in Settings).
- Overlay + legacy action menu now resolve aphelionSkin from config (prefs fallback) instead of assuming dark/light; the Snapchat overlay follows the selected skin (VeilAura chip renders in skin glow).
- About: PrayNikita credited as main developer (avatar drawable pfp_praynikita), fork devs moved to Honorable Mentions, story block removed.
- i18n: target app / skin settings, tasks tagline and quick actions subtitle localized (en/de); replay + pin menu keys added.
- Replay: new chat action menu entry opens the last focused snap in a local fullscreen viewer (image or looping video). Server-side replay is not possible without Snapchat protobuf work.
- Easter egg: old retro-game triggers (About title, developer cards) replaced with a new fullscreen "Signal Hunt" mini-game (30s, glowing tile, score/best, restart, close). Five taps on the About title still opens it.
- Builds: fixbatch2 (10m54s), fixbatch3 (17m08s), fixbatch4 (9m50s), all BUILD SUCCESSFUL; installed on device 1983d743 and smoke tested.
- Push blocker: GitHub credentials expired in this session (GCM prompt disabled); commits stay local until `git push veil fix/manager-layout` with a fresh login.

## Session 2026-12-16 - Snapchat-only cleanup (no foreign repo downloads)

- Removed AutoPatchServer entirely (app/src/main/.../setup/patch/AutoPatchServer.kt deleted): setup now installs only the bundled app/src/main/assets/snapchat/snapchat.apk, no GitHub repo downloads (particle-box / curious-freak gone).
- Reddit removed from the manager UI: activeTargetApp is hardcoded to SNAPCHAT (RemoteSideContext), target-app switch row + limited-target settings screen deleted (AphelionSettings), Reddit update channel deleted (Updater: UpdateTarget.REDDIT, getLatestRedditUpdate, REDDIT_INSTALLED_RELEASE_TAG_PREF), APK filename now "VeilSnap-<ver>.apk", "Switch to Reddit in settings" hint removed, About suffix/tagline no longer Reddit-aware, IntroShowcase shows Snapchat only, Setup subtitle updated.
- Manifest: Reddit package query, Reddit receivers (config/log) and RedditConfigProvider removed; xposedscope no longer lists com.reddit.frontpage.
- Core reddit runtime (core/.../reddit) intentionally untouched - just unreachable via the UI now.
- Build: build-reddit-cleanup.log BUILD SUCCESSFUL in 9m17s (scratch-v176). Installed on emulator-5554 (Medium_Phone); setup walked through with Skip Auto Setup.
- Verified via screenshots: setup showcase (Snapchat only), Home (tagline without switch hint, quick actions subtitle), Settings (no Target App card / no repatch_reddit), About (VeilSnap, Snapchat tagline), Signal Hunt easter egg still opens on 5 taps.
- Push still blocked (same GitHub credential issue); commits remain local.

## Session 2026-12-16 (2) - VeilPulse rename + content i18n pass

- Renamed display feature "VeilAura" -> "VeilPulse" in all 28 lang JSONs (168 string values); internal symbols (LivingVeilAura, isVeilAuraActive, prefs keys) unchanged.
- New translatable strings: skin picker (title/subtitle/Active/Android 12+ badges, accent label via format {name}), setup showcase (welcome/subtitle/supported apps/hint/features/more), logger Pinned Conversations, social Preview.
- Hardcoded copy replaced in AphelionSettings, AphelionSkinPicker (labels as params), ThemeSelectorScreen + SetupSkinPicker/SetupSkinCard (labels as params), IntroShowcaseScreen (SupportedAppCard labels as params), LoggerHistoryRoot, SocialRootSection. en_US + de_DE seeded; other locales fall back to English.
- Build: build-i18n-rename2.log BUILD SUCCESSFUL in 24m59s; installed on emulator-5554; Home shows "VeilPulse Active!", Settings skin picker shows "Active" badge and "Accent: SAPPHIRE".
- Easter egg re-verified: About -> tap "VeilSnap" title 5x (max 1.5s between taps) opens Signal Hunt (30s round, 650ms tile fade, wrong tile flashes red, game over sheet with Play again/Close). Automated adb taps cannot beat the 650ms window (screencap round trip ~1.5s), so the score stays 0 without manual play.
- Changelog v1.7.7: added VeilPulse rename + i18n lines.
- Push still blocked (GitHub credentials); commit stays local.

## Session 2026-12-16 (3) - Feature batch (existing-feature audit + additions)

- Audit: features 1 (Snap-side AdBlockFix/Link/Dialog/Navigation controls), 3 (Config export/import incl. loadFromString), 5 (Reset Setup dialog launching SetupActivity) already existed -> reported, not rebuilt. Feature 7: 61 referenced but missing de_DE keys added; remaining missing keys are unreferenced (verifyTranslations clean for used keys).
- Added: VeilPulse indicator toggle row in UI Settings (PremiumPreferenceToggle test_mode / debug_test_mode, default on); Setup card row "Show setup again" (starts SetupActivity without config reset) above Reset; Settings footer "Veil <version> · Snapchat".
- Added: What's New dialog on Home (reads assets/changelog.txt, pref app_last_seen_version vs versionName, shows once per version; AestheticDialog).
- New lang keys en_US + de_DE: home_settings.{veil_pulse_label,onboarding_title,replay_onboarding_action,whats_new_title}.
- New asset: app/src/main/assets/changelog.txt (v1.7.7 highlights; maintain manually).
- Fix: Scripts globe button navigated to missing route manage_repos (crash) -> manage_script_repos (ScriptingRootSection.kt).
- Builds: compile-check.log OK 3m11s; build-features.log BUILD SUCCESSFUL 8m33s. Verified on emulator: globe opens Manage Script Repositories, What's New dialog shows, footer "Veil 1.7.7 · Snapchat", Settings localized, black-Settings bug on light skins (Lumina) no longer reproduces.
- Bug in first build: What's New title rendered raw key (AphelionHomeView's translation is not the home_settings category) -> now context.translation["manager.sections.home_settings.whats_new_title"]; rebuild build-features2.log for verification.
- NOTE: the live working tree for this fork is C:\Users\Public\purrfect-build\purrfect-v176 (branch fix/manager-layout). C:\Users\Daniela Schaffer\AndroidStudioProjects\purrfect is a separate upstream clone on dev without the fork changes.

## Session 2026-12-16 (4) - Bring-your-own Snapchat APK (no bundled APK)

- Removed the bundled Snapchat APK: app/src/main/assets/snapchat/snapchat.apk (201 MB) was gitignored (.gitignore line 30) and never in git; moved to C:\Users\Public\purrfect-build\snapchat-bundled-backup.apk. Debug APK drops from ~270 MB to 68 MB.
- TargetAppInstallScreen: removed copyBundledTargetApk/downloadTargetApk/installApk; added importPickedApk (SAF OpenDocument -> cacheDir/snapchat-picked.apk, package-name validation via getPackageArchiveInfo), cloneInstalledApks (sourceDir + splitSourceDirs -> cacheDir/snapchat-clone), installApks (1 APK -> ACTION_VIEW/FileProvider; multiple -> PackageInstaller MULTI-APK session with mutable PendingIntent), startCloneInstalled, apkPickerLauncher. UI: no source -> "Select Snapchat APK" + "Use installed Snapchat" (clone enabled only if installed); with source -> "Patch Snapchat" + "Choose a different APK".
- HeadlessPatchActivity: supports optional "apk" extra (file path) instead of only the bundled asset.
- Lang keys (en_US + de_DE under setup.patch_app; en only under setup.root_install_app): pick_apk_button, clone_installed_button, change_apk_button, invalid_apk_error, apk_selected_log, cloned_apks_log, clone_not_installed_error, no_source_error. Plus 96 referenced-but-missing de_DE keys translated (list_gap.py reports 0 used gaps; ~1039 unreferenced keys remain untranslated).
- Build build-apkpick.log BUILD SUCCESSFUL 22m05s (Rust rebuild after wsl --shutdown), installed.
- Emulator test (emulator-5554): clone of installed Snapchat works; "Snapchat is still installed. Uninstall it first to continue." guard works; SAF picker via DocumentsUI -> /sdcard/Download/snapchat-test.apk (201 MB) validated and patched; PackageInstaller install triggered the unknown-sources prompt (Veil -> Allow from this source), then install succeeded; setup completed and opened Home; patched com.snapchat.android 14.23.0.54 installed.
- Bug found in test: "Choose a different APK" only cleared the source and returned to the two source buttons instead of opening the picker -> now launches apkPickerLauncher after clearing (build-pickerfix.log BUILD SUCCESSFUL 12m39s; verified on emulator: tapping "Choose a different APK" opens DocumentsUI directly). armv7 build started (build-armv7.log).
- Release signing prepared: keystore copied to %USERPROFILE%\.android\veil-release.keystore; %USERPROFILE%\.gradle\gradle.properties has PS_RELEASE_STORE_PASSWORD / PS_RELEASE_KEY_ALIAS=veil / PS_RELEASE_KEY_PASSWORD (values in veil-release-KEEP-SAFE.txt). release.yml is workflow_dispatch only and expects PS_BASE_64, PS_RELEASE_KEY_ALIAS, PS_RELEASE_STORE_PASSWORD, PS_RELEASE_KEY_PASSWORD secrets.
- Emulator notes: windowed start with -no-snapshot-load -no-snapshot-save works; -no-window worked as fallback when OpenGL failed; host was memory-starved (Memory Compression ~9 GB) so stop Gradle daemons before booting and keep the AVD cold-booted.
- armv7 build build-armv7.log BUILD SUCCESSFUL in 57m29s (Rust armv7 from scratch; APK 66 MB); not installed (no armv7 hardware; emulator-5554 is x86_64).
- Commits: fix/manager-layout -> 3926959f (this batch) on top of 9213f6f2; merged fast-forward into release/1.7.7; local tag v1.7.7 on 3926959f.
- Push still blocked (GitHub credentials expired; GIT_TERMINAL_PROMPT=0 -> could not read Username for github.com); branches, tag and workflow stay local until a fresh `git push veil fix/manager-layout release/1.7.7 v1.7.7`.

## Session 2026-12-17 - Repatch hint for outdated patched Snapchat

- Phone setup finished by the user on device 1983d743 (Snapchat repatched 10:30:54, versionName 14.23.0.54, single base.apk, logged in, module loads "Loading Veil v1.7.7#unknown", SYSTEM_ALERT_WINDOW allow). Device disconnected ~12:00 and stayed offline.
- New Requirement `REPATCH_SNAPCHAT = 0b10000000000`; SetupActivity: `isSnapchatRepatchFlow`, `isRepatchFlow = isRedditRepatchFlow || isSnapchatRepatchFlow`, extra screen `PatchSnapchatScreen(flow = REPATCH)` route "repatchSnapchat", visibleScreens filter `!isRepatchFlow`; launched with `requirements=REPATCH_SNAPCHAT` (+ NEW_TASK). REPATCH flow skips the "still installed -> uninstall first" guard and clones the installed (already patched) Snapchat APK, repatching it with the same signing key (in-place update, no data loss).
- AphelionHomeView: What's New dialog now also opens when installed Snapchat's embedded module differs from the current Veil APK: reads `assets/lspatch/modules/io.github.praynikita.veil.apk` from `com.snapchat.android` sourceDir, compares `size:crc32` with `size:crc32` of Veil's own sourceDir APK. States NONE / UP_TO_DATE / OUTDATED / NOT_PATCHED (module entry missing). Dismiss stores `repatch_prompt_dismissed_sig` (current APK signature) so it does not nag again until the Veil APK changes. Confirm button = repatch action (opens Setup), warning icon + hint text. Helpers `SnapchatPatchState`, `veilApkSignature`, `inspectSnapchatPatch`, `openSnapchatRepatchSetup`.
- Lang keys en_US + de_DE under `manager.sections.home_settings`: repatch_action, repatch_outdated_hint, repatch_not_patched_hint. changelog.txt + changelogs-stable.txt lines added.
- TargetAppInstallScreen: install watcher poll cap raised 80 -> 500 (~96 s -> ~10 min) because the 225 MB PackageInstaller update took ~3 min on the emulator; watcher timed out and "Finish setup" stayed disabled until "Already Installed?" -> "Snapchat installed" was tapped.
- Builds: compile-repatch.log OK 4m40s; build-repatch.log OK 10m18s; build-repatch2.log OK 41m50s (throttled by memory pressure; emulator had to be killed to free ~6 GB).
- Emulator verification (emulator-5554, x86_64, then killed): new APK over old -> Home showed What's New dialog with warning icon/hint + "Repatch Snapchat" (e20-e21); repatch flow: Step 1 of 1 "Auto Patcher: Snapchat" -> "Use installed Snapchat" clone (e22-e23) -> "Patch Snapchat" ~3 min (e24-e26) -> "Install patched Snapchat" -> PackageInstaller "Update this app?" -> "App updated" (lastUpdateTime 2026-12-17 11:24:18) -> "Already Installed?" -> Finish setup -> Home, no dialog (e27-e34). Pulled installed Snapchat APK: embedded module `68453032:79c8ca3d` == current Veil APK signature -> MATCH.
- Dropped: user reported overlay / VeilPulse indicator "not working" then said "vergiss es"; no change made.
- Release state: local tag v1.7.7 still on 8f9d6ad9 (pre-repatch); workflow run 50014293269 status unchecked; new commits not yet pushed (GCM `git credential fill` timed out once).


