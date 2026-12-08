# ui/transactions

Quick-add transaction entry.

- `AddTransactionViewModel` — owns the form, defaults to today/first account/expense,
  validates, and saves with a UUID v7. The `Clock` is injected.
- `AddTransactionSheet` — amount-first field, expense/income chips, account and category
  chips, date picker, optional merchant/note.
- `TransactionsViewModel` + `TransactionsScreen` — grouped-by-day ledger, search across
  merchant/note/category/account, and All/Expense/Income filters. Archived accounts are
  still named via `observeAllAccounts`.
- Categories come from the `Categories` catalog; income/expense switches the visible set.
