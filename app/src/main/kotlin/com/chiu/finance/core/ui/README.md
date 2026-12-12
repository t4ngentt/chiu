# core/ui

`AmountText` is the **only** component allowed to render money.

- Requires a `Currency`; delegates all formatting to `core/money/MoneyFormatter`.
- `hidden` defaults to `LocalPrivacy.current`; the local itself defaults to `true` so a
  host that has not loaded the stored preference fails closed.
- When hidden, the value blurs on API 31+ with a radius scaled to the rendered type size
  (8–32dp) and an unbounded edge treatment, and masks it (`₹••••••` / `$••••••`) on API 26-30.
- Hidden amounts are removed from accessibility semantics ("Amount hidden") so TalkBack
  does not read the real value.
- `LocalPrivacy` carries the app-wide mask state, provided at the activity root from the
  persisted preference. `LocalPrivacyToggle` carries the one hide/reveal action, provided
  by `MainNavigation`; `PrivacyToggleButton` is the shared top-bar eye.
- `LocalGrouping` carries the app-wide grouping override; `AmountText` falls back to the
  currency's default when it is null.

Tests: `app/src/test/kotlin/com/chiu/finance/core/ui/AmountTextContentTest.kt`,
`AmountTextPrivacyTest.kt`, `PrivacyToggleButtonTest.kt`.
Previews: `AmountTextVisiblePreview`, `AmountTextHiddenPreview`, `AmountTextUsdPreview`.
