# Phase 18 — Capture, compare & attach execution ledger

Plan: [`2026-12-21-phase-18-capture-compare-attachments.md`](2026-12-21-phase-18-capture-compare-attachments.md)
Spec: [`2026-12-21-phase-18-capture-compare-attachments-design.md`](../specs/2026-12-21-phase-18-capture-compare-attachments-design.md)

## Task status

- [x] Task 1 — Merchant inline completion (`2c1a416`)
  - Resolver, repository directory flow, visual-transformation field, tap accept, accessibility action, chip exclusion; targeted tests green.
- [x] Task 2 — Amount expression evaluator + compact calculator (`a70b08b`)
  - BigDecimal BODMAS parser + keypad in Add Transaction; Save commit-or-block behavior; draft discard; targeted tests green.
- [x] Task 3 — Save & add another (`6df2d0e`)
  - VM reset/entry generation, secondary action visibility, dirty baseline/refocus, calculator coordination; targeted tests green.
- [x] Task 4 — Comparison reports and drill-down (`36e328a`)
  - ComparisonCalculator modes/rows/percent rules, ComparisonViewModel, CompareScreen, Home link/route, merchant/spend-class/currency filters; targeted tests green.
- [x] Task 5 — Transaction attachments (`88c2132`)
  - Domain/repository/file staging, Room v13→v14 + schema 14.json, staged Save/Discard VM/UI, delete/Undo/startup cleanup, Delete all clear, non-exported FileProvider; targeted tests green.
- [x] Task 6 — Verification, guards, docs
  - `./gradlew testDebugUnitTest`: **716 tests, 0 failures** after review fixes.
  - `./gradlew lintDebug`: **0 errors / 27 warnings** (no new source warnings; dependency warning count delta).
  - Full migration chain 1→14, ManifestSecurity, DesignGuard and CopyGuardrail pass.

## Final review fixes (`1e44fe3`)

- **Important — rotation staging deletion:** startup cleanup moved to `AttachmentMaintenance` (`AtomicBoolean` once per process singleton) called from `MainActivity`; test proves repeated calls clean once and failure can retry. Stage files survive rotation with the retained ViewModel.
- **Important — comparison retry dead path:** `.catch { emit(Error) }` moved inside `retryTrigger.flatMapLatest`; failing-then-succeeding repository test proves `retry()` reaches Content.
- **Important — cancelled import orphan:** `stage()` checks `ensureActive()` between chunks and cleans `.part`/destination on cancellation; VM reset cancels+joins old job then calls `discardStaging(transactionId)` and `discardStaged`; busy-close test proves cleanup.
- **Important — merchant accept cursor:** field now owns `TextFieldValue` and sets selection to end on accept/accessibility action; test types after accept and gets `Rickshaws`.
- **Minor/edge fixes with tests:** trailing-dot expressions accepted (`12.`), comparison `New` uses string resource, Delete all test uses real repository file cleanup, exact manifest permission assertion, transfer save clears staged attachments, comparison drilldown helper test verifies currency/spend-class/merchant/category/tag scope and row-total match, Net no-percent assertion, Save-and-another invalid-expression/widget/discard-prompt tests, merchant typed-only save test, calculator restoration test.

## Deferred minors

- Merchant completion rotation-specific UI test and full TalkBack/keyboard traversal checks remain Phase 16 hardware QA.
- Attachment mid-copy DB failure rollback is implemented defensively but only normal/cancellation/cleanup paths are unit-tested; hardware document-picker/FileProvider viewing remains Phase 16 QA.

## Rulings carried from reviewer "Declined to judge"

- Unary signs/chained unary operators: keep current grammar; unary signs tested, chained signs out of practical scope — cost if wrong: uncommon invalid input yields syntax error.
- Domain `"Uncategorized"` literal: follows existing report calculator convention — cost if wrong: future localization needs shared domain/UI resource pass.
- Provider MIME + extension fallback without magic-byte sniffing: matches spec — cost if wrong: mislabeled provider MIME could be rejected/accepted by declared type.
- Display-name trim/120-char bound: names are never paths — cost if wrong: only visual truncation.
- Existing exported widget receiver untouched: pre-existing component — cost if wrong: covered by existing widget security posture, not Phase 18.
- Transfer-only ranges showing empty comparison copy: transfers are not income/spending by design — cost if wrong: wording could be clearer.
- Locale/non-ASCII merchant case-folding: existing directory conventions — cost if wrong: edge-case ranking differences.
- `clearLastDeleted(null)` default does not purge per-id attachments: no production caller passes null; Navigation passes deleted id — cost if wrong: future caller using null would need explicit cleanup.

## Notes

- Started-up attachment cleanup is called from `MainActivity.onCreate` via process-once `AttachmentMaintenance` so Robolectric app startup does not instantiate SQLCipher; same user-visible startup cleanup and rotation-safe.
- Attachment repository stages under `attachments/staging/<transactionId>/<id>` and commits to `attachments/<transactionId>/<id>`; DAO metadata stores relative `storedFileName`.
- Comparison percentage helper returns `null` for hidden mode; UI hides it, Net never shows percentages.
