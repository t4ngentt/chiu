# Changelog

All notable changes to this project are documented here.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.3.0] - 2026-12-21

### Added
- Merchant inline completion with a muted suffix after four typed characters; tapping the
  field accepts the stored merchant name, typing continues to refine, and saving without
  tapping keeps only typed text.
- Compact BODMAS calculator for the Add Transaction amount field (parentheses, `+ − × ÷`,
  decimal precision, currency rounding, accessible keypad, error states); normal keyboard
  entry remains the default and `=` applies the result.
- Save & add another for new non-transfer entries: keeps the sheet open, preserves context,
  clears entry fields, resets the dirty baseline and refocuses amount; hidden for edits,
  transfers, and the quick-add widget.
- Compare screen reachable from Home: month-over-month, same month last year, year-over-year,
  and year-to-date comparisons with income/spending/net summary, category/merchant/tag
  tables, privacy masking, and drill-down into currency-scoped filtered Transactions.
- Local transaction attachments: images and PDFs stored in app-private storage (max 5 files,
  10 MB each), staged through Save/Discard, opened via a non-exported FileProvider, cleaned
  up on delete/Undo expiry and Delete all data. No OCR, cloud, network, or new permissions.

### Changed
- Transaction filters support merchant, spending/P2P class, and currency scopes for
  comparison drill-down, with saved-state restoration and criteria labels.
- Room schema v14 adds `transaction_attachments`; migration v13→v14 and full migration chain
  updated.

### Verification
- **716 tests, 0 failures**; `lintDebug` **0 errors / 27 warnings** (no new source warnings;
  dependency-update warning count delta).
- Signed with the existing Chiu certificate; `apksigner verify` and `jarsigner -verify`
  pass; `libsqlcipher.so` present for arm64-v8a, armeabi-v7a, x86 and x86_64.
- Version `1.3.0`, `versionCode` 8; Room schema 14.
- `chiu-release.apk`: **25,295,341 bytes**, SHA-256 `de0897ea8fa5011304118db1d2c63564f18bf72c3ec5e9b87217e7094888eaf6`.
- `chiu-release.aab`: **20,845,153 bytes**, SHA-256 `4f0404efca42f3d5fbeab313b59bf2cd3763a1cb5789392218b2f4ba99b3055f`.
- GitHub release: https://github.com/t4ngentt/chiu/releases/tag/v1.3.0.

## [1.2.1] - 2026-12-18

### Fixed
- Floating dock shadow no longer clips into a rectangular backplate: `animateContentSize`
  moved from the outer `Surface` to its inner content so the rounded elevation shadow renders
  correctly while preserving the size animation.
- Verification: **611 tests, 0 failures**; `lintDebug` **0 errors / 26 warnings**; signed APK
  **25,187,773 bytes** / AAB **20,751,398 bytes**; version `1.2.1`, `versionCode` 7.

## [1.2.0] - 2026-12-18

### Copy, journeys & depth — Phase 15
- Copy cleanup: report/flow/budget summaries now come from UI string resources (no English
  summary construction in domain); removed dead strings and spec/backend phrasing. Kept copy
  global-neutral: no UPI/localized vocabulary or localized preset names yet (user decision;
  tracked in ADR-0012).
- Transactions: removed permanent tag chips; search placeholder shortened; filtered context
  header shows criteria, filtered total, count and Clear while criteria are active; selected
  rows get a quiet sage wash and `selected` semantics; transfer rows open a read-only sheet and
  delete both legs atomically with Undo; bulk categorize confirms, reports success/failure,
  and supports Undo; delete snackbar names the transaction.
- Add sheet: defaults to the most recently used active account; Category sits directly under
  Amount/Type; date/account context stays visible; classification moved into More details;
  `openForDate` supports Calendar day entry.
- Bills: neutral starter presets (Rent, Savings, Credit card bill, Broadband, Mobile recharge,
  TV, Electricity), day/month pickers replacing free text with inline invalid-day validation;
  sticky Save/IME and mark-paid keep working.
- Calendar: day sheet adds “Add expense on {date}” opening Add on that date; future open bill
  occurrences render hollow day markers and Due rows; empty days retain an action.
- Settings: Manage group first; grouping Preview sits directly under the grouping control;
  Lock-after collapses unless biometric lock is on; Data/Export sits next to Security; new
  “On this device” card states no cloud/bank/SMS connection, shows last export time, and keeps
  the explicit “Saved to <file>” state.
- Net Worth: string-resource account type labels, tappable account rows into Ledger, and a real
  trend takeaway (“Up … since …”); Flow controls/table drill-down preserved.
- ADR-0012 scopes and defers the Needs-review queue, payment receipt metadata, saved scopes/
  Track from, and ledger peek/chart grammar; records client-copy guardrails and the Live
  Updates policy. Added guardrail regression tests.
- Verification at Phase 15: **574 tests, 0 failures**; `lintDebug` **0 errors / 26 warnings**.

### Production feel & craft — Phase 17
- Money renderer truth: `AmountText` no longer blur-shimmers on first composition/scroll;
  72% fit floor + two-line fallback; Flow full-label rows at large text; totals wrap.
- Trust: lock suppresses Compose dialogs/sheets/menus above the lock overlay; unlock state
  survives rotation/config changes; privacy masks chart, bar, heat and Sankey geometry;
  widget Saved/Undo waits for explicit action with live-region announcement.
- One retained-sheet contract across Add/Account/Bill/Budget/Category/Tag editors: hide
  before clear, saving/closing guards, inline Save spinners, full-height sheets, dirty
  discard dialogs on scrim/swipe/back and rotation-safe baselines; picker Confirm disabled
  without a selection.
- Dead ends closed: Coming up → All bills, Calendar due rows → Bills, Accounts → Net Worth,
  archived-account editing, bill failure feedback/skip Undo, Settings auth gate/export reset,
  “No change” delta and “Set plan” first run.
- Design system: documented type/money roles; one icon family through `ChiuIcons` with a
  bespoke Plan glyph; check-marked selected chips; shared trailing-control `ChiuChoiceRow`;
  48dp radio-semantic icon/colour pickers; scalable tag marks; neutral info discs.
- Composition: paper `ChiuTopAppBar`; de-carded Home quick actions/Coming up/Flow card/Bills
  rows; shared `TransferDetailSheet` across Transactions/Calendar/Ledger; Accounts summary
  and edit rail; dark tonal ladder, stronger calendar heat steps and neutral info discs.
- System surfaces: branded cold-start frame, trimmed/tinted `chiu_mark`, rounded themed
  widget loading card, Chiu notification icon; Google Play/Android surfaces unchanged.
- Follow-up polish: onboarding statement/due/EMI day pickers; dirty-discard guards on all
  editor sheets; adaptive 640dp centered content on wide/tablet windows; expandable complete
  per-point trend tables for Home/Net Worth; 48dp calendar cells at 320dp via narrow-grid
  horizontal scroll; saveable TagPicker draft; dock indicator/content-size/label fade on one
  `ChiuMotion.tab()` token. Rendered preview/device QA and light warm-paper depth review
  remain Phase 16.

### Verification
- **611 tests, 0 failures**; `lintDebug` **0 errors / 26 warnings** (no new warnings).
- Version `1.2.0`, `versionCode` 6; signed APK **25,187,769 bytes** and AAB **20,751,566 bytes**,
  `libsqlcipher.so` for all four ABIs; SHA-256 APK
  `c000c409b355e7b6816edc14f24ed013ce2fa2eb1c8690e0da0fa54d8ff3367d`, AAB
  `6419d7a00ab452d73d6d820f562795f9e509f62e139e74545b5cb98b4f14b131`; published on
  GitHub release `v1.2.0`.

## [1.1.1] - 2026-12-15

### Motion, navigation & state resilience — Phase 14
- Added `ChiuMotion` tokens (0/120/180/220/160/120ms, 240ms ceiling; Enter/Exit curves;
  8dp/24dp shifts) and routed onboarding/calendar/chart/Vico/lock/amount transitions through
  them. “More details” expands at 180ms; category/budget bars and Vico animate data changes
  only; reduced motion at scale 0/0.5 is tested.
- Explicit Navigation 3 push/pop/predictive-pop transitions (220/160ms, ≤24dp shift) and
  120ms root-tab crossfades. System back walks onboarding steps, returns non-Home root tabs to
  Home, and dirty add-entry back asks before discarding; predictive back is opted in on the
  manifest and IME mode moved to the activity.
- Onboarding transition guard + saving spinners; add/filter/calendar sheets hide before state
  changes; focus clears on saved chips/date/tag pickers and amount focus runs once per opening;
  lock clears focus without refocus after unlock.
- Saveable add-sheet pickers, settings dialogs, calendar day sheet, transaction selection/filter
  dialogs and filter draft; sticky IME-safe filter and tag/category editor footers.
- `SavedStateHandle` restores onboarding drafts, in-progress transaction entry, and transactions
  search/type/advanced filters after process death.
- Snackbar host respects navigation/IME insets and dock clearance, replaces stale save
  confirmations, and passes the delete id through Undo. Dock uses one measured moving active
  pill, merged tab/selected semantics, 48dp targets, and active-tab reselect (scroll-top/today).

### Verification
- `testDebugUnitTest`: **554 tests, 0 failures**.
- `lintDebug`: **0 errors / 29 warnings**.
- Version `1.1.1`, `versionCode` 5.
- Signed release APK **25,059,769 bytes** and AAB **20,653,594 bytes**; `apksigner verify`
  and `jarsigner -verify` pass; `libsqlcipher.so` present for all four ABIs; published on
  GitHub release `v1.1.1`.

## [1.1.0] - 2026-12-15

### Design — Phase 13 statement surface & identity
- Dock destination renamed **Plan** with a StackedBarChart glyph; FAB is the only filled
  accent; active tab is a quiet tonal pill with tab/selected semantics; large-text dock uses
  icon-only plus a persistent active dot instead of clipping labels.
- Section headings lose the repeated emerald tick; secondary settings groups, organizing rows,
  and budget rows move onto paper with hairlines.
- Added SemiBold `moneyRow`/`moneyInline` styles for ledger amounts; body floor raised to
  14sp; ledger running balance labelled “Bal.”; account edit pencil muted.
- Onboarding Welcome/Lock use the sparrow-C mark; theme/currency/account/grouping use one
  radio-style selection grammar with visible marks; CTAs anchor in a bottom footer; duplicate
  Account-step top Skip removed; credit-card cycle/due/minimum-due and loan EMI/tenure/EMI-day
  fields appear inline with validation and a skip-for-now retry hint on save failure.
- Calendar heatmap uses three stronger levels, outlined legend, tap hint, rounded ripple and
  48dp cells; removed unexplained zero-spend dot.
- Row/chart polish: minus/plus quick-action icons, better travel glyph, no duplicated category
  in support lines, explicit over-budget percentages, two-line range/Upcoming labels.
- Persistent dock rule documented as root-only with `DockMetrics.clearance`; typography,
  tabular-figure, and dock-contrast tests added; 200% previews for onboarding/settings/calendar.

### Design — Phase 12 truth, hierarchy & trust
- Home now leads with **Spent this period**, shows Where it went above the fold, uses a
  quieter inline quick-action row, hides Net worth until it is meaningful, and merges
  card/loan dues plus bills into one date-ordered **Coming up** section that stays visible
  even when everything is paid.
- Budgets no longer shows a red negative before a cap exists; it now shows a cap setup state
  and a reconcilable **Spent / Other commitments / Bills this month / Loan EMIs / Safe to
  spend** breakdown, with duplicate alerts and monthly-plan cards removed.
- Planning sheets (bills, budgets, goals, contributions, accounts) keep their Save action
  above the keyboard and show inline saving/disabled feedback.
- Flow Sankey labels live in reserved gutters, category colours are stable, >6 categories
  fold into Other, the data table is a disclosure with tappable transaction drill-down, and
  Flow gains period controls, a privacy eye, a 200% preview, and a Retry error state.

### Fixed
- Overlapping deletes/Undo now restore the transaction named by the snackbar; failed undos
  keep the transaction and show an error instead of silently losing it.
- Marking a bill paid uses the occurrence due date, has one primary action, and supports
  Undo/un-pay that removes the created transaction and reopens the occurrence.
- The add sheet cannot be dismissed mid-save in normal or widget flows; failures stay visible.
- Locking preserves navigation/UI state with a blocking lock overlay; biometric user cancel
  returns to idle instead of showing an error.
- Widget quick-add waits for accounts, handles the no-account case, renders the stored theme,
  and shows a saved confirmation with Undo before closing.
- All load failures use a shared retry state; Budgets/Bills empty states offer an action;
  export/delete show progress and reset safely.
- Privacy hiding snaps in one frame; Budgets, Calendar, Flow, and Ledger now expose the eye,
  and invalid form fields/errors are marked and announced.
- Removed unused strings left by the old Home/Flow/Budget surfaces; lint warnings are down to
  28 with 0 errors.

### Verification
- `testDebugUnitTest`: **535 tests, 0 failures**.
- `lintDebug`: **0 errors / 28 warnings**.
- Version `1.1.0`, `versionCode` 4.
- Signed release APK **25,025,293 bytes** and AAB **20,621,283 bytes**; both pass signature
  verification and contain SQLCipher for all four packaged ABIs.
- Tag `v1.1.0` and GitHub release published with the signed APK/AAB.

## [1.0.2] - 2026-12-14

### Added
- Live Indian/Western grouping separators while typing in every money field (transaction,
  onboarding opening balance, accounts, bills, budgets, goal contributions, reconciliation,
  and transaction filters). The stored value stays ungrouped, so parsing is unchanged.
- Visible Select mode in Transactions, replacing long-press-only bulk selection.
- New-category creation directly from the transaction sheet.
- Active-filter chip with one-tap clearing.
- Home “No recurring bills yet / Add bill” row for first-bill discoverability.
- Save haptic feedback and large-text widget handling.

### Changed
- Optional transaction fields (date, merchant, note, tags, favourite) are collapsed behind
  More details for new entries; editing and templates expand them.
- Startup no longer blocks on DataStore; a fail-closed loading surface waits for the first
  preference emission.
- Search is debounced by 150 ms; CSV export streams entries into the zip.
- Report/filter work runs on `Dispatchers.Default`, screen flows use `WhileSubscribed`, and
  Transactions shares one Room feed.
- `versionName` 1.0.2, `versionCode` 3.

### Security
- Widget quick-add requires a per-install random token; forged extras are ignored.
- CSV formula prefixes are neutralized without breaking negative numbers.
- Delete-all clears the crash log; biometric prompts cancel on destroy; key deletion is
  test-only; a user without a device credential can still disable the lock.
- The debuggable debug APK is no longer tracked; only signed release artifacts are public.

### Release
- Signed 1.0.2 APK **24,971,665 bytes** and AAB **20,568,973 bytes**; both pass signature
  verification and contain SQLCipher for all four packaged ABIs.

## [1.0.1] - 2026-12-14

### Added
- SQLCipher database encryption with a random passphrase wrapped by an Android Keystore
  key; a one-time migration converts an existing plaintext `chiu.db` in place (ADR-0011).
- Widget appearance option: signature green or the app's light/dark theme colors.
- Widget quick-add-only surface: no biometric prompt, no app unlock, closes after saving.
- Optional biometric-enable step at the end of onboarding.
- Save confirmation snackbar and a global delete/undo snackbar.
- Calendar day-sheet transactions open the edit sheet.
- Bills entry point in Settings so the first recurring bill is reachable.

### Changed
- Enabling **or disabling** the biometric lock now asks for confirmation at that moment.
- The add-transaction Save/Delete actions are pinned above the keyboard instead of sitting
  below the scrolling form.
- Home category bars open Transactions filtered by category and the report period;
  uncategorized bars are not clickable.
- The lock button keeps its “Unlock” label while authenticating.
- Amount auto-focus in the add sheet is skipped when TalkBack touch exploration is on.
- `versionName` 1.0.1, `versionCode` 2.

### Accessibility
- Onboarding step transitions and animated progress dots.
- Transaction rows expose “Edit transaction” and “Select transaction” click labels.
- Calendar month changes slide/fade; chart and dock animations follow the system animation
  scale.
- Add sheet and onboarding are covered at 200% font scale.

### Security
- CSV export is explicitly documented as unencrypted and user-managed.

### Release
- Signed 1.0.1 APK (24,933,301 bytes) and AAB (20,536,619 bytes); both pass signature
  verification and contain the SQLCipher native libraries for all four packaged ABIs.

## [1.0.0] - 2026-12-14

### Added
- Recurring bills v1: manual monthly, weekly, or yearly series with materialised
  occurrences, mark paid/skip/snooze, pause/resume, a Bills screen, Home summary,
  safe-to-spend reservation, reminders, and CSV export.
- Local crash log in app-private storage with a Settings share action; no telemetry.
- Signed `1.0.0` release APK/AAB with release signing values kept outside the repository.
- Room schema v13 adds recurring bills and occurrences with a 12→13 migration.
- CSV export: accounts, transactions, categories, tags, budgets, goals, and contributions
  as a zip of UTF-8 CSV files with a schema manifest.
- Net worth: a Home card and detail screen with assets, liabilities, 12-month history, and
  per-account breakdown.
- Advanced transaction filters: account, category, tag, date range, and amount range,
  combined with search and the existing type filter.
- Local reminders: due-date, budget, monthly-review, and backup notifications via
  WorkManager; no network and no telemetry.
- Security controls: optional screenshot blocking, recent-apps privacy, configurable lock
  timeout, and biometric re-auth before export or delete.
- Quick-add home-screen widget: one tap opens the transaction sheet. Room-free Glance widget
  with the new sparrow-C mark.
- Biometric lock: opt-in fingerprint/face/PIN protection that engages on launch and resume,
  with device-credential fallback and a retry-only lock screen.
- Delete all local data: a confirmed destructive reset clears accounts, transactions,
  categories, tags, budgets, goals, and preferences, then returns Chiu to onboarding.
- User-owned category and tag catalog: categories are optional, tags are a managed catalog with
  icons and colours, history updates on rename/recolour, and category/tag marks appear in the
  list, ledger, and calendar. Room schema v12 migrates old tag text and keeps existing data.
- Privacy mode: an eye toggle on Home, Accounts, Transactions, and Settings blurs every
  amount app-wide. Persisted; fails closed on launch so balances never flash.
- Optional four-screen onboarding: Light/System/Dark appearance, currency/grouping with a
  live sample, first account, and a Ready summary. Skip top-right, one-time only; existing
  installs with an account are backfilled and never see it.
- Credit-card statement cycles: statement/due days, amount due, minimum due/paid state,
  overdue detection, and an **Upcoming** card on Home.
- Loan terms (original principal, EMI, tenure, EMI day) and a loan-EMI reserve in
  safe-to-spend. Room schema v11.
- Phase 0: Android project scaffold (Kotlin, Jetpack Compose, Material 3, Navigation 3).
- Gradle version catalog and pinned wrapper (AGP 9.0.1, Gradle 9.1.0, Kotlin 2.3.20).
- CI workflow template at `docs/ci/android.yml` (build, unit tests, lint, APK artifact);
  activation instructions in `docs/ci/README.md`, pending GitHub `workflow` token scope.
- `scripts/dev-env.sh` for reproducible toolchain setup.
- Stack ADR, README build instructions, CHANGELOG, and `progress.md` status log.
- `MoneyFormatter` for **INR and USD** with selectable Indian/Western grouping and
  half-up minor-unit rounding (Phase 1; ADR-0002).
- Data-driven `Currency` registry with per-currency precision; adding a currency needs no
  formatter or UI change (ADR-0003).
- `AmountText`, the single money-rendering composable, requires a currency and supports
  privacy blur/mask plus hidden-from-accessibility semantics (Phase 1).
- Domain model: `Account`/`AccountType`, `Transaction`/`TransactionType`, `AccountBalance`,
  and `BalanceCalculator` with asset/liability semantics and per-account currency (Phase 1).
- Room persistence for accounts with Hilt injection and exported schema v1; archiving is a
  flag, never a delete (Phase 1).
- Accounts UI: list with computed balances, add/edit sheet, type and currency selection,
  opening balance, credit limit, archive, and empty/error states (Phase 1).
- `MoneyParser` for user-entered amounts and `UuidV7` for time-ordered IDs (Phase 1).
- Account reconciliation with signed adjustments, preserved separately from the opening
  balance; Room v2 migration (Phase 1).
- Settings with default currency, selectable Indian/Western grouping, DataStore persistence,
  and an app-wide grouping override (Phase 1).
- Phase 1 integration test covering bank/card/loan balances, reconcile, and archive.
- Phase 2 transaction ledger: category catalog, Room v3 `transactions` table with indices,
  DAO/mapper/repository, and Hilt wiring.
- Quick-add transaction sheet (amount-first, account/category chips, date picker) and live
  balance updates from the ledger.
- Transactions list grouped by day with search and expense/income filters, including history
  for archived accounts.
- Transaction editing and deletion with an Undo snackbar.
- Package navigation READMEs under `core/`, `core/money/`, `core/ui/`, `domain/`,
  `domain/account/`, `scripts/`, `docs/adr/`.

- Account ledger: per-account history with a running balance, archived-account read-only
  mode, and add-from-ledger.
- Transfers: `TRANSFER_OUT` / `TRANSFER_IN` legs sharing a `transferGroupId`, written
  atomically; a Transfer mode in quick-add with a destination account. Transfers are
  excluded from spending.
- Reconcile now starts from the ledger balance (including transactions) and editing an
  account preserves its reconciliation adjustment.
- Editable categories with subcategories, Material icons, colour, ordering, safe archiving,
  and a Categories screen under Settings.
- Transaction tags with entry suggestions and a tag filter in the transaction list.
- Merchant autocomplete from transaction history.
- Saved/favourite transaction templates for quick repeat entry.
- Bulk selection and categorize in the transaction list.
- Archiving a parent category archives its children; an account's currency is immutable
  after creation to avoid relabelling stored amounts.
- Room schema v4–v8: transfer group ids, categories, tag columns, saved templates, and
  template tags, each with a migration and exported schema.
- ADR-0005 (transfers) and ADR-0006 (Phase 3 organizing model).
- Spend/P2P classification on expenses, with a P2P toggle in quick-add.
- `SpendingCalculator`: spending totals exclude P2P, income, and transfers, grouped per
  currency; shown as "Spent this month" in the transaction list.
- Room schema v9 adds each expense's `spendClass`; ADR-0007.
- Phase 5 dashboard: net cash flow hero, month/year/custom periods, per-currency totals,
  category breakdown, per-category trends, top merchants, account cards with sparklines.
- Chart component system (`KpiCard`, `ChartCard`, `CategoryBarRow`, `Sparkline`,
  `TrendChart`, `EmptyChart`, `DataTable`) backed by Vico 2.4.4.
- Monthly Flow screen: balanced income → outflow Sankey with a data table, reached from
  Home.
- Floating four-destination dock + global quick-add; Home is the start destination.
- Quiet Ledger colour tokens and tabular-numeral typography; dark mode verified.
- ADR-0008 records the reporting model, chart choices, and dock.
- Phase 6 budgets: per-category monthly limits with progress and 80% alerts, an overall
  monthly cap, committed recurring spending, and safe-to-spend.
- Savings goals with target/date, contribution tracking, progress, and completion.
- Budgets dock destination with month/currency selection and Loading/Empty/Error/Content
  states.
- Room schema v10 for category budgets, plans, goals, and contributions; ADR-0009.
- GitHub Actions CI is active and green: build, JVM/Compose tests, lint, and debug APK
  artifact on every push to `main`.
- Finance calendar: a spending month grid with four-step heat, activity dots, today ring,
  month navigation and Today, plus a read-only day sheet showing every transaction with
  Spent and Net. Reachable from the dock and Home's month pill.

### Fixed
- Privacy blur now scales with the rendered type size and uses an unbounded edge treatment,
  so large amounts are fully masked and the blur no longer ends in straight side edges.
- Flow canvas labels, dashboard chart takeaways, chart accessibility summaries, and calendar
  day descriptions now respect privacy mode instead of leaking formatted amounts.

### Changed
- Dock active destination now expands and collapses with a short fade/size transition.
- New sparrow-C brand mark: green on paper for the launcher, a paper badge on the emerald
  splash, and transparent/white-outline variants under `assets/brand/`.
- Emerald Editorial visual pass: forest hero, sage accents, and a Light / System / Dark
  appearance setting in Settings. Dark mode keeps its existing palette and character.
- Production UI pass: bundled IBM Plex Sans, 20dp card shape scale, white surfaces on warm
  paper, real account/category icons, 48dp dock targets, icon quick actions, segmented range
  and type filters, radio-card settings, redesigned Flow/Sankey, shared empty states, and an
  emerald adaptive launcher icon.

### Documentation
- `docs/UI_AUDIT.md`: production UI review, fixes, and remaining Phase 9 polish.
- `docs/DESIGN.md` and ADR-0004: visualization-first UI, typography and chart rules.
- `docs/DESIGN_RESEARCH.md`: cited psychology and data-viz research, the Quiet Ledger
  language, contrast-measured palettes, and screen blueprints.
- `HANDOFF.md`: local setup, version guardrails, remaining Phase 7 work, and resume rules.

### Security
- Disabled cloud backup and device transfer; financial data stays on device.
