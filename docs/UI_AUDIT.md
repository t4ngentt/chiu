# Chiu — UI Audit

Date: 2026-12-10. Scope: Dashboard, Budgets, Flow, Settings, Accounts, Transactions,
quick-add, dock. Reviewed by rendering the real screens as Compose previews at phone width
and comparing against Play-Store-grade finance apps.

## Verdict

The baseline was **functionally strong and visually prototype-grade**: hierarchy was right,
but type, surfaces, iconography, and control density read like a wireframe. The target is a
quiet, premium, scannable 4.5-star product — not decoration.

## Findings and fixes

| # | Severity | Finding | Fix |
|---|---|---|---|
| 1 | High | System Roboto gave no brand voice; labels were 11sp | Bundled **IBM Plex Sans** (3 weights, OFL), tabular numerals, 12sp label floor |
| 2 | High | Beige cards on beige background; almost no surface separation | White cards on warm paper; `surfaceVariant` reserved for tracks; 20dp card shape |
| 3 | High | Dark-mode progress tracks used `surfaceVariant == surface` → invisible | Split surface roles; tracks use `surfaceContainerHigh` |
| 4 | High | Letter badges (`BK`, `CC`, `F`) and wrong icon semantics | Single `ChiuIcons` family: real account/category/dock icons |
| 5 | High | Quick actions overflowed horizontally; fourth button clipped | Four equal icon tiles in one row |
| 6 | High | Sankey was a raw monochrome canvas with floating labels | Card framing, per-category colour, larger type, totals, data table card |
| 7 | Medium | Budget progress used Material's stop-dot indicator | Custom rounded progress bar |
| 8 | Medium | Dense inline budget metadata | Split spent/committed and goal-days into readable lines |
| 9 | Medium | Settings choices were chips — not scannable as settings | Radio cards with title + description |
| 10 | Medium | Transactions had five stacked chrome layers | Circular search, segmented type filter, compact summary |
| 11 | Medium | Dock targets were 44dp and lacked gesture-nav inset | 48dp targets + `navigationBarsPadding` |
| 12 | Medium | Home led with a generic “Home” app bar | “Your money” header + settings; month pill + segmented range |
| 13 | Low | Deprecated directional icons (RTL) | AutoMirrored back/chevron icons |
| 14 | Low | Empty states were plain text | Shared `ChiuEmptyState` with tonal icon + one action |
| 15 | Low | Generic Android robot launcher icon | Chiu ledger-stroke icon, emerald adaptive background, splash |
| 16 | Medium | Sankey was monochrome with floating labels and no frame | Card, per-category colour, 12sp labels with amounts, in/out totals, data-table card |
| 17 | Low | Empty states were plain text blocks | Shared `ChiuEmptyState` with tonal icon and one action |
| 18 | Low | Settings preview card collapsed to its content width | Full-width preview card |
| 19 | Low | Launcher/splash still template | Emerald adaptive icon and splash background |

## Verification

- `testDebugUnitTest` — **245 tests**, green (2026-12-10).
- `assembleDebug` — green; debug APK produced.
- `lintDebug` — **0 errors, 24 warnings** (dependency-update suggestions and unused legacy
  strings; no correctness findings).
- Compose previews rendered at phone width for Home, Budgets, Flow, Settings, the account
  empty state, the transaction row, and the dock. Dark variants for Home and Flow were
  reviewed after fixing the preview harness to paint the theme background; surfaces, text,
  segmented controls, progress bars, and chart links all remain legible.
- Toolchain: Gradle 9.1.0, AGP 9.0.1, JDK 21, compile/target SDK 36.

## Still recommended (Phase 9)

- Roborazzi screenshot matrix: Home/Flow/Budgets/Transactions in light, dark, empty, privacy.
- Formal contrast + grayscale audit of every chart.
- Motion pass: dock selection, sheet transitions, number changes; reduced-motion support.
- Privacy mode blurring on charts and axis labels.
- Long-content stress tests at 320dp and 200% font scale.
- Tablet/foldable layout (two-pane reports).

## Design rules reinforced

- One accent, one icon family, one money component.
- Cards are white blocks, not beige panels.
- A control must earn its vertical space; chrome above a list should collapse.
- Premium is type, spacing, and restraint — not gradients or shadows.
