# Credit cards & loans — design

Date: 2026-12-11. Status: proposed. Phase 8 in [`docs/Chiu.md`](../../../Chiu.md).

## Intent

Make liabilities behave like real liabilities: a credit card has a statement cycle, a due
date, an amount due, and a minimum; a loan has an EMI, tenure, and remaining balance. Surface
what is due next on Home, and let known loan EMIs reserve room in safe-to-spend without
double-counting card purchases.

## Goals

- Per-card statement day, due day, minimum percentage/floor, and derived amount due.
- Statement-cycle math that respects boundaries, month lengths, and payments after the
  statement.
- Loan terms (original principal, EMI, tenure, EMI day) and a remaining balance from the
  ledger.
- Upcoming dues on Home; loan EMIs in safe-to-spend.
- Schema v11, account form fields, tests, and a rendered surface.

## Non-goals

- Amortization schedules, interest accrual, or principal/interest split. The loan balance is
  what the ledger says is owed; EMI is a commitment, not a bank statement.
- Card rewards, statements/PDFs, autopay, reminders, or notification permissions.
- Multi-currency conversion.
- Editing a posted EMI as a special object; EMIs remain ordinary transfers to the loan.

## Anti-goals

- Double-counting card spending. Card purchases already consume a budget; subtracting the
  card bill again would make safe-to-spend lie.
- Pretending we know a bank's minimum due. The percentage and floor are user-configured and
  labelled as estimates.
- Storing a statement snapshot we cannot keep in sync with edits. Everything derives from the
  ledger.
- Nagging. Dues are information, not a red-alert state.

## Approaches considered

### Card amount due

1. **Current outstanding only** — simple, but not a statement cycle and cannot answer “what is
   due on the 18th”.
2. **Derived statement cycle (chosen)** — latest statement close, ledger up to that date,
   payments after it, unbilled spend after it. No snapshots; edits recompute.
3. **Stored statement snapshots** — accurate to a bank statement but creates a second source
   of truth and an import/edit reconciliation problem.

### Loan balance

1. **Full amortization** — interest rate, schedule, principal/interest split. Accurate but a
   second accounting system and far beyond the phase.
2. **Ledger balance + terms (chosen)** — remaining is current owed from transactions; original
   principal, EMI, tenure, and EMI day are informational and drive the next due.
3. **Manual remaining field** — drifts from the ledger and duplicates reconciliation.

### Safe-to-spend

1. **Subtract card dues too** — double-counts purchases already in spending.
2. **Subtract loan EMIs only (chosen)** — card dues are displayed, not reserved; the purchase
   is already spending. Loan EMI legs are transfers, so reserving them is not double counting.
3. **Ignore dues** — leaves committed EMIs out of the number the phase asked to improve.

## Card model

New optional account fields:

| Field | Meaning |
|---|---|
| `statementDayOfMonth` | 1–31; clamped to the month's last day. |
| `paymentDueDayOfMonth` | 1–31; if ≤ statement day, the due date is next month. |
| `minimumDuePercent` | 0–100; default 5 when unset. |
| `minimumDueFloorMinorUnits` | Optional floor, default 0. |

Both days must be present for a card to produce a due. Existing cards stay valid and simply
show outstanding only until edited.

### Derived values

For a card, using transactions on that card up to today:

- `close` = latest statement day on or before today.
- `statementOutstanding` = max(0, opening owed + expenses ≤ close − payments ≤ close).
  Payments are `TRANSFER_IN` or `INCOME` on the card; a refund is income.
- `paidAfterClose` = payments with close < date ≤ today.
- `amountDue` = max(0, statementOutstanding − paidAfterClose).
- `minimumDue` = min(statementOutstanding, max(floor,
  ceil(statementOutstanding × percent / 100))); 0 when nothing was billed.
- `minimumPaid` = statementOutstanding == 0 || paidAfterClose ≥ minimumDue.
- `paidInFull` = amountDue == 0.
- `unbilled` = max(0, expenses after close − max(0, paidAfterClose − statementOutstanding)).
- `outstanding` = max(0, opening owed + all expenses ≤ today − all payments ≤ today).
- `dueDate` = the next due day after close; overdue when amountDue > 0 and dueDate < today.

Transactions after today never affect a due. Statement day 31 clamps to 28/29/30 as needed.
Expenses on the statement day are included; the previous statement day is excluded.

## Loan model

New optional account fields:

| Field | Meaning |
|---|---|
| `originalPrincipalMinorUnits` | Optional original principal, for display/progress. |
| `emiAmountMinorUnits` | Monthly EMI. |
| `tenureMonths` | 1–600. |
| `emiDayOfMonth` | 1–31, clamped. |

`remaining` is `BalanceCalculator.balance(account).owedMinorUnits`, driven by ledger
transfers/expenses. The next EMI date is this month if the clamped day is today or later, else
next month. No overdue tracking for loans in v1.

## Upcoming dues

`DuesCalculator` returns:

```kotlin
data class CardDue(
  val accountId: String,
  val accountName: String,
  val currency: Currency,
  val statementDate: LocalDate,
  val dueDate: LocalDate,
  val amountDueMinorUnits: Long,
  val minimumDueMinorUnits: Long,
  val unbilledMinorUnits: Long,
  val outstandingMinorUnits: Long,
  val minimumPaid: Boolean,
  val paidInFull: Boolean,
  val isOverdue: Boolean,
)

data class LoanDue(
  val accountId: String,
  val accountName: String,
  val currency: Currency,
  val dueDate: LocalDate,
  val amountMinorUnits: Long,
  val remainingMinorUnits: Long,
  val originalPrincipalMinorUnits: Long?,
  val tenureMonths: Int?,
)

data class UpcomingDues(
  val currency: Currency,
  val cards: List<CardDue>,
  val loans: List<LoanDue>,
)
```

Home shows unpaid cards and loan EMIs sorted by due date, maximum three rows plus “+N more”.
Cards with no terms, zero amount due, or no due date are omitted. The row shows the account
name, due date, amount, and an “Overdue” chip when needed.

Safe-to-spend receives `DuesCalculator.loanReserve(month, today, currency, accounts,
transactions)` = sum of loan EMI dates in that month, from the current month onward. Card dues
are deliberately excluded and explained in the Budgets copy (“Card purchases are already in
spending”). This keeps one number honest instead of reserving the same rupee twice.

## Data and wiring

- Room v11 adds nullable columns to `accounts`: the four card fields, four loan fields.
- Migration `MIGRATION_10_11` uses `ALTER TABLE` for each nullable column; no table rebuild.
- `AccountEntity`, mapper, and `Account` carry the fields; validation enforces ranges.
- `AccountsViewModel` parses optional fields; blank means “not set”.
- `DashboardUiState.Content` gains `dues: UpcomingDues`; Home renders it after quick actions.
- `MonthlyBudget` gains `upcomingDuesMinorUnits`; `BudgetCalculator.month` accepts a default 0
  so existing callers/tests compile. `BudgetsViewModel` passes the loan reserve.
- Settings/budgets copy names card dues as information and loan EMIs as reserved.

## Account form

- Credit card: existing credit limit, then “Billing cycle (optional)” — statement day, due day
  in one row; minimum percent, minimum floor in another. Helper: “Used to estimate what is
  due; not a bank statement.”
- Loan: “Loan terms (optional)” — original principal, EMI amount, tenure months, EMI day.
- Validation: day 1–31, percent 0–100, tenure 1–600, amounts ≥ 0. Inline errors, nothing saved
  on failure.
- Blank fields remain null and the feature degrades to outstanding-only.

## Tests first

Domain:

- `statement_day_clamps_to_the_end_of_february`
- `transaction_on_the_statement_day_is_billed`
- `transaction_after_the_statement_is_unbilled`
- `amount_due_includes_opening_owed_and_subtracts_payments_after_the_statement`
- `minimum_due_uses_percent_and_floor`
- `minimum_paid_and_paid_in_full_are_distinct`
- `due_date_rolls_to_next_month_when_due_day_precedes_statement_day`
- `overdue_card_due_is_flagged`
- `loan_next_emi_rolls_to_next_month_after_the_emi_day`
- `loan_remaining_comes_from_the_ledger`
- `loan_reserve_sums_only_loans_for_the_month`
- `card_purchases_are_not_double_counted_in_safe_to_spend`

Data:

- `account_terms_round_trip_through_room`
- `migration_10_11_preserves_existing_accounts`
- `invalid_day_or_percent_is_rejected`

ViewModel/UI:

- `saving_a_card_persists_its_billing_cycle`
- `saving_a_loan_persists_its_terms`
- `blank_terms_are_saved_as_null`
- `home_shows_upcoming_card_and_loan_dues`
- `home_hides_dues_without_terms`
- `budgets_safe_to_spend_subtracts_loan_reserve`

## Out of scope / deferred

- Interest and amortization.
- Card statement PDFs/import and reward points.
- Autopay, reminders, notification permissions.
- Editing an EMI as a grouped object.
- A dedicated liabilities screen; Home’s dues card is the surface.
- FX.

## What is left to the builder

- Exact card row layout on Home and whether the overdue chip uses warning or negative tone.
- Copy for the minimum-due estimate disclaimer.
- Whether the account form groups terms in an expandable section or always shows them.
- Dues card ordering when a card and loan share a date.
