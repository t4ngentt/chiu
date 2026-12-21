# Handoff — resume here

Snapshot taken **2026-12-21**. Branch `main`; **1.3.0** is released, shipping Phase 18
(capture, compare, attachments) on top of Phases 15 + 17 and the 1.2.1 shadow fix. The next
scheduled work is **Phase 16 — Design QA, screenshots & release** (including rendered
preview/device verification deferred from Phases 17–18). The plan lives in
[`docs/Chiu.md`](docs/Chiu.md); status evidence is in [`progress.md`](progress.md); design
review rules are in [`docs/DESIGN_AGENT_BRIEF.md`](docs/DESIGN_AGENT_BRIEF.md).

Read in this order:

1. **This file** — where we stopped and what to do next.
2. [`progress.md`](progress.md) — phase status, evidence, blockers, session log.
3. [`docs/Chiu.md`](docs/Chiu.md) — the plan, rules, phases, TDD strategy.
4. [`docs/DESIGN.md`](docs/DESIGN.md) + [`docs/DESIGN_RESEARCH.md`](docs/DESIGN_RESEARCH.md)
   before touching UI.
5. [`docs/DESIGN_RECOMMENDATIONS.md`](docs/DESIGN_RECOMMENDATIONS.md) — the 2026-12-14
   four-specialist design/UX/motion review, rendered preview evidence, priorities, and
   suggested pass order.
6. [`docs/FEATURE_ANALYSIS_2026.md`](docs/FEATURE_ANALYSIS_2026.md) — the Sure/market
   analysis and the prioritized 1.0/1.1 menu.
7. [`docs/DESIGN_RECOMMENDATIONS_2026-12-16.md`](docs/DESIGN_RECOMMENDATIONS_2026-12-16.md) —
   latest six-specialist production-polish review (art, type/icons, motion, UX/a11y, Android
   craft, external research).
8. [`docs/superpowers/plans/2026-12-16-phase-17-production-feel-craft.md`](docs/superpowers/plans/2026-12-16-phase-17-production-feel-craft.md) —
   **Phase 17 — Production Feel & Craft**, code/tests complete (611 tests, 0 failures;
   `lintDebug` 0 errors / 26 warnings); execution evidence and deferred preview/device notes
   in [`docs/superpowers/plans/2026-12-16-phase-17-ledger.md`](docs/superpowers/plans/2026-12-16-phase-17-ledger.md).
9. [`docs/superpowers/specs/2026-12-21-phase-18-capture-compare-attachments-design.md`](docs/superpowers/specs/2026-12-21-phase-18-capture-compare-attachments-design.md) +
   [`docs/superpowers/plans/2026-12-21-phase-18-ledger.md`](docs/superpowers/plans/2026-12-21-phase-18-ledger.md) —
   **Phase 18 — Capture, Compare & Attach**, code/tests complete and released in 1.3.0
   (716 tests, 0 failures; `lintDebug` 0 errors / 27 warnings).
10. [`docs/RELEASE_NOTES_1.3.0.md`](docs/RELEASE_NOTES_1.3.0.md) — current signed release
   notes and verified artifact hashes; [`docs/RELEASE_NOTES_1.2.1.md`](docs/RELEASE_NOTES_1.2.1.md)
   and [`docs/RELEASE_NOTES_1.2.0.md`](docs/RELEASE_NOTES_1.2.0.md) have prior notes.

---

## Where the project is

| Phase | Status |
|---|---|
| 0 — Foundations | **Done (code)**. CI active and green; ktlint/detekt deferred to Phase 10. |
| 1 — Data core & accounts | **Done (code)**. Device smoke pending. |
| 2 — Manual entry engine | **Done (code)**. Ledger, transfers, edit/delete/undo, filters. |
| 3 — Organizing | **Done (code)**. Categories, tags, merchants, saved entries, bulk categorize. |
| 4 — Indian semantics | **Done (code)**. Spend/P2P class, per-currency spending totals. |
| 5 — Dashboard & reports | **Done (code)**. Home, charts, Flow, dock; net worth added. |
| 6 — Budgets & goals | **Done (code)**. Safe-to-spend, category budgets, alerts, goals. |
| 7 — Finance calendar | **Done (code)**. Month heat grid, day sheet, dock + Home entry. |
| 8 — Credit cards & loans | **Done (code)**. Statement cycles, dues, loan EMIs, Home surface. |
| 8.5 — Optional onboarding | **Done (code)**. Four-step, skippable first run; Light/System/Dark. |
| 8.6 — Category & tag catalog | **Done (code)**. Optional categories, managed tags, icons/colours, v12 migration, history marks. |
| 9 — Platform polish | **Done (code).** TalkBack sweep skipped by user; automated screenshots/device smoke moved to Phase 10. |
| 10 — Hardening & release | **Done (release).** Signed 1.0.0 APK/AAB; user reported a clean smoke run on 2026-12-14. Play upload is external. |
| 11 — Deferred backlog | Post-1.0, unscheduled. |
| 12 — Truth, hierarchy & trust | **Done (code).** 520 tests green, lint 0/28; updated previews reviewed. Device QA in Phase 16. |
| 13 — Statement surface & identity | **Done (code).** Plan dock/tonal accent, plain headings, money-row hierarchy, two-tier surfaces, onboarding brand/selection/CTA/inline fields, calendar/row polish, 200%; 535 tests, lint 0/28; device QA Phase 16. |
| 14 — Motion, navigation & state resilience | **Done (code).** ChiuMotion tokens, Nav3/predictive-back specs, system/dirty back, sheet continuity, focus/IME, SavedStateHandle drafts/filters, snackbar/dock insets, moving indicator, reduced motion; 554 tests, lint 0/29; device QA Phase 16. |
| 15 — Copy, journeys & depth | **Done; released in 1.2.0.** Copy cleanup/global-neutral copy, filtered context/selection/transfer/bulk Undo, add-sheet ordering, bill presets/pickers, calendar due bills/add-on-day, Settings Manage/local-only, Net Worth labels/trend/ledger links; vocabulary pass + depth candidates deferred (ADR-0012); 574 tests, lint 0/26; device QA Phase 16. |
| 16 — Design QA, screenshots & release | Not started. Next. |
| 17 — Production feel & craft | **Done; released in 1.2.0 (dock shadow patched in 1.2.1).** 611 tests, 0 failures; onboarding day pickers, dirty-discard guards, adaptive max-width, chart tables, 320dp calendar targets, saveable tag draft, unified dock token; **lintDebug 0 errors / 26 warnings** (no new warnings); rendered previews/device checks remain Phase 16. |
| 18 — Capture, compare & attach | **Done; released in 1.3.0.** Merchant inline completion, compact BODMAS calculator, Save & add another, Compare reports with currency/spend-class drill-down, local image/PDF attachments (Room schema 14, staged Save/Discard, cancellation/Undo/Delete-all cleanup, process-once startup cleanup, FileProvider); **716 tests, 0 failures**, lint 0 errors / 27 warnings; rendered/device QA remains Phase 16. |

**Tests:** **716 JVM/Compose tests, 0 failures** on 2026-12-21 (1.3.0). **Build:** release
compile/tests/lint green on the pinned toolchain (Gradle 9.1.0, AGP 9.0.1, JDK 21,
compileSdk 36). Room schemas 1–14 committed. Lint is **0 errors / 27 warnings** (no new
source warnings).

**Verification:** `testDebugUnitTest` is green (**716 tests, 0 failures**); `lintDebug` is
**0 errors / 27 warnings** (no new source warnings; dependency-update delta). Signed 1.3.0
artifacts are `chiu-release.apk` (**25,295,341 bytes**) and `chiu-release.aab`
(**20,845,153 bytes**); `apksigner verify`/`jarsigner -verify` passed,
`versionName=1.3.0`/`versionCode=8`, and `libsqlcipher.so` is present for all four ABIs.
APK SHA-256 `de0897ea8fa5011304118db1d2c63564f18bf72c3ec5e9b87217e7094888eaf6`; AAB SHA-256 `4f0404efca42f3d5fbeab313b59bf2cd3763a1cb5789392218b2f4ba99b3055f`. User reported a clean device check
for 1.0.2 on 2026-12-14; 1.1.1/1.2.x/1.3.0 device smoke and rendered preview/device QA
remain recommended/Phase 16.

**Signing:** the keystore and passwords live outside the repository. Back them up before
shipping; losing the key means no future updates to the same Play listing. See
[`docs/RELEASE.md`](docs/RELEASE.md).

### Continuing elsewhere — remote state

- Repository: **https://github.com/t4ngentt/chiu** — branch `main` is pushed and clean.
- Latest published release: **v1.3.0** (versionCode 8), with signed
  `chiu-release.apk` (**25,295,341 bytes**) and `chiu-release.aab` (**20,845,153 bytes**)
  attached on GitHub. `main` contains all completed Phase 15–18 work; 1.2.1 and 1.2.0
  remain published as prior releases.
- In remote git already: source, tests, Room schemas 1–14, `docs/Chiu.md`, `docs/RELEASE.md`,
  `docs/RELEASE_NOTES_*.md`, `docs/adr/` including ADR-0012, plans, `progress.md`, this file,
  `CHANGELOG.md`, and the release artifacts in the repository root.
- **Intentionally not in git — carry these separately and keep them private:** the release
  keystore `/home/codespaces/.chiu-keystore/chiu-release.jks`, its signing values
  `/home/codespaces/.chiu-keystore/signing.env` (`CHIU_KEYSTORE_PATH`,
  `CHIU_KEYSTORE_PASSWORD`, `CHIU_KEY_ALIAS`, `CHIU_KEY_PASSWORD`), and any local backup of
  them. Never commit `*.jks`, `keystore.properties`, `signing.env`, real financial data, or
  `local.properties`.
- **Regenerable, not needed from this box:** `/tmp/chiu-swap`, `/tmp/android-sdk`,
  `/tmp/gradle`, `app/build/`, and other ignored build outputs. A fresh clone + Android
  Studio/Gradle recreates them; see “Set up on the local PC” below.
- Remote checks done for handoff: `main` matches `origin/main`; tags `v1.2.0`, `v1.2.1` and
  `v1.3.0` exist; GitHub releases `v1.2.0`, `v1.2.1` and `v1.3.0` are published with both
  assets and expected sizes. CI is
  `.github/workflows/android.yml` on `main` (debug build/tests/lint + debug artifact only;
  signed releases are manual).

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

## What to do next — Phase 16

1. Read [`docs/Chiu.md`](docs/Chiu.md) Phase 16 and [`docs/DESIGN_RECOMMENDATIONS.md`](docs/DESIGN_RECOMMENDATIONS.md);
   keep the locked Phase 12–16 decisions (four tabs with Budgets → Plan, FAB the sole filled
   dock accent, standard previews show real values, privacy hide snaps, local-only/no AI
   mascot; global-neutral copy until localization is planned).
2. Work **Phase 16 — Design QA, screenshots & release** with its tests-first list in
   `docs/Chiu.md`:
   - Preview truth: real values in standard previews + dedicated privacy variants, missing
     onboarding/dock/settings/calendar/budget/flow previews, fix Currency preview.
   - Screenshot matrix/Roborazzi for light/dark/privacy/empty variants; archive reviewed set.
   - Accessibility/contrast/200%/320dp/landscape/TalkBack checks; 5-second/squint/grayscale
     and design-regression tests.
   - Full suite/lint evidence, coverage audit, version/release docs if shipping, signed
     artifact verification and device smoke checklist.
3. Keep Phase 14/15/17 device-only checks plus 1.2.0 smoke on the Phase 16 hardware list;
   this build box has no emulator/device. Global vocabulary pass and localized presets remain
   deferred (ADR-0012); localized copy needs its own plan.
4. The 1.3.0 build is signed, tagged `v1.3.0`, and published:
   https://github.com/t4ngentt/chiu/releases/tag/v1.3.0
5. Back up the keystore and its four signing values outside this Codespace. Play Console
   upload remains out of scope for now.

### Known gaps / deliberate deferrals

- **Device checks:** 1.0.2 was user-reported clean on 2026-12-14. 1.3.0 device smoke and
  rendered preview/device QA remain recommended for merchant completion IME/cursor, calculator
  keys, Compare drill-down, attachment picker/FileProvider/rotation, plus the floating dock
  shadow, onboarding day pickers, lock/privacy geometry, dirty-discard dialogs, 320dp calendar
  grid, widget undo, large-text/TalkBack, predictive back, rotation/IME/process-death
  restoration, and adaptive width; keep these and the SQLCipher upgrade/widget-biometric paths
  on the Phase 16 hardware list.
- **Global copy deferral (ADR-0012):** Chiu is treated as global for now; do not add UPI or
  localized vocabulary/preset names until a localization plan exists. Depth candidates
  (Needs-review queue, payment receipt metadata, saved scopes/Track from, ledger peek/chart
  grammar) are explicitly deferred in ADR-0012; Live Updates is documented as not applicable
  to current foreground/local jobs.
- Optional transaction fields are collapsed for new entries; bulk select has a visible
  Select action while long-press remains. Budgets/Bills eager state and scale paging remain
  deferred performance work (see the security/performance audit remediation).
- Roborazzi screenshot matrix is still pending; manual light/dark renders were reviewed.
- Recurring bills v1 supports manual monthly/weekly/yearly series; auto-detection,
  transfers, subscription audit, and ICS export are not built.
- CSV export is shipped; CSV import is 1.1. Full JSON backup/restore is still deferred.
- Budget rollover, envelope moves, fiscal year (April–March), and payday cycle are 1.1.
- Local reminders cover dues, budgets, monthly review, and backup; bill lead times feed the
  same due reminder.
- Onboarding’s serif headline and richer motion are deferred; the flow uses the app type.
- Card statement snapshots, interest, and loan amortization are deferred; dues derive from
  the ledger.
- Transfers cannot be edited as a group yet; delete and recreate.
- Saved entries prefill the sheet (two taps), not an immediate one-tap post.
- No payment-channel field (GPay/PhonePe/cash) by design; see locked decision 4.
- No bank sync, SMS parsing, Account Aggregator, family sharing, or cloud sync.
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

Latest commits: `a729b11` (onboarding docs), `8146dfb` (onboarding), `d722187` (onboarding
plan), `31eb2b7` (Phase 8 review fixes), `b5bde52` (Phase 8 docs), `a0bc040` (Home dues +
loan reserve), `8fca53c` (account terms), `31b6123` (Room v11), `ad4c757` (dues math),
`1997c29` (Phase 8 design/plan), `8f1bf50` (review fixes / large text), `d48f5ac` (Emerald
Editorial evidence), `12ab6a4` (dark appearance preview), `7fedcfc` (appearance + Phase 8.5),
`9917f0a` (secondary surfaces), `9d3c720` (Home hero), `d276cc5` (tokens + theme mode),
`65fc6f3` (calendar dock/Home wiring), `a002b8b` (calendar screen), `4095e64` (calendar view
model), `a756341` (calendar math), `30adf57` + `8c0e7b0` (calendar design/plan), `899d1b2`
(UI audit docs), `996adc8` (launcher icon / splash), `f70dfe7`
(Flow + empty states), `8c2ca32` (IBM Plex, shapes, icons, screen refinements), `f03a10e`
(CI activation), `8eb9288` (Phase 6 docs), `9a22e34` (budgets/goals screen), `e38d9d7` (budgets
VM), `3f649a4` (budget persistence), `34124f7` (budget math), `4575438` (year→month fix),
`867d31d` (dashboard, charts, Flow), `8eb0a28`
(Spend/P2P classification), `1d41ef5` (emulator smoke), `e4a97df` (category/currency
fixes), `fc8c093` (saved tags), `eacf44c` (saved transactions), `31e2f40` (tags),
`0f00beb` (bulk categorize), `0f94637` (merchant autocomplete), `d41e600` (categories),
`0b39b46` (ledger + transfers + reconcile fixes).
