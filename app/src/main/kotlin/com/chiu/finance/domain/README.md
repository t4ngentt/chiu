# domain

Pure Kotlin business rules. **No Android imports** — this layer must stay reusable and
testable without a device, so a future iOS/KMP client could share it.

| Package | Responsibility |
|---|---|
| `account/` | Accounts, transactions, balance semantics |
| `category/` | Default category catalog |
| `preferences/` | App-wide display preferences |

Rules:

- Money is `Long` minor units plus a `Currency`; never a float.
- Validate at construction (`require`); invalid objects should be impossible.
- Transactions are immutable; balances are computed, never stored as truth.
