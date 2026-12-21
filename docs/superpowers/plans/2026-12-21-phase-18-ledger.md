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
  - `./gradlew testDebugUnitTest`: **698 tests, 0 failures**.
  - `./gradlew lintDebug`: **0 errors / 27 warnings** (no new source warnings; dependency warning count delta).
  - Full migration chain 1→14, ManifestSecurity, DesignGuard and CopyGuardrail pass.

## Notes

- Started-up attachment cleanup is called from `MainActivity.onCreate` (IO coroutine) instead of `ChiuApplication` injection so Robolectric app startup does not instantiate SQLCipher. Same user-visible startup cleanup.
- Attachment repository stages under `attachments/staging/<transactionId>/<id>` and commits to `attachments/<transactionId>/<id>`; DAO metadata stores relative `storedFileName`.
- Comparison percentage helper returns `null` for hidden mode; UI hides it, Net never shows percentages.
