# data/budget

Room persistence for budgets and goals (schema v10).

- `category_budgets` — id, category, currency, monthly limit; indexed by category/currency.
- `budget_plans` — one row per currency: monthly cap and committed recurring amount.
- `savings_goals` — target, optional date, archived flag, order.
- `goal_contributions` — goal id, amount, date, note; indexed by goal.
- `RoomBudgetRepository` / `RoomGoalRepository` map entities to domain values.

Archiving a goal keeps its contributions; budgets are deleted only when the user removes
the limit. See ADR-0009.
