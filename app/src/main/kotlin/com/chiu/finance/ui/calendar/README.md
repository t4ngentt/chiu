# ui/calendar

The finance calendar: one month of spending at a glance, plus a day sheet with every
transaction.

| Piece | Responsibility |
|---|---|
| `CalendarViewModel` | Owns the visible `YearMonth`, the default currency, and the `CalendarUiState`. Combines accounts, transactions, categories, and preferences; derives `CalendarRow`s once per transaction so the sheet never re-queries. |
| `CalendarScreen` | Renders Loading / Error / Empty / Content, the month grid, heat legend, and the modal day sheet. All copy comes from `strings.xml`. |

- **Spend** on the grid is `CalendarCalculator`'s spending total (P2P, income, and transfers
  excluded). **Events** include everything, which is why an income-only day gets a dot but
  no heat.
- `openMonth` exists because Navigation3 entries can be recreated; the screen applies the
  navigation month once per entry with `rememberSaveable`, so rotation keeps the month the
  user browsed to. `today()` handles a dock entry with no month argument.
- Money is formatted only through `AmountText`; day-cell accessibility strings use the same
  currency grouping.
- Previews:
  - `com.chiu.finance.ui.calendar.CalendarScreenKt.CalendarContentPreview` (light + dark)
  - `com.chiu.finance.ui.calendar.CalendarScreenKt.CalendarDaySheetPreview`

- Phase 15: the day sheet exposes “Add expense on {date}” (hides before opening Add on that
  date) and open bill occurrences in the month/currency appear as hollow day markers plus
  “Due” rows; empty days keep the add action.
