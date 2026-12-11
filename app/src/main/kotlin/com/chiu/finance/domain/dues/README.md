# domain/dues

Derives credit-card statements and loan EMIs from the ledger. Nothing is snapshotted.

## Card statement

For a card with a statement day and a due day:

- **close** = latest statement day on or before today, clamped to month length.
- **statement amount** = opening owed + expenses up to close − payments up to close.
- **paid after** = transfers-in and income on the card after close.
- **amount due** = max(0, statement amount − paid after).
- **unbilled** = spending after close, net of payments that exceeded the statement.
- **minimum due** = min(statement amount, max(floor, ceil(statement × percent / 100))).
- **paid in full** and **minimum paid** are separate states, because paying the minimum still
  leaves a balance.

A payment is a `TRANSFER_IN` or `INCOME` on the card. Every `EXPENSE` is a charge, including
P2P-classified rows. Future-dated rows never affect a due.

## Loan EMI

- Terms are informational: original principal, EMI, tenure, EMI day.
- Remaining is `BalanceCalculator.balance(...).owedMinorUnits`; the ledger is the source of truth.
- The next EMI is this month's clamped day, or next month after it passes.
- There is no amortization or interest split in v1.

## Safe-to-spend

`loanReserve` sums loan EMIs for current/future months. Card dues are **not** reserved: the
card purchases already count as spending, so subtracting the bill again would double-count.
Future months reserve; past months do not.
