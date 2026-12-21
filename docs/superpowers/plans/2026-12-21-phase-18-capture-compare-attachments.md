# Phase 18 — Capture, Compare, and Attach Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [x]`) syntax for tracking.

**Goal:** Ship merchant inline completion, a compact BODMAS amount calculator, Save & add another, comparison reports with drill-down, and local transaction attachments.

**Architecture:** Five vertical slices over the existing Compose/Room/Hilt app. Pure evaluators/calculators live in `core/money` and `domain/*`; Room changes are limited to one v13→v14 migration for attachments; UI stays inside existing paper/quiet-ledger patterns and shared components.

**Tech Stack:** Kotlin, Jetpack Compose/Material 3, Navigation 3, Room + SQLCipher, Hilt, DataStore, JUnit/Robolectric/Compose UI tests.

**Spec:** [`docs/superpowers/specs/2026-12-21-phase-18-capture-compare-attachments-design.md`](../specs/2026-12-21-phase-18-capture-compare-attachments-design.md)

## Global Constraints

- Local-only: no `INTERNET`, `ACCESS_NETWORK_STATE`, storage, or camera permission; no new dependency; no cloud/telemetry.
- Global-neutral copy per ADR-0012; no `!`, no banned coaching words (`CopyGuardrailTest`).
- Icons only through `ChiuIcons`; modals only through `Chiu*` wrappers; no raw `fontSize` in UI; motion uses `ChiuMotion`; 48dp touch targets; 320dp and 200% usable; privacy mode masks amounts and derived percentages.
- Room migration explicit, schema v14 exported, all prior versions migrate in `ChiuDatabaseFullMigrationTest`.
- No release/version bump unless separately requested.

## Review Focus

- Saving a transaction while the merchant ghost is visible must save typed text only, not the completion.
- Calculator input such as `2 + 3 × 4`, `(2+3)×4`, `1÷0`, and `Save` while the keypad is open must not save a stale or invalid amount.
- Save & add another must not show a discard prompt after reset, must hide for edits/transfers/widget, and must refocus amount.
- Comparison drill-down in a multi-currency ledger must constrain currency, spend class, and merchant/tag/category and match the row total; zero-current rows are not clickable; Net shows no percentage.
- Attachment add/remove must stage through Save/Discard; delete/Undo and Delete all data must not orphan or lose files; staged/uncommitted files must never appear in another transaction.

---

## Task 1: Merchant inline completion

**Files:**
- Create: `app/src/main/kotlin/com/chiu/finance/domain/merchant/MerchantDirectory.kt` (candidate + completion models/resolver)
- Create: `app/src/test/kotlin/com/chiu/finance/domain/merchant/MerchantCompletionTest.kt`
- Create: `app/src/main/kotlin/com/chiu/finance/ui/transactions/MerchantCompletionField.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/domain/account/TransactionRepository.kt`, `app/src/main/kotlin/com/chiu/finance/data/transaction/TransactionDao.kt`, `app/src/main/kotlin/com/chiu/finance/data/transaction/RoomTransactionRepository.kt`, `app/src/main/kotlin/com/chiu/finance/ui/transactions/AddTransactionViewModel.kt`, `app/src/main/kotlin/com/chiu/finance/ui/transactions/AddTransactionHost.kt`, `app/src/main/kotlin/com/chiu/finance/ui/transactions/AddTransactionSheet.kt`
- Modify tests/fakes: `app/src/test/kotlin/com/chiu/finance/testing/FakeTransactionRepository.kt`, `app/src/test/kotlin/com/chiu/finance/data/transaction/TransactionDaoTest.kt`, `app/src/test/kotlin/com/chiu/finance/ui/transactions/AddTransactionSheetTest.kt`, `AddTransactionViewModelTest.kt`
- Strings: `app/src/main/res/values/strings.xml`

**Interfaces:**
- Produces: `data class MerchantCandidate(val name: String, val useCount: Int, val lastUsedEpochDay: Long)`, `data class MerchantCompletion(val completedName: String, val suffix: String)`, `object MerchantCompletionResolver { const val MIN_PREFIX_LENGTH = 4; fun resolve(input: String, candidates: List<MerchantCandidate>): MerchantCompletion? }`.
- Produces: `TransactionRepository.observeMerchantDirectory(): Flow<List<MerchantCandidate>>`.
- Produces: `MerchantCompletionField(value: String, onValueChange: (String) -> Unit, candidates: List<MerchantCandidate>, modifier: Modifier = Modifier)`.

- [x] **Step 1:** Write failing resolver tests: `<4` chars none; `rick`→`shaw`; `ricks`→`haw`; exact `rick` ignored while `Rickshaw` still completes; case-insensitive prefix/stored suffix; ranking (uses, last used, alpha, exact); whitespace/typo none.
- [x] **Step 2:** Write failing DAO/repository tests: trims blanks, folds case (most recent spelling), counts uses, tracks last used. Run targeted tests; confirm failure.
- [x] **Step 3:** Implement domain resolver + repository query/flow. Keep `observeRecentMerchants()` or update callers; all repository implementations/fakes compile.
- [x] **Step 4:** Wire AddTransactionViewModel directory state; update Host/Sheet params. Build `MerchantCompletionField` with muted suffix via visual transformation, tap-anywhere-while-active overlay/pointer accept, custom accessibility action, typed-only semantics; exclude active candidate from chips; save typed state only.
- [x] **Step 5:** UI tests: ghost does not alter save payload before tap; tap accepts; typing continues; chips exclude active; rotation keeps state; custom action exists. Run targeted tests green.

## Task 2: Amount expression evaluator + compact calculator

**Files:**
- Create: `app/src/main/kotlin/com/chiu/finance/core/money/AmountExpression.kt`
- Create: `app/src/test/kotlin/com/chiu/finance/core/money/AmountExpressionTest.kt`
- Create: `app/src/main/kotlin/com/chiu/finance/ui/components/CalculatorKeypad.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/transactions/AddTransactionSheet.kt`, `app/src/main/kotlin/com/chiu/finance/ui/icons/ChiuIcons.kt`, `app/src/main/res/values/strings.xml`
- Tests: `AddTransactionSheetTest.kt`

**Interfaces:**
- Produces: `enum class AmountExpressionError { Empty, InvalidSyntax, UnbalancedParentheses, DivideByZero, NonPositive, TooLarge }`, `sealed interface AmountExpressionResult { data class Success(val minorUnits: Long); data class Failure(val error: AmountExpressionError) }`, `object AmountExpression { fun evaluate(input: String, currency: Currency): AmountExpressionResult }`.
- Produces: `@Composable fun CalculatorKeypad(expression: String, error: AmountExpressionError?, onKey: (CalculatorKey) -> Unit, modifier: Modifier = Modifier)` with key enum covering digits, decimal, operators, parentheses, clear, backspace, equals.

- [x] **Step 1:** Failing evaluator tests: BODMAS precedence, parentheses, left-associative `−`/`÷`, decimals/half-up rounding, zero-decimal currency, divide by zero, non-positive, malformed/unbalanced, overflow, implicit multiplication rejected, unary sign rules.
- [x] **Step 2:** Implement parser/evaluator with `BigDecimal` high precision; run unit tests green.
- [x] **Step 3:** Add calculator icon/backspace icons to `ChiuIcons` and global-neutral strings; implement themed 4-column keypad (48dp keys, accessible descriptions, no raw font sizes).
- [x] **Step 4:** Wire into AddTransactionSheet amount field: toggle opens panel with saveable draft seeded from current amount; system keyboard hidden; read-only expression display; close discards draft; `=` applies valid result and closes; invalid shows live-region error and leaves form amount; Save applies valid expression then saves, or blocks invalid. Save & add another uses same rule and reset closes panel.
- [x] **Step 5:** Compose tests for open/close, key entry, `=`, invalid save block, valid save, rotation retention; run targeted tests.

## Task 3: Save & add another

**Files:**
- Modify: `AddTransactionUiState.kt` (`entryGeneration`), `AddTransactionViewModel.kt`, `AddTransactionHost.kt`, `AddTransactionSheet.kt`, `strings.xml`
- Tests: `AddTransactionViewModelTest.kt`, `AddTransactionHostTest.kt`, `AddTransactionSheetTest.kt`

**Interfaces:**
- Produces: `AddTransactionViewModel.saveAndAnother()`; form `entryGeneration: Int = 0` persisted in SavedStateHandle.
- Sheet params: `onSaveAndAnother: () -> Unit = {}`, `allowSaveAndAnother: Boolean = true`; host passes false for `quickAddOnly`.

- [x] **Step 1:** Failing VM tests: reset preserves type/account/date/category/spend class; clears amount/merchant/note/tags/favourite/destination/error; increments generation; emits saved; failure leaves form; process-death restore; edit/transfer guard.
- [x] **Step 2:** Implement VM reset path + SavedStateHandle key; preserve `save()` behavior.
- [x] **Step 3:** Sheet/host: secondary full-width action visible only for new non-transfer non-widget; dirty baseline keyed by `transactionId, entryGeneration`; details/reset/refocus amount; calculator close on generation change; tests for visibility, keep-open, refocus, no discard prompt, widget hidden.

## Task 4: Comparison reports and drill-down

**Files:**
- Create: `app/src/main/kotlin/com/chiu/finance/domain/report/ComparisonCalculator.kt`
- Create: `app/src/test/kotlin/com/chiu/finance/domain/report/ComparisonCalculatorTest.kt`
- Create: `app/src/main/kotlin/com/chiu/finance/ui/compare/ComparisonViewModel.kt`, `CompareScreen.kt`
- Create: `app/src/test/kotlin/com/chiu/finance/ui/compare/ComparisonViewModelTest.kt`, `CompareScreenTest.kt`, `ComparisonNavigationTest.kt`
- Modify: `NavigationKeys.kt`, `Navigation.kt`, `MainActivity.kt`, `DashboardScreen.kt`, `DashboardHierarchyTest.kt`, `TransactionFilters.kt`, `TransactionsViewModel.kt`, `TransactionsScreen.kt`, `TransactionsViewModelTest.kt`, `TransactionsScreenTest.kt`, `strings.xml`

**Interfaces:**
- Produces: `enum class ComparisonMode { MONTH_OVER_MONTH, SAME_MONTH_LAST_YEAR, YEAR_OVER_YEAR, YEAR_TO_DATE }`.
- Produces: `ComparisonRanges(current: ReportPeriod, comparison: ReportPeriod, currentLabel: String, comparisonLabel: String)` via `ComparisonCalculator.ranges(mode, anchorMonth, today)`.
- Produces: `ComparisonReport`, `ComparisonMetric`, `ComparisonRow`, `ComparisonTarget` (`Category`, `Merchant`, `Tag`) and `ComparisonCalculator.build(...)`; percentages shown only when baseline > 0, Net never percentage.
- Produces: `ComparisonViewModel(accountRepository, transactionRepository, categoryRepository, tagRepository, clock, computationDispatcher)` with `uiState`, `selectMode`, `previous`, `next`, `selectCurrency`, `retry`.
- `TransactionFilters` adds `merchant: String?`, `spendClass: SpendClass?`, `currencyCode: String?`; matches account currency, trimmed exact merchant, spend class; activeCount/clear/SavedStateHandle/label include them.

- [x] **Step 1:** Failing domain tests for all four ranges (month prev, same month last year, year, YTD leap clamp/current partial), summary math, P2P/transfer exclusion, category/merchant/tag aggregation/unions/sorting/tags overlap, deltas, percent rules, multi-currency isolation.
- [x] **Step 2:** Implement calculator/range builder; run domain tests.
- [x] **Step 3:** Extend `TransactionFilters` + TransactionsViewModel/Screen criteria label/persistence; tests for merchant/spendClass/currency filters and clear/restore.
- [x] **Step 4:** Implement `ComparisonViewModel` with isolated state and `CompareScreen` (top bar, mode/period controls, currency chips, summary + 3 table sections, quiet empty/error/loading, stacked 200%/320dp rows, privacy masking, clickable only current > 0). Add Home entry and NavKey/route/drill-down wiring (type EXPENSE, spendClass SPEND, currencyCode, date range + dimension; clear query first; switch to Transactions tab).
- [x] **Step 5:** VM/UI/navigation tests: independent period from Dashboard, multi-currency drill-down filters, zero-current non-clickable, privacy masks, Home→Compare→back.

## Task 5: Transaction attachments

**Files:**
- Create: `domain/attachment/TransactionAttachment.kt` (models/error/result/repository interface/limits)
- Create: `data/attachment/TransactionAttachmentEntity.kt`, `TransactionAttachmentDao.kt`, `RoomAttachmentRepository.kt` mapping helpers
- Create: `ui/transactions/TransactionAttachmentsSection.kt`
- Create: `app/src/main/res/xml/attachment_paths.xml`
- Modify: `data/ChiuDatabase.kt` (v14 + entity + migration 13→14), `di/DatabaseModule.kt`, `di/RepositoryModule.kt`, `data/transaction/TransactionDao.kt` (all IDs), `data/preferences/LocalDataResetter.kt`, `ui/transactions/AddTransactionUiState.kt`, `AddTransactionViewModel.kt`, `AddTransactionHost.kt`, `AddTransactionSheet.kt`, `ChiuApplication.kt`, `AndroidManifest.xml`, `strings.xml`
- Tests/fakes: `FakeAttachmentRepository.kt`, update all AddTransactionViewModel constructions where constructor changes; `ChiuDatabaseMigrationTest.kt`, `ChiuDatabaseFullMigrationTest.kt`, `LocalDataResetterTest.kt`, `ManifestSecurityTest.kt`, new attachment repository/DAO/VM/UI tests.

**Interfaces:**
- Produces: `TransactionAttachment`, `StagedAttachment`, `AttachmentError`, `AttachmentStageResult`, `AttachmentRepository` (`observeForTransaction`, `stage(transactionId, uri)`, `commit(transactionId, staged, removedIds)`, `discardStaged`, `deleteForTransaction`, `cleanupOnStart`).
- Produces: `AttachmentLimits.MAX_PER_TRANSACTION = 5`, `MAX_BYTES = 10 * 1024 * 1024`, allowed MIME set.
- ViewModel exposes `attachments: StateFlow<List<TransactionAttachment>>`, `attachmentState: StateFlow<AttachmentEditState>` (`staged`, `removedIds`, `isBusy`, `error`), and methods stage/remove/discard/commit; Save disabled while busy; close/discard cleans staged files.

- [x] **Step 1:** Failing migration tests v13→14 and full chain target 14; DAO round-trip/order.
- [x] **Step 2:** Failing repository tests with Robolectric temp files: stage JPEG/PNG/WebP/PDF success, unsupported/empty/>10MB/read failure cleanup, 6th limit, commit moves+inserts+deletes removed, discard cleans staged, deleteForTransaction removes row/files, cleanupOnStart removes orphans+staging, DB failure cleanup (where feasible).
- [x] **Step 3:** Implement domain + Room v14 + repository/file store + migration registration + schema JSON; update resetter/cleartext and application cleanup.
- [x] **Step 4:** Implement staged ViewModel state + edit-sheet section: picker (OpenDocument image/pdf), busy/error, add/remove confirm, view via non-exported FileProvider, staging through Save/Discard, delete transaction keeps attachments through Undo and clear purges, reset cleans files. Wire picker callbacks and dirty guard.
- [x] **Step 5:** Tests: VM stage/commit/discard/busy/cancel; UI section only edit mode, confirm remove, errors, helper copy, accessibility; ManifestSecurity test (provider non-exported, no new permission); resetter clears files via fake/real.

## Task 6: Verification, guards, and docs

**Files:**
- Modify: `progress.md`, `CHANGELOG.md` (Implementation notes), plan ledger
- Tests: full suite + `DesignGuardTest`, `CopyGuardrailTest`, `ManifestSecurityTest`, migration tests.

- [x] **Step 1:** Run `source scripts/dev-env.sh && ./gradlew testDebugUnitTest` — all tests pass.
- [x] **Step 2:** Run `./gradlew lintDebug` — 0 errors, no new warnings beyond 26 baseline.
- [x] **Step 3:** Inspect `git diff`, confirm no new permissions/deps/forbidden copy/icons; update `progress.md` and `CHANGELOG.md` with dated implementation status and evidence.
- [x] **Step 4:** Commit coherent slices; final whole-branch review by fresh reviewer.
