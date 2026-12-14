# Chiu release guide

## Current release

| Field | Value |
|---|---|
| `versionName` | `1.0.0` |
| `versionCode` | `1` |
| Min SDK | 26 |
| Target/compile SDK | 36 |
| Minify | Off for 1.0; Android lint is the gate |
| Signing | `keystore.properties` or environment variables, never committed |
| Last signed build | APK **17,131,362 bytes**; AAB **16,521,115 bytes**; `apksigner verify` passes |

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

Check `versionName=1.0.0` and `versionCode=1`.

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
8. Upgrade from the previous release build; confirm schema 12→13 data survives.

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
