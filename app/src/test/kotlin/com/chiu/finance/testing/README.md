# test/testing

Shared fakes used by more than one test. Keep them in-memory, deterministic, and free of
Android dependencies.

| Fake | Used by |
|---|---|
| `FakePreferencesRepository` | Accounts/Settings ViewModel tests and the integration flow |
| `FakeAccountRepository` | Accounts and quick-add ViewModel tests |
| `FakeTransactionRepository` | Accounts and quick-add ViewModel tests |
| `FakeGoalRepository` | Budgets and navigation tests |