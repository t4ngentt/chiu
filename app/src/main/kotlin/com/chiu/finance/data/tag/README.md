# data/tag

Room persistence for the user-owned tag catalog.

- `tags`: id, name, optional icon, palette colour, archived flag.
- `transaction_tags` and `saved_transaction_tags`: many-to-many joins. No SQL foreign keys,
  matching the rest of the schema; repositories delete joins when an owner is deleted.
- `TagDao.observeUsageCounts()` drives the “Used on N” line in the manager.
- IDs are UUID v7 strings generated in the domain/ViewModel layer or during migration.
- Schema v12 adds the three tables and removes the old pipeline-delimited tag columns.

Tests: `app/src/test/kotlin/com/chiu/finance/data/tag/RoomTagRepositoryTest.kt`.
