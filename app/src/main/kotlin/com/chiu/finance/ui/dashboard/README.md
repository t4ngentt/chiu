# ui/dashboard

The Home screen: one visual answer to "where did my money go?".

- `DashboardViewModel` combines accounts, transactions, categories, the selected period,
  and the selected currency into a `DashboardReport` plus a matching `FlowReport`.
- Month / Year / Custom periods, previous/next navigation, per-currency chips.
- Net-cash-flow hero, income/out/P2P totals, quick actions, account cards with sparklines,
  category bars with a drill-down dialog, a Vico trend, top merchants, and View-flow.
- Empty state links straight into Add account.

Tests: `app/src/test/kotlin/com/chiu/finance/ui/dashboard/`.
