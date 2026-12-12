# AGENT_LOG

## Session 2026-12-12 — Autonomous run

### Environment / blockers
- GitHub auth MISSING: `gh auth status` not logged in, `GITHUB_TOKEN`/`GH_TOKEN` unset -> `BLOCKER.md`. Push/PR and issue scraping blocked; local work continues.
- Old PAT from chat must be revoked.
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
- Rebuild + reinstall, verify light/dark screenshots incl. opaque bottom bar and new Scripts CTA.
- Then Step 2 issues (local TODO/FIXME available; GitHub part blocked), Step 3 wishes, Step 4 PLAN.md + subagent review; commit locally on `ui-redesign`.
