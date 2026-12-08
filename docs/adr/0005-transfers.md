# ADR-0005: Transfers as two linked legs

- **Status:** Accepted
- **Date:** 2026-12-09

## Context

Phase 1 defined `TransactionType.TRANSFER`, but `BalanceCalculator` ignored it and there was
no way to create one. A transfer must never be mistaken for spending, and a half-written
transfer must be impossible.

## Decision

- Replace the unused single `TRANSFER` value with **`TRANSFER_OUT` and `TRANSFER_IN`**.
  `TRANSFER` remains in the enum only for compatibility with any pre-existing row and is
  treated as a no-op by the calculator.
- Both legs carry a shared, non-null **`transferGroupId`**. `Transaction` rejects a transfer
  leg without one, and rejects a group id on a non-transfer row.
- `TransactionRepository.saveTransfer(out, in)` writes both rows through one Room
  `@Transaction` DAO method, so a failure rolls both back.
- `RecordTransfer` is the first multi-step use case: it validates the request and creates
  the legs with UUID v7 ids.
- Both accounts must share a currency. There is no FX in v1 (ADR-0002); cross-currency
  transfers are rejected rather than silently relabelled.
- Transfer legs use the stable category id `transfer`, which is not part of the spending
  catalog. `BalanceCalculator` applies `-amount` / `+amount`; spending totals ignore both.
- `saveTransfer` refuses the same account and mismatched group ids as a second line of
  defence.

## Consequences

- Room schema v4 adds nullable `transferGroupId`; a migration and exported schema exist.
- Transfer legs are deliberately not editable one at a time. Editing a transfer means
  deleting and recreating it (a future slice may add a group editor).
- Reports built in Phase 5 can exclude transfers by type without special-casing accounts.
- UPI P2P/self-transfer classification in Phase 4 can reuse the two-leg model.
