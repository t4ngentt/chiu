# ui/navigation

The floating pill dock.

- Four destinations: Home, Transactions, Plan (Budgets), Calendar, plus quick-add.
- One measured tonal pill glides behind the active destination (`ChiuMotion.tab`, one moving
  indicator). Inactive items stay 48dp and keep content descriptions; active items merge the
  label and expose `Role.Tab` + `selected` semantics.
- Re-tapping the active destination is meaningful: Calendar jumps to today; Home, Transactions
  and Plan reset their scroll to the top.
- Navigation switches tabs by replacing the top-level back-stack entry, so the dock never grows
  an unbounded history. System back from a non-Home root tab returns Home.
- Root/detail transitions use explicit Navigation 3 specs from `ui/motion/ChiuMotion.kt`: 220ms
  push / 160ms pop with a 24dp shift; root tabs crossfade at 120ms with no slide.
- Snackbars sit above the measured dock clearance (`DockMetrics.snackbarBottomPadding`) with
  `navigationBarsPadding()` and `imePadding()`; stale confirmations are dismissed before a new
  one is shown.
