# domain/calendar

Read-only month aggregation for the finance calendar.

`CalendarCalculator` answers two different questions for each day of a month:

| Question | Rule |
|---|---|
| **How much was spent?** | `TransactionType.EXPENSE` with `SpendClass.SPEND` on an account in the requested currency. P2P, income, and transfer legs are excluded. |
| **Did anything happen?** | Every transaction leg on a matching account, including income, P2P, and both sides of a transfer. |

- `build` returns every day of the month, including zero-spend days, so the grid never
  invents or skips dates.
- `monthSpendMinorUnits` therefore equals `SpendingCalculator.total` for the same rows.
- `leadingBlanks` supplies the locale week-start offset; grid code never computes weekday
  arithmetic itself.
- No Android, Compose, or Room types. The module works on domain models only.
