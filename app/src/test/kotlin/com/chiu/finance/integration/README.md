# test/integration

End-to-end JVM tests across real layers.

- `AccountsFlowTest` runs a real in-memory Room database, `RoomAccountRepository`, and
  `AccountsViewModel` under Robolectric (SDK 35).
- Covers the Phase 1 exit criteria: bank + credit card + loan balances; reconcile persists;
  archiving the last account returns the empty state.

These are still JVM tests; a physical-device smoke run remains a separate check on the
GPU machine.
