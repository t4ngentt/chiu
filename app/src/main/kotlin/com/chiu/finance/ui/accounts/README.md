# ui/accounts

Accounts list and the add/edit sheet.

- `AccountsUiState` — `Loading`, `Empty`, `Content`, `Error`; `AccountUi` pairs an account
  with its computed balance; `AccountFormState` + `AccountFormError`.
- `AccountsViewModel` — observes active accounts, computes balances, owns form state,
  validates and saves. Every account gets a UUID v7.
- `AccountsScreen` — list, empty/error states, add FAB, `ModalBottomSheet` form. Liabilities
  show **Owed**; assets show their net balance.

Archiving is available in the edit sheet and is reversible only by re-creating the account
for now; the row stays in history because the DAO flags it.
