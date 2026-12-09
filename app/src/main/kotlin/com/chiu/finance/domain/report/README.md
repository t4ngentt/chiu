# domain/report

Pure-Kotlin reporting math for the dashboard and Flow screen.

- `ReportPeriod` — closed Month / Year / Custom ranges; custom includes both boundaries.
- `ReportCalculator` — per-currency totals, month-over-month deltas, category breakdowns
  with per-category trends, top merchants, account sparklines, zero-filled buckets, and
  LTTB downsampling.
- `FlowCalculator` — balanced income → outflow Sankey model with deficit/saved balancing,
  an eight-category cap, an accessible summary, and data-table rows.

Rules: spending always comes from `SpendingCalculator`; totals are never mixed across
currencies; a previous period with no data produces no delta.

Tests: `app/src/test/kotlin/com/chiu/finance/domain/report/`.
