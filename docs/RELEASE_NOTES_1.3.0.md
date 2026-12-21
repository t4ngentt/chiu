# Chiu 1.3.0

Chiu 1.3.0 is the Phase 18 feature release: faster entry, comparison reports, and local
transaction attachments. It remains fully local and global-neutral, adds no network calls,
cloud account, or new permissions, and moves the database to schema v14.

## Capture

- **Merchant inline completion.** After four typed characters, matching local merchants
  complete inline with a muted suffix. Keep typing to refine, or tap the field (or use the
  accessibility action) to accept the stored name with the cursor at the end. Saving without
  accepting keeps only the typed text. The directory is built from local transactions,
  case-folded with latest spelling and ranked by uses, recency, and name.
- **Compact BODMAS calculator.** The Add Transaction amount field can open a themed compact
  keypad supporting parentheses, `+ − × ÷`, decimals, and proper operator precedence with
  `BigDecimal` math and one final currency round. `=` applies the result and closes the
  panel; Save or Save & add another resolves a valid open expression first and blocks on an
  error. Normal keyboard entry remains the default.
- **Save & add another.** New non-transfer entries can save and keep the sheet open with the
  same type, account, date, category, and spend class, clearing amount/merchant/note/tags and
  refocusing amount. Hidden for edits, transfers, and the quick-add widget. The dirty
  baseline resets so closing afterwards does not prompt a discard.

## Compare

- New **Compare** screen reachable from Home with month-over-month, same month last year,
  year-over-year, and year-to-date ranges (leap-day safe), using an isolated period/currency
  state from Home.
- Summary rows for income, spending (P2P excluded), and net, plus category, merchant, and
  tag tables with current/comparison/delta values. Net never shows a percentage; percentages
  appear only with a positive baseline; tags note overlapping attribution.
- Privacy mode masks amounts and derived percentages; rows stack cleanly at large text and
  narrow widths.
- Tapping a current-spending category, merchant, or tag row drills into Transactions with the
  period, expense + spending class, currency, and dimension filters applied. Comparison-only
  rows are not clickable.

## Local attachments

- Attach images (JPEG/PNG/WebP) or PDFs to saved transactions: maximum 5 files per
  transaction, 10 MB each, copied into app-private storage. No OCR, cloud, network, or
  storage permission.
- Adding/removing is staged through the edit sheet's Save/Discard contract. Busy imports
  disable saving and are cancelled/discarded safely on close. Startup cleanup runs once per
  process so rotating the device cannot delete staged attachments; startup also removes
  abandoned staging and orphan files.
- Deleting a transaction keeps its files through the Undo window and purges them when Undo
  expires; Delete all data clears attachment files as well as the database/preferences.
- Attachments open through a non-exported FileProvider in the system viewer. Not included in
  CSV export.

## Data and quality

- **Room schema v14:** new `transaction_attachments` table and index, explicit v13→v14
  migration, schema JSON committed, full migration chain 1→14 tested.
- **Transaction filters:** added merchant, spend-class, and currency scopes for drill-down,
  with SavedStateHandle restoration and criteria labels.
- **Verification:** **716 tests, 0 failures**; `lintDebug` **0 errors / 27 warnings** (no new
  source warnings; dependency-update warning delta). `DesignGuardTest`, `CopyGuardrailTest`,
  `ManifestSecurityTest`, and migration tests pass.
- **Build:** signed with the existing Chiu certificate
  (`SHA-256 553c7b93587a7bd6f58d6dad1d6aa777e5394f582c33ff1abc2f0fa48b848150`);
  `apksigner verify` and `jarsigner -verify` pass; `libsqlcipher.so` present for arm64-v8a,
  armeabi-v7a, x86 and x86_64.
- `chiu-release.apk`: **25,295,341 bytes**;
  SHA-256 `de0897ea8fa5011304118db1d2c63564f18bf72c3ec5e9b87217e7094888eaf6`.
- `chiu-release.aab`: **20,845,153 bytes**;
  SHA-256 `4f0404efca42f3d5fbeab313b59bf2cd3763a1cb5789392218b2f4ba99b3055f`.
- Version `1.3.0`, `versionCode` 8. Hardware-only checks (rendered preview matrix, TalkBack,
  document picker/FileProvider viewing, attachment rotation/process-death behavior, and
  prior Phase 16 QA) remain recommended on a device.
