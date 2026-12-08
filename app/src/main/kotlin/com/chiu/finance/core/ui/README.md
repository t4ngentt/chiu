# core/ui

`AmountText` is the **only** component allowed to render money.

- Requires a `Currency`; delegates all formatting to `core/money/MoneyFormatter`.
- `hidden = true` blurs the value on API 31+ and masks it (`₹••••••` / `$••••••`) on
  API 26-30.
- Hidden amounts are removed from accessibility semantics ("Amount hidden") so TalkBack
  does not read the real value.
- `LocalGrouping` carries the app-wide grouping override; `AmountText` falls back to the
  currency's default when it is null.

Tests: `app/src/test/kotlin/com/chiu/finance/core/ui/AmountTextContentTest.kt`.
Previews: `AmountTextVisiblePreview`, `AmountTextHiddenPreview`, `AmountTextUsdPreview`.
