# CI workflow

`android.yml` is the Android CI workflow. It is **active** at
[`.github/workflows/android.yml`](../../.github/workflows/android.yml) and runs on every push
and pull request to `main`:

- Temurin JDK 21 + `android-actions/setup-android@v4`.
- Installs platform 36 and build-tools 36.0.0.
- Runs `./gradlew --no-daemon assembleDebug testDebugUnitTest lint`.
- Uploads the debug APK artifact.

`docs/ci/android.yml` is the tracked source of truth. If you change the workflow, update the
template first and copy it into `.github/workflows/android.yml` so a fresh clone cannot lose
it:

```bash
cp docs/ci/android.yml .github/workflows/android.yml
```

Notes:

- `setup-android@v4` is required; v3 tries to install the retired `sdkmanager tools` package
  and fails on current runners.
- `gradle.properties` uses a 1 GB metaspace ceiling so Android lint fits on the GitHub
  runner.
- The workflow uses the pinned Gradle wrapper (9.1.0), unlike the local verification box,
  which used a cached 9.6.1 because the 9.1.0 distribution download stalled.
