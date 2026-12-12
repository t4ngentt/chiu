# ui/transactions

Quick-add transaction entry and history.

- `AddTransactionViewModel` — owns the form, defaults to today/first account/expense with no
  forced category, validates, and saves with a UUID v7. It exposes the active tag catalog,
  toggles tag ids, and creates a tag inline (duplicate names select the existing tag).
- `AddTransactionSheet` — amount-first field, expense/income chips, account chips, an optional
  category (including “No category”), a tag picker, date picker, and optional merchant/note.
- `TransactionsViewModel` + `TransactionsScreen` — grouped-by-day ledger, search across
  merchant/note/category/account, type filters, tag-id filters, and category/tag marks.
  Archived accounts are still named via `observeAllAccounts`.
- Categories and tags come from their Room catalogs; income/expense switches the visible
  category set. Tags used by history remain filterable even after archiving.
