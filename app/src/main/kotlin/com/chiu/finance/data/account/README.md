# data/account

Room-backed account persistence.

- `AccountEntity` — `accounts` table; currency stored as ISO code, `archived` indexed.
- `AccountDao` — observe active accounts, get by id, upsert, archive.
- `AccountEntityMapper` — entity ↔ domain; unknown currency codes fail loudly.
- `RoomAccountRepository` — implements `domain/account/AccountRepository`.

Archiving is a flag, never a delete, so history survives.
