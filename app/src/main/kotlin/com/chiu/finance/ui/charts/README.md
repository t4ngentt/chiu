# ui/charts

The shared chart component system. Reports are composed from these; never ad-hoc.

- `KpiCard`, `ChartCard`, `CategoryBarRow`, `Sparkline`, `TrendChart` (Vico 2.4.4),
  `EmptyChart`, `DataTable`.
- Every card carries a plain-language takeaway; canvases carry it as a content description;
  `DataTable` is the accessible alternative and keeps money inside `AmountText`.
- Bars start at zero; the palette is a single accent, so charts survive grayscale.
- Sparklines and the Sankey are Canvas drawings; the line chart uses Vico.

Vico 2.4.4 is pinned because 2.5.x requires compileSdk 37 / AGP 9.1.
