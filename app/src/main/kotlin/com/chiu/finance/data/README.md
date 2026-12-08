# data

Persistence implementations. Depends on `domain`; nothing in `domain` may depend on this
package.

| Package | Responsibility |
|---|---|
| `account/` | Room entity, DAO, mapper, repository implementation |
| `transaction/` | Transaction ledger entity, DAO, mapper, repository |
| `preferences/` | DataStore-backed settings |
| `ChiuDatabase` | The Room database |

Rules: entities never leak past this layer; map to domain models at the boundary. Store
enums and currencies by stable string code, never ordinal.
