# domain/account

The financial core.

| Type | Meaning |
|---|---|
| `Account` | Bank, cash, wallet, credit card, or loan; carries a `Currency` |
| `AccountType` | `isLiability` decides balance direction |
| `Transaction` | One positive amount + direction (`INCOME`/`EXPENSE`/`TRANSFER_OUT`/`TRANSFER_IN`) |
| `AccountBalance` | Signed `netMinorUnits` and non-negative `owedMinorUnits` |
| `BalanceCalculator` | Assets add income, liabilities add expense to what is owed |
| `LedgerCalculator` | Chronological entries with a running signed balance |
| `RecordTransfer` | Creates two linked transfer legs atomically |

Rules:

- Opening balances are non-negative magnitudes; a liability's opening is the amount owed.
- Transaction amounts are strictly positive; direction is the type.
- Transactions from other accounts are ignored by `BalanceCalculator`.
- Paying a credit card or loan is an `INCOME` on the liability and reduces the amount owed.
- Transfer legs share a `transferGroupId` and are rejected without one.
- Transfers between different currencies are rejected (no FX in v1).

Tests: `app/src/test/kotlin/com/chiu/finance/domain/account/`.
