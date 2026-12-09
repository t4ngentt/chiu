# ui/budgets

The Budgets dock destination.

- Month and currency selection; safe-to-spend hero with spending/cap/committed context.
- In-app alert card at the 80% threshold and an over-budget state above the limit.
- Category budget rows with progress and edit sheet; overall plan sheet.
- Savings goal rows with contribution progress, contribute sheet, add/edit/archive.
- Loading, Empty, Error, and Content states; empty sections teach the next action.

All money goes through `AmountText`; spending comes from `SpendingCalculator` through
`BudgetCalculator`. See ADR-0009.

Tests: `app/src/test/kotlin/com/chiu/finance/ui/budgets/`.
