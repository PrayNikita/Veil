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
