# core/money

`MoneyFormatter` is the **only** place that turns money into text.

- Input is `Long` minor units (paise for INR, cents for USD); never `Double`/`Float`.
- Currencies: `INR` (`₹`, Indian grouping) and `USD` (`$`, Western grouping).
- Grouping is selectable: `Grouping.INDIAN` (`₹1,00,000`) or `Grouping.WESTERN`
  (`$1,000,000`). Defaults come from the currency.
- Hidden minor units round half-up; shown minor units use exactly two decimals.
- Negative amounts render as `-₹1,23,456` / `-$1,234.56`.
- No FX conversion exists; each amount is in its own currency.

Tests: `app/src/test/kotlin/com/chiu/finance/core/money/MoneyFormatterTest.kt`.

Never format money outside this package; use `core/ui/AmountText` in screens.
