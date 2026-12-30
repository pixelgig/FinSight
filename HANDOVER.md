# FinSight — handover notes (30 December 2026)

This file records where the project and tools are, what was done, what was built, what is left, and a prompt to start the next agent.

## 1. Project and tools on this PC

- **Project folder:** `C:\Users\Pc\OneDrive\Documents\FinSight` (moved here from the Freebuff local-projects folder on 30 December 2026).
- Git branch `main`, clean tree at commit `948e1f8` (not pushed). `HANDOVER.md` is in the repo root.
- **Android SDK (already on the PC):** `C:\Users\Pc\Documents\Codex\2026-12-20\now\work\sdk`
  - Platforms: `android-35`, `android-37.1` (installed this session), `android-37.2`
  - Build tools: `35.0.0`, `36.0.0`, `37.0.0` (`aapt2.exe`, `apksigner.bat`)
  - Also has `platform-tools`, `emulator`, `ndk`, `cmake`, `system-images`
- **JDK 21:** `C:\Users\Pc\jdk21\jdk-21.0.13.1+2` (Microsoft OpenJDK 21.0.13.1)
- `local.properties` (gitignored): `sdk.dir=C:/Users/Pc/Documents/Codex/2026-12-20/now/work/sdk`
  - Use forward slashes. Escaped backslashes fail with `SdkLocator.validateSdkPath` IOException.
- Gradle: wrapper downloads Gradle 9.9.3. AGP 9.5.3, Kotlin 2.4.21.
- Shell: Git Bash on Windows. Set env before Gradle:

```bash
cd "/c/Users/Pc/OneDrive/Documents/FinSight"
export JAVA_HOME="/c/Users/Pc/jdk21/jdk-21.0.13.1+2"
export PATH="$JAVA_HOME/bin:$PATH"
export ANDROID_HOME="C:/Users/Pc/Documents/Codex/2026-12-20/now/work/sdk"
```

- Leftover setup folders outside the project (can be deleted): `C:\Users\Pc\AndroidSdk`, `/tmp/sdkdl` (`jdk21.zip`, `cmdtools.zip`).
- Git identity is repo-local: `FinSight <FinSight@users.noreply.github.com>`.
- OneDrive will sync the folder. Gradle build output and `.gradle` are large; `.gitignore` already excludes build output.

## 2. What was created or changed

Committed in `522ef6d` (43 files changed). All changes are UI, resources, copy and tests; offline behavior, parser, database and permissions were not changed.

### Theme and design system
- `core/designsystem/src/main/java/com/finsight/tracker/ui/theme/colorscheme/FinSight.kt`: explicit `GlassScheme` (light/dark navy + mint + soft neutral) and `PaperScheme` (warm neutrals, teal hero). Both call `.withReadableInk()`.
- `core/designsystem/src/main/java/com/finsight/tracker/ui/theme/Color.kt`: default `md_theme_*` fallback palette replaced with FinSight navy/mint.
- `core/designsystem/src/main/java/com/finsight/tracker/ui/theme/Shape.kt`: rounder radii (6/10/14/20/28/24/32/48 dp).
- `core/designsystem/src/test/java/com/finsight/tracker/data/preferences/AppearancePreferenceNamesTest.kt`: fixed stale expectations (default font is `SYSTEM`; `ThemeStyle` now includes `GLASS`, `PAPER`).

### Brand assets
- `app/src/main/res/mipmap-anydpi/ic_launcher_foreground.xml`, `ic_launcher_monochrome.xml`: mint “F monogram + upward trend spark” mark, centered in the adaptive-icon safe zone.
- `app/src/main/res/drawable/finsight_mark.xml`, `ic_notification.xml`: same mark for in-app use and notifications.
- `app/src/main/res/values/ic_launcher_background.xml`: navy `#0A1B2E`.
- `app/src/main/res/values/themes.xml`, `values-night/themes.xml`: splash colors `#0A1B2E` / `#06111D`.

### Screens and components
- `app/src/main/java/com/finsight/tracker/navigation/FinSightBottomNavigation.kt`: glass floating pill, primary selected pill, primary Ask button, background gradient.
- `app/src/main/java/com/finsight/tracker/ui/components/NavDock.kt`: docked action button uses `primaryContainer`/`onPrimaryContainer`.
- `app/src/main/java/com/finsight/tracker/ui/components/cards/BalanceCard.kt`: 28 dp hero card, accent wash/rings use `primary` instead of hardcoded teal.
- `app/src/main/java/com/finsight/tracker/ui/components/FinSightEmptyState.kt`: rewritten; removed morph animation; rounded tonal badge with hairline border, kept mascot slot and actions.
- `app/src/main/java/com/finsight/tracker/presentation/onboarding/OnBoardingScreen.kt`: WelcomeStep brand badge with launcher mark; setup card restyled.
- `app/src/main/java/com/finsight/tracker/presentation/chat/ChatScreen.kt`: `ChatHero` places the signal mascot on a rounded tonal badge.
- `app/src/main/java/com/finsight/tracker/presentation/home/HomeShortcuts.kt`: shortcut tiles use `secondaryContainer` with hairline border.
- `app/src/main/java/com/finsight/tracker/presentation/share/ShareCard.kt`: Midnight/Aurora/Paper card palettes recolored to navy/mint/warm paper.
- `NOTICE.md`: added 30 December 2026 change note.

### Copy
- `app/src/main/res/values/strings_rules.xml`, `conscience_lines.xml`, `strings_settings.xml`: removed owl wording from default strings.
- All `values*/strings*.xml` and `conscience_lines.xml`: replaced 🦉 emoji (✨ in strings, 🌙 in conscience lines).

### Test fixes needed for Windows
- `app/src/test/.../VoiceEntryTest.kt`, `ChatTurnTest.kt`, `BrandIconsTest.kt`: removed `"` from three backticked test method names. Windows cannot create `.class` files with `"` in the name.

## 3. What was built and checked

- Debug APK (F-Droid flavor): `app/build/outputs/apk/fdroid/debug/app-fdroid-debug.apk`
  - Copied to `downloads/FinSight.apk` (66,721,251 bytes, SHA-256 `a425c4c1fdb7b9a991ec3c3f7e1c8a05d7ec0b941d40586a90f0a2323afdd2cd`).
  - Package `app.finsight.local.debug`, versionCode 116, versionName `0.2.0-debug`, compileSdk 37, targetSdk 36, minSdk 26, label FinSight.
  - Permissions kept as before (READ_SMS, RECEIVE_SMS, notifications, etc.).
  - Verified with `aapt2 dump badging/resources` and `apksigner verify` (V2 Android Debug cert). Icon resources present (`mipmap/ic_launcher`, `ic_launcher_round`, `ic_launcher_foreground`, `ic_launcher_monochrome`) and background is `#ff0a1b2e`.

Commands:
```bash
# Build debug APK
./gradlew :app:assembleFdroidDebug --max-workers=2 --no-configuration-cache

# Parser checks: 31 checks passed
bash finsight-tests/run.sh

# Design system tests: 42 passed (contrast, dark scheme, fonts, names)
./gradlew :core:designsystem:testDebugUnitTest --max-workers=2 --no-configuration-cache

# App meter contrast test: passed
./gradlew :app:testFdroidDebugUnitTest --tests "*MeterContrastTest" --max-workers=2 --no-configuration-cache
```

Verify APK (Git Bash):
```bash
SDK="/c/Users/Pc/Documents/Codex/2026-12-20/now/work/sdk"
APK="app/build/outputs/apk/fdroid/debug/app-fdroid-debug.apk"
"$SDK/build-tools/37.0.0/aapt2.exe" dump badging "$APK"
"$SDK/build-tools/37.0.0/apksigner.bat" verify "$APK"
```

## 4. What is still left

1. **On-device visual check (not done).** No emulator or phone was run. Check the APK on a device: launcher icon, splash, Glass light/dark, Paper light/dark, dock, Home, Transactions, Planning, Insights, Ask, Settings, onboarding, empty states, share cards.
2. **Screen-level polish not started** for Transactions, Planning, Insights/Analytics, Settings and the remaining onboarding steps. They inherit the new palette and shapes, but their layouts were not redesigned.
3. **Appearance settings previews** (theme style cards, font previews) were not reviewed or restyled.
4. **Motion and loading states** were not tuned or checked.
5. **Hardcoded colors remain** in `TagBreakdownCard.kt` (Google-style category colors) and `AchievementBadge` if full brand consistency is wanted.
6. **Owl leftovers in non-visual code**: `Mascot.kt` draws only the 3-bar signal, but dead owl geometry remains in `MascotShapes.kt` and in comments/tests (about 11 files). Localized `conscience_lines.xml` still contain translated words for “owl” in some languages (emoji was replaced only).
7. **FINSIGHT.md and `docs/` do not exist** in the repo (`FINSIGHT.md` was deleted in `e995cac`).
8. **Release work**: only the F-Droid debug variant was built. No signed release APK/AAB, no version bump, no F-Droid/Play metadata update, and no `git push` (commits are local).

## 5. Prompt for the next agent (Antigravity)

Copy the text below into Antigravity:

```text
Continue the FinSight Android redesign in C:\Users\Pc\OneDrive\Documents\FinSight (Windows, Git Bash).

Read HANDOVER.md, AGENTS.md, README.md, NOTICE.md and TRADEMARKS.md first, then check git log and git status.

Tools already on this PC:
- Android SDK: C:\Users\Pc\Documents\Codex\2026-12-20\now\work\sdk (platforms 35, 37.1, 37.2; build-tools 35.0.0, 36.0.0, 37.0.0; aapt2 and apksigner are in build-tools\37.0.0)
- JDK 21: C:\Users\Pc\jdk21\jdk-21.0.13.1+2
- local.properties already points to the SDK. Do not use escaped backslashes there.

Before Gradle commands run:
  export JAVA_HOME="/c/Users/Pc/jdk21/jdk-21.0.13.1+2"
  export PATH="$JAVA_HOME/bin:$PATH"
  export ANDROID_HOME="C:/Users/Pc/Documents/Codex/2026-12-20/now/work/sdk"

State at commit 948e1f8:
- Navy/mint Glass (default) and warm Paper schemes, rounder shapes, new F monogram launcher and notification mark, navy splash, restyled floating dock, Home hero and shortcuts, empty state, chat hero, onboarding welcome, share card themes, and owl copy cleanup are done.
- Build passes with: ./gradlew :app:assembleFdroidDebug --max-workers=2 --no-configuration-cache
- Parser checks pass: bash finsight-tests/run.sh (31 checks)
- Tests pass: ./gradlew :core:designsystem:testDebugUnitTest and ./gradlew :app:testFdroidDebugUnitTest --tests "*MeterContrastTest"
- Updated APK is at downloads\FinSight.apk

Your tasks:
1. Keep the app fully offline, keep AGPL attribution and database compatibility, and do not remove features.
2. Review the APK on a device or emulator for the first time and fix visual problems on the main screens.
3. Continue screen-level FinSight polish for Transactions, Planning, Insights, Ask, Settings and the remaining onboarding steps. Keep the design original and avoid PennyWise shapes, owl mascots and green-heavy visuals.
4. Review appearance previews and motion/loading states. Clean up hardcoded category colors in TagBreakdownCard.kt and AchievementBadge if useful.
5. After each phase, run the parser checks, build the debug APK, verify package, permissions, launcher icon and signature, update downloads\FinSight.apk, update NOTICE.md and HANDOVER.md, and commit clearly to main. Do not push unless asked.
6. Report what you checked, what failed, and what you could not check. Do not call the redesign complete until the main screens are reviewed and the build passes.
```
