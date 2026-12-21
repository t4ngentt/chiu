# Phase 18 — Capture, compare, and attach — design

Date: 2026-12-21. Status: proposed. Next feature phase after 1.2.1.

## Intent

Close five everyday gaps without changing Chiu's local-only, global-neutral, quiet-ledger
character:

- Finish merchant names inline while typing (no chips-only guessing).
- Let people do small arithmetic while entering an amount.
- Let people enter several transactions without reopening the sheet each time.
- Make it possible to compare periods, not just view one period in isolation.
- Let people keep local receipt/reference files attached to a transaction.

## Goals

- Merchant inline completion with a muted suffix after four typed characters, local merchant
  directory only, tap-to-accept, and no change to saved text unless accepted.
- A compact, themed, BODMAS-aware calculator keypad for the Add Transaction amount field.
- "Save & add another" for new, non-transfer entries, keeping the sheet open and focused.
- A dedicated Compare screen reachable from Home with month-over-month, year-over-year,
  annual, and year-to-date comparisons; summary and category/merchant/tag tables; drill-down
  into filtered Transactions.
- Device-only attachments on saved transactions: images/PDF, app-private files, no OCR,
  no network, no new permissions; safe with transaction delete/Undo and Delete all data.
- Tests and guards for every slice; existing 611 tests stay green.

## Non-goals

- Recurring templates for all transaction types (deferred from Phase 18).
- Encrypted backup/restore and CSV import (consider later).
- Sample ledger onboarding, extra widgets, Home forecast card, loan payoff planner,
  refund matching, splits, reconciliation, receipt inbox, OCR.
- Calculator in Bills, Budgets, Accounts, onboarding, or filter amount fields in this phase.
- Attaching files to a brand-new draft before its first save.
- Inline attachment thumbnails/gallery, camera capture, or annotating attachments.
- Cloud sync, bank links, telemetry, network calls, new dependencies, or permissions.
- Localized vocabulary changes (ADR-0012 remains in force).

## Anti-goals

- Ghost text that leaks into the saved merchant or survives as selected text.
- A calculator that uses floating point, silently drops operator precedence, or lets Save
  persist an unapplied/invalid expression.
- Auto-posting or altering anything outside the transaction being entered.
- Comparison views that count P2P, income, or transfers as spending, or that hide the
  arithmetic behind an unexplained color.
- Attachments that become unreadable or orphaned after delete/Undo, rotation, or process
  death; thumbnail/preview data exposed without the app lock/privacy layer.
- Judgmental copy, scores, streaks, mascots, or AI.
- A second full ledger filter UI or a new bottom-dock destination.

## Constraints and guardrails

- Local-only contract stays true: no `INTERNET`, `ACCESS_NETWORK_STATE`, storage, or camera
  permission; no new dependency.
- All icons route through `ChiuIcons`; all modal windows through `Chiu*` wrappers; no raw
  `fontSize` in UI; motion uses `ChiuMotion`; 48dp touch targets; low-vision/200% and 320dp
  layouts remain usable; privacy mode masks amounts and derived percentages.
- Copy is global-neutral, neutral English, no exclamation marks, no banned coaching words
  (`CopyGuardrailTest`).
- Room migrations are explicit, schema JSON is checked in via `exportSchema`, and every
  prior version reaches the new version in `ChiuDatabaseFullMigrationTest`.
- Phase 16 hardware/render QA remains deferred separately.

## Approaches considered

### Merchant completion

1. **Chip-only suggestions (current)** — discoverable but slow; requires leaving the text.
2. **Inline suffix through visual transformation (chosen)** — typed state stays the source
   of truth; the directory supplies only a muted suffix; tapping accepts the stored name.
3. **Write completion into the text field and track a ghost selection** — fragile with
   cursor movement, IME composition, backspace, and rotation; rejected.

### Amount calculator

1. **Inline expression typed into the normal amount field** — no custom keypad, but Android
   numeric keyboards do not expose parentheses/×/÷ consistently and grouping/validation get
   murky.
2. **Optional compact keypad panel from the amount field (chosen)** — normal typing stays
   unchanged; the keypad is hidden until asked for; expression state is local, result is
   applied explicitly to the existing amount field.
3. **Full calculator screen/dialog** — too heavy for a quick split of a bill; rejected.

### Save & add another

1. **Close and reopen the sheet with preserved defaults** — loses focus/scroll continuity
   and adds animation/snackbar churn.
2. **Keep the sheet open and reset the form in place (chosen)** — same save pipeline, same
   host, next entry focused on amount.
3. **Auto-save every keystroke/draft row** — violates explicit-save expectations; rejected.

### Comparison reports

1. **More cards on Home** — Home is already answer-first; comparisons need room for tables
   and period controls.
2. **A dedicated Compare screen from Home (chosen)** — reuses the quiet ledger/table
   language, keeps Home unchanged except for a link, and supports drill-down.
3. **A new bottom-dock tab** — increases navigation hierarchy for an occasional report;
   rejected.

### Attachments

1. **Store external content URIs and rely on grants** — grants can expire; files can move or
   disappear; not acceptable for an on-device ledger.
2. **Store blobs in SQLite** — bloats the database and complicates migrations/backups.
3. **App-private file per attachment + metadata row in Room (chosen)** — durable while the
   app is installed, easy to validate/delete, and keeps the database light.

## 1. Merchant inline completion

### Behaviour

- Matching begins when the merchant field contains **at least 4 typed characters**.
- The local merchant directory is the distinct set of non-blank merchant names from saved
  transactions. Names differing only in case are one directory entry, using the most
  recently used spelling.
- Match is a **case-insensitive prefix** match on the raw typed text. Candidates that equal the
  typed text case-insensitively are ineligible, but they do **not** suppress completion from a
  longer candidate: with “Rick” and “Rickshaw” in the directory, typing `rick` completes
  `shaw` to “Rickshaw”. Leading/trailing whitespace simply prevents a match.
- Ranking when several entries match: **most uses, then most recently used, then
  case-insensitive alphabetical**, then exact spelling for determinism.
- The suggestion shows the stored name with its remaining suffix rendered inline in
  `MaterialTheme.colorScheme.onSurfaceVariant` (not a second field, placeholder, or chip).
- Example: typed `rick` → rendered `rick` + muted `shaw`; continuing with `s` → `ricks` +
  muted `haw`; typing a mismatch hides the ghost. Pressing backspace deletes typed
  characters only.
- Tapping anywhere in the merchant field while a completion is visible accepts it: the
  field value becomes the stored candidate name (stored casing), cursor at end, focus and
  keyboard retained. With no completion, the field behaves normally.
- The ghost suffix is never part of form state, SavedStateHandle, CSV export, or saved
  transactions. Saving while it is visible saves only the typed text.
- Existing suggestion chips stay for alternate matches; the active ghost candidate is
  omitted from the chips to avoid duplication.

### Data and interfaces

- Add a repository flow for directory candidates:
  `MerchantCandidate(name, useCount, lastUsedEpochDay)` (exact package/naming left to
  builder). Existing `observeRecentMerchants()` may remain for compatibility/tests or be
  replaced after updating callers; no Room schema change.
- Pure `MerchantCompletion` resolver (domain/core): given input text and candidates, returns
  `completedName` and `suffix` or null. Tested without Compose.
- Compose: a dedicated merchant field/wrapper around a single-line `OutlinedTextField` using
  a `VisualTransformation` for the muted suffix and pointer handling that accepts while a
  completion is active. Implementation detail (visual transformation + initial-pass tap
  detection) is left to the builder, but the interaction contract above is fixed.

### Accessibility

- The semantics value of the field remains the typed text only.
- Expose an accessibility action such as "Complete <name>" (or equivalent) when a completion
  exists, plus a non-intrusive state/description. Do not announce ghost calls as the value.
- Muted suffix still meets contrast through the existing `onSurfaceVariant` token; no raw
  colors or font sizes.

### Tests

Domain/unit: threshold below 4, exact candidate ineligible while a longer candidate still
completes, case-insensitive prefix, stored casing, ranking tie-breaks, whitespace mismatch,
typo hides, continued typing shrinks suffix. Data: directory
query trims blanks, folds case, counts uses, tracks latest use. ViewModel/UI: ghost candidate
updates as text changes; tap accepts and calls `onMerchantChange(fullName)`; save without tap
keeps typed-only merchant; alternate chips exclude active candidate; rotation keeps typed
state and recomputes; accessibility action present.

## 2. Compact amount calculator

### Evaluator

- Pure `AmountExpression` evaluator in `core/money`, independent of Compose.
- Grammar: non-negative decimal numbers (`.` decimal point, same digit precision rules as
  amount input), parentheses, binary `+`, `−`/`-`, `×`/`*`, `÷`/`/`; whitespace ignored.
- BODMAS: brackets first; `×` and `÷` left-to-right before `+` and `−`; left-to-right within
  equal precedence. No implicit multiplication (`2(3)` invalid), no exponents, percentages,
  or scientific notation.
- Uses `BigDecimal` (high-precision intermediate arithmetic), rounds once to the currency's
  minor units with `HALF_UP`, and must fit `Long` minor units. Reject empty, incomplete,
  malformed, unbalanced parentheses, divide by zero, non-positive final result, overflow, and
  invalid trailing/adjacent operators with a typed error result. No floating-point math.
- Applied result uses the existing display/input formatting path for the selected account
  currency; PaymentParser/AmountInput behavior for plain amounts is unchanged.

### UI

- Add a compact calculator affordance (trailing icon or equivalent) to the amount field in
  `AddTransactionSheet`, for new and edit entries. Normal system-keyboard typing remains the
  default.
- Tapping it opens a compact inline panel directly below the amount field. The system
  keyboard is hidden while the panel is open; the amount field is not edited by normal text
  input during this mode.
- Panel layout: expression display/preview + compact 4-column keypad using Chiu theme tokens:
  digits, decimal, `(`, `)`, `+ − × ÷`, clear, backspace, `=`. Minimum 48dp targets; no raw
  font sizes; accessible content descriptions ("Open calculator", "Plus", "Backspace",
  "Equals", etc.—wording global-neutral).
- The panel keeps a local, saveable expression draft; the form's amount value is unchanged
  until commit. Opening the panel seeds the expression from the current valid amount when
  present (blank otherwise). Closing the panel without applying discards the draft and
  restores the normal field.
- `=` on a valid expression applies the formatted result to the normal amount field, clears
  the error, closes the panel, and restores normal editing. On invalid/incomplete input it
  keeps the panel open and shows a polite live-region error without changing the amount.
- If a save action is used while the panel is open: a valid expression is applied before the
  save runs; invalid input shows the panel error and does not save. This applies to both
  **Save** and **Save & add another**. After a successful Save & add another reset, the panel
  closes and its draft is discarded. This keeps the explicit-save contract intact.
- Privacy/grouping/currency prefix behavior matches the existing amount field; only Add
  Transaction uses the calculator in this phase.

### Tests

Evaluator: precedence (`2 + 3 × 4 = 14`), parentheses overrides, left-associativity for
`−`/`÷`, decimals and half-up rounding, currency zero-decimal rounding, zero-divisor,
non-positive result, malformed/unbalanced input, overflow, leading/trailing operator, unary
minus/negative operands if supported, no implicit multiplication. UI: open/close discards
draft; key taps build expression; `=` updates amount and closes; invalid stays open with
live-region error; Save applies valid or blocks invalid; rotation retains open panel/expression;
keys meet touch target and accessibility checks; no new design-guard violations.

## 3. Save & add another

### Behaviour

- Add a secondary full-width action **Save & add another** under Save when all of:
  new entry (`!isEditing`), not a transfer, and not in the quick-add-widget-only host.
  Hidden for edits, transfers, and widget quick-add.
- Uses the same validation and persistence path as Save. On success:
  - Saves one transaction (and saves as favourite if that option was enabled), updates
    `lastSaved`, and emits the normal `saved` event/snackbar.
  - Keeps the sheet open and resets to a new-entry form with:
    - **preserved:** type, account, date, category, spend class;
    - **cleared:** amount, merchant, note, tags, favourite toggle/label, destination/transfer
      fields, error, saving flags, transaction id/open-edit state.
  - Increments an entry generation/session token in the form so the sheet's dirty baseline
    resets, preserving `instance`/rotation correctly and avoiding a discard prompt for the
    saved row.
  - Closes any open calculator panel and discards its local expression draft; refocuses the
    amount field (following the existing touch-exploration auto-focus policy) and keeps sheet
    scroll usable.
- On validation or persistence failure, stays in the current form with its error exactly as
  Save does today; shell does not reset.
- Saving remains disabled/in-progress while `isSaving` or category creation is busy.

### Wiring

- Add `saveAndAnother` to `AddTransactionViewModel` (or `save(addAnother: Boolean)`), leaving
  `save()` callers working. Add form generation/entry token persisted in SavedStateHandle.
- `AddTransactionHost` tells the sheet whether the secondary action is allowed;
  `quickAddOnly` passes false.

### Tests

VM: reset preserves/clears exactly the listed fields; each click writes one row; emits saved;
failure does not reset; favourite is persisted then cleared; saved form restores after
rotation/process death. Host/UI: button visible only for new non-transfer non-widget entries;
sheet stays open; amount refocused; dirty-discard dialog does not appear after save-and-another;
edits/transfers/widget hide the button.

## 4. Comparison reports

### Modes and ranges

A pure comparison period builder supports four modes anchored on a month or year:

| Mode | Current range | Comparison range |
|---|---|---|
| Month over month | selected calendar month | previous calendar month |
| Same month last year | selected calendar month | same month, previous year |
| Year over year | selected calendar year (Jan 1–Dec 31) | previous calendar year |
| Year to date | Jan 1 of selected year → today if selected year is current, else Dec 31 | same month/day span in previous year, clamping Feb 29 to Feb 28 |

- Previous/next arrows shift the anchor month or year according to mode. Default screen state:
  current month, month-over-month, selected currency defaulting to the first available sorted
  currency (with currency chips when multiple exist).
- Mode/extent labels are explicit about both date ranges so YTD and partial years are never
  ambiguous.

### Report data

Pure `ComparisonCalculator` takes the two ranges, currency, accounts, transactions, categories,
and tags, and returns:

- **Summary**: income (all `INCOME`), spending (`SpendingCalculator.total`, excludes P2P and
  transfers), net (income minus `EXPENSE`, matching existing reports). Each has current,
  comparison, and delta (`current - comparison`).
- **Category rows**: spending grouped by categoryId (null → "Uncategorized"); union of
  categories present in either period; current category names; rows with both zero omitted;
  sorted by current amount descending, then comparison, then name.
- **Merchant rows**: true spending grouped by trimmed non-blank merchant name (consistent
  with existing top-merchant aggregation); union of both periods; sorted the same way.
- **Tag rows**: true spending counted once per attached tag (so totals can overlap); only
  known tags, including archived; union of both periods; sorted the same way.
- Every row carries current, comparison, and delta amounts. Percentage change is shown only
  when the baseline is positive: baseline `0` with current `> 0` shows “New”; baseline `> 0`
  with current `0` shows −100%; the percentage is omitted when baseline is `0` and current is
  `0` (which is omitted as a row). **Net never shows a percentage** because it can be
  negative; it shows the signed delta amount only. Income and spending percentages use their
  non-negative baselines; no absolute-value or signed-negative denominator rule is needed.
- Amounts stay in currency minor units; no floating point for money. Rows are grouped by
  selected currency; other currencies are not mixed.
- Privacy mode masks all amounts and derived percentages; signs/labels still make sense when
  hidden.

### Screen and navigation

- Add a pushable `Compare` destination (no dock tab) reachable from a quiet Home row next to
  the existing Flow entry. Back returns to Home; top bar has back and privacy toggle.
- Layout follows Phase 17 quiet-ledger language: paper top bar, un-carded sections/tables,
  Chiu tokens, section headings, 48dp rows; at 200% font rows become stacked label/value
  blocks rather than clipped columns; 320dp stays scrollable.
- Content top to bottom:
  - Period/mode controls and explicit current vs comparison labels; currency chips if multi.
  - Summary section: Income, Spending, Net rows with current, comparison, delta (and
    percentage where applicable).
  - Categories, Merchants, Tags sections with rows: label, current amount, comparison amount,
    signed delta; quiet inline legend/column labels; helper for overlapping tag totals.
  - Empty state when no transactions exist in either range; sections show compact empty text
    when their dimension has no rows. Empty comparison data still shows current rows/deltas
    cleanly.
- No new chart or dependency; tables are the primary visual and accessible surface.
- Use a `ComparisonViewModel` (or equivalent isolated state holder) with its own
  anchor/mode/currency so changing Compare periods does not change Home's period. It observes
  accounts, transactions, categories, tags and computes off the UI path with
  `ComputationDispatcher` like existing reports.

### Drill-down into Transactions

- Tapping a Category, Merchant, or Tag row with **current spending greater than zero** opens
  Transactions filtered to that dimension for the **current** comparison range and spending
  rows, clearing any previous query/filter first (same pattern as Flow drill-down). Rows that
  exist only in the comparison period (`current == 0`) are rendered without a click action or
  affordance.
- Extend `TransactionFilters` to represent:
  - `merchant: String?` (exact trimmed merchant match),
  - `spendClass: SpendClass?` (drill-down sets `SPEND`, excluding P2P expenses), and
  - `currencyCode: String?` (matches the currency of the transaction's account, so a
    multi-currency drill-down reconciles with the selected-currency comparison row).
- Drill-down uses existing date range and category/tag filters; type filter set to EXPENSE.
  "Uncategorized" total is not drillable unless an existing filter can represent it; named
  categories/merchants/tags with current spending are drillable. Active filter
  criteria label/count/clear and SavedStateHandle cover merchant, spend class, and currency;
  the full filter sheet does not need to expose merchant/spend-class/currency controls in this
  phase.
- Rows remain clickable at 48dp; disabled/non-drillable rows have no click action or affordance.

### Tests

Domain: each mode's current/comparison boundaries and labels; YTD leap-day clamp and current
year partial end; month/year navigation; income/spending/net math; P2P and transfers excluded
from spending; category null grouping; merchant trimming/union; tag overlap; sorting; deltas
and zero-baseline percentage; multi-currency isolation. Data/VM: comparison state changes
independently of Dashboard; computation dispatch and error/loading/empty states. Filters/UI:
merchant and spend-class filters match/restore/clear; criteria label; category/merchant/tag
drill-down opens Transactions with exact filters; multi-currency drill-down includes the
currency constraint; comparison-only rows are non-clickable; privacy masks amounts and
percentages; large-font stacked layout; no vertical clipping at 320dp; Home entry navigates
to Compare and back.

## 5. Transaction attachments

### Model and storage

- New domain model `TransactionAttachment`: id, transactionId, displayName, mimeType,
  sizeBytes, storedFileName, createdAtEpochMillis.
- Room v14 adds `transaction_attachments`:
  - `id` TEXT primary key, `transactionId` TEXT indexed, `displayName` TEXT, `mimeType` TEXT,
    `sizeBytes` INTEGER, `storedFileName` TEXT, `createdAtEpochMillis` INTEGER.
  - No FK cascade (consistent with existing manual cleanup/tag joins).
  - Migration `MIGRATION_13_14` creates table + index; entity/DAO/mapper added; schema JSON
    regenerated; full migration test targets version 14.
- Files live in app-private storage under `filesDir/attachments/<transactionId>/<generated-id>`
  (no external/shared storage, no media scanner). Stored names are generated; display names
  are never used as paths. The file store is isolated behind a repository/store so JVM tests
  can use a temp directory.
- Import validation:
  - Allowed MIME types: JPEG, PNG, WebP, PDF (detect from content resolver, fallback by
    extension when null); reject others.
  - Max **5 attachments per transaction** and **10 MB per file**; reject empty files.
  - Copy via streaming on IO dispatcher to a temp file, abort + delete if size exceeded;
    display name from the content provider (fallback "Attachment", bounded/sanitized for UI);
    insert metadata only after successful copy; delete copied file if DB insert fails.
- Listing/preview: observe attachments for a transaction ordered oldest first. Tapping a row
  opens the local file in an external viewer via a non-exported `FileProvider` with a
  temporary read URI grant; no viewer/activity found produces a gentle error. No in-app
  gallery/thumbnail grid.

### UI

- Attachments section appears in the transaction edit sheet (only when editing an existing
  non-transfer transaction), inside expanded details or as its own labeled group below
  existing details — builder chooses the exact placement that keeps the sheet compact.
- Attachment changes follow the sheet's explicit-save contract: adding/removing is **staged
  in the edit session**, committed when the transaction is saved, and discarded if the sheet
  is dismissed/discarded without saving. Existing attachments remain untouched until Save;
  removed rows are marked pending until commit. Imported files are copied immediately into an
  app-private staging area (so the picker URI grant is no longer needed), and moved into
  final transaction storage on commit. Leaving/discarding cleans up staged files and clears
  pending removals. Rotation keeps staged state; process death may drop unsaved staged
  changes (startup cleanup removes leftover staging files) and must never affect committed
  attachments.
- While an attachment import is running: Save and Save & add another are disabled (or wait
  until the import finishes); dismissing/discarding cancels the import and deletes its
  partial staged file. Attachment operations show a busy state until finished.
- Section includes helper copy: on this device only / not included in CSV export (global-
  neutral), an Add attachment action (system OpenDocument picker accepting images + PDF),
  inline live-region error for unsupported/too-large/limit/read failures, and rows with type
  icon, display name, human-readable size, and remove action. Empty state: "No attachments
  yet." Remove asks for confirmation through `ChiuAlertDialog` before staging removal (unless
  the attachment was added in the same unsaved session, where removing drops it). No section
  for new drafts/transfers.
- Section rows use `ChiuIcons` (add attachment, image/file, delete/close as appropriate) and
  standard typography/touch targets. Private filename text does not show amounts; app lock
  already gates the sheet.
- Errors and strings are global-neutral and pass copy guardrails.

### Delete, undo, reset, and orphans

- Saving an edit commits transaction fields plus staged attachment additions/removals. Commit
  inserts new metadata rows and moves staged files into final storage, deletes metadata rows
  and files for staged removals, and treats a failed attachment commit as a save failure with
  staged state retained for retry (or clearly reports partial failure without orphaning
  files). Removing an unsaved staged attachment simply deletes its staged file. A committed
  attachment removal deletes its metadata row and file; a failed file delete leaves no visible
  row and is cleaned by orphan cleanup.
- Deleting a transaction through the existing sheet/Undo flow must **not** immediately delete
  its attachment rows/files: keep them while Undo is possible. `undoDelete` restores the
  transaction and its attachments reappear. When the Undo snackbar ends without undo
  (`clearLastDeleted` commit path), delete that transaction's attachment rows and files. If
  the process dies during the Undo window, an orphan cleanup on app start removes attachment
  rows/files whose transaction no longer exists; startup cleanup also removes abandoned
  staging files.
- Delete all data (`LocalDataResetter`) clears attachment files as well as DB/preferences/
  crash log; update its test to assert the directory is empty.
- CSV export ignores attachments; no export format/schema change beyond the database table.
- Transaction delete also remains correct for transfers (no attachments in v1).

### Manifest/provider

- Add a non-exported `FileProvider` for `filesDir/attachments`, `grantUriPermissions=true`,
  with an XML path file; authority scoped to the app id. This adds no runtime permission and
  no exported component. Update manifest/security tests if needed.

### Tests

Data/storage: migration 13→14 preserves existing transactions and creates the table/index;
full migration 1→14; DAO round trip/list order; import JPEG/PNG/WebP/PDF success; unsupported
type, empty file, >10MB, sixth attachment, copy failure, DB failure cleanup; stage/commit/
discard lifecycle; removal of staged vs committed attachments; busy-state cancellation on
discard; rotation retains staged changes; startup orphan/staging cleanup; transaction delete
keeps attachments through Undo and clear purges; Delete all data clears files.
ViewModel/UI: edit observes/stages/commits/removes attachments; remove confirm dialog; errors
live region; Save/Discard semantics; section absent for new entry/transfer; picker callback
wiring; accessibility descriptions; `ManifestSecurityTest` confirms no new permissions/
exported components.

## Cross-cutting verification

- New pure/domain/data/ViewModel/UI tests alongside existing Robolectric/Compose test
  conventions.
- Full `testDebugUnitTest` (existing 611 + new tests), `lintDebug` (maintain 0 errors and no
  new warnings beyond the current 26-warning baseline), `DesignGuardTest`,
  `CopyGuardrailTest`, `ManifestSecurityTest`, migration tests.
- Rendered/preview check where feasible in this box; hardware-only checks remain in Phase 16.
- Update `progress.md`, `CHANGELOG.md` (when implementing/releasing), and plan ledger after
  work is actually done. No version bump unless a release is approved.

## Deferred / later

- Recurring templates for all transaction types.
- Backup/restore, CSV import, sample ledger, widgets, forecast, loan planner, refunds,
  splits, reconciliation, receipt inbox/OCR.
- Calculator in other amount fields; attachment add-while-drafting, thumbnails/gallery,
  camera capture, attachment encryption beyond app sandbox/device lock, and backup inclusion.
- Phase 16 remaining rendered screenshot matrix and hardware QA.

## Left to the builder

- Exact package/class names and whether to rename or keep `observeRecentMerchants()`.
- Compose mechanism for inline muted suffix + tap acceptance that meets the contract on
  Robolectric/Compose and real IME behavior; visual transformation plus initial-pass gesture
  is the anticipated route.
- Exact keypad layout/icon names and whether operator keys also accept hardware keyboard entry
  in the panel; provided BODMAS/error/commit contract holds.
- Exact helper copy and layout placement of the calculator panel/attachments section within
  the existing sheet, subject to global-neutral copy and design tokens.
- Comparison ViewModel/navigation wiring details and exact accessible table/stacked layout at
  200%/320dp; exact representation of the spend-class/merchant/currency filter fields as long
  as drill-down matches report definitions.
- File-provider authority/path XML naming and error/confirmation wording as long as no
  exported component or permission is added.
- Concrete limit/confirmation UI polish, as long as the stated bounds and safety behavior
  hold.
