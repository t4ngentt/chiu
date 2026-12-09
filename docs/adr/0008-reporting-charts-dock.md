# ADR-0008: Reporting model, charts, and the Home dock

- **Status:** Accepted
- **Date:** 2026-12-10

## Context

Phase 5 turns the ledger into answers: where money went, how the month compares, and how
income flows into spending. The visual language is governed by `DESIGN.md`, Vico is the
locked chart library, and the app must stay on `compileSdk 36` until AGP supports 37.

## Decision

### Reporting math

- `ReportPeriod` is a closed range: `Month`, `Year`, or `Custom`. `Custom` includes both
  boundaries and rejects an inverted range.
- `ReportCalculator` builds a `DashboardReport` per currency from the same account and
  transaction data the UI already observes. **No FX**: totals are never added across
  currencies.
- Spending numbers always come from `SpendingCalculator`. Income is summed separately;
  P2P is surfaced as excluded; transfers are ignored.
- Month-over-month comparison is `null` when the previous period has no transactions, so
  the UI never presents a fake baseline.
- Trend buckets are daily for periods up to 62 days and monthly otherwise, zero-filled so
  sparse data stays continuous. Series longer than 40 points are downsampled with
  Largest-Triangle-Three-Buckets, preserving the first/last points and peaks.
- Every category carries its own trend for the same period; the drill-down dialog repeats
  the period and category total.
- `FlowCalculator` builds a balanced income → outflow Sankey: a deficit becomes a source, a
  surplus becomes a "Saved" sink, and at most eight outflow categories are shown (the rest
  collapse into "Other"). It exposes a text summary and a data-table row per link.

### Charts and screens

- Vico **2.4.4** is used for the line trend. 2.5.x requires compileSdk 37 / AGP 9.1, so it
  is intentionally held back. Sparklines and the Sankey are Compose `Canvas` drawings
  because they need no axes and the Sankey is not a Vico chart type.
- The chart component system lives in `ui/charts`: `KpiCard`, `ChartCard`, `CategoryBarRow`,
  `Sparkline`, `TrendChart`, `EmptyChart`, `DataTable`.
- Every chart card shows a plain-language takeaway and a data-table/accessible equivalent.
  Canvas charts carry the summary as their content description.
- Home is the start destination. The floating dock has four destinations (Home,
  Transactions, Budgets, Calendar) plus quick-add; the active destination expands into a
  labelled pill. Budgets and Calendar are honest placeholders until Phases 6–7.
- The quick-add sheet is hosted once at the navigation root, so it works from every screen
  and placeholder.
- `Theme.kt` now carries the Quiet Ledger palette (warm paper/deep ink, one emerald accent)
  and full Material surface-container roles. The system sans with tabular numerals is the
  approved fallback until IBM Plex Sans is bundled.

## Consequences

- The dashboard reconciles with the ledger by construction and excludes P2P/income/transfers
  from spending.
- Adding a report means composing the chart components and reusing the calculators; it must
  never sum expenses directly.
- Vico cannot be bumped until the AGP/compileSdk ceiling moves.
- Screenshot tests (light/dark/empty) and privacy-mode chart masking remain open; privacy
  is Phase 9. A dark-mode emulator pass and a manual Flow/Home pass were used for this
  slice.
- Budgets/Calendar placeholders are explicit, not dead screens; their phases replace them.
