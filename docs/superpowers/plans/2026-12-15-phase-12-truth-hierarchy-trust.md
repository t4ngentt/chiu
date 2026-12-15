# Phase 12 — Truth, Hierarchy & Trust Implementation Plan

> **Status:** Complete 2026-12-15. Verified with **520 tests, 0 failures**; `lintDebug`
> **0 errors / 28 warnings**. Updated previews are in
> `docs/design-review-2026-12-15/previews/`.

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development
> (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use
> checkbox (`- [ ]`) syntax for tracking.

**Goal:** Make each key screen answer its question in the first viewport, keep Budget and
Bill numbers honest and reconcilable, rebuild Flow, fix dark-mode hero contrast, and close
the trust/state bugs (undo, mark-paid, save dismiss, lock, errors, privacy, widget).

**Architecture:** Keep the existing single-activity Compose + Hilt + Room architecture.
Change presentation/state in the existing ViewModels and screens; add small reusable
components (`ChiuErrorState`, privacy helpers, shared sheet/footer pattern) rather than new
layers. Preserve existing money/domain types and migrations; no schema change in Phase 12.

**Tech Stack:** Kotlin, Jetpack Compose Material 3, Hilt, Room, Navigation 3, Glance,
Robolectric Compose tests, JUnit4, Gradle 9.1.

**Spec:** [`docs/Chiu.md`](../../Chiu.md) Phase 12 +
[`docs/DESIGN_RECOMMENDATIONS.md`](../../DESIGN_RECOMMENDATIONS.md) §4–§7/§9.

## Global Constraints

- TDD: write a failing test first, watch it fail for the expected reason, implement the
  minimum, rerun, then full suite.
- All user-facing strings live in `app/src/main/res/values/strings.xml`; no hardcoded UI copy.
- All money rendering goes through `AmountText`/the single formatter; amounts stay ink except
  semantic negative/over-budget with words + sign.
- Privacy: hiding money snaps in one frame; reveal may fade ≤120ms; every money screen has
  `PrivacyToggleButton`.
- No new dependency, permission, or Room schema change without an ADR. No network.
- Preserve existing public interfaces unless a deliberate change is required; keep old tests
  passing or updated only where the spec intentionally changes behavior.
- 48dp touch targets, content descriptions, selected/disabled/error semantics, light/dark,
  200% font scale.
- The app must remain buildable/runnable after every task; commit each task independently.
- Commands on this box: `source scripts/dev-env.sh; ./gradlew --no-daemon --max-workers=1
  -Dorg.gradle.jvmargs="-Xmx2048m -XX:MaxMetaspaceSize=768m" testDebugUnitTest --tests ...`.

## Review Focus

- Concurrent deletes/Undo: A deleted then B deleted before the snackbar resolves; A's Undo
  must restore A only, never B; failed restore must keep an error/retry path.
- `markPaid` occurrence due date vs today; paid occurrence Undo must remove the created
  transaction and reopen the exact occurrence; failure must be visible.
- Dismissing the add sheet during an in-flight save in both normal and widget paths; failure
  must not vanish with the sheet.
- Lock/unlock while a sheet/filter is open: preserve shell state without re-focusing the
  keyboard; biometric user-cancel is not an error.
- Flow Sankey labels/gutters/contrast/colors with 0, 1, 8+ categories and large text; data
  table rows must remain exposed to TalkBack.
- Privacy hide frame must not show readable digits; every money screen exposes the toggle.
- Widget quick-add cold start with no accounts loaded vs zero accounts; theme on first frame;
  Saved·Undo confirmation before finishing.

---

### Task 1: Home hierarchy, dark hero, and closing layout/state

**Files:**
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/dashboard/DashboardScreen.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/theme/Theme.kt` (dark hero token if needed)
- Modify: `app/src/main/res/values/strings.xml`
- Test: `app/src/test/kotlin/com/chiu/finance/ui/dashboard/DashboardCalendarEntryTest.kt`
- Test: new `app/src/test/kotlin/com/chiu/finance/ui/dashboard/DashboardHierarchyTest.kt`

**Interfaces:**
- `DashboardScreen(...)` signature unchanged; internal `DashboardContent` layout order changes.
- `DashboardUiState.Content` unchanged (already carries report, selected, flow, dues, netWorth).
- Add draft/period-aware subtitle string(s), e.g. `home_subtitle_period`.
- Keep `DashboardScreenKt.DashboardContentPreview` updated to new layout.

- [ ] **Step 1: Write failing dashboard hierarchy test.** Compose test using `DashboardScreen`
  + `DashboardViewModel` with one bank account, salary/food transactions, one open bill row
  in `BillsUiState.Content`, and a narrow/standard viewport. Assert:
  - hero contains `Spent` + period label and no `Net cash flow` hero label;
  - `Where it went` appears in semantics/scroll ordering before `Net worth` and before
    `Accounts` (or assert category nodes visible without scrolling when bounded viewport);
  - a single-account bank with no liabilities does not render `Net worth` card;
  - `Coming up` renders when bills exist; when all bills are paid/skipped/paused it renders
    `All caught up this month`; when no bills and `BillsUiState.Empty`, existing empty-first
    bill row remains;
  - period subtitle updates for Year/Custom range.
- [ ] **Step 2: Run test to verify it fails** for the old hero/order/conditional copy.
- [ ] **Step 3: Implement Home hierarchy.**
  - `KpiCard` hero label `Spent · {period.label}`, amount `selected.spendingMinorUnits`,
    sparkline `selected.trend`; keep `SpendingDelta`; replace net-flow hero with compact
    `In / Out` row (retain P2P excluded as a subtle context line only if nonzero or in Flow).
  - Order: header, period, currency chips, hero, compact quick-actions, **Where it went**,
    conditional net worth, **Coming up**, accounts, trend, merchants, View flow.
  - `QuickActions`: slim inline tonal row at normal text; keep 2×2 branch at fontScale ≥1.5.
  - Conditional net worth: show only if any account currency share has liabilities > 0 or
    accounts.size > 1 (per selected currency; use `state.report.accounts` / snapshot).
  - Merge dues + open bills into one `Coming up` section (date-sorted, top 3 rows, tappable
    to Bills/Accounts as appropriate); keep `noBills` empty prompt; if bills exist but no
    open rows show `All caught up this month`; keep empty first-bill row when no bills.
  - Add `home_subtitle_period` = `A clear view of %1$s.` and use `period.label`.
  - Dark hero: ensure `heroSurface` dark is distinctly above card/background (use
    `ForestDark #102A24` tokens; assert contrast/tokens in theme test if practical).
- [ ] **Step 4: Run targeted dashboard tests**; update existing preview expectations/search
  if any.
- [ ] **Step 5: Commit** `feat: make Home answer-first and merge coming up`.

### Task 2: Budgets honesty, duplicate cleanup, and planning-sheet keyboard safety

**Files:**
- Modify: `app/src/main/kotlin/com/chiu/finance/domain/budget/BudgetCalculator.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/budgets/BudgetsScreen.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/budgets/BudgetsViewModel.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/bills/BillsScreen.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/accounts/AccountsScreen.kt`
- Modify: `app/src/main/res/values/strings.xml`
- Test: `app/src/test/kotlin/com/chiu/finance/domain/budget/BudgetCalculatorTest.kt`
- Test: `app/src/test/kotlin/com/chiu/finance/ui/budgets/BudgetsViewModelTest.kt`
- Test: `app/src/test/kotlin/com/chiu/finance/ui/budgets/BudgetsScreenTest.kt`
- Test: `app/src/test/kotlin/com/chiu/finance/ui/bills/BillsScreenTest.kt`

**Interfaces:**
- Keep `MonthlyBudget` fields compatible; add derived visibility helper or use
  `capMinorUnits == 0L` for setup state. Ensure safe-to-spend arithmetic subtracts bills
  once; either make `committedRecurringMinorUnits` include/exclude tooltip or add an
  explicit breakdown UI. Existing `BudgetPlan.committedRecurringMinorUnits` semantics stay;
  UI copy should distinguish `Manual committed` and `Bills this month` when both exist (or
  stop asking for bills twice in PlanForm when active bills exist — choose one and test).
- Add `BudgetFormError`? Existing enum covers validation; use inline `isError` on fields.
- Sticky footer pattern: modal sheet content scrolls in weighted `Column`/`LazyColumn`,
  footer outside scroll with `imePadding()` + `navigationBarsPadding()`, Save enabled/disabled
  with inline progress text (`Saving…`).
- Add `BillsScreen` `PrivacyToggleButton`? Bills already has one; verify Budgets/Flow/
  Calendar/Ledger in Task 6.

- [ ] **Step 1: Write failing arithmetic/state tests.** In `BudgetCalculatorTest`:
  - cap 0 + spending shows `safeToSpend` setup state (UI layer test) not red negative
    (test state/visibility via `BudgetsScreenTest`: no `Safe to spend` negative hero; shows
    `Set a monthly cap…`).
  - safe-to-spend equals `cap - spending - committed - dues - bills` and exposes all
    components; add/adjust test for no double count when manual committed is 0 and bills
    exist, and when both values are shown as separate lines.
  - `BudgetsViewModelTest`: plan form/upcoming bills behavior; goal target date/empty state
    copy.
- [ ] **Step 2: Run tests to verify fail.**
- [ ] **Step 3: Implement Budgets UI/VM/domain.**
  - `OverallBudgetCard`: if `capMinorUnits == 0L`, show setup card with
    `set a monthly cap...` copy + Edit plan, no negative amount/red; else show hero amount,
    progress, breakdown lines: Spent / cap, Committed (manual), Loan EMIs, Upcoming bills,
    and `Safe to spend`; no duplicate MonthlyPlanCard; remove AlertsCard (status already in
    category rows); one Edit plan aligned to content edge.
  - `BudgetsContent`: remove alert card + monthly plan card; keep category rows with status;
    ensure goal empty/target-date-passed action.
  - `BudgetsScreen` Loading/Empty/Error use shared `ChiuErrorState`/proper empty state
    (Task 6 shared component; for now add string/empty copy + action if Task 6 not yet built).
  - Rewrite `committed_recurring_hint` / EMI hint copy: `EMIs are already set aside.`;
    clarify manual committed vs bills; remove dead `budgets_placeholder` string.
  - Add sticky footer + `imePadding()` to `BillEditorSheet`, BudgetSheetHost forms, and
    `AccountFormSheet`; show inline progress (`Saving…`) while `isSaving`; mark invalid
    fields `isError`.
- [ ] **Step 4: Run targeted Budgets/Bills/Accounts tests.**
- [ ] **Step 5: Commit** `feat: make budgets honest and planning sheets keyboard-safe`.

### Task 3: Flow Sankey rebuild + controls/accessibility

**Files:**
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/flow/FlowScreen.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/dashboard/DashboardViewModel.kt` (if
  exposing period navigation is needed; `DashboardScreen` has prev/next)
- Modify: `app/src/main/kotlin/com/chiu/finance/domain/report/FlowCalculator.kt` (Other
  already exists; ensure 6+ aggregate/stable color inputs)
- Modify: `app/src/main/kotlin/com/chiu/finance/Navigation.kt` (Flow callbacks: onCategory?
  period controls? privacy button already can use `PrivacyToggleButton`)
- Modify: strings
- Test: `FlowCalculatorTest.kt`, `FlowScreenTest.kt`

**Interfaces:**
- `FlowScreen(viewModel, onBack, modifier)` may gain optional `onOpenTransactions`/filter
  callback or use existing transactions view model in Navigation; preserve default so
  previews/tests stay source-compatible.
- `FlowReport` remains; add stable color key helper in Flow UI (category id → semantic palette
  index not list rank; saved/other fixed).
- Flow data table disclosure state `rememberSaveable`.

- [ ] **Step 1: Write failing Flow tests.**
  - `FlowCalculatorTest`: >6 expense categories aggregate to `Other`; zero categories/empty
    report; same category id maintains same color across reorder (UI unit helper test).
  - `FlowScreenTest`: Data table initially hidden/behind disclosure (or expand action);
    clicking disclosure reveals rows; tapping row invokes callback; error state shows Retry
    not "No flow"; 200% preview renders without crash/overlap using semantics.
- [ ] **Step 2: Run tests to verify fail.**
- [ ] **Step 3: Implement Flow UI.**
  - Replace canvas label placement: define fixed label gutters outside bands (left/right),
    calculate two-line label block height, sort/space labels with `maxOf` using full block
    height, keep text `onSurface`/ink with ≥4.5:1, amount labels on-surface/muted only on
    background not bands; use `FontFamily`/Plex, respect `fontScale` and fallback/overflow.
  - Stable colors: map income/expense/saved/other via deterministic category-id hash or
    ordered semantic mapping; never two categories share a palette color (update palette
    allocation); dark bands readable.
  - Data table: `var showTable by rememberSaveable { mutableStateOf(false) }`, icon/button
    with `expanded` semantics; tap rows opens filtered transactions (callback).
  - Add prev/next/period controls via ViewModel methods; privacy eye in top bar
    (`PrivacyToggleButton`).
  - Distinct error state with retry via shared `ChiuErrorState` (Task 6 component; implement
    component early in Task 6 or add it in Task 6 before this? Coordinate).
  - Add 200% preview `@Preview(fontScale = 2f)`.
- [ ] **Step 4: Run Flow tests.**
- [ ] **Step 5: Commit** `feat: rebuild flow sankey and add drill-down controls`.

### Task 4: Trust/state correctness — undo, mark-paid, save dismiss, lock/biometric

**Files:**
- Modify: `AddTransactionViewModel.kt`, `AddTransactionHost.kt`, `Navigation.kt`
- Modify: `BillsViewModel.kt`, `BillsScreen.kt`
- Modify: `MainActivity.kt`, `BiometricGate.kt`, `LockScreen.kt`
- Tests: `AddTransactionViewModelTest.kt`, `AddTransactionHostTest.kt`,
  `BillsViewModelTest.kt`, `BillsScreenTest.kt`, `LockScreenTest.kt`, new
  `BiometricGateTest.kt`/`LockFlowTest.kt` as feasible.

**Interfaces:**
- Replace `lastDeleted`/`undoDelete()`/`clearLastDeleted()` conflation with an explicit
  deleted event carrying transaction + stable handle (e.g. `DeletedTransaction` or
  `pendingDeleted: Transaction?` plus `undoDelete(transactionId: String)` — keep existing
  methods delegating for compatibility if needed). Undo suspend/success/failure event.
- `BillsViewModel`: add `paidEvents`/`billActionMessage`/`undoMarkPaid(occurrence, txId)` or
  repository-level `unmarkPaid`; check existing repo interface (may add `unmarkPaid` method
  and Room implementation + test).
- `BiometricGate`: add cancellation callback/status (`onCancel`) or result enum; map
  `ERROR_USER_CANCELED`, `ERROR_NEGATIVE_BUTTON` to non-error idle.
- `MainActivity`: preserve `MainNavigation` composition/state across lock (keep shell in a
  saveable holder or overlay lock above shell with sensitive content hidden only visually?
  see review recommendation; choose explicit approach; ensure backstack/filter state survives);
  optional unlock fade-in; cold-start theme neutral loading until preference.
- `AddTransactionHost`: block dismiss when `state.isSaving` for both paths; keep sheet open
  until save resolves; widget progress; never call `close()` before resolve.
- Widget: wait for accounts first / backfill; zero-account state; stored theme on first
  frame; Saved·Undo state (`saved` event holds sheet briefly before finish). Add
  `WidgetQuickAddState` and tests in `AddTransactionHostTest`/new widget tests.

- [ ] **Step 1: Write failing tests for each bug**:
  `undo_restores_the_transaction_named_by_the_snackbar_when_deletes_overlap`,
  `failed_undo_keeps_transaction_available_and_reports_error`,
  `mark_bill_paid_dates_transaction_on_occurrence_due_date_and_undo_reopens_it`,
  `dismissing_add_sheet_during_save_is_blocked_and_failure_remains_visible`,
  `biometric_user_cancel_returns_to_idle_without_error`, lock retention test,
  widget tests.
- [ ] **Step 2: Run tests to verify fail.**
- [ ] **Step 3: Implement fixes** (smallest coherent changes; keep semantics/labels).
- [ ] **Step 4: Run targeted tests.**
- [ ] **Step 5: Commit** `fix: make delete, bills, save and lock states trustworthy`.

### Task 5: Shared error/empty/progress states, privacy snap + eyes, widget/cold-start

**Files:**
- Add: `app/src/main/kotlin/com/chiu/finance/ui/components/ChiuErrorState.kt`
- Modify: all screens with `error_load_failed` handling (Dashboard, Transactions, Settings,
  Calendar, Accounts, Budgets, Bills, NetWorth, Flow, Category, Tag)
- Modify: `SettingsViewModel.kt`, `SettingsScreen.kt`
- Modify: `AmountText.kt`, `BudgetsScreen.kt`, `CalendarScreen.kt`, `FlowScreen.kt`,
  `LedgerScreen.kt` (privacy eyes; Flow done Task 3 but verify)
- Modify: `MainActivity.kt` (cold-start theme), `AddTransactionSheet.kt`/budget/bills/account
  forms for `isError`/live regions/progress.
- Tests: new `ChiuErrorStateTest`, `AmountTextPrivacyTest`/new snap test,
  `SettingsViewModelTest`, `SettingsScreenTest`, screen tests for error/empty/retry.

- [ ] **Step 1: Write failing tests**: error screen shows retry and calls it; Flow error not
  empty; Budgets empty copy/action; privacy hide has no animated blur frame; every money
  screen exposes privacy toggle; export reset/progress; delete-all dialog cannot reopen
  while deleting; cold-start theme test if feasible.
- [ ] **Step 2: Run tests to verify fail.**
- [ ] **Step 3: Implement** shared `ChiuErrorState`, copy, progress/disabled/validation
  semantics, snap privacy (`if (content.blurred) radius target immediately`; test helper
  `amountBlurAnimationMillis(hidden)` / skip animation on hide), eyes, export/delete state
  fixes, cold-start neutral loading.
- [ ] **Step 4: Run targeted tests.**
- [ ] **Step 5: Commit** `feat: add shared error states and privacy/feedback correctness`.

### Task 6: Phase 12 verification and docs

**Files:**
- Test files touched above; previews
- Modify: `docs/Chiu.md` Phase 12 checkboxes statuses only when complete; `progress.md`
  session log/evidence; `HANDOFF.md` if needed; `CHANGELOG.md` per feature commit.

- [ ] Run `testDebugUnitTest` full suite and `lintDebug`; fix failures/warnings.
- [ ] Render updated previews (Home light/dark/200%, Budgets, Flow, Bills, etc.) and compare
  against `docs/design-review-2026-12-14/previews/`.
- [ ] Update Phase 12 checkboxes in `docs/Chiu.md` (only verified items) and `progress.md`
  with test counts/evidence; note any deliberately deferred item as an explicit exit gap.
- [ ] Commit `docs: record phase 12 verification` and report exact commands/results.
