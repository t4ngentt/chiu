# test/ui/transactions

`AddTransactionViewModelTest` — defaults (today, first account, expense category), income
switch, save, invalid/zero amount, missing account, merchant/note trimming.

`TransactionsViewModelTest` — empty state, date grouping, day nets, search, filters, and
archived-account history.

Uses shared `FakeAccountRepository`, `FakeTransactionRepository`, and a fixed `Clock`.
