# FinSight — handover notes (30 December 2026)

This file records what was done on this Windows PC, where the tools and files are, what was built, and what is left.

## 1. Tools and paths on this PC

- Project: `C:\Users\Pc\.config\freebuff-desktop\local-projects\21a51bc9-4db0-41e3-a884-2df4ca6c3c31\FinSight` (Git branch `main`, clean tree at commit `522ef6d`; not pushed).
- Android SDK (already on the PC): `C:\Users\Pc\Documents\Codex\2026-12-20\now\work\sdk`
  - Platforms: `android-35`, `android-37.1` (installed this session), `android-37.2`
  - Build tools: `35.0.0`, `36.0.0`, `37.0.0` (`aapt2.exe`, `apksigner.bat`)
  - Also has `platform-tools`, `emulator`, `ndk`, `cmake`, `system-images`
- JDK 21: `C:\Users\Pc\jdk21\jdk-21.0.13.1+2` (Microsoft OpenJDK 21.0.13.1)
- `FinSight/local.properties` (gitignored): `sdk.dir=C:/Users/Pc/Documents/Codex/2026-12-20/now/work/sdk`
  - Use forward slashes. Escaped backslashes fail with `SdkLocator.validateSdkPath` IOException.
- Gradle: wrapper downloads Gradle 9.9.3. AGP 9.5.3, Kotlin 2.4.21.
- Shell used: Git Bash on Windows. Set env before Gradle:

```bash
cd FinSight
export JAVA_HOME="/c/Users/Pc/jdk21/jdk-21.0.13.1+2"
export PATH="$JAVA_HOME/bin:$PATH"
export ANDROID_HOME="C:/Users/Pc/Documents/Codex/2026-12-20/now/work/sdk"
```

- Leftover duplicates from setup (outside project, can be deleted): `C:\Users\Pc\AndroidSdk`, `/tmp/sdkdl` (`jdk21.zip`, `cmdtools.zip`).
- Git identity was set repo-local to match history: `FinSight <FinSight@users.noreply.github.com>`.

## 2. What was created or changed

Committed in `522ef6d` (43 files changed). All changes are UI, resources, copy and tests; offline behavior, parser, database and permissions were not changed.

### Theme and design system
- `core/designsystem/src/main/java/com/finsight/tracker/ui/theme/colorscheme/FinSight.kt`: full explicit `GlassScheme` (light/dark navy + mint + soft neutral) and `PaperScheme` (warm neutrals, teal hero). Both call `.withReadableInk()`.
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

- Debug APK (F-Droid flavor): `FinSight/app/build/outputs/apk/fdroid/debug/app-fdroid-debug.apk`
  - Copied to `FinSight/downloads/FinSight.apk` (66,721,251 bytes, SHA-256 `a425c4c1fdb7b9a991ec3c3f7e1c8a05d7ec0b941d40586a90f0a2323afdd2cd`).
  - Package `app.finsight.local.debug`, versionCode 116, versionName `0.2.0-debug`, compileSdk 37, targetSdk 36, minSdk 26, label FinSight.
  - Permissions kept as before (READ_SMS, RECEIVE_SMS, notifications, etc.).
  - Verified with `aapt2 dump badging/resources` and `apksigner verify` (V2 Android Debug cert). Icon resources present (`mipmap/ic_launcher`, `ic_launcher_round`, `ic_launcher_foreground`, `ic_launcher_monochrome`) and background is `#ff0a1b2e`.

Commands:
```bash
# Build debug APK (about 19 min first run, 33 s incremental)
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
8. **Release work**: only the F-Droid debug variant was built. No signed release APK/AAB, no version bump, no F-Droid/Play metadata update, and no `git push` (commit `522ef6d` is local).
