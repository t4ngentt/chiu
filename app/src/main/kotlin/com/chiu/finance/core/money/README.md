# core/money

`MoneyFormatter` is the **only** place that turns money into text.

- Input is `Long` minor units; precision comes from `Currency.minorUnits` (0-4), so JPY
  (zero decimals) and KWD (three) work without formatter changes.
- Currencies are **data-driven**: `Currency` is a data class and `Currencies` is the single
  registry. Enabled today: INR (`₹`, Indian grouping) and USD (`$`, Western grouping).
- Adding a currency means constructing one and adding it to `Currencies.all`; never edit
  the formatter or `AmountText`. Persist by `code`, never by ordinal.
- Grouping is selectable per amount: `Grouping.INDIAN` (`₹1,00,000`) or `Grouping.WESTERN`
  (`$1,000,000`). The default comes from the currency.
- Hidden minor units round half-up; shown minor units use the currency's precision.
- No FX conversion exists; each amount is in its own currency.
- `MoneyParser` turns user input (symbols, grouping, decimals) into `Long` minor units;
  it rejects blank, negative, malformed, and overflowing input.

This package is pure Kotlin with no Android imports, so a future iOS/KMP client can reuse it.

Tests: `app/src/test/kotlin/com/chiu/finance/core/money/MoneyFormatterTest.kt`.

Never format money outside this package; use `core/ui/AmountText` in screens.
