# Handoff — resume here

Snapshot taken **2026-12-09**. Branch `main`, HEAD `eacf44c` plus the documentation commit.
Working tree clean; nothing has been pushed (the user asked for local-only commits).

Read in this order:

1. **This file** — where we stopped and what to do next.
2. [`progress.md`](progress.md) — phase status, evidence, blockers, session log.
3. [`docs/Chiu.md`](docs/Chiu.md) — the plan, rules, phases, TDD strategy.
4. [`docs/DESIGN.md`](docs/DESIGN.md) + [`docs/DESIGN_RESEARCH.md`](docs/DESIGN_RESEARCH.md)
   before touching UI.

---

## Where the project is

| Phase | Status |
|---|---|
| 0 — Foundations | **Done (code)**. CI active and green; ktlint/detekt deferred to Phase 10. |
| 1 — Data core & accounts | **Done (code)**. Device smoke pending. |
| 2 — Manual entry engine | **Done (code)**. Ledger, transfers, edit/delete/undo, filters. |
| 3 — Organizing | **Done (code)**. Categories, tags, merchants, saved entries, bulk categorize. |
| 4 — Indian semantics | **Done (code)**. Spend/P2P class, per-currency spending totals. |
| 5 — Dashboard & reports | **Done (code)**. Home, charts, Flow, dock; screenshot matrix pending. |
| 6 — Budgets & goals | **Done (code)**. Safe-to-spend, category budgets, alerts, goals. |
| 7 — Finance calendar | **Next.** |
| 8–11 | Not started. |

**Tests:** 245 JVM/Compose tests. **Build:** debug APK + lint green. Room schemas 1–10
committed.

**Verification caveat:** the local PC has the pinned AGP/Kotlin/SDK versions, but the
wrapper's Gradle 9.1.0 download stalled. Verification used the cached Gradle **9.6.1**
with a **JDK 17 toolchain**; `gradle/wrapper/gradle-wrapper.properties` still pins 9.1.0.
Re-run `./gradlew` on a machine with the 9.1.0 distribution before a release.

---

## Set up on the local PC

1. `git clone https://github.com/t4ngentt/chiu.git` and open the folder in Android Studio.
2. **Gradle JDK: 21** (full JDK). This project also declares `jvmToolchain(17)`, so a JDK 17
   must be visible to Gradle (Android Studio's JBR 17/21 usually covers this). If Gradle
   cannot find it, install JDK 17 and set `org.gradle.java.installations.paths`. On the
   verification PC it lives at `/home/tangent/.local/jdk17/jdk-17.0.21.1+2`.
3. SDK: **platform 36** + **build-tools 36.0.0**. Android Studio will offer to install them.
4. Let Android Studio create `local.properties`; it is gitignored and must not be committed.
5. Verify:

   ```bash
   ./gradlew testDebugUnitTest
   ./gradlew lint
   ./gradlew assembleDebug
   ```

**Do not source `scripts/dev-env.sh` on the local PC.** It exists for the old Codespace and
points `ANDROID_HOME` at `/tmp/android-sdk` and `GRADLE_USER_HOME` at `/tmp/gradle`.

### Version guardrails

- AGP **9.0.1**, Gradle wrapper **9.1.0**, Kotlin **2.3.20**, JDK **21** to run Gradle.
- `compileSdk`/`targetSdk` **36**. AGP 9.0.1 does not support 37.
- Robolectric tests are pinned to **SDK 35**.
- `gradle.properties` is tuned for an 8 GB machine: 2 GB heap, one worker, Kotlin
  in-process, configuration cache off. On a stronger PC you may raise the heap, but change
  it deliberately and commit the change.

---

## What to do next (Phase 7 — finance calendar)

1. Replace the Calendar dock placeholder with a month grid of debit events.
2. Tap a day → bottom sheet with that day's transactions; navigate months and jump to today.
3. Use `SpendingCalculator`/`ReportPeriod` for day totals; calendar totals must match the
   ledger exactly.
4. Handle month boundaries and leap days in domain tests.
5. Keep Loading/Empty/Error/Content states and accessible day labels.

### Known gaps / deliberate deferrals

- Roborazzi screenshot matrix (Home/Flow/Budgets light/dark/empty) is still pending;
  emulator screenshots and a dark-mode pass were done manually.
- Calendar dock destination is an honest placeholder until Phase 7.
- Budget rollover and recurring transactions are deferred; committed recurring spending is
  a manual input. See ADR-0009.
- Transfers cannot be edited as a group yet; delete and recreate.
- Tags are a pipe-delimited column, not entities. Rename/delete/global tag UI is deferred;
  see ADR-0006 for when to promote them to tables.
- Saved entries prefill the sheet (two taps), not an immediate one-tap post. This avoids
  accidental duplicate entries.
- No payment-channel field (GPay/PhonePe/cash) by design; see locked decision 4.
- No physical-device run yet (API 36 emulator passes done); privacy mode/biometrics/
  FLAG_SECURE remain Phase 9.
- Vico 2.4.4 is pinned because 2.5.x requires compileSdk 37 / AGP 9.1.

---

## Open blockers / deferred

- **CI is active and green** on `main` (`.github/workflows/android.yml`).
- **ktlint + detekt** deferred to Phase 10.
- **Physical-device smoke run** still pending. Checklist: create bank/card/loan, add/edit/
  delete/undo a transaction, open the ledger, make a transfer, reconcile, create a category,
  add tags, repeat a saved entry, bulk categorize, toggle grouping.
- **Gradle wrapper 9.1.0** distribution was not available on the verification box.

---

## Rules for whoever resumes

1. `git pull` first. Check `git status`; if the local PC left uncommitted work, inspect it
   before touching anything.
2. Read `progress.md`; a phase is `Done` only with evidence.
3. TDD: failing test → RED verified → minimum code → GREEN → full suite → commit.
4. Conventional Commits, one logical change per commit. Push each slice when the user asks.
5. Update `progress.md` at every phase/milestone change. Never mark a phase done in
   `docs/Chiu.md`; status lives in `progress.md`.
6. Money only through `AmountText`; every user-facing string in `strings.xml`; no secrets,
   real financial data, or keystores in the public repo.
7. If a skill/suggestion contradicts a locked decision, `docs/Chiu.md` wins; record the
   conflict instead of silently following it.

---

## Map

```
app/src/main/kotlin/com/chiu/finance/
  core/        money formatter/parser, AmountText, UUID v7
  domain/      accounts, transactions, ledger, transfers, categories, saved, reports,
               budgets and goals
  data/        Room entities/DAOs/mappers/repositories, DataStore
  di/          Hilt modules
  ui/          dashboard, charts, flow, budgets, accounts, ledger, transactions,
               categories, navigation (dock), settings, theme
app/src/test/  mirrors the packages + integration/
docs/          plan, design, ADRs (0001–0006), CI template
progress.md    phase status + session log
HANDOFF.md     this file
```

Latest commits: `7c517fa` (CI metaspace), `ca057f3` (CI setup action), `f7328b1` (CI
activation), `8eb9288` (Phase 6 docs), `9a22e34` (budgets/goals screen), `e38d9d7` (budgets
VM), `3f649a4` (budget persistence), `34124f7` (budget math), `4575438` (year→month fix),
`867d31d` (dashboard, charts, Flow), `8eb0a28`
(Spend/P2P classification), `1d41ef5` (emulator smoke), `e4a97df` (category/currency
fixes), `fc8c093` (saved tags), `eacf44c` (saved transactions), `31e2f40` (tags),
`0f00beb` (bulk categorize), `0f94637` (merchant autocomplete), `d41e600` (categories),
`0b39b46` (ledger + transfers + reconcile fixes).
