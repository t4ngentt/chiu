# data/transaction

Room-backed transaction ledger.

- `TransactionEntity` — `transactions` table, indexed by account, category, and epoch day.
- `TransactionDao` — observe all / per account, get, upsert, delete.
- `TransactionEntityMapper` — entity ↔ domain; type by stable name, date as epoch day.
- `RoomTransactionRepository` — implements `domain/account/TransactionRepository`.
