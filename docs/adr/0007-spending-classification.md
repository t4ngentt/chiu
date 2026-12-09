# ADR-0007: Spending classification for UPI semantics

- **Status:** Accepted
- **Date:** 2026-12-09

## Context

UPI money movements are not all spending. Paying a merchant is spending; paying a friend
back is not; moving money between your own accounts is not; receiving money is not. The
balance must still reflect every movement, so classification cannot be modelled by
dropping or zeroing transactions.

The transaction model already separates direction (`INCOME`, `EXPENSE`, `TRANSFER_OUT`,
`TRANSFER_IN`). Phase 4 needs one orthogonal axis on expenses.

## Decision

- Add `SpendClass { SPEND, P2P }` to `Transaction`. It is meaningful only for
  `TransactionType.EXPENSE`; income and transfer legs must keep the default `SPEND`, which
  is ignored for them. The constructor enforces this.
- `SPEND` is the default, so a quick entry with no classification counts as spending.
- Self-transfers are **not** a spend class: they use the two-leg transfer model from
  ADR-0005, which already reduces one account and increases the other and is excluded from
  spending.
- `SpendingCalculator` is the single definition of "spent":
  - `total(transactions, currency)` for a pre-filtered set,
  - `p2pTotal(...)` for the excluded amount,
  - `byCurrency(transactions, accounts)` for multi-currency reports.
- Spending aggregates are per currency. No FX conversion is introduced (ADR-0002).
- The transaction list shows a monthly "Spent this month" line built from
  `SpendingCalculator`, so the exclusion is visible before the Phase 5 dashboard exists.
- Persist the class by its enum name. Room schema v9 adds
  `spendClass TEXT NOT NULL DEFAULT 'SPEND'`.

## Consequences

- P2P entries still reduce the account balance and remain in the ledger; they simply do not
  contribute to spending totals.
- Income and transfers are excluded by type, not by a fake P2P class.
- Adding another subtype (for example cash withdrawal) is an enum value, a migration, and
  a calculator test — not a redesign.
- The transaction list keeps a cash-flow day net; the monthly summary is the spending
  number. Phase 5 reports must use `SpendingCalculator`, never a raw expense sum.
