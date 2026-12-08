# test/data/account

- `AccountEntityMapperTest` — entity/domain round-trip, persisted currency code, archived
  state, unknown currency rejection. Pure JVM.
- `AccountDaoTest` — in-memory Room under Robolectric.

Robolectric is pinned to **SDK 35** because 4.18.1 does not support the app's compileSdk 36.
Revisit when Robolectric supports 36.
