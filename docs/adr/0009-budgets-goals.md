# ADR-0009: Budgets, safe-to-spend, and savings goals

- **Status:** Accepted
- **Date:** 2026-12-10

## Context

Phase 6 turns tracking into planning: per-category monthly limits, an overall monthly cap
with a safe-to-spend number, and savings goals. The app is local-only and multi-currency
without FX, and all spending must keep using the single `SpendingCalculator`.

## Decision

### Budgets

- `CategoryBudget` is a **recurring monthly limit per category per currency**. It is not
  tied to a specific month, so it applies to every month until edited or deleted.
- `BudgetPlan` is the overall monthly plan per currency: `monthlyCapMinorUnits` plus
  `committedRecurringMinorUnits`.
- **Safe to spend = cap − spending − committed recurring.** It may be negative; the UI shows
  it in the negative colour instead of hiding the gap.
- `BudgetCalculator` uses `SpendingCalculator`, so P2P, income, and transfers never
  consume a budget.
- Progress is `spent / limit`; a category is **over** when `spent > limit`. Alerts fire at
  **80%** (`BudgetCalculator.ALERT_THRESHOLD`) for both categories and the overall cap.
- There is intentionally no rollover in Phase 6; that stays in the deferred backlog.

### Goals

- `SavingsGoal` stores name, currency, target, optional target date, archive flag, and order.
- `GoalContribution` records each contribution; progress is the sum of contributions for
  that goal. A goal is complete at or above its target.
- Contributions are independent of transactions in Phase 6. Linking them to accounts or
  transfers is a later decision; the goal total is not a second ledger.

### Persistence and currency

- Room schema v10 adds `category_budgets`, `budget_plans`, `savings_goals`, and
  `goal_contributions`, with indices on category/currency and goal, plus a migration from 9.
- Budgets and plans are **per currency**; the screen selects a currency and never adds
  amounts across currencies (no FX).
- `BudgetsViewModel` combines the repositories with the selected month and currency, so
  safe-to-spend and progress update as transactions arrive.

## Consequences

- The transaction ledger remains the only source of spending truth; budgets are derived.
- Committed recurring spending is a manual number until recurring transactions exist
  (post-1.0 backlog). It is subtracted from safe-to-spend but not double-counted in spending.
- Deleting a category budget only removes the limit; spending history is untouched.
- Goals do not lock money in an account; they are progress trackers.
- In-app alerts only; no notifications or background work in this phase.
