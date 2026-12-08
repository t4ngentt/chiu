# test/data/transaction

- `TransactionEntityMapperTest` — round-trip, type stored by name, epoch-day date.
- `TransactionDaoTest` — in-memory Room under Robolectric: upsert/get, newest-first ordering,
  per-account filtering, delete.
