# Chiu

A personal finance tracker for Indian finances — accounts, credit cards, loans, UPI-aware
transactions, budgets, a finance calendar, net worth, CSV export, local reminders, and
local-only privacy.

**Status:** 1.1.1 motion, navigation and state-resilience release — builds on 1.1.0's
statement surface and trust fixes with Phase 14: `ChiuMotion` tokens, explicit Nav3/
predictive-back transitions, system/dirty back handling, sheet hide-before-clear continuity,
focus/IME cleanup, saveable filter/form state, `SavedStateHandle` drafts, snackbar/dock
insets, a moving dock indicator, and reduced-motion tests. The working tree also contains
**Phase 15 — Copy, journeys & depth** (unreleased): global-neutral copy cleanup, filtered
transaction context/selection/transfer/bulk Undo, add-sheet ordering/recent-account default,
bill presets/pickers, calendar add-on-day/due bills, Settings Manage/local-only contract,
Net Worth labels/trend/ledger links, and ADR-0012 deferrals/guardrails. **574 tests pass**,
lint is **0 errors / 26 warnings**, and the signed APK/AAB are built (`chiu-release.apk`
25.06 MB, `chiu-release.aab` 20.65 MB) and published on the
[`v1.1.1` release](https://github.com/t4ngentt/chiu/releases/tag/v1.1.1). Device smoke for
1.1.1, Phase 14/15 hardware-only checks remain recommended; the prior 1.0.2 device check was
clean.
Accounts, transactions, ledger, transfers, editable categories, tags, merchant autocomplete,
saved entries, bulk categorize, P2P-aware spending, dashboard/Flow reports, budgets/goals,
credit-card/loan dues, net worth, recurring bills, CSV export, advanced filters, local
reminders, privacy/security, and a quick-add widget. **574 tests pass** on the pinned
toolchain. The plan lives in [`docs/Chiu.md`](docs/Chiu.md); verified status lives in
[`progress.md`](progress.md); release steps are in [`docs/RELEASE.md`](docs/RELEASE.md).

## What it is

- Native Android, Kotlin + Jetpack Compose.
- Fully local: no server, no account, no network calls. Your data never leaves the phone.
- The Room database is encrypted at rest with SQLCipher; the random passphrase is wrapped by
  an Android Keystore key. CSV exports are plaintext and remain the user's responsibility.
- Indian by default: `₹1,00,000` / lakh / crore formatting, UPI spend vs P2P vs
  self-transfer, SIP/EMI/credit-card cycles.
- Privacy mode: one toggle blurs every money value. Biometric lock guards access.
- Portable: CSV export covers accounts, transactions, categories, tags, budgets, goals,
  recurring bills, and occurrences.
- Prepared for 1.0: screenshot blocking, recent-apps privacy, lock timeout, local
  due/budget/review reminders, and recurring bills with safe-to-spend integration.

## Principles

- Test-driven development: no production code without a failing test first.
- Readable, modular, secure — see the engineering standards in the plan.
- Every amount renders through one `AmountText` primitive, so privacy mode can never leak.
- Visualization-first: charts and typography carry the insight, not decoration. Premium,
  calm, scannable.

## Repository layout

```
app/                    # Android application module
gradle/                 # wrapper + version catalog (libs.versions.toml)
scripts/dev-env.sh      # Codespace-only toolchain setup
docs/Chiu.md            # the plan: features, phases, rules, TDD strategy
docs/DESIGN.md          # visual design: type, colour, charts, motion, copy
docs/DESIGN_RESEARCH.md # evidence, sources, palette ratios, screen rationale
docs/FEATURE_ANALYSIS_2026.md # Sure/market analysis and the prioritized feature menu
docs/UI_AUDIT.md        # visual, accessibility, and tap-effort audit
docs/DESIGN_AGENT_BRIEF.md # design-review charter for future UI work
docs/DESIGN_REVIEW_1.0.2.md # current design-review findings and resolutions
docs/SECURITY_PERFORMANCE_AUDIT.md # security, performance, and retention audit
docs/SCREENSHOT_MATRIX.md # on-demand light/dark/200%/privacy preview coverage
docs/adr/               # architecture decision records
docs/ci/android.yml     # CI workflow template (enable with docs/ci/README.md)
progress.md             # live phase status and verified work
HANDOFF.md              # resume here: setup, next steps, open blockers
```

## Building

Requirements: **JDK 21 (full JDK with `javac`)**, Android SDK with **platform 36** and **build-tools 36.0.0**.

On this development machine:

```bash
source scripts/dev-env.sh        # sets JDK/SDK/Gradle paths, writes local.properties

./gradlew assembleDebug          # debug APK
./gradlew testDebugUnitTest      # JVM unit tests
./gradlew lint                   # Android lint
```

Anywhere else, point Gradle at your SDK first (never committed):

```bash
echo "sdk.dir=$ANDROID_HOME" > local.properties
./gradlew assembleDebug
```

The debug APK lands in `app/build/outputs/apk/debug/`.

For a signed release, follow [`docs/RELEASE.md`](docs/RELEASE.md). The short version:

```bash
source /path/to/signing.env          # four CHIU_* signing variables
./gradlew assembleRelease bundleRelease
```

Release outputs land in `app/build/outputs/apk/release/` and
`app/build/outputs/bundle/release/`. Never commit the keystore or its passwords.

Versions are pinned in `gradle/libs.versions.toml` and the Gradle wrapper. AGP is on
9.x; `compileSdk`/`targetSdk` are 36 until AGP supports 37. Do not edit `local.properties`
into git — it is ignored and machine-specific.

## Privacy

This repository is public. It must never contain real financial data, screenshots with
real amounts, keystores, or `local.properties`. See `.gitignore`.

## License

[MIT](LICENSE) © 2026 t4ngentt.
