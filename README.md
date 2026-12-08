# Chiu

A personal finance tracker for Indian finances — accounts, credit cards, loans, UPI-aware
transactions, budgets, a finance calendar, and local-only privacy.

**Status:** Phase 0 — Android project scaffold in place. The design and phased
implementation plan live in [`docs/Chiu.md`](docs/Chiu.md).

## What it will be

- Native Android, Kotlin + Jetpack Compose.
- Fully local: no server, no account, no network calls. Your data never leaves the phone.
- Indian by default: `₹1,00,000` / lakh / crore formatting, UPI spend vs P2P vs
  self-transfer, SIP/EMI/credit-card cycles.
- Privacy mode: one toggle blurs every money value. Biometric lock guards access.

## Principles

- Test-driven development: no production code without a failing test first.
- Readable, modular, secure — see the engineering standards in the plan.
- Every amount renders through one `AmountText` primitive, so privacy mode can never leak.

## Repository layout

```
app/                    # Android application module
gradle/                 # wrapper + version catalog (libs.versions.toml)
docs/Chiu.md            # the plan: features, phases, rules, TDD strategy
progress.md             # live phase status and verified work
.github/workflows/      # CI (build/tests/lint/APK); pending GitHub `workflow` scope
```

## Building

Requirements: **JDK 21**, Android SDK with **platform 36** and **build-tools 36.0.0**.

```bash
# Point at your SDK (never committed)
echo "sdk.dir=$ANDROID_HOME" > local.properties

./gradlew assembleDebug          # debug APK
./gradlew testDebugUnitTest      # JVM unit tests
./gradlew lint                   # Android lint
```

The debug APK lands in `app/build/outputs/apk/debug/`.

Versions are pinned in `gradle/libs.versions.toml` and the Gradle wrapper. AGP is on
9.x; `compileSdk`/`targetSdk` are 36 until AGP supports 37. Do not edit `local.properties`
into git — it is ignored and machine-specific.

## Privacy

This repository is public. It must never contain real financial data, screenshots with
real amounts, keystores, or `local.properties`. See `.gitignore`.

## License

[MIT](LICENSE) © 2026 t4ngentt.
