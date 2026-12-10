# Finance calendar — design

Date: 2026-12-10. Status: proposed. Phase 7 in [`docs/Chiu.md`](../../Chiu.md).

## Intent

Replace the Calendar dock placeholder with a month view that answers **“where did my money
go, day by day?”** at a glance. It is a reading surface, not an entry surface: tapping a day
opens the detail, and the existing quick-add remains the way to record money.

## Goals

- A month grid where every day shows whether spending happened and roughly how much,
  without printing amounts into 44dp cells.
- Day totals that match the ledger and the rest of the app exactly.
- Tap a day to see that day's full story: every transaction, day spending, and day net.
- Month navigation, today, and entry from Home's month pill as well as the dock.
- Calm, theme-aware visuals consistent with Quiet Ledger; light and dark are both first-class.

## Non-goals

- Reminders, recurring events, bill-due alerts. Explicitly out of scope in the phase plan.
- Editing or adding transactions from the day sheet.
- Week or year heat maps; this is a month view.
- A currency switcher inside Calendar. It follows the app's default currency; multi-currency
  switching here is deferred (the dashboard already has a per-report selector).

## Anti-goals

- A wall of numbers in the grid. Amounts live in the sheet; the grid carries shape.
- Colour-only meaning. Heat always pairs with the day number and a labelled legend.
- Inventing totals. Day spend is the same predicate as `SpendingCalculator`.

## Constraints

- Local only; no network. Compose, Hilt, Room, DataStore as elsewhere.
- `TransactionType` has five values, including legacy `TRANSFER` and the two transfer legs.
- Amounts are positive; direction is in the type. Multi-currency, no FX.
- Every string in `strings.xml`; money only through `AmountText`.
- TDD; Robolectric Compose tests follow the existing `FlowScreenTest` pattern.

## Approaches considered

1. **Custom Compose month grid (chosen).** `java.time.YearMonth` supplies the day math;
   a 7-column layout draws the grid. No dependency, complete control over Quiet Ledger,
   straightforward a11y via semantics. Cost: we own week-start and leap-year logic — covered
   by domain tests.
2. **kizitonwose/Calendar library.** Mature month pager with adapters. Cost: a dependency and
   an API to learn for a read-only month; its styling and pager behaviour would be fought
   rather than reused.
3. **Material3 DatePicker/DateRangePicker.** Free accessibility and date math. Cost: it is
   built for picking a date, not showing spending shape; making it a heat map means
   overriding its internal layout, which is brittle.

The custom grid is the smallest thing that satisfies the phase and keeps the visual language
coherent.

## Decisions

### What the heat means

Day heat and day spending count **expenses classified `SPEND`**, P2P excluded, for accounts
in the app's default currency. This is the same predicate as `SpendingCalculator.isSpending`,
so calendar totals match Home's “Spent this month” and Budgets.

The day sheet still lists **every transaction** on that day in the selected currency:
income, expenses (including P2P), and both transfer legs. A day with only income or a
transfer gets a small “activity” dot but no heat, because nothing was spent. The sheet shows
“Spent” and “Net” separately so the two questions never blur.

### Grid and heat

- Seven columns, locale-derived first day of week, narrow localised weekday labels.
- Days outside the month are blank; no adjacent-month spill-over.
- Each cell: day number, a heat tint behind it, and an activity dot when the day has events
  but zero spend. Today gets a ring; a selected day uses the container fill.
- Heat is four steps relative to the month's largest day: `ceil(4 × day / max)`, clamped
  1–4 for any non-zero spend. Relative scaling keeps a quiet month visible.
- Cell content description: “2 December: spent ₹1,250, 3 transactions”, using plurals.
  Minimum touch target 48dp; width is `weight(1f)` with `aspectRatio(1f)`.
- Legend under the summary: “Less” + four swatches + “More”.

### Header and states

- Top app bar: “Calendar”. Below it, a month pill with chevrons, matching Home. A “Today”
  text button appears when the visible month is not the current month.
- Summary line: “Spent ₹28,000 in December 2026”, or “No spending recorded” when zero.
  The grid is always rendered for Content, even when the month is empty.
- Loading: centred spinner. Error: existing load-failed message. Empty: no accounts in the
  default currency → shared `ChiuEmptyState` with “Add account”, navigating to Accounts.
- Content always carries the whole month, including zero-spend days.

### Day sheet

- `ModalBottomSheet` titled with the full date, e.g. “2 December 2026”.
- Header stats: Spent and Net, both using `AmountText`; Net may be negative.
- Rows: category icon, label (`merchant ?: note ?: category name`; transfer legs show
  “Transfer out” / “Transfer in”), and a signed amount.
- Order: outflows and inflows interleaved by repository order, which is stable for a day.
- Empty day: “No transactions on this day.”
- Sheet is read-only; no navigation into the ledger from v1.

### Navigation and wiring

- `Calendar` becomes `@Serializable data class Calendar(val year: Int? = null, val month: Int? = null)`.
  Nulls mean “current month” for the dock entry.
- The dock opens `Calendar()`; Home's month pill opens `Calendar(year, monthValue)` for the
  month currently displayed.
- `DashboardScreen` gains `onOpenCalendar: (YearMonth) -> Unit`; the pill label becomes
  clickable while the chevrons keep changing months.
- `CalendarScreen` takes the optional initial month and calls `viewModel.openMonth(...)` in a
  `LaunchedEffect`; the view model owns all subsequent navigation.

### Domain model

New `domain/calendar/` (with README):

```kotlin
data class CalendarDay(
  val date: LocalDate,
  val spendMinorUnits: Long,
  val eventCount: Int,
)

data class CalendarMonth(
  val yearMonth: YearMonth,
  val currency: Currency,
  val days: List<CalendarDay>,   // every day of the month
  val monthSpendMinorUnits: Long,
  val maxDaySpendMinorUnits: Long,
)

object CalendarCalculator {
  fun build(
    yearMonth: YearMonth,
    currency: Currency,
    accounts: List<Account>,
    transactions: List<Transaction>,
  ): CalendarMonth
}
```

`build` filters to accounts in `currency`, buckets every transaction by date, sums spend with
`SpendingCalculator.isSpending`, and counts all transactions as events. No Android types.

`CalendarViewModel` combines accounts, transactions, categories, and preferences; exposes
`CalendarUiState` (Loading / Empty / Error / Content) and the selected month. Day-sheet rows
are derived on selection from the already-loaded transactions, not re-queried.

### Strings and a11y

- All copy in `strings.xml`; transaction counts use plurals.
- Day cells and sheet rows expose merged semantics with spoken dates and amounts, not just
  painted glyphs.
- The grid is reachable and scrollable; the screen fits one month without scrolling on a
  typical phone, but the column remains scrollable for font scaling.

## Tests first

Domain (`CalendarCalculatorTest`):

- `transaction_is_placed_on_its_correct_day`
- `same_day_spending_is_summed`
- `calendar_day_total_matches_the_ledger`
- `p2p_and_income_are_excluded_from_spend_but_count_as_events`
- `transfers_count_as_events_without_spend`
- `other_currency_accounts_are_excluded`
- `month_boundaries_and_leap_day_are_handled`
- `empty_month_returns_every_day_with_zero_spend`

UI (`CalendarScreenTest`, Robolectric):

- `tapping_a_day_opens_that_days_transactions`
- `empty_day_sheet_says_no_transactions`
- `month_arrows_change_the_visible_month`

## Out of scope / deferred

- Recurring transactions and reminders (Phase 8+/deliberate deferral).
- Per-day budget markers, payday markers, and salary overlays.
- Calendar currency switcher.
- Swipe between months, animations beyond the sheet.

## Left to the builder

- Exact heat alphas per level, cell padding, and dot size.
- Final copy for the summary, legend, and empty-day line.
- Whether the month pill is one large click target or only its label; the whole pill is
  preferred if chevrons remain separate 48dp targets.
- Sheet typography and divider treatment within the existing design system.
