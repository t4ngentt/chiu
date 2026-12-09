# ui/flow

The monthly Flow drill-down: income → outflow as a Sankey, with its data table.

- Reads the current `DashboardViewModel` state, so the period and currency always match
  Home and the total is repeated.
- The Canvas diagram is balanced (deficit/saved nodes) and capped at eight outflow
  categories; labels are thinned to avoid collisions.
- The summary and data table are the accessible equivalents.

Tests: `app/src/test/kotlin/com/chiu/finance/ui/flow/`.
