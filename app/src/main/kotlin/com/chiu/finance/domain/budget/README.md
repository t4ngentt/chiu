# domain/budget

Budget and goal arithmetic, independent of Android and Room.

- `CategoryBudget` — recurring monthly limit for one category in one currency.
- `BudgetPlan` — overall monthly cap plus committed recurring spending per currency.
- `BudgetCalculator.month(...)` — spending from `SpendingCalculator`, category progress,
  over/alert states at 80%, and safe-to-spend (`cap − spending − committed`).
- `SavingsGoal` / `GoalContribution` / `GoalProgress` — goals sum contributions and complete
  at their target.
- `BudgetRepository` / `GoalRepository` — persistence contracts implemented in `data/`.

Tests: `app/src/test/kotlin/com/chiu/finance/domain/budget/`.
