# Chiu — Progress Log

Phase-driven record of what is actually built, verified, and still open.
The plan and rules live in [`Chiu.md`](../docs/Chiu.md); this file reports status.

**Last updated:** 2026-12-21 (1.3.0 released; Phase 16 QA remains)

**Resuming?** Read [`HANDOFF.md`](HANDOFF.md) first.

**Status legend:** `Done` · `In progress` · `Blocked` · `Not started`

> Rule: a phase is `Done` only when every item in its Definition of Done passes.
> Anything unverified stays `In progress`, even if it looks finished.

## How this log is maintained

- Update phase status at the end of every work session.
- A phase moves to `Done` only with evidence: the command, its output, and the artifact.
- Add one dated entry to the session log per session.
- `docs/Chiu.md` defines what should happen; this file reports what did.
- Never delete history. Correct an earlier entry with a new one.

## Tracking assets

| File | Purpose |
|---|---|
| `docs/Chiu.md` | Plan, rules, phases, TDD strategy — the source of truth for *what* |
| `docs/DESIGN.md` | Visual language: type, colour, spacing, charts, motion, copy |
| `docs/DESIGN_RESEARCH.md` | Evidence, sources, contrast ratios, and screen rationale |
| `docs/DESIGN_RECOMMENDATIONS.md` | 2026-12-14 specialist recommendations, evidence, pass mapping |
| `docs/design-review-2026-12-14/previews/` | Rendered preview set reviewed by the specialists |
| `progress.md` | This file: status, evidence, blockers |
| `CHANGELOG.md` | User-visible changes, Keep a Changelog format |
| `docs/adr/` | Decisions that are hard to reverse |
| `docs/ci/README.md` | How to activate the CI workflow |

---

## Phase overview

| Phase | Name | Status | Notes |
|---|---|---|---|
| 0 | Foundations & tooling | **Done (code)** | CI active and green; ktlint/detekt deferred to Phase 10 |
| 1 | Data core & accounts | **Done (code)** | Money, domain, Room/Hilt, account UI, reconcile, settings, integration test |
| 2 | Manual entry engine | **Done (code)** | Ledger, quick-add, list/filter, edit/delete/undo, transfers, running balance |
| 3 | Organizing | **Done (code)** | Categories/subcategories, tags, merchant autocomplete, saved entries, bulk categorize |
| 4 | Indian semantics | **Done (code)** | Spend/P2P classification, per-currency spending totals, transfers |
| 5 | Dashboard & reports | **Done (code)** | Home, chart system, Flow, dock, range views |
| 6 | Budgets & goals | **Done (code)** | Safe-to-spend, category budgets, alerts, goals |
| 7 | Finance calendar | **Done (code)** | Month heat grid, day sheet, Home + dock entry |
| 8 | Credit cards & loans | **Done (code)** | Statement cycles, dues, loan EMIs, Home surface, safe-to-spend reserve |
| 8.5 | Optional onboarding | **Done (code)** | Skippable four-screen first run with appearance, currency, first account |
| 8.6 | Category & tag catalog | **Done (code)** | Optional categories, managed tags, icons/colours, v12 migration, history marks |
| 9 | Platform polish | **Done (code)** | Privacy, delete-all, biometrics, widget, logo, motion; TalkBack skipped by user |
| 10 | Hardening & release | **Done (release)** | Signed 1.0.0 APK/AAB, crash log, 5k pass; user-reported smoke clean; Play upload external |
| 11 | Deferred backlog | Not started | Post-1.0, unscheduled |
| 12 | Truth, hierarchy & trust | **Done (code)** | Answer-first Home, reconcilable Budgets, Flow rebuild, dark hero, undo/bills/save/lock/privacy/widget fixes; 520 tests, lint 0/28; device QA Phase 16 |
| 13 | Statement surface & identity | **Done (code)** | Plan dock/quiet accent, plain headings, money-row hierarchy, two-tier surfaces, onboarding brand/selection/CTA/inline fields, calendar/row polish, 200%; 535 tests, lint 0/28; device QA Phase 16 |
| 14 | Motion, navigation & state resilience | **Done (code)** | ChiuMotion tokens, Nav3/predictive-back specs, system/dirty back, sheet hide continuity, transition guard, focus/IME/draft restoration, snackbar/dock insets, moving dock indicator, reduced motion; 554 tests, lint 0/29; device QA Phase 16 |
| 15 | Copy, journeys & depth | **Done; released in 1.2.0** | Copy cleanup/global-neutral copy, filtered context/selection/transfer/bulk Undo, add-sheet ordering, bill presets/pickers, calendar due bills/add-on-day, settings Manage/local-only, Net Worth labels/trend/ledger links; vocabulary pass + depth candidates explicitly deferred (ADR-0012); 574 tests, lint 0/26; device QA Phase 16 |
| 16 | Design QA, screenshots & release | Not started | Preview truth, screenshot matrix, accessibility/contrast, verification/release docs |
| 17 | Production feel & craft | **Done; released in 1.2.0** | Six-specialist critique remediation: AmountText reveal/fit, fail-closed lock/privacy geometry & config state, retained sheet/picker contract, dead ends/trust truth, onboarding insets/restoration, type/money ramp, icon/selection grammar, composition/headers, dark/heat/info color tokens, choreography/shared transfer sheet, accessibility/system surfaces, design guards; follow-up polish (onboarding day pickers, dirty-discard guards, adaptive max-width, chart data disclosures, 320dp calendar grid, saveable tag draft, unified dock tab token); **611 tests, 0 failures**, `lintDebug` 0 errors / 26 warnings; plan/ledger in `docs/superpowers/plans/2026-12-16-phase-17-*`; rendered previews + device QA stay Phase 16 |
| 18 | Capture, compare & attach | **Done; released in 1.3.0** | Merchant muted inline completion; compact BODMAS calculator; Save & add another; Compare screen (MoM/last year/annual/YTD) with category/merchant/tag drill-down incl. currency/spend-class filters; local image/PDF attachments (Room v14, staged Save/Discard, delete/Undo cleanup, process-once startup cleanup, non-exported FileProvider, no OCR/network); **716 tests, 0 failures**, `lintDebug` 0 errors / 27 warnings (no new code warnings; dependency-only delta); signed APK **25,295,341 bytes** / AAB **20,845,153 bytes**; tag/release `v1.3.0`; hardware QA stays Phase 16 |

---

## Environment (this machine)

This box is for development and builds. Real device/emulator testing happens on a
separate machine with Android Studio and a GPU.

| Item | Value |
|---|---|
| OS | Ubuntu 24.04 (Codespace), 2 vCPU, ~7.8 GB RAM |
| Java | JDK **21** (`/usr/local/sdkman/candidates/java/21.0.12+1-ms`) — full JDK with `javac`; the `/usr/lib` JDK 21 is a runtime and breaks Hilt |
| Build memory | Gradle `-Xmx2048m`, one worker, Kotlin in-process, configuration cache disabled |
| Swap | 4 GB file at `/tmp/chiu-swap`; required because the box has no swap and Hilt/KSP OOMs without it |
| Android SDK | `/tmp/android-sdk` (963 MB) |
| Gradle cache | `/tmp/gradle` (1.4 GB) |
| Android CLI | `~/.local/bin/android` (v1.1.17123800) |
| Storage | 32 GB volume: ~8.8 GB free · `/tmp` separate 44 GB: ~37 GB free |
| Device | No emulator/device on this box. Visual checks use `android preview` |

**Why `/tmp`:** the repo volume is the constrained 32 GB one. SDK and caches live on the
larger `/tmp` disk and can be recreated; nothing there is source of truth.

**Environment setup for a new shell:**

```bash
source scripts/dev-env.sh
```

After a machine restart, re-enable the swap file (it is not persistent):

```bash
sudo swapon /tmp/chiu-swap
# if the file is gone:
# sudo fallocate -l 4G /tmp/chiu-swap && sudo chmod 600 /tmp/chiu-swap \
#   && sudo mkswap /tmp/chiu-swap && sudo swapon /tmp/chiu-swap
```

---

## Phase 0 — Foundations & tooling

**Status: Done (code).** CI is active and green; ktlint/detekt remain deliberately deferred
to Phase 10, and a physical-device smoke run is still pending.

### Done and verified

- [x] Git repo created on GitHub: `t4ngentt/chiu`, **public**, MIT licensed.
- [x] Android project scaffold generated with the official `android create empty-activity`
      template: Kotlin, Jetpack Compose, Material 3, Navigation 3.
- [x] Gradle version catalog + pinned wrapper committed.
- [x] `assembleDebug` succeeds → `app/build/outputs/apk/debug/app-debug.apk` (~12 MB).
- [x] `testDebugUnitTest` passes: 4 tests.
      - `ManifestSecurityTest`: backup disabled, only launcher exported.
      - `MainScreenViewModelTest`: scaffold state test.
- [x] `lint` passes.
- [x] Manifest hardened: `allowBackup=false`, `fullBackupContent=false`,
      `dataExtractionRules` excludes root/file/database/sharedpref/external for both
      cloud backup and device transfer.
- [x] Headless Compose preview rendered via `android preview` (no emulator).
- [x] `README.md` with build instructions; `CHANGELOG.md`; `docs/adr/0001-stack.md`.
- [x] CI workflow template tracked at `docs/ci/android.yml` with activation notes.
- [x] `scripts/dev-env.sh` for reproducible toolchain setup.

### Pending

- [x] **Activate CI workflow.** `.github/workflows/android.yml` is active and green on
      `main`; the tracked template is `docs/ci/android.yml`. Added `setup-android@v4` and
      raised Gradle metaspace to 1 GB for lint on the runner.
- [ ] ktlint + detekt — **deferred to Phase 10**; their Gradle 9 / AGP 9 support lags.
- [ ] Physical-device smoke run on the GPU machine (sideload the APK).

### Blockers

None. The earlier `workflow` scope blocker is resolved; CI runs on every push to `main`.

### Pinned versions (why)

| Tool | Version | Reason |
|---|---|---|
| AGP | 9.0.1 | Template default; tested only through compileSdk 36.1 |
| Gradle | 9.1.0 | Wrapper, matches AGP 9 |
| Kotlin | 2.3.20 | Template default |
| JDK | 21 | AGP requires 17+; 25 is too new |
| compileSdk / targetSdk | 36 | AGP 9.0.1 fails with `android-37 not found` |
| Compose BOM | 2026.03.01 | Template default |
| Navigation | 3.0.1 | Template default |

### Reproduce Phase 0 locally

```bash
source scripts/dev-env.sh
cd chiu

./gradlew assembleDebug
./gradlew testDebugUnitTest
./gradlew lint
```

Headless UI screenshot:

```bash
android --sdk=/tmp/android-sdk preview list :app
android --sdk=/tmp/android-sdk preview render :app \
  --fqn com.chiu.finance.ui.main.MainScreenKt.MainScreenPreview \
  --output=/tmp/chiu-preview
```

### Commits

- `8fa2087` — feat: add Phase 0 Android scaffold, manifest hardening
- `eb11cbb` — docs: record Phase 0 status and CI scope blocker
- `8bd0695` — docs: add phase-driven progress log
- `cfd63c1` — chore: make CI template and toolchain setup reproducible

---

## Next actions (in order)

1. **Chiu 1.2.1 is released** (1.2.0 Phases 15 + 17 + follow-up polish plus the dock-shadow
   fix; 611 tests, 0 failures; `lintDebug` 0 errors / 26 warnings; signed APK/AAB on GitHub
   release `v1.2.1`).
2. Next finish **Phase 16 — Design QA, screenshots & release** on the 1.2.0 build:
   real-value privacy-off previews + privacy variants, full-screen/inset/dialog/200%/320dp/
   long-INR screenshot matrix, accessibility/contrast/visual QA, and hardware smoke.
   Carry over Phase 17 deferred rendered/device checks and the light warm-paper candidate
   review documented in `docs/superpowers/plans/2026-12-16-phase-17-ledger.md`.
3. Phase 11 (deferred post-1.0 ideas) stays unscheduled; localized vocabulary and the four
   Phase 15 depth candidates remain deferred per ADR-0012; ktlint/detekt and Play upload
   remain deferred release/engineering operations.

---

## Phase 1 — Data core & accounts

**Status: Done (code).** Device smoke run pending on the GPU machine.

### Done

- [x] `MoneyFormatter` in `core/money`: **data-driven currencies**, selectable Indian/Western
      grouping, per-currency precision, half-up rounding, negatives.
- [x] 18 formatter tests, written first (RED on unresolved `Currencies`), then GREEN.
- [x] `Currency` data class + `Currencies` registry + `Grouping` enum. Extensibility proven
      by tests with hypothetical GBP and zero-decimal JPY; no formatter change needed.
- [x] ADR-0002 (multi-currency) and ADR-0003 (data-driven registry) record the decisions.
- [x] `AmountText` composable: requires a `Currency`, formats through `MoneyFormatter`;
      blur on API 31+, masked text (`₹••••••` / `$••••••`) on API 26-30; hidden from TalkBack.
- [x] 4 `AmountText` tests; visible/hidden INR and visible USD previews rendered and checked.
- [x] Directory READMEs for `core/`, `core/money/`, `core/ui/`, `scripts/`, `docs/adr/`.
- [x] Domain model: `Account` + `AccountType` (bank, cash, wallet, credit card, loan),
      `Transaction` + `TransactionType`, `AccountBalance`, `BalanceCalculator`.
      Per-account `Currency`; validation in `init`.
- [x] 12 domain tests (Account 3, BalanceCalculator 7, Transaction 2) were failing and are
      now green. Assets add income; liabilities add expense to what is owed; other accounts
      ignored.
- [x] Directory READMEs for `domain/` and `domain/account/`.
- [x] Room persistence: `AccountEntity`, `AccountDao`, `ChiuDatabase`, entity↔domain mapper,
      `RoomAccountRepository`. Archived accounts are filtered in SQL, never deleted.
- [x] Schema v1 exported and committed at `app/schemas/.../1.json`.
- [x] Hilt (KSP) wiring: `ChiuApplication`, `DatabaseModule`, `RepositoryModule`,
      `@AndroidEntryPoint`.
- [x] 8 data tests: mapper round-trip/unknown currency, Robolectric DAO (upsert, active
      filter, archive, sort). **46 tests total**; lint and debug APK green.
- [x] Build fixed for this machine: full JDK 21 with `javac`, 2 GB Gradle, one worker,
      Kotlin in-process, configuration cache off.
- [x] `MoneyParser` (11 tests) turns "₹1,234.56" / "1,00,000" into `Long` minor units.
- [x] `UuidV7` (4 tests, injectable `Clock`) generates time-ordered account IDs.
- [x] Accounts UI: list with computed balances, add/edit `ModalBottomSheet`, type + currency
      chips, opening balance, credit limit, archive, empty/error states. Previews rendered.
- [x] `AccountsViewModel` (8 tests) with Hilt activity-scoped injection; form errors are
      enums, so all user text stays in `strings.xml`.
- [x] **67 tests total**; lint and debug APK green. Build stable with a 4 GB swap file.
- [x] Reconcile: a signed `adjustmentMinorUnits` stored separately from the opening balance;
      "set actual balance" dialog for assets and "amount owed" for liabilities; Room **v2**
      migration and schema export. 5 new tests (73 total).
- [x] Settings + DataStore: default currency, grouping (Automatic / Indian / Western), live
      preview, app-wide `LocalGrouping`; new accounts use the default currency. 6 new tests.
- [x] Phase 1 exit criteria proven by a real Room + repository + ViewModel integration test:
      bank + credit card + loan balances, reconcile persistence, archive → empty. 3 tests.
- [x] **82 tests total**; lint and APK green.

### Pending

- [ ] `Clock` injection where dates/times enter the domain (arrives with the use cases).
- [ ] Physical-device smoke run on the GPU machine: create bank + card + loan, reconcile,
      toggle grouping.

### Commits

- `282701e` — feat(money): add Indian money formatter
- `ba55ccd` — feat(ui): add privacy-aware AmountText and package docs
- `b74c5d4` — feat(money): support INR and USD with selectable grouping
- `a7cbadc` — refactor(money): make currencies a data-driven registry
- `9e280bd` — feat(domain): add accounts, transactions, and balance semantics
- `05f22d6` — feat(data): persist accounts with Room and Hilt
- `fdb85e4` — feat(accounts): add account list and add/edit flow

---

## Phase 2 — Manual entry engine

**Status: Done (code).** Physical-device smoke run pending.

### Done

- [x] `Transaction` extended with `categoryId`, `note`, `merchant`; amount stays positive.
- [x] Static `Category` catalog (`Categories`) for expense and income defaults, keyed by
      stable id so Phase 3 can swap in a user-editable table without a transaction migration.
- [x] Room **v3**: `transactions` table indexed by account, category, and date; `MIGRATION_2_3`
      and schema `3.json`.
- [x] `TransactionDao`, entity mapper, `RoomTransactionRepository`, Hilt binding.
- [x] 10 new tests (mapper, DAO, category catalog). **92 total**, lint/APK green.
- [x] Quick-add `AddTransactionSheet` from Accounts: amount-first, expense/income, account
      and category chips, date picker, optional merchant/note.
- [x] Transactions wired into account balances; `Clock` is injected for "today".
- [x] 8 new tests (quick-add ViewModel, accounts balance, integration expense). **100 total**.
- [x] Transactions list grouped by day, with search across merchant/note/category/account,
      All/Expense/Income filters, day nets (single-currency only), and archived-account history.
- [x] 6 new tests; **106 total**, lint/APK green.
- [x] Edit/delete + undo: row tap prefills the quick-add sheet in edit mode, save keeps the
      transaction id, delete shows an Undo snackbar, undo restores the row.
- [x] `MoneyFormatter.forInput` is shared by account and transaction edit forms.
- [x] 5 new tests; **111 total**, lint/APK green.

- [x] Account ledger: per-account history, day groups, running balance, archived read-only,
      add-from-ledger. `LedgerCalculator` + `LedgerViewModel` + `LedgerScreen`.
- [x] Basic transfer: `TRANSFER_OUT` / `TRANSFER_IN` legs sharing a `transferGroupId`,
      atomic Room write, same-currency guard, Transfer mode in quick-add.
- [x] Reconcile now reads the balance from the ledger and editing preserves the adjustment.
- [x] 141 tests at the Phase 2 checkpoint; lint and debug APK green.

### Pending

- [ ] Physical-device smoke run on the GPU machine (same checklist as Phase 1).
- [ ] Edit an existing transfer as a group (currently delete + recreate).

### Commits

- `3dffd57` — feat(transactions): add category catalog and Room ledger
- `215d2e0` — feat(transactions): add quick-add sheet and live balances
- `9e8be96` — feat(transactions): add searchable grouped transaction list
- `e7562fc` — feat(transactions): edit, delete, and undo
- `0b39b46` — feat: add account ledger, transfers, and reconcile fixes

---

## Phase 3 — Organizing

**Status: Done (code).** Physical-device smoke run pending.

### Done

- [x] Editable category table seeded from the static catalog with **stable ids**, so the
      transaction ledger needed no data migration.
- [x] Subcategories via `parentId`, Material icon keys, colour, `sortOrder`, and safe
      archiving; Categories screen under Settings with add/edit/archive/reorder.
- [x] Quick-add reads active categories from the repository; transaction rows resolve
      custom categories by id.
- [x] Tags stored on the transaction, entered as suggestions, shown on rows, and filterable
      in the list.
- [x] Merchant autocomplete from distinct past merchants, newest first.
- [x] Saved/favourite templates: save from quick-add, one tap to prefill, only expenses and
      income.
- [x] Bulk select + categorize from the transaction list (transfers excluded).
- [x] Room v5–v8 with migrations and exported schemas 5–8; ADR-0006.
- [x] 176 tests; lint and debug APK green.

### Pending

- [ ] Physical-device smoke run (categories, tags, saved entry, bulk categorize). An
      emulator smoke run passed: cold launch on API 36, Transactions, Settings, Categories,
      and the seeded category catalog.
- [ ] Tag management (rename/delete) and global tag entities — deliberately deferred; see
      ADR-0006 for the trade-off.

### Commits

- `d41e600` — feat: add editable categories with subcategories
- `0f94637` — feat: autocomplete merchants from transaction history
- `0f00beb` — feat: bulk categorize selected transactions
- `31e2f40` — feat: add transaction tags and tag filtering
- `eacf44c` — feat: add saved transactions for quick repeat entry
- `fc8c093` — feat: carry tags into saved transaction templates
- `e4a97df` — fix: archive subcategories with their parent and lock account currency

---

## Phase 4 — Indian semantics

**Status: Done (code).** Physical-device smoke run pending.

### Done

- [x] `SpendClass` (`SPEND`, `P2P`) on expenses, defaulting to `SPEND`; income and transfer
      legs keep the default and are ignored. The constructor rejects P2P on non-expenses.
- [x] `SpendingCalculator` is the one definition of spending: P2P, income, and transfer
      legs are excluded; totals are per currency with no FX.
- [x] Quick-add classification chips (Spending / P2P transfer) with a plain-language hint.
- [x] Transaction rows label P2P entries; the transaction list shows a per-currency
      "Spent this month" line driven by `SpendingCalculator`.
- [x] Room v9 (`spendClass`) with migration and schema export; ADR-0007.
- [x] Transfers remain the two-leg model (ADR-0005); self-transfers are excluded from
      spending by type, not by a fake class. No payment-channel field was added.
- [x] **188 tests**; lint and debug APK green.

### Pending

- [ ] Physical-device smoke run (P2P entry, monthly spending line, transfer exclusion).
- [ ] Wire `SpendingCalculator` into Phase 5 dashboard/report cards; the list summary is the
      only aggregate today.

### Commits

- `8eb0a28` — feat: classify expenses as spend or p2p

---

## Phase 5 — Dashboard & visual reports

**Status: Done (code).** Screenshot matrix and physical-device smoke pending.

### Done

- [x] `ReportPeriod` (Month / Year / inclusive Custom), `ReportCalculator`, and
      `FlowCalculator` in `domain/report`; no FX, per-currency totals.
- [x] Month-over-month deltas return null when the previous period is empty.
- [x] Daily/monthly zero-filled trends, per-category trends, and LTTB downsampling to 40
      points.
- [x] Balanced income → outflow Sankey with deficit/saved balancing, an 8-category cap,
      uncategorized handling, summary, and data table.
- [x] Vico **2.4.4** line charts plus a shared chart component system (`KpiCard`,
      `ChartCard`, `CategoryBarRow`, `Sparkline`, `TrendChart`, `EmptyChart`, `DataTable`).
- [x] Home dashboard: net-cash-flow hero, period controls, currency chips, quick actions,
      account cards with sparklines, category breakdown + drill-down dialog, trend, top
      merchants, and a View-flow card.
- [x] Flow screen reached from Home, with a Canvas Sankey and accessible data table.
- [x] Floating four-destination dock (Home, Transactions, Budgets, Calendar) with quick-add;
      Home is the start destination; Budgets/Calendar are honest placeholders for Phases 6–7.
- [x] Global quick-add host so the sheet works from every destination.
- [x] Quiet Ledger palette, full Material surface roles, tabular numerals; light and dark
      verified on the API 36 emulator.
- [x] **217 tests** including report/flow math, dashboard VM, dock Compose test, and Flow
      screen test; lint and debug APK green.
- [x] ADR-0008.

### Pending

- [ ] Roborazzi screenshot matrix: Home/Flow in light, dark, empty (privacy screenshots wait
      for Phase 9).
- [ ] Physical-device smoke run.
- [ ] Formal grayscale chart audit; the palette is single-accent and every chart has a text
      equivalent, but this has only been checked visually.
- [ ] Replace the Budgets/Calendar placeholders in Phases 6 and 7.

### Commits

- `867d31d` — feat: add dashboard, chart system, and flow screen
- `4575438` — fix: keep the last month when switching from year to month

---

## Phase 6 — Budgets & goals

**Status: Done (code).** Screenshot matrix and physical-device smoke pending.

### Done

- [x] `BudgetCalculator`: per-category progress, over state at `spent > limit`, alerts at
      80%, per-currency isolation, and safe-to-spend (`cap − spending − committed`).
- [x] `SavingsGoal` + `GoalContribution` with summed progress, completion at target, and
      days-left/target-passed states.
- [x] Room v10: `category_budgets`, `budget_plans`, `savings_goals`, `goal_contributions`
      with migration and exported schema 10.
- [x] Budgets ViewModel: month/currency selection, plan and category forms, goal forms,
      contributions, archiving, validation.
- [x] Budgets dock screen replacing the placeholder: safe-to-spend hero, overall progress,
      alert card, category rows with near/over states, monthly plan card, goal rows.
- [x] Month/currency controls; budgets remain per currency with no FX.
- [x] 245 tests including budget math, DAO/mappers, ViewModel, and a Compose screen test;
      emulator check with 80%/87% near-limit and 166% over-budget rows plus goals.
- [x] ADR-0009.

### Pending

- [ ] Physical-device smoke run.
- [ ] Budget rollover is deliberately deferred (post-1.0 backlog).
- [ ] Recurring transactions remain out of scope; committed recurring is a manual input.
- [ ] Roborazzi screenshot matrix still pending.
- [ ] Replace the Calendar placeholder in Phase 7.

### Commits

- `34124f7` — feat: add budget and goal math
- `3f649a4` — feat: persist budgets, plans, goals, and contributions
- `e38d9d7` — feat: add budgets and goals view model
- `9a22e34` — feat: add budgets and goals screen

---

## Phase 7 — Finance calendar

**Status: Done (code).** Physical-device smoke and screenshot matrix pending.

### Done

- [x] `domain/calendar`: `CalendarCalculator` with per-day spend (expenses only, P2P
      excluded), event counts (all legs), every day of the month, and locale week offset.
- [x] `CalendarViewModel`: default currency, month navigation, open-once initial month,
      day-row map, and Loading/Empty/Error/Content states.
- [x] Calendar screen: month pill with chevrons, four-step heat grid with activity dots and
      a today ring, legend, month summary, Today action, and accessible day descriptions.
- [x] Read-only day sheet: full date, Spent/Net, and every transaction with signed amounts
      and category icons.
- [x] Dock destination and Home month-pill entry; placeholder screen/string removed.
- [x] 25 new tests (9 calculator, 5 view model, 9 screen, 1 Home entry, 1 Calendar→Accounts
      navigation); **270 total**.
- [x] Final review fixes: scrollable day sheet, per-entry month handling, add-on-top Accounts
      navigation, 120dp dock inset, and 48dp day targets at 360dp.
- [x] Verified: `testDebugUnitTest assembleDebug lintDebug` green; lint **0 errors / 24
      warnings**; light, dark, and sheet previews reviewed at phone width.

### Pending

- [ ] Physical-device smoke run.
- [ ] Roborazzi screenshot matrix (Home/Flow/Budgets/Calendar light/dark/empty).
- [ ] Calendar currency switcher is deferred; the screen follows the default currency.
- [ ] Reminders and recurring events remain out of scope.

### Commits

- `a756341` — feat: add day spend calculator
- `4095e64` — feat: add calendar view model
- `a002b8b` — feat: add month grid and day sheet
- `65fc6f3` — feat: wire dock and home entry

---

## Phase 8 — Credit cards & loans

**Status: Done (code).** Physical-device smoke and screenshot matrix pending.

### Done

- [x] Card terms: statement day, due day, minimum percentage/floor, optional.
- [x] `DuesCalculator`: statement cycle from the ledger, payments after the statement,
      unbilled spend, minimum/paid states, due-date rollover, month-end clamping.
- [x] Loan terms: original principal, EMI, tenure, EMI day; remaining from the ledger.
- [x] Room v11 with exported schema 11 and `MIGRATION_10_11`.
- [x] Account form fields and validation for cycles and loan terms.
- [x] Home **Upcoming** card: unpaid card dues and loan EMIs, overdue marked, +N more.
- [x] Safe-to-spend reserves loan EMIs; card dues stay informational because purchases are
      already spending (no double count).
- [x] 26 new tests; **310 total**. Lint **0 errors / 25 warnings**.

### Pending

- [ ] Physical-device smoke run.
- [ ] Roborazzi screenshot matrix.
- [ ] Amortization/interest split and statement snapshots are deliberately deferred.

### Commits

- `ad4c757` — feat: add dues math for cards and loans
- `31b6123` — feat: persist card and loan terms in room v11
- `8fca53c` — feat: capture card cycles and loan terms
- `a0bc040` — feat: surface upcoming dues and reserve loan emis

---

## Phase 8.5 — Optional onboarding

**Status: Done (code).** Screen matrix and physical-device smoke pending.

### Done

- [x] Nullable `onboardingCompleted`; new installs stage Light, existing installs with an
      account backfill System and never see the flow.
- [x] Four screens: Welcome + appearance, currency/grouping with live sample, first account,
      Ready.
- [x] Skip top-right, Back, progress dots; staged choices persist on Skip.
- [x] First account saves immediately through `AccountRepository`.
- [x] Atomic `completeOnboarding` writes theme, currency, grouping, and the flag in one edit.
- [x] App gate in `MainActivity`; staged theme previews live, including system bars.
- [x] 10 new tests (7 view model, 3 Compose); **320 total**. Lint **0 errors / 25 warnings**.

### Pending

- [ ] Roborazzi screenshot matrix for all four steps in light/dark.
- [ ] Physical-device smoke run.
- [ ] Serif onboarding headline and richer motion are deferred to the design polish backlog.

### Commits

- `d722187` — docs: add optional onboarding implementation plan
- `8146dfb` — feat: add optional onboarding

---

## Phases 9–16 — Status

Phases 9–10 are complete. Phase 11 remains the unscheduled post-1.0 deferred backlog. The
scheduled design/UX program from the 2026-12-14 specialist review is now **Phases 12–16** in
[`docs/Chiu.md`](docs/Chiu.md); each phase has its full checkbox deliverables, tests-first
list, and exit criteria there.

### Phase 12 — Truth, hierarchy & trust

**Status: Done (code), 2026-12-15.** Answer-first Home (Spent hero, Where it went above fold,
Coming up merge, conditional Net worth), Budget cap-unset/honest breakdown/dedup, Flow Sankey
rebuild with stable colours and disclosure drill-down, distinct dark hero, undo/mark-paid/
save-dismiss/lock-shell fixes, shared error states with retry, progress/validation feedback,
privacy snap and eye coverage, widget account/no-account/undo handling.
**Evidence:** **520 tests, 0 failures**; `lintDebug` **0 errors / 28 warnings**; updated
previews in `docs/design-review-2026-12-15/previews/`. Device QA remains in Phase 16.

### Phase 13 — Statement surface & identity

**Status: Done (code), 2026-12-15.** Landed: Budgets → Plan dock rename, FAB-only filled
accent, quiet tonal active pill, StackedBarChart Plan glyph, tab/selected semantics, 360dp/
1.3×/200% dock behavior, plain section headings (no repeated emerald dash), money-row
hierarchy (`moneyRow`/`moneyInline`), 14sp body floor, settings/budget flat groups with
hairlines, ledger-native icons, calendar 3-step heatmap/legend/hint/rounded cells, onboarding
sparrow-C mark + wordmark, one radio/check selection grammar, bottom-anchored CTA footer,
single Skip behavior, inline credit-card cycle/due/minimum-due and loan EMI/tenure fields with
validation and save-failure retry hint, 200% label wrapping, and typography/contrast tests.
**Verification:** **535 tests, 0 failures**; `lintDebug` **0 errors / 28 warnings**; final
previews preserved in `docs/design-review-2026-12-15/phase13-previews/`. Device-only checks
remain Phase 16.

### Phase 14 — Motion, navigation & state resilience

**Status: Done (code), 2026-12-15.** Added `ChiuMotion` tokens (`snap 0`, `micro 120`,
`inline 180`, `screenIn 220`, `screenOut 160`, `tab 120`, ceiling 240ms; Enter/Exit curves;
8dp/24dp shifts). Explicit Nav3 push/pop/predictive-pop specs and 120ms root-tab crossfade;
system back walks onboarding steps, returns non-Home tabs to Home, and dirty add-entry back
shows discard confirmation; manifest opts into predictive back and moves IME mode to the
activity. Onboarding transition guard + inline saving progress; sheets hide before state is
dropped, calendar day sheet hides before edit opens; filter sheet is IME-safe with sticky
actions and saveable draft; Tag/Category editors use sticky footers; add-sheet pickers,
settings dialogs, selection mode and calendar day are saveable. `SavedStateHandle` restores
onboarding drafts, in-progress transaction entry, and transaction search/filters after process
death. Focus clears on saved chips/date/tag pickers and amount focus runs once after sheet
settle without delay; lock clears focus and unlock does not refocus. Snackbars respect
navigation/IME insets and dismiss stale Undo/save confirmations. Dock has one measured moving
indicator, merged tab/selected semantics, active reselect (scroll-top/today), and 48dp
targets. Charts/bars use change-only 180ms animation, Vico animates in change-only without
first-frame draw, and reduced motion is tested at 0 and 0.5 scales.
**Verification:** **554 tests, 0 failures**; `lintDebug` **0 errors / 29 warnings** (28 prior
+ expected API-33 `enableOnBackInvokedCallback` attribute warning). Device-only checks
(predictive-back feel, IME/rotation/process death on hardware) remain Phase 16.

### Phase 15 — Copy, journeys & depth

**Status: Done (code), 2026-12-15.** Landed: copy cleanup with English summaries built from
string resources/UI (removed domain summary strings and dead strings); global-neutral copy
and neutral bill presets (localized vocabulary pass deferred by user decision). Transactions:
removed permanent tag row, shorter search, filtered context header with count/total/Clear,
selected-row sage wash + selected semantics, read-only transfer sheet with atomic both-leg
delete/Undo, bulk-categorize confirmation + success/failure snackbar + Undo, named delete
snackbar. Add sheet: most-recent active account default, Category directly under Amount/Type,
visible date/account context, classification moved into More details, `openForDate` for
Calendar. Bills: neutral starter presets, day/month pickers with inline invalid-day validation,
sticky Save/IME and mark-paid kept. Calendar: day-sheet add-expense with selected date, future
open bill occurrences as hollow markers/Due rows, empty-day action. Settings: Manage group
first, Preview adjacent to grouping, Lock-after only with biometric lock, Data/Export next to
Security, on-device/local-only card with last-export time and explicit Saved-to-file state.
Net Worth: string-resource type labels, ledger links, real trend takeaway. `ADR-0012` scopes
and explicitly defers the Needs-review queue, payment receipt metadata, saved scopes/Track
from, and ledger peek/chart grammar; records guardrails and Live Updates policy.
**Verification:** **574 tests, 0 failures**; `lintDebug` **0 errors / 26 warnings**. Device-only
checks remain Phase 16.

### Phase 16 — Design QA, screenshots & release

**Status: Not started.** Preview truth/defaults, Roborazzi/screenshot matrix, accessibility/
contrast/grayscale/5-second checks, test coverage audit, full suite/lint, release docs/version
and evidence.

---

## Session log

### 2026-12-21 — Chiu 1.3.0 release

- Bumped `versionName` 1.3.0 / `versionCode` 8; no new permissions, network, or dependencies;
  Room schema 14 (`transaction_attachments`, migration 13→14).
- Full verification: **716 tests, 0 failures**; `lintDebug` **0 errors / 27 warnings** (no
  new source warnings; dependency warning count delta); guards/migration tests pass.
- Signed release built with the existing Chiu keystore via `assembleRelease` +
  `bundleRelease`; `apksigner verify` and `jarsigner -verify` pass; certificate SHA-256
  `553c7b93587a7bd6f58d6dad1d6aa777e5394f582c33ff1abc2f0fa48b848150`; `libsqlcipher.so`
  present for arm64-v8a, armeabi-v7a, x86 and x86_64.
- Artifacts: `chiu-release.apk` **25,295,341 bytes**, SHA-256 `de0897ea8fa5011304118db1d2c63564f18bf72c3ec5e9b87217e7094888eaf6`;
  `chiu-release.aab` **20,845,153 bytes**, SHA-256 `4f0404efca42f3d5fbeab313b59bf2cd3763a1cb5789392218b2f4ba99b3055f`; copied to repo root
  and published on tag/release `v1.3.0`: https://github.com/t4ngentt/chiu/releases/tag/v1.3.0.
- Rendered preview/hardware checks (merchant IME/cursor, calculator keys, Compare drill-down,
  attachment picker/FileProvider/rotation, prior Phase 16 list) remain recommended on device.

### 2026-12-21 — Phase 18 Capture, compare & attach (code/tests)

- Merchant inline completion: local case-folded directory (`MerchantCandidate`), muted
  suffix after 4 typed characters via visual transformation, tap-anywhere acceptance, typed
  text remains the saved/semantics value, custom accessibility action; alternate chips
  exclude the active candidate.
- Amount calculator: pure `BigDecimal` BODMAS evaluator (parentheses, `+ − × ÷`, decimals,
  currency rounding, typed errors) + compact themed keypad in Add Transaction; valid `=`
  applies and closes; Save/Save & add another resolve valid expressions first or block on
  errors; close discards draft.
- Save & add another: new non-transfer entries keep sheet open, preserve type/account/date/
  category/spend class, clear entry fields, increment entry generation, reset dirty baseline
  and refocus amount; hidden in edits/transfers/quick-add widget.
- Compare reports: `ComparisonCalculator` for month-over-month, same month last year,
  year-over-year, year-to-date (leap-day clamp); isolated `ComparisonViewModel`; Home →
  Compare screen with summary and category/merchant/tag tables, privacy masking, stacked
  large-text rows, clickable only current-spending rows; drill-down extends
  `TransactionFilters` with merchant, spend class, and currency scope.
- Attachments: Room v13→v14 `transaction_attachments` + exported schema; app-private file
  store with system picker staging, 5-file/10 MB validation, JPEG/PNG/WebP/PDF; staged
  add/remove commits on Save and discards on close; delete keeps files through Undo and purges
  when the Undo window ends; startup/anchor cleanup and Delete all data clear attachments;
  non-exported FileProvider for viewing; no OCR/network/new permissions.
- Docs: design spec and execution plan saved under `docs/superpowers/specs|plans/2026-12-21-*`.
- Final review fixes: process-once attachment maintenance (rotation-safe), cancellation-aware
  staging + `discardStaging` backstop, comparison retry catch inside `flatMapLatest`, merchant
  `TextFieldValue` cursor-at-end acceptance, trailing-dot amount expressions, string-resource
  "New", real-file Delete-all test, exact manifest permissions assertion, transfer success
  staging cleanup, comparison drilldown helper tests, Net no-percent assertion, Save & add
  another discard/widget/invalid-calculator coverage and calculator restoration test.
- Verification: **716 tests, 0 failures** (`./gradlew testDebugUnitTest`); `lintDebug`
  **0 errors / 27 warnings** (no new source warnings; dependency-update warning count delta);
  `DesignGuardTest`, `CopyGuardrailTest`, `ManifestSecurityTest`, migration tests pass.
  No release cut; Phase 16 rendered/device QA remains pending.

### 2026-12-18 — Chiu 1.2.1 patch release

- Fixed floating dock elevation shadow clipping: moved `animateContentSize` from the outer
  `Surface` to its inner content box, keeping the size transition while restoring the rounded
  shadow on all sides. Verified with headless preview renders before/after.
- Bumped `versionName` 1.2.1 / `versionCode` 7. Full suite **611 tests, 0 failures**;
  `lintDebug` **0 errors / 26 warnings**; signed APK **25,187,773 bytes** (SHA-256
  `218c371bd7e851e5b694f6600f54ffcf2bf5ac774f540eb97a6bdc6b45565d42`), AAB **20,751,398
  bytes** (SHA-256 `64cc98d08ba63a4f04d7f9f372afa2e2aa60bbe78896214cff87b0bb20bf8ec7`);
  tag/release `v1.2.1` published.

### 2026-12-18 — Chiu 1.2.0 release

- Bumped `versionName` 1.2.0 / `versionCode` 6 (from 1.1.1 / 5); no Room schema, permission,
  network, dependency, or localization changes.
- Full verification before release: **611 tests, 0 failures**; `lintDebug` **0 errors / 26
  warnings** (same warning count as baseline).
- Signed release built with the existing Chiu keystore via `assembleRelease` +
  `bundleRelease`; `apksigner verify` and `jarsigner -verify` pass; certificate SHA-256
  `553c7b93587a7bd6f58d6dad1d6aa777e5394f582c33ff1abc2f0fa48b848150`; `libsqlcipher.so`
  present for arm64-v8a, armeabi-v7a, x86 and x86_64.
- Artifacts: `chiu-release.apk` **25,187,769 bytes**, SHA-256
  `c000c409b355e7b6816edc14f24ed013ce2fa2eb1c8690e0da0fa54d8ff3367d`; `chiu-release.aab`
  **20,751,566 bytes**, SHA-256
  `6419d7a00ab452d73d6d820f562795f9e509f62e139e74545b5cb98b4f14b131`; copied to repo root
  and published on tag/release `v1.2.0`.
- Rendered preview matrix/android hardware smoke remain recommended on device (build box has
  no emulator/device); `.github/workflows/android.yml` is CI-only (debug build + tests/lint +
  debug artifact), not release automation.

### 2026-12-18 — Phase 17 follow-up polish

- Onboarding: added shared `DayOfMonthPicker`; statement/due/EMI day fields now open day
  pickers (stacked at large text) with selected-day display; test added.
- Sheets: added `dirtyKey`/`dirtySignature` to `ChiuModalBottomSheet`; Accounts, Bills,
  Budgets (all forms), Category and Tag editors now guard scrim/swipe/back with a Keep
  editing / Discard dialog and saveable baseline. `ModalDirtyContractTest` added.
- Adaptive: `Modifier.chiuAdaptiveWidth(640dp)` centers the app shell and onboarding on wide
  windows; `AdaptiveContentTest` added.
- Charts: `TrendDataDisclosure` exposes full per-point tables for Home and Net Worth trends;
  sparkline descriptions include point counts; `ChartAlternativesTest` added.
- Calendar: grid keeps ≥48dp cells at 320dp via horizontal grid scroll only when narrower
  than 336dp; 320/360 tests assert targets. TagPicker drafts restore across rotation. Dock
  indicator/content-size/label fade share `ChiuMotion.tab()`.
- Verification: **611 tests, 0 failures**; `lintDebug` **0 errors / 26 warnings** (no new
  warnings vs baseline). Rendered preview matrix, light warm-paper candidate review and
  hardware QA remain Phase 16.

### 2026-12-16 — Phase 17 Production Feel & Craft (code/tests)

- Implemented Phase 17 in slices with TDD/targeted + full-suite verification:
  `AmountText` reveal guard + fit policy; fail-closed `LocalLocked` modal gate + Activity-scoped
  `AppLockViewModel`; privacy geometry masking; retained-sheet close/save/dirty/picker contract;
  trust/dead-end closures (Coming up→Bills, Accounts→Net Worth, archived edit, bill failures/skip
  Undo, explicit widget Undo + live region, Settings gates/export reset); onboarding insets/
  validation/restoration; token type/money ramp; icon/selection/48dp picker grammar; composition/
  headers/de-carding; dark/heat/info token experiments; shared transfer sheet + inline motion;
  accessibility/system surfaces (branded cold start, trimmed mark, widget loading, notification).
- Guards: `DesignGuardTest` (centralized icons, shared modal wrapper, no infinite motion/spring/
  delay, no raw UI font sizes, motion ceiling). Full suite **604 tests, 0 failures**.
- `lintDebug`: **0 errors / 26 warnings** (same warning count as baseline; no new warnings).
- Rendered preview matrix + device-only QA remain Phase 16; secondary follow-ups documented in
  `docs/superpowers/plans/2026-12-16-phase-17-ledger.md`.

### 2026-12-16 — Six-specialist production polish review

- Dispatched six read-only design specialists (art direction/anti-generic, typography/iconography,
  motion/interaction, UX/accessibility, production Android craft, external research). Evidence:
  Phase 13 renders + current source at `00fc876`; no device/SDK; no app code changed.
- Reports saved in `docs/design-review-2026-12-16/01..06-*.md`; consolidated brief in
  [`docs/DESIGN_RECOMMENDATIONS_2026-12-16.md`](docs/DESIGN_RECOMMENDATIONS_2026-12-16.md).
- Highest-leverage findings: `AmountText` first-composition blur shimmer; lock overlay not covering
  Compose Dialog/Sheet/Popup windows; privacy mode leaking chart/bar/heat geometry; rotation
  re-locking/biometric prompts; incomplete sheet dismiss/save contracts; type ramp/money hierarchy
  drift + 200% money fit; card-default Home/composition; mixed icon/selection grammar + colour-only
  chips; undersized pickers/day cells; missing headings/live regions; silent failures/dead ends;
  widget 1.5s Undo; no real-value preview matrix/design guards.
- Proposed production-feel pass slices A–E in the recommendation doc; awaiting user approval before
  code changes. Phase 15 remains complete/unreleased; latest published release is 1.1.1.

### 2026-12-16 — Remote continuity check

- Verified local `main` matches `origin/main`, working tree is clean, tags include
  `v1.1.0` and `v1.1.1`, and GitHub release `v1.1.1` is public with signed
  `chiu-release.apk` (**25,059,769 bytes**) and `chiu-release.aab` (**20,653,594 bytes**).
- Confirmed all Phase 14–15 code, tests, ADRs, plans, release notes, and handoff/progress
  docs are on remote `main`; latest release remains 1.1.1 with Phase 15 unreleased.
- Updated `HANDOFF.md` with the remote-continuity checklist. Keystore and signing values stay
  local/private and must be carried separately (never committed); build/SDK caches are
  regenerable.

### 2026-12-15 — Phase 15 complete

- Copy cleanup moved English report/flow summaries into UI string resources (removed
  `ReportCalculator`/`FlowCalculator`/`BudgetCalculator` summary strings) and removed dead
  strings. Per user direction the app stays global-neutral: no UPI/localized vocabulary or
  localized preset names added; ADR-0012 records the deferral.
- Transactions: removed permanent tag chips, filtered context header + Clear, selected-row wash
  and semantics, transfer read-only sheet + atomic both-leg delete/Undo, bulk-categorize
  confirmation/feedback/Undo, named delete snackbar.
- Add sheet: most-recent account default, Category under Amount/Type, visible date/account
  context, classification moved to More details, `openForDate`.
- Bills: neutral presets + day/month pickers + inline invalid-day validation (sticky/IME and
  mark-paid preserved). Calendar: add-expense on selected date, future bill markers + Due rows,
  empty-day action. Settings: Manage first, Preview under grouping, conditional Lock-after,
  Data/Export near Security, local-only card/last export/Saved-to-file. Net Worth: resource type
  labels, tappable ledger rows, real trend takeaway.
- ADR-0012 scopes/deferrs the four depth candidates, verifies guardrails, and records the Live
  Updates policy; CopyGuardrailTest enforces global-neutral/local-only copy.
- Verification: **574 tests, 0 failures**; `lintDebug` **0 errors / 26 warnings**. Device-only
  QA remains Phase 16.

### 2026-12-15 — 1.1.1 release

- Version **1.1.1** (`versionCode` 5) ships Phase 14. Verification inside the release build:
  **554 tests, 0 failures**; `lintDebug` **0 errors / 29 warnings**; `assembleRelease`/
  `bundleRelease` green; `apksigner verify` and `jarsigner -verify` pass; `libsqlcipher.so`
  present for all four ABIs.
- Signed artifacts: `chiu-release.apk` **25,059,769 bytes** and `chiu-release.aab`
  **20,653,594 bytes**. SHA-256 APK
  `abdd08fef91a3848c0690fc3872800c152fd4c0297e098c36d19682541c9fe20`; AAB
  `e8b15342570dda24577145c2555300d0a134ca775a36f5efa1cc622f8d9b2016`.
- Tag `v1.1.1` and GitHub release published with the signed APK/AAB:
  https://github.com/t4ngentt/chiu/releases/tag/v1.1.1
- 1.1.1 device smoke remains recommended (predictive-back feel, sheet/focus/IME, rotation/
  process-death restoration, lock/unlock no-refocus); prior 1.0.2 device check was clean.

### 2026-12-15 — Phase 14 complete

- Implemented `ui/motion/ChiuMotion` + explicit Navigation 3 push/pop/predictive-pop/tab
  specs, onboarding/calendar ≤24dp+fade transitions, chart/budget/Vico change-only motion,
  and reduced-motion (`MotionDurationScale` 0 and 0.5) tests.
- System/predictive back: onboarding steps 2–4, non-Home root tabs → Home, dirty add-sheet
  discard confirmation; `enableOnBackInvokedCallback=true`; IME mode moved to activity.
- Sheet/state resilience: hide-before-clear in add sheet and filter apply; calendar day sheet
  hides before edit; onboarding CTA transition guard + saving spinners; focus/IME cleanup;
  sticky filter/editor footers; saveable pickers/dialogs/selection/day/filter draft;
  `SavedStateHandle` restoration for onboarding, add-entry draft, and transactions
  search/filters; lock clears focus without refocus on unlock; snackbar insets + stale
  confirmation dismissal; moving dock indicator with tab/selected semantics and active
  reselect.
- Verification: **554 tests, 0 failures**; `lintDebug` **0 errors / 29 warnings**; tests added
  for system back, tab back, onboarding back/double-tap guard, filter rotation, saved-chip
  focus/date picker, process-death drafts/filters, snackbar contract, moving dock indicator,
  and reduced motion. Device-only QA remains Phase 16.
- Freed workspace space before starting: removed the unused root `.venv` (1.4 GB) and
  regenerable build caches.

### 2026-12-15 — 1.1.0 release

- Version **1.1.0** (`versionCode` 4) ships Phases 12–13. Full verification inside the
  release build: **535 tests, 0 failures**; `lintDebug` **0 errors / 28 warnings**;
  `assembleRelease`/`bundleRelease` green; `apksigner verify` and `jarsigner -verify` pass;
  `libsqlcipher.so` present for all four ABIs.
- Signed artifacts: `chiu-release.apk` **25,025,293 bytes** and `chiu-release.aab`
  **20,621,283 bytes**. SHA-256 APK
  `9e821f7b88257ac35546c8f3a3e21521f1a4b7937d33634a797693f593606bfd`; AAB
  `3c6c2a2800c84cc3060a2618ed35b9df342c2170ea82d67e74a936a13150b860`.
- Tag `v1.1.0` and GitHub release published with the signed APK/AAB:
  https://github.com/t4ngentt/chiu/releases/tag/v1.1.0
- 1.1.0 device smoke remains recommended; prior 1.0.2 device check was clean.

### 2026-12-15 — Phase 13 complete

- **Dock/Plan:** Budgets → **Plan**; FAB only filled accent; quiet tonal active pill;
  StackedBarChart Plan glyph; `Role.Tab` + selected semantics; active destination clickable;
  icon-only + persistent active dot at ≥1.3× with full content descriptions; 360dp/1.3×/200%
  previews reviewed.
- **Chrome/type:** removed repeated emerald heading dash; 2×2 quick-action/minus-plus and
  travel icon cleanup; flat settings groups, organizing rows, and budget rows with a single
  closing hairline; `moneyRow`/`moneyInline` SemiBold styles; 14sp body floor; ledger
  running-balance “Bal.” label; muted account edit pencil.
- **Onboarding:** sparrow-C mark + “Chiu” on Welcome/Lock; one radio/check grammar across
  theme/currency/grouping/account; bottom-anchored CTA footer; duplicate Account Skip removed;
  inline credit-card credit-limit/statement/due/minimum-due and loan EMI/tenure/EMI-day fields
  with validation and save-failure retry hint.
- **Calendar/rows:** three stronger heat levels, outlined legend, tap hint, rounded ripple
  with 48dp cells, zero-spend dot removed; duplicate category removed from support lines;
  explicit over-budget percentages; large-text range/Upcoming wrapping.
- **Verification:** **535 JVM/Compose tests, 0 failures**; `lintDebug` **0 errors / 28
  warnings**; typography/tabular/contrast tests added; Phase 13 previews in
  `docs/design-review-2026-12-15/phase13-previews/`. Device-only checks remain Phase 16.

### 2026-12-15 — Phase 13 started

- **Dock:** Budgets renamed **Plan**; FAB is the only filled accent; active pill is quiet
  sage/emerald-container with ink content; Plan glyph is StackedBarChart; every destination
  exposes `Role.Tab` + `selected` semantics; active destination clickable; icon-only + dot at
  ≥1.3× with full content descriptions instead of clipping; previews for active destinations.
- **Chrome/type:** removed repeated emerald tick from `SectionHeading`; added `moneyRow` and
  `moneyInline` SemiBold styles and applied to transaction/day/account/budget/ledger amounts;
  raised `bodySmall` to 14sp; label ledger running balance; muted account edit pencil.
- **Onboarding:** sparrow-C mark + “Chiu” wordmark on Welcome and Lock; radio/check selection
  grammar across theme/currency/account/grouping; bottom-anchored CTA footer; top Skip removed
  on Account to match Skip-for-now; mark/selection tests.
- **Calendar/rows:** three stronger heat levels, outlined legend, tap hint, removed zero-spend
  dot, rounded ripple with 48dp cell target; ledger-native minus/plus quick-action glyphs;
  travel glyph; duplicate category removed from support lines; explicit `>100%` budget status;
  range/Upcoming labels wrap at large text.
- **Two-tier cleanup (partial):** settings secondary groups and budget category rows sit on
  paper with hairlines; persistent-dock rule recorded as root-only in `DESIGN.md` with
  `DockMetrics.clearance`.
- **Verification:** **525 tests, 0 failures**; `lintDebug` **0 errors / 29 warnings**.
  Remaining Phase 13 work tracked in `docs/Chiu.md` and the Phase 13 plan.

### 2026-12-15 — Phase 12 complete

- **Home:** Spent hero, In/Out context, Where it went above the fold, slim quick-action row,
  conditional Net worth, date-ordered Coming up (stays visible when all paid), period-aware
  subtitle, distinct dark hero.
- **Budgets:** cap-unset setup state, full reconcilable breakdown (Other commitments + Bills
  this month + Loan EMIs), removed alerts/monthly-plan duplicates, one Edit plan, keyboard-safe
  sticky footers across bill/budget/goal/account forms.
- **Flow:** label gutters with non-overlapping two-line blocks, stable unique category colours,
  readable dark bands, >6 categories → Other, data-table disclosure with tappable drill-down,
  prev/next controls, privacy eye, 200% preview, Retry error state.
- **Trust:** overlapping-delete Undo fixed with per-transaction events/failure reporting;
  mark-paid dates on occurrence due date with Undo/un-pay and visible failures; add-sheet
  dismissal blocked while saving; lock shell preserves state and blocks touches/semantics;
  biometric user cancel is idle, not an error; cold-start waits for stored theme; widget
  waits for accounts, handles zero accounts, renders saved confirmation with Undo.
- **Shared states:** `ChiuErrorState` with Retry across all screens; Budgets/Bills empty
  actions; export/delete progress + reset; inline saving labels, field errors and live-region
  validation; privacy hide snaps in one frame and Budgets/Calendar/Flow/Ledger have eyes.
- **Verification:** **520 tests, 0 failures**; `lintDebug` **0 errors / 28 warnings**; Home,
  Budgets, Flow, Calendar, Settings previews rendered and reviewed. Preserved under
  `docs/design-review-2026-12-15/previews/`. Device-only checks remain Phase 16.

### 2026-12-15 — Design/UX recommendations integrated into phases 12–16

- Added Phases 12–16 to `docs/Chiu.md` with detailed checkbox deliverables, tests-first
  lists, and exit criteria covering every recommendation from
  [`docs/DESIGN_RECOMMENDATIONS.md`](docs/DESIGN_RECOMMENDATIONS.md).
- Recorded adopted decisions: four tabs with Budgets renamed Plan; Spent Home hero; preserve
  lock shell state; ForestDark hero; emerald 90/10 semantics; real-value previews; widget
  Saved·Undo; "statement, not a dashboard" + guardrails.
- Aligned `docs/DESIGN.md` tokens/rules (type ramp, colour discipline, two-tier surfaces,
  Plan label, motion tokens, careful-clerk copy) and Phase 9 privacy note (snap hide).
- Updated `progress.md` phase overview/next actions and Phase 12 as next active phase.
- Removed regional/Indian-language, locale, and additional currency/region expansion tasks
  from Phases 12–16; deferred them to Phase 11 post-1.0 ideas. Renamed Phase 15 to
  "Copy, journeys & depth" to make clear it covers copy/vocabulary only. No app code changed
  yet.

### 2026-12-14 — Design, UX, and motion research pass

- Ran four independent specialist reviews against 26 rendered current-source previews and
  the design/source files: visual identity & anti-generic audit, interaction/motion audit,
  UX/IA & personality audit, and external reference research.
- Recorded the complete findings, exact file/screen references, external sources, motion
  token proposal, recommended decisions, and three-pass implementation order in
  [`docs/DESIGN_RECOMMENDATIONS.md`](docs/DESIGN_RECOMMENDATIONS.md).
- Preserved the reviewed preview set under `docs/design-review-2026-12-14/previews/`.
- No application code changed. Headline themes: “a statement, not a dashboard”; Home answer
  first; Budgets honesty/double-count; Flow Sankey rebuild; dark hero contrast; trust/state
  fixes for undo, mark-paid, save-dismiss, lock, widget; onboarding brand/selection; privacy
  snap; 200%/preview truth; explicit motion tokens replacing 700ms Nav3 defaults.

### 2026-12-14 — 1.0.2 usability, security, and performance pass

- **Money input:** live grouping separators in every amount field, cursor-aware, respecting
  the Settings Indian/Western choice (including widget quick-add).
- **#5 UX:** optional transaction fields behind More details; visible Select mode; category
  creation from the sheet; active-filter chip; quiet Home first-bill row; widget large-text
  handling; `Confirm` haptic on save; selected-state tint on the Select action.
- **#3 security:** widget quick-add token; CSV formula neutralization; crash-log clear on
  reset; biometric prompt cancellation; test-only key deletion; no-credential disable path;
  debuggable debug APK untracked.
- **#4 performance:** injected `Dispatchers.Default` for report/filter/aggregation flows;
  `WhileSubscribed` for Transactions; conditional add-sheet collection; async startup; 150 ms
  search debounce; shared transaction feed; streaming CSV; Home-only Bills UI collection;
  widget-refresh dedupe.
- Tests: **495 total, 0 failures**; lint **0 errors / 32 warnings**. Signed
  **24,971,665-byte APK** and **20,568,973-byte AAB**; `apksigner verify` and
  `jarsigner -verify` pass; SQLCipher libs present for all four ABIs.
- Version `1.0.2` (`versionCode` 3). Tag `v1.0.2` and the GitHub release are published:
  https://github.com/t4ngentt/chiu/releases/tag/v1.0.2
- User reported a clean 1.0.2 device check on 2026-12-14.

### 2026-12-14 — Live grouping separators in money inputs

- Added a reusable `AmountInput` sanitizer and `GroupedAmountVisualTransformation`; the
  stored value stays ungrouped, so parsing and cursor mapping are unchanged.
- Applied live Indian/Western grouping to every money field: transaction amount, onboarding
  opening balance, account opening/credit limit/minimum due/principal/EMI/reconcile, bill
  amount, category budget/plan/goal/contribution, and transaction min/max filters.
- Grouping follows `LocalGrouping` (the user's Settings override) with the account/currency
  default as fallback; the widget quick-add path now inherits the same override.
- Input is sanitized as typed: symbols/letters/spaces/commas are dropped, one decimal point
  is accepted, fraction digits respect the currency, absurdly long input is capped, and
  redundant leading zeroes collapse.
- Tests: **491 total, 0 failures** (12 new formatter/transformation tests). Lint:
  **0 errors / 32 warnings**; debug APK built (33,412,076 bytes).

### 2026-12-14 — Security & performance audit

- Added `docs/SECURITY_PERFORMANCE_AUDIT.md` covering the shipped 1.0.1 code, manifest,
  crypto/key handling, migration, export, widget/intents, Room, and ViewModel flows.
- **No critical/high code vulnerability:** no `INTERNET`, no WebView/dynamic code, no
  analytics, no exported provider, backup disabled, release not debuggable, immutable
  PendingIntent, no logging of financial values, no secrets in git history.
- Flagged: debuggable `chiu-debug.apk` tracked in the repo, spoofable widget quick-add extra,
  CSV formula injection, crash log surviving delete-all, biometric prompt retention, and the
  no-credential disable edge case.
- Performance/RAM: heavy report/filter work on Main (92 ms at 5k), eager screen flows and
  full-list copies, 750 ms blocking bootstrap, first-frame SQLCipher migration, and
  non-streaming CSV export.

### 2026-12-14 — 1.0.1 encrypted database, widget express lane, effort pass

- **Database encryption:** SQLCipher 4.21.0 behind Room via `SupportOpenHelperFactory`.
  A random 32-byte passphrase is wrapped by a non-exportable Android Keystore AES-GCM key
  in `noBackupFilesDir`. The one-time plaintext→encrypted migration checkpoints WAL, exports
  into a temp DB, validates it, moves the original aside, and restores it on failure. ADR-0011.
  CSV exports stay plaintext and are labelled as user-managed.
- **Widget:** tapping the widget now opens a **quick-add-only** surface; it never unlocks the
  app and never prompts for biometrics, and it closes after save/dismiss. The sheet skips the
  blocking preference read for a faster first frame. Added an optional “Use app theme colors”
  setting (signature green remains the default) with live widget refresh.
- **Biometrics:** enabling **or disabling** the lock in Settings asks for confirmation at that
  moment. Onboarding has an optional biometric-enable card on the Ready step, using the same
  confirmation path.
- **Effort/accessibility pass:** sticky Save/Delete footer above the keyboard and a fully
  expanded add sheet (200% font-scale regression test); calendar day rows open the editor;
  Home category bars open filtered transactions; global save confirmation and delete/undo
  snackbars; lock button keeps its label while authenticating; TalkBack labels on transaction
  rows, row-level switch targets, and “Step X of Y” onboarding dots; 48dp category-bar targets;
  calendar month slide/fade; Bills entry in Settings when none exist.
- Tests: **479 total, 0 failures** (`testDebugUnitTest`, 2026-12-14). Version `1.0.1`
  (`versionCode` 2).
- Lint: **0 errors / 32 warnings** (`lintDebug`). Signed **24,933,301-byte APK** and
  **20,536,619-byte AAB**; `apksigner verify` and `jarsigner -verify` pass. The APK/AAB
  contain `libsqlcipher.so` for arm64-v8a, armeabi-v7a, x86, and x86_64.
- Tag `v1.0.1` and the GitHub release are published with the signed APK/AAB:
  https://github.com/t4ngentt/chiu/releases/tag/v1.0.1

### 2026-12-14 — Phase 10 release hardening

- `versionName` is **1.0.0**, `versionCode` **1**; release signing reads four `CHIU_*`
  values from the environment or a gitignored `keystore.properties`.
- Added local crash logging (`last-crash.txt` in app-private storage) with a Settings share
  action; no telemetry or network.
- Added a 5k-transaction report smoke test: **92 ms** for dashboard, Flow, net worth, and
  budget calculations on this box.
- Built a signed release APK (**17,131,362 bytes**) and AAB (**16,521,115 bytes**);
  `apksigner verify` passes and the APK reports `versionName=1.0.0`, `versionCode=1`.
- Tests: **464 total, 0 failures**; lint **0 errors / 32 warnings**. Device install/upgrade
  smoke was reported clean by the user on 2026-12-14. Tag `v1.0.0` and the GitHub release
  carry the signed APK/AAB.

### 2026-12-13 — Recurring bills v1

- Added Room schema v13 with `recurring_bills` and `recurring_occurrences`, plus the 12→13
  migration and full-chain coverage.
- Manual monthly/weekly/yearly series with start/end dates, day-of-month/weekday/yearly
  fields, lead days, account/category, and expense/income types.
- Occurrences can be marked paid (creates the ledger transaction and links it), skipped,
  snoozed, or left open. Series can be paused/resumed and deleted without deleting history.
- New Bills screen and Home summary card; safe-to-spend subtracts open expense occurrences
  in the selected month; reminders include bill lead times; CSV export includes bills and
  occurrences.
- Tests: **464 total, 0 failures**; lint **0 errors / 32 warnings**; signed release APK/AAB built.

### 2026-12-13 — Phase 10 trust, export, reporting, filters, reminders

- **CSV export** writes a zip of accounts, transactions, categories, tags, budgets, goals,
  contributions, and a schema manifest through the Storage Access Framework. Export counts
  as a backup and resets the monthly backup-reminder clock.
- **Security**: optional screenshot blocking (`FLAG_SECURE`), recent-apps privacy on API 33+,
  configurable lock timeout, and biometric re-auth before export or delete-all.
- **Net worth** is computed per currency from active accounts, with a 12-month history, a
  Home card, and a detail screen with assets, liabilities, and per-account breakdown.
- **Advanced filters** add account, category, tag, date range, and amount range to the
  transaction list, including tag names in search.
- **Local reminders** use WorkManager for due dates, budget alerts, monthly review, and backup
  prompts. They run on-device only and dedupe by day/month.
- Tests: **448 total, 0 failures**; lint **0 errors / 32 warnings**; debug APK refreshed.

### 2026-12-13 — Phase 10 full migration chain

- Phase 9 closed with the TalkBack traversal explicitly skipped by the user; the preview matrix
  and device smoke carry into Phase 10.
- Added a full migration test that creates schemas 1–11 and validates each path to v12, plus a
  v1 account that survives the whole chain. **414 total tests, 0 failures.**

### 2026-12-12 — Phase 9 widget, logo, and blur polish

- Quick-add Glance widget opens the transaction sheet through a consume-once intent extra;
  no database access in the widget itself.
- New sparrow-C brand mark: green `#0E6B5C` on paper, paper adaptive-icon background, green
  foreground, cream splash badge. Transparent brand asset carries a white rounded outline.
- Privacy blur now scales from 8–32dp with the rendered type size and uses an unbounded edge
  treatment; the straight side edges are gone and large hero amounts are fully masked.
- Privacy audit closed the remaining leaks: Flow canvas labels, chart takeaways and
  accessibility summaries, and calendar day descriptions now mask amounts.
- Rendered a 19-image light/dark/200%/privacy preview matrix and documented the coverage and
  gaps in `docs/SCREENSHOT_MATRIX.md`; dock active pill now animates; duplicate tag
  announcements were removed from pickers and rows.
- Tests: **412 total, 0 failures**; blur verified in a 200% font-scale preview.

### 2026-12-12 — Phase 9 biometric lock

- Persisted **Biometric lock** preference. MainActivity is a FragmentActivity and shows only the
  lock surface while locked; the prompt engages on cold start and after returning from the
  background.
- API 30+ uses strong biometrics or the device credential in one prompt; API 26–29 uses the
  legacy prompt with the credential fallback, and a Keyguard intent is the last resort.
- Failure keeps the app locked with a retry and an error; success renders the app.
- Tests: **406 total, 0 failures** including lock state, policy, preference persistence, and
  Settings toggle.

### 2026-12-12 — Phase 9 delete-all

- `LocalDataResetter` clears every Room table first, then the DataStore, so onboarding cannot
  re-open over data that still exists. Preferences and the one-time flag are erased.
- Settings has a destructive **Data** section with an explicit dialog; failure keeps the data
  and reports it. Deleting returns the app to the Welcome step.
- Tests: **397 total, 0 failures**, including resetter and onboarding-return coverage.

### 2026-12-12 — Phase 8.6 category & tag catalog

- Categories are optional; tags are a first-class catalog with `transaction_tags` and
  `saved_transaction_tags` joins. Rename/recolour updates history; archive hides from pickers
  and keeps history; restore is supported.
- Room v12 rebuilds transactions and saved templates without the CSV columns, converts old tag
  text into catalog rows, and keeps existing categories. Fresh installs seed five categories.
- Shared 40-icon grid and 10-colour palette; category editor, Tags manager, entry picker, and
  category/tag marks in list, ledger, and calendar.
- Verified: **392 tests, 0 failures**; rendered marks in light, dark, and privacy; **lint 0
  errors / 25 warnings**; debug APK 22 MB at the repo root.

### 2026-12-11 — Phase 9 privacy mode

- Added persisted `privacyMode` with a fail-closed bootstrap: amounts stay masked until
  DataStore emits, including the 750ms timeout path.
- `AmountText` now defaults to `LocalPrivacy`; 8dp blur with a 180ms transition, masked
  fallback on API 26-30, and the existing hidden semantics for TalkBack.
- Shared eye toggle in Dashboard, Accounts, Transactions, and Settings; the root provider
  updates every screen instantly.
- Verified: **330 tests, 0 failures** (`testDebugUnitTest`), including persistence,
  fail-closed default, toggle wiring, and DataStore restart.

### 2026-12-11 — Phase 8.5 optional onboarding

- Added nullable `onboardingCompleted` and atomic `completeOnboarding`.
- Existing installs with an account backfill System and never see the flow; new installs
  stage Light.
- Built Welcome + appearance, currency/grouping with live sample, first account, and Ready.
- Skip persists staged choices; the first account saves immediately; the app gates behind
  onboarding and previews the staged theme live.
- Verified: **320 tests**, debug APK, **lint 0 errors / 25 warnings**; four steps rendered
  light and dark.
- Branch `phase-8-5-onboarding`; local only until review and merge.

### 2026-12-11 — Phase 8 credit cards & loans

- Added card statement terms and loan terms to `Account`, with validation.
- Added `domain/dues`: ledger-derived statement amount, payments after close, unbilled
  spend, minimum/paid states, overdue, due-date rollover, month-end clamping, loan EMI dates,
  and loan reserve.
- Room v11 with nullable columns, exported schema 11, and `MIGRATION_10_11`.
- Account form captures billing cycles and loan terms; blank means “not set”.
- Home shows an **Upcoming** card of unpaid card dues and loan EMIs; Budgets shows the loan
  reserve. Card dues are not subtracted from safe-to-spend (purchases already are spending).
- Verified: **310 tests**, debug APK, **lint 0 errors / 25 warnings**; Home/Budgets light and
  dark rendered.
- Merged to `main` locally at `31eb2b7`; not pushed.

### 2026-12-10 — Emerald Editorial

- Added forest / emerald / sage tokens and contrast tests; light Home now has a forest hero,
  cream/mint numerals, sage quick-action halos, a forest dock pill, and a ledger rule.
- Applied sage to progress tracks, empty states, account/category/sheet halos, and the
  calendar today ring; Settings sections use the ledger rule.
- Added `ThemeMode` (Light / System / Dark) persisted in DataStore, live switching, and a
  Settings Appearance card. Existing installs keep following the system until Phase 8.5 sets
  Light for new installs.
- Added **Phase 8.5 — Optional onboarding** to `docs/Chiu.md` and the phase tables, with the
  full design and implementation plan under `docs/superpowers/`.
- Verified: **284 tests**, debug APK, **lint 0 errors / 24 warnings**; light/dark matrix for
  Home, Budgets, Flow, Calendar, and Settings reviewed at phone width.
- Merged to `main` locally at `8f1bf50`; not pushed.
### 2026-12-10 — Phase 7 finance calendar

- Added `domain/calendar` with day spend (P2P/income/transfers excluded) and event counts,
  plus locale week-start offsets; totals reuse `SpendingCalculator`.
- Added `CalendarViewModel` with default currency, month navigation, one-shot initial month,
  day rows, and Loading/Empty/Error/Content.
- Added the Calendar screen: four-step heat grid, activity dots, today ring, legend, month
  summary, Today, accessible day descriptions, and a read-only day sheet with Spent/Net.
- Wired the dock and Home month pill; removed the placeholder screen and string.
- Verified: **270 tests**, debug APK, **lint 0 errors / 24 warnings**; light, dark, and sheet
  previews rendered at phone width.
- Final review fixes: scrollable sheet, per-entry month entry, add-on-top Accounts, dock
  inset, and 48dp day targets at 360dp.
- Commits `a756341`, `4095e64`, `a002b8b`, `65fc6f3`; local only, **not pushed**.

### 2026-12-10 — Production UI pass

- Reviewed rendered Dashboard, Budgets, Flow, Settings, Accounts empty, and transaction row.
- Added `docs/UI_AUDIT.md` with severity-ranked findings and remaining Phase 9 work.
- Bundled **IBM Plex Sans** (3 weights, OFL); new shape scale (20dp cards, 12dp inputs).
- White cards on warm paper; fixed invisible dark-mode progress tracks; removed surface tint.
- Added `material-icons-extended` + one `ChiuIcons` family; replaced letter badges.
- Dock: 48dp targets, gesture-nav inset, real icons. Home: header, segmented ranges, icon
  quick actions. Transactions: circular search + segmented filters. Settings: radio cards.
- Flow: card framing, per-category colour, larger labels with amounts, totals, data-table card.
- Shared `ChiuEmptyState`; emerald adaptive icon + splash.
- Verified on the Codespace with the pinned toolchain: `testDebugUnitTest assembleDebug`
  green (245 tests); earlier run confirmed `lint` green. This resolves the stale
  Gradle 9.6.1/JDK 17 caveat from 2026-12-08 — Gradle 9.1.0 and JDK 21 now work here.
- Local commits only; **not pushed**, per instruction.

### 2026-12-10 — CI activation

- Pushed the local Phase 2–6 work to `origin/main`.
- Activated `.github/workflows/android.yml`; upgraded `setup-android` to v4 and raised the
  Gradle metaspace to 1 GB so lint fits on the runner.
- CI run `48427486835` is green: setup, SDK, build, tests, lint, APK artifact. Phase 0's
  workflow-scope blocker is closed.

### 2026-12-10 — Phase 6 budgets & goals

- Added `domain/budget` math and tests for safe-to-spend, category progress, 80% alerts,
  over state, zero-spend, P2P exclusion, currency isolation, and goal completion.
- Added Room v10 tables/migration for budgets, plans, goals, and contributions.
- Added `BudgetsViewModel` with month/currency selection, plan/category/goal forms,
  contributions, and archiving; added the real Budgets screen and replaced the dock
  placeholder.
- Verified on the API 36 emulator: safe-to-spend, near-limit and over-budget rows, alert
  card, monthly plan, goals with dates, and the edit-budget sheet.
- **245 tests**; lint and debug APK pending the final full pass.

### 2026-12-10 — Phase 5 dashboard & reports

- Added the reporting domain (periods, dashboards, per-category trends, LTTB downsampling,
  balanced Flow/Sankey math) with 18 new tests.
- Added Vico 2.4.4 (2.5.x needs compileSdk 37) and the chart component system.
- Built Home, the four-destination dock, global quick-add, the Flow screen, and honest
  Budgets/Calendar placeholders. Home is the start destination.
- Replaced the template palette with Quiet Ledger tokens and tabular numerals.
- Verified on the API 36 emulator: Home with seeded ledger data, category bars, Vico trend,
  top merchants, Flow Sankey + data table, quick-add from Budgets, and dark mode.
- Verified the year view, category drill-down trend, Flow data table, quick-add from the
  Budgets placeholder, and dark mode on the emulator.
- **217 tests**, `assembleDebug`, and `lint` green. Screenshot matrix and device smoke remain.

### 2026-12-09 — Phase 4 Indian semantics

- Added `SpendClass` (`SPEND`, `P2P`) to expenses, defaulting to spend; persisted in Room
  v9 with a migration and schema export.
- Added `SpendingCalculator` (total, P2P total, per-currency grouping) and a monthly
  "Spent this month" line in the transaction list.
- Added the P2P classification chips to quick-add and a P2P label on rows.
- **188 tests**, `assembleDebug`, and `lint` green. Emulator smoke of the Phase 3 build
  passed earlier; the Phase 4 APK is built for the next smoke run.

### 2026-12-09 — Phase 2 close-out (local PC)

- Added `LedgerCalculator`, `LedgerViewModel`, `LedgerScreen`, and `observeForAccount`:
  day-grouped history with a running balance, archived read-only, add-from-ledger.
- Added transfers: `TRANSFER_OUT`/`TRANSFER_IN`, shared `transferGroupId`, atomic Room
  write, same-currency validation, and a Transfer mode in quick-add.
- Fixed two money-path bugs: reconcile ignored transactions, and saving an edit reset the
  reconciliation adjustment. Regression tests cover both.
- Room v4 + schema; `RecordTransfer` is the first multi-step use case.
- Verified with 141 tests, `assembleDebug`, and `lint` (all green) at `0b39b46`.

### 2026-12-09 — Phase 3 organizing (local PC)

- Added editable categories with subcategories, Material icon keys, colour, ordering,
  archiving, and a Categories screen. Seeded with the existing stable ids.
- Added tags on transactions (suggestion chips + list filter), merchant autocomplete from
  history, saved/favourite templates, and bulk categorize from the transaction list.
- Room v5–v8 with migrations and exported schemas 5–8; ADR-0006 records the model and the
  denormalized-tag trade-off.
- Verified with **176 tests**, `assembleDebug`, and `lint` (all green) at `e4a97df`.
- Final polish: archiving a parent archives its children, and an account's currency is
  locked after creation so stored minor units cannot be silently relabelled.
- Emulator smoke on API 36: `app-debug.apk` installed and cold-launched, Transactions and
  Settings render, and the Categories screen showed the seeded expense/income catalog.
  Screenshots stayed in `/tmp` (no financial data, nothing committed).
- **Verification caveat:** this local PC has the pinned AGP/Kotlin/SDK versions but the
  wrapper's Gradle 9.1.0 download stalled. Builds used the cached Gradle 9.6.1 with a
  JDK 17 toolchain. The project pins are unchanged; re-run the wrapper once on a machine
  with the 9.1.0 distribution before release.

### 2026-12-08

- Created public repo `t4ngentt/chiu` with MIT license, `.gitignore`, README, and the plan.
- Verified build feasibility on this machine; installed JDK 21 + Android SDK in `/tmp`.
- Generated and committed the Android scaffold (AGP 9.0.1, Kotlin 2.3.20, Compose).
- Pinned compile/target SDK 36 after AGP rejected 37.
- Hardened manifest against backup/data extraction.
- Added manifest security tests; all unit tests and lint pass.
- Rendered the first headless UI screenshot.
- CI workflow written; push blocked by missing `workflow` token scope.

### 2026-12-08 — tracking and reproducibility

- Moved the CI workflow to a tracked template at `docs/ci/android.yml` so it survives a
  clone; added activation steps in `docs/ci/README.md`.
- Added `scripts/dev-env.sh` to configure JDK/SDK/Gradle and create `local.properties`.
- Added this progress log and a "how this log is maintained" rule.
- Documented tracking assets and the difference between the plan (`docs/Chiu.md`) and
  status (`progress.md`).

### 2026-12-08 — Phase 1 started

- Wrote failing `MoneyFormatterTest` (8 cases) and confirmed RED.
- Implemented `MoneyFormatter`: Indian grouping, half-up rounding, negatives, optional paise.
- Full unit suite green: 12/12. Committed `282701e`.
- Next: `AmountText` (test-first), then Room/account model.

### 2026-12-08 — AmountText

- Wrote `AmountTextContentTest` first and confirmed RED.
- Implemented `AmountText`: formatter-backed, blur on API 31+, mask below, hidden from TalkBack.
- Full suite green: 15/15. Rendered visible and hidden previews; hidden is unreadable.
- Added navigation READMEs for new packages and `scripts/`, `docs/adr/`.

### 2026-12-08 — Multi-currency (INR + USD)

- Changed the single-currency decision: INR and USD, with selectable Indian/Western grouping.
- Wrote 14 formatter tests first (INR, USD, grouping override) and confirmed RED.
- Added `Currency` + `Grouping`; refactored `MoneyFormatter` and `AmountText` to require a currency.
- Full suite green: 22/22. USD preview verified: `$1,234,567.89`.
- ADR-0002 records the decision and the no-FX rule.
- User-facing currency/grouping selector deferred; the formatter hook exists.

### 2026-12-08 — Extensible currencies

- Reworked `Currency` from an enum to a data class plus a `Currencies` registry, with
  `minorUnits` precision per currency.
- Formatter now derives precision from the currency; tested with hypothetical GBP (2 dp)
  and JPY (0 dp) with **no formatter change**.
- 18 formatter tests, 26 total green. ADR-0003 added; plan and package READMEs updated.
- Guardrail recorded: `core/money` stays pure Kotlin so a future iOS/KMP client can reuse
  it. No iOS work is planned now.

### 2026-12-08 — Design direction

- Added `docs/DESIGN.md`: visualization-first, premium/refined/scannable principles,
  typography with tabular numerals, colour rules, chart rules, core components, motion,
  copy, and anti-patterns.
- ADR-0004 records the decision. Phase 5 now ships the chart component system before the
  reports, and every chart must pass the DESIGN.md checklist.
- No code yet; this governs Phases 5 and 9.

### 2026-12-08 — Design research & Quiet Ledger

- Researched finance UX psychology, chart perception, and best-in-class apps (Copilot,
  Monarch, Jupiter, CRED, Wise, PhonePe).
- Added `docs/DESIGN_RESEARCH.md` with citations, measured contrast, and screen blueprints.
- Defined the **Quiet Ledger** language: IBM Plex Sans + tabular numerals, warm paper/deep
  ink, one emerald accent, single-accent charts.
- Corrected a chart rule: donuts only for 2–3 parts; sorted bars otherwise, because length
  is judged accurately and area/angle are not.
- Added trust rules (on-device statement, tap-through to source, delete-all-data) and the
  empty-state three-jobs rule.

### 2026-12-08 — Floating dock and monthly Flow

- Reviewed reference UIs (Balancebook, a minimal finance mock; the third link returned HTML).
- Adopted a **floating pill dock**: four destinations (Home, Transactions, Budgets, Calendar)
  plus a quick-add **+**. Five tabs would be too crowded on a phone.
- The category-wise monthly **Sankey** is in, but on a dedicated **Flow** screen reached from
  Home — not a fifth tab and not the default dashboard chart.
- Updated DESIGN.md, DESIGN_RESEARCH.md, and Phase 2/5 deliverables, tests, and exit criteria.

### 2026-12-08 — Domain model and balances

- Found 12 untracked failing domain tests (`Account`, `BalanceCalculator`, `Transaction`)
  already in the tree; treated them as user work and implemented to green rather than
  deleting them.
- Added `domain/account`: `AccountType`, `Account` (per-account `Currency`), `Transaction`,
  `AccountBalance`, `BalanceCalculator`.
- 38 tests total, lint green. Added directory READMEs for `domain/` and `domain/account/`.

### 2026-12-08 — Room, Hilt, schema v1

- Wired Room 2.8.5, Hilt 2.61, KSP 2.3.15, Robolectric 4.18.1, DataStore 1.3.0.
- Added `AccountEntity`, `AccountDao`, `ChiuDatabase`, mapper, `RoomAccountRepository`,
  `DatabaseModule`, `RepositoryModule`, `ChiuApplication`.
- Exported and committed Room schema v1; archived accounts filtered in SQL.
- 8 data tests (mapper + Robolectric DAO); **46 tests total**, lint and APK green.
- Build issues fixed: `/usr/lib` JDK 21 had no `javac`; daemon OOM under 8 GB/no swap.
  Now uses SDKMAN JDK 21, 2 GB Gradle, one worker, Kotlin in-process, config cache off.
- Robolectric pinned to SDK 35 because 4.18.1 does not support compileSdk 36.

### 2026-12-08 — Accounts UI

- Added `MoneyParser` (11 tests) and `UuidV7` (4 tests).
- Added `AccountsViewModel` (8 tests) and `AccountsScreen`: list, balances, add/edit sheet,
  type/currency chips, credit limit, archive, empty/error states.
- Replaced the generated template screen and data repository; Hilt ViewModel is
  activity-scoped, so no extra navigation-compose dependency was needed.
- 67 tests total; account card and empty-state previews rendered headlessly.
- Added 4 GB swap at `/tmp/chiu-swap`; the build OOMed without it.

### 2026-12-08 — Reconcile

- Added a signed `adjustmentMinorUnits` to `Account`, separate from the opening balance.
- `BalanceCalculator` now includes adjustments; assets reduce/increase net, liabilities
  adjust what is owed.
- Room v2: `MIGRATION_1_2` adds the column with default 0; schema `2.json` exported.
- Edit sheet gains a Reconcile dialog: actual balance for assets, amount owed for liabilities.
- 5 new tests (balance, mapper, ViewModel); **73 total**, lint and APK green.

### 2026-12-08 — Settings, grouping, exit criteria

- Added `UserPreferences` / `PreferencesRepository` and a DataStore-backed implementation
  (`chiu_settings`): default currency + grouping override.
- Settings screen with currency, Automatic/Indian/Western grouping, and a live preview.
- `LocalGrouping` applies the override to every `AmountText`; new accounts use the default
  currency.
- Added `AccountsFlowTest`: real Room + repository + ViewModel — bank/card/loan balances,
  reconcile persistence, archive → empty.
- **82 tests total**, lint and APK green. Phase 1 is code-complete; physical smoke pending.

### 2026-12-08 — Phase 2 ledger

- Started Phase 2: `Transaction` gained `categoryId`, `note`, and `merchant`.
- Added the static `Categories` catalog; transaction rows store stable ids.
- Room v3 adds the `transactions` table with account/category/date indices and a migration.
- Added `TransactionDao`, mapper, `RoomTransactionRepository`, and Hilt binding.
- 10 new tests; **92 total**, lint and APK green.

### 2026-12-08 — Quick-add transactions

- Added `AddTransactionViewModel` + `AddTransactionSheet`: amount-first entry, expense/income,
  account/category chips, date picker, optional merchant/note.
- `Clock` is injected via `TimeModule`; new transactions default to today.
- Accounts now combine accounts + transactions, so an expense immediately reduces the balance.
- 8 new tests; **100 total**, lint and APK green.

### 2026-12-08 — Transactions list

- Added `TransactionsViewModel` and `TransactionsScreen`: day groups, search, type filters.
- Archived accounts still name their history via `observeAllAccounts`.
- Accounts top bar now opens Transactions; Add account/Settings moved into an overflow menu.
- 6 new tests; **106 total**, lint and APK green. Row preview rendered.

### 2026-12-08 — Edit, delete, undo

- Tapping a transaction opens the quick-add sheet in edit mode; save keeps its id.
- Delete removes the row and shows an Undo snackbar; undo restores it.
- Added `MoneyFormatter.forInput` and reused it for account and transaction prefill.
- 5 new tests; **111 total**, lint and APK green.

### 2026-12-08 — Handoff to local PC

- Confirmed local `main` matches `origin/main` at `3e3bef0`; working tree clean.
- Added `HANDOFF.md`: local setup, version guardrails, Phase 2 close-out tasks with
  acceptance criteria, blockers, resume rules, and a code map. Linked from README/progress.

### 2026-12-08 — Design direction

- Added a visualization-first, premium UI/UX direction to the plan: charts as product,
  scannable hierarchy, intentional typography, restrained palette, functional motion.
- Expanded Phase 5 with visualization deliverables and tests; Phase 9 with a design polish
  audit; added a "Design system & visualization" rules section and locked decision 16.
- Not building UI yet; this guides Phases 5 and 9.

---

## Known constraints

- No emulator on this box (2 vCPU, ~4 GB free RAM). Use `android preview` / Roborazzi.
- The root `chiu-release.apk` and `chiu-release.aab` are tracked release artifacts (explicit
  `.gitignore` exceptions); `chiu-debug.apk` is local-only/ignored, and `app/build/` output
  and previews are not tracked.
- `/tmp` caches are disposable. Reinstall steps are above.
- Public repo: never commit real financial data, screenshots with real amounts, or secrets.
