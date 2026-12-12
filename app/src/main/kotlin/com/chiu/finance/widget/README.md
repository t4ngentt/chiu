# widget

The home-screen quick-add widget.

- `ChiuQuickAddWidget` renders a 2×1 emerald card with the green sparrow-C and one tap target.
  Tapping launches `MainActivity` with a Glance `ActionParameters` extra.
- `QuickAdd` owns the extra name and the consume-once contract. `MainActivity` consumes it in
  `onCreate`/`onNewIntent`, opens the transaction sheet, and removes the extra so recreation
  does not open it twice.
- `ChiuWidgetReceiver` is the manifest receiver; `res/xml/chiu_widget_info.xml` configures the
  cell size and loading layout.
- No database access happens in the widget; the sheet is the only writer.

Tests: `app/src/test/kotlin/com/chiu/finance/widget/QuickAddTest.kt`. Instrumented creation is a
device smoke item for Phase 10.
