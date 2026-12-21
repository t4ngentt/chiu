# Chiu release guide

## Current release

| Field | Value |
|---|---|
| `versionName` | `1.3.0` |
| `versionCode` | `8` |
| Min SDK | 26 |
| Target/compile SDK | 36 |
| Minify | Off for 1.0.x–1.3.x; Android lint is the gate |
| Signing | `keystore.properties` or environment variables, never committed |
| Last signed build | APK **25,295,341 bytes**; AAB **20,845,153 bytes**; `apksigner verify` and `jarsigner -verify` pass; `libsqlcipher.so` present for all four ABIs |
| Previous release | `1.2.1` (versionCode `7`), APK **25,187,773 bytes**; AAB **20,751,398 bytes**; `1.2.0` (versionCode `6`), APK **25,187,769 bytes**; AAB **20,751,566 bytes**; `1.1.1` (versionCode `5`), APK **25,059,769 bytes**; AAB **20,653,594 bytes**; `1.1.0` (versionCode `4`), APK **25,025,293 bytes**; AAB **20,621,283 bytes**; `1.0.2` (versionCode `3`), APK **24,971,665 bytes**; AAB **20,568,973 bytes**; `1.0.1` (versionCode `2`), APK **24,933,301 bytes**; AAB **20,536,619 bytes**; `1.0.0` APK **17,131,362 bytes** |

## Signing

Chiu expects four values. Put them in a **local** `keystore.properties` at the repository
root (gitignored), or export them as environment variables:

```properties
storeFile=/absolute/path/to/chiu-release.jks
storePassword=...
keyAlias=chiu
keyPassword=...
```

Environment equivalents:

```bash
export CHIU_KEYSTORE_PATH=/absolute/path/to/chiu-release.jks
export CHIU_KEYSTORE_PASSWORD=...
export CHIU_KEY_ALIAS=chiu
export CHIU_KEY_PASSWORD=...
```

`app/build.gradle.kts` configures the release signing config only when all four values are
present. Without them, `assembleRelease` produces an unsigned APK for local inspection.

### First keystore

Generate it **outside the repository** and back it up in a password manager or offline
vault. Losing it means you cannot publish updates to the same Play Store listing.

```bash
mkdir -p ~/.chiu-keystore
keytool -genkeypair -v \
  -keystore ~/.chiu-keystore/chiu-release.jks \
  -alias chiu \
  -keyalg RSA -keysize 4096 -validity 10000 \
  -storepass "$(openssl rand -hex 24)" \
  -keypass "$(openssl rand -hex 24)" \
  -dname "CN=Chiu, OU=Mobile, O=Chiu, L=Bengaluru, ST=Karnataka, C=IN"
```

Store the generated passwords in the same vault. Do not put them in the repository,
`gradle.properties`, `local.properties`, CI logs, or screenshots.

## Build

```bash
source scripts/dev-env.sh
./gradlew --no-daemon testDebugUnitTest lintDebug
./gradlew --no-daemon assembleRelease bundleRelease
```

Artifacts:

- `app/build/outputs/apk/release/app-release.apk`
- `app/build/outputs/bundle/release/app-release.aab`

Copy the APK to the repository root as `chiu-release.apk` for direct sideloading, and the
AAB for Play Console upload.

## Verify

```bash
$ANDROID_HOME/build-tools/36.0.0/apksigner verify --print-certs chiu-release.apk
$ANDROID_HOME/build-tools/36.0.0/aapt dump badging chiu-release.apk | head
```

Check `versionName=1.3.0` and `versionCode=8`.

## 1.3.0 checklist

- [x] `versionName` 1.3.0 / `versionCode` 8
- [x] full unit suite green (716 tests)
- [x] `lintDebug` 0 errors / 27 warnings (no new source warnings; dependency-update delta)
- [x] Phase 18 capture/compare/attachments shipped; Room schema v14 migration verified
- [x] signed APK/AAB built and verified (existing Chiu certificate)
- [x] APK/AAB contain `libsqlcipher.so` for arm64-v8a, armeabi-v7a, x86, and x86_64
- [x] Tag `v1.3.0` and GitHub release published with the signed APK/AAB:
      https://github.com/t4ngentt/chiu/releases/tag/v1.3.0
- [ ] device smoke for 1.3.0 (merchant completion IME/cursor, calculator keys, Compare
      drill-down, attachments picker/FileProvider/rotation, rendered preview/device QA,
      TalkBack, lock/privacy, Phase 16 backlog) — recommended; prior 1.0.2 device check was
      clean

SHA-256: APK `de0897ea8fa5011304118db1d2c63564f18bf72c3ec5e9b87217e7094888eaf6`; AAB `4f0404efca42f3d5fbeab313b59bf2cd3763a1cb5789392218b2f4ba99b3055f`.

## 1.2.1 checklist

- [x] `versionName` 1.2.1 / `versionCode` 7
- [x] full unit suite green (611 tests)
- [x] `lintDebug` 0 errors / 26 warnings (no new warnings vs baseline)
- [x] floating dock rounded shadow fixed (size animation moved inside Surface content)
- [x] signed APK/AAB built and verified (existing Chiu certificate)
- [x] APK/AAB contain `libsqlcipher.so` for arm64-v8a, armeabi-v7a, x86, and x86_64
- [x] Tag `v1.2.1` and GitHub release published with the signed APK/AAB:
      https://github.com/t4ngentt/chiu/releases/tag/v1.2.1
- [ ] device smoke for 1.2.1 (floating dock shadow, rendered preview/device QA, TalkBack,
      lock/privacy, dirty-discard dialogs, calendar grid, widget) — recommended; prior 1.0.2
      device check was clean

SHA-256: APK `218c371bd7e851e5b694f6600f54ffcf2bf5ac774f540eb97a6bdc6b45565d42`;
AAB `64cc98d08ba63a4f04d7f9f372afa2e2aa60bbe78896214cff87b0bb20bf8ec7`.

## 1.2.0 checklist

- [x] `versionName` 1.2.0 / `versionCode` 6
- [x] full unit suite green (611 tests)
- [x] `lintDebug` 0 errors / 26 warnings (no new warnings vs baseline)
- [x] signed APK/AAB built and verified (existing Chiu certificate)
- [x] APK/AAB contain `libsqlcipher.so` for arm64-v8a, armeabi-v7a, x86, and x86_64
- [x] Tag `v1.2.0` and GitHub release published with the signed APK/AAB:
      https://github.com/t4ngentt/chiu/releases/tag/v1.2.0
- [ ] device smoke for 1.2.0 (rendered preview/golden matrix, TalkBack, lock/privacy,
      onboarding day pickers, dirty-discard dialogs, 320dp calendar grid, widget) —
      recommended; prior 1.0.2 device check was clean

SHA-256: APK `c000c409b355e7b6816edc14f24ed013ce2fa2eb1c8690e0da0fa54d8ff3367d`;
AAB `6419d7a00ab452d73d6d820f562795f9e509f62e139e74545b5cb98b4f14b131`.

## 1.1.1 checklist

- [x] `versionName` 1.1.1 / `versionCode` 5
- [x] full unit suite green (554 tests)
- [x] `lintDebug` 0 errors / 29 warnings (28 prior + expected API-33 predictive-back attribute)
- [x] signed APK/AAB built and verified
- [x] APK/AAB contain `libsqlcipher.so` for arm64-v8a, armeabi-v7a, x86, and x86_64
- [x] Tag `v1.1.1` and GitHub release published with the signed APK/AAB
- [ ] device smoke for 1.1.1 (predictive-back feel, sheet hide/focus/IME, rotation/process-death
      restoration, lock/unlock without refocus) — recommended; prior 1.0.2 device check was clean

SHA-256: APK `abdd08fef91a3848c0690fc3872800c152fd4c0297e098c36d19682541c9fe20`;
AAB `e8b15342570dda24577145c2555300d0a134ca775a36f5efa1cc622f8d9b2016`.

## 1.1.0 checklist

- [x] `versionName` 1.1.0 / `versionCode` 4
- [x] full unit suite green (535 tests)
- [x] `lintDebug` 0 errors / 28 warnings
- [x] signed APK/AAB built and verified
- [x] APK/AAB contain `libsqlcipher.so` for arm64-v8a, armeabi-v7a, x86, and x86_64
- [x] Tag `v1.1.0` and GitHub release published with the signed APK/AAB
- [ ] device smoke for 1.1.0 (onboarding card/loan fields, lock overlay, widget undo,
      large-text/TalkBack) — recommended; prior 1.0.2 device check was clean

SHA-256: APK `9e821f7b88257ac35546c8f3a3e21521f1a4b7937d33634a797693f593606bfd`;
AAB `3c6c2a2800c84cc3060a2618ed35b9df342c2170ea82d67e74a936a13150b860`.

## 1.0.2 checklist

- [x] full unit suite green (495 tests)
- [x] `lintDebug` 0 errors / 32 warnings
- [x] signed APK/AAB built and verified
- [x] APK/AAB contain `libsqlcipher.so` for arm64-v8a, armeabi-v7a, x86, and x86_64
- [x] Tag `v1.0.2` and GitHub release published with the signed APK/AAB
- [x] live grouping checked in Indian and Western modes, including middle-of-number edit
- [x] progressive disclosure / select / filter chip / first-bill row smoke
- [x] widget quick-add token and large-text widget smoke
- [x] upgrade from 1.0.1 with data

User-reported clean 1.0.2 device check: 2026-12-14.

## 1.0.1 database encryption

The 1.0.1 build encrypts the Room database with SQLCipher (ADR-0011).

- On the first launch over an existing 1.0.0 install, `chiu.db` is converted in place. The
  plaintext file is moved aside only after the encrypted copy is written and non-empty; the
  plaintext backup is removed only after the encrypted file is in place, and is restored if
  the final rename fails.
- The database passphrase lives in `noBackupFilesDir/chiu_db_key.bin`, wrapped by an Android
  Keystore key. Do not clear app data or restore the database without the key.
- **Do not downgrade to 1.0.0 after opening 1.0.1**; 1.0.0 cannot read the encrypted file.
- Verify the upgrade on a real device with real 1.0.0 data: row counts match, the app opens
  after a cold start, and `chiu.db` no longer starts with `SQLite format 3`.
- CSV exports remain unencrypted. The export hint says so; treat the zip as sensitive.
- Verify the APK contains `libsqlcipher.so` for each packaged ABI:

```bash
unzip -l chiu-release.apk | grep libsqlcipher
```

## Install / upgrade smoke

On a real device:

1. Uninstall any debug build (different signing key).
2. Install `chiu-release.apk`; cold launch.
3. Complete onboarding, add an account, add a transaction, create a recurring bill, mark it
   paid, open Net worth, apply a filter, export CSV.
4. Enable reminders and confirm the notification permission flow.
5. Enable screenshot blocking and recents privacy; verify both.
6. Enable biometric lock, background the app past the timeout, unlock.
7. Restart the phone and confirm the widget, reminders, and data survive.
8. Upgrade from the 1.0.0 release build with real data; confirm schema 13 data and row
   counts survive the encryption migration.
9. With biometric lock on, tap the widget: the quick-add sheet must open without a
   biometric prompt, save in two taps, and return to the launcher; reopening the app must
   still prompt.
10. Toggle **Quick-add widget → Use app theme colors** and confirm the live widget switches
    between the green card and the light/dark app palette.
11. With the keyboard open in the add sheet, confirm Save and Delete stay visible above it,
    including at 200% font scale.
12. In Calendar, open a day and tap a transaction; the edit sheet must open and saving must
    show the confirmation snackbar.

## Release checklist

- [x] `versionName` / `versionCode` bumped
- [x] signing values present outside the repo
- [x] `testDebugUnitTest` green
- [x] `lintDebug` 0 errors
- [x] `assembleRelease` + `bundleRelease` green
- [x] `apksigner verify` passes
- [x] clean install + upgrade smoke (user-reported 2026-12-14)
- [x] README/release notes updated
- [x] APK/AAB pushed and tagged `v1.0.0`
- [ ] keystore backed up separately
- [ ] Play Console upload

### 1.0.1 checklist

- [x] `versionName` 1.0.1 / `versionCode` 2
- [x] SQLCipher dependency and Keystore-wrapped passphrase (ADR-0011)
- [x] `testDebugUnitTest` — 479 tests, 0 failures
- [x] `lintDebug` — 0 errors / 32 warnings
- [x] `assembleRelease` + `bundleRelease` green
- [x] APK contains `libsqlcipher.so` for each ABI
- [x] Tag `v1.0.1` and GitHub release published with the signed APK/AAB
- [ ] upgrade smoke from 1.0.0 with real data; encrypted file verified
- [ ] widget quick add with biometric on/off; widget theme toggle
- [ ] TalkBack + 200% font pass on device
- [ ] keystore backed up separately
- [ ] Play Console upload (out of scope for now)

## Lint and static analysis

Android lint is the current gate. `ktlint` and `detekt` are deliberately deferred: their
Gradle plugin support lags AGP 9 / Kotlin 2.3, and adding them mid-release risks a
non-reproducible build. Revisit them in 1.0.x with a standalone CLI or a compatible plugin.

## Known release limits

- No emulator or device is available on the build box; install/upgrade and biometric/widget
  smoke must happen on real hardware.
- `minifyEnabled` is off for 1.0. Enable R8 in a 1.0.x hardening pass with a full regression
  run.
- The release APK is signed with the key described above; it is not a Play Store upload until
  the AAB is uploaded with the same key.
