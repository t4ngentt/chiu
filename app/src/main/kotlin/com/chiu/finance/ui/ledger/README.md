# ui/ledger

One account's history with a running balance.

- `LedgerViewModel` observes the account and its transactions, then uses
  `LedgerCalculator` so the last row matches the account balance.
- `LedgerScreen` shows a balance header, day groups, per-row running balances, an empty
  state, and add-from-ledger. Archived accounts are read-only.
- Transfer legs are shown but cannot be edited individually.

Tests: `app/src/test/kotlin/com/chiu/finance/ui/ledger/`.
