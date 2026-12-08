# core/money

`MoneyFormatter` is the **only** place that turns money into text.

- Input is `Long` paise (integer minor units); never `Double`/`Float`.
- Indian grouping: `₹1,00,000`, `₹1,00,00,000`.
- Hidden paise round half-up; shown paise use exactly two decimals.
- Negative amounts render as `-₹1,23,456`.

Tests: `app/src/test/kotlin/com/chiu/finance/core/money/MoneyFormatterTest.kt`.

Never format money outside this package; use `core/ui/AmountText` in screens.
