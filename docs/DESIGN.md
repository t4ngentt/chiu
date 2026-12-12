# Chiu — Design Direction

Visualization-first, premium, refined, approachable, scannable. This document makes those
words concrete so every screen can be judged against them. The evidence, sources, palette
ratios, and rationale live in [`DESIGN_RESEARCH.md`](DESIGN_RESEARCH.md).

## Intent

A person should understand their month in **under five seconds** without reading a table.
Numbers are the detail; shape is the story.

## Chosen language: Quiet Ledger

Warm paper in light, deep ink in dark, one green family with three tones, editorial type.
Premium comes from hierarchy, spacing, and restraint — not decoration.

- **Type:** bundled **IBM Plex Sans** (Regular/Medium/SemiBold, OFL), tabular numerals for every money value.
- **Light:** background `#F6F3EC`, surface `#FFFFFF`, ink `#121A17`, primary `#0F6B57`,
  forest `#103B32`, sage `#E7F0EA`.
- **Dark:** background `#0E1116`, surface `#161A21`, ink `#ECEAE4`, primary `#5FD3BC`.
- **Semantics:** negative `#B3402F` light / `#F08A7A` dark; never colour alone.
- All measured contrast ratios, the categorical chart palette, and the rationale live in
  [`DESIGN_RESEARCH.md`](DESIGN_RESEARCH.md).

## Principles

1. **Show the shape before the number.** Lead with a chart, sparkline, or progress ring;
   put the exact amount next to it, not instead of it.
2. **One question per screen.** Dashboard answers "where did it go?"; accounts answer
   "what do I have?"; calendar answers "what happened when?".
3. **Scannable hierarchy.** Big number → trend → breakdown → transaction detail. Never
   four equally loud elements.
4. **Quiet chrome, loud data.** Muted surfaces, restrained colour, generous whitespace.
   The data is the only thing allowed to be visually loud.
5. **Approachable, never judgmental.** "No spending yet" not "You failed your budget".
6. **Premium through restraint.** Fewer colours, fewer borders, fewer icons, better type.
   Premium is consistency, not decoration.
7. **Accessible by default.** Contrast, font scaling, touch targets, and text alternatives
   are part of the design, not a later pass.

## Typography

- One sans family. No novelty fonts. Material 3 type scale as the base.
- **Tabular numerals for every money value**, so columns and cards align. Proportional
  numerals only in prose.
- Minimum body size 14sp; line height 1.4–1.5×.
- Scale: display 32–40sp, headline 24–28sp, title 18–20sp, body 14–16sp, label 12–14sp.
- Numbers get more weight than labels; labels are muted and smaller.

## Colour

- **Emerald Editorial:** one green family, three tones.
  - **Forest** for the single hero/brand surface (`#103B32` light).
  - **Emerald** for action and signal (`#0F6B57`).
  - **Sage** for washes, selected states, and icon halos (`#E7F0EA`).
- **One forest content surface per screen.** The dock's active pill is navigation chrome and
  does not count as content.
- **Sage stays under ~20% of the viewport.** It is a wash, never a slab.
- **No green-on-green.** Cream text on forest, ink or emerald on sage, measured pairs only.
- **Numbers stay ink**, except cream on the forest hero. Colour never changes a number's
  meaning without a sign or label.
- **Outlines:** `outline` is for interactive borders and meets 3:1; `outlineVariant` is for
  decorative dividers only.
- Neutral base + one green family. Semantic positive/negative/warning colours are separate.
- Never encode meaning by colour alone — pair with text, icon, or shape.
- AA contrast in light and dark. Dark mode is a first-class theme, not an inversion; it keeps
  its deep-ink surfaces and precise emerald rather than becoming uniformly green.
- Charts use a 5–7 colour categorical palette that is colour-blind safe; beyond that,
  group into "Other".
- **Appearance:** Light / System / Dark, editable in Settings. New installs will default to
  Light when Phase 8.5 onboarding ships; existing installs keep following the phone.

## Brand mark

The launcher mark is a **sparrow-shaped “C”** in signature green `#0E6B5C` on paper
`#F6F3EC`; it ships as an adaptive icon with a monochrome layer for themed icons. Android 12+
places the green mark on a paper badge over the emerald splash. The brand asset also ships as a
transparent rounded square with a 3px white outline. Keep the silhouette one shape: no
letterforms, gradients, or detail that disappears at 48dp.

## Layout & spacing

- 4dp grid, 8dp rhythm. Screen padding 16dp; **card radius 20dp**.
- Cards are white blocks on warm paper; never beige-on-beige. Progress tracks use the sage
  track token in light and `surfaceContainerHigh` in dark, not the card surface.
- Prefer separators and spacing over shadows. Soft shadows only for the floating dock, the
  quick-add button, and the hero card.
- Cards are scannable blocks: label, hero value, trend, caption. No nested cards.
- Money never truncates. If it does not fit, reduce the type scale, never the information.

## Navigation & quick add

- **Floating pill dock**, 16dp above the gesture area, 20–24dp radius, with four
  destinations: Home, Transactions, Budgets, Calendar. Targets are 48dp; gesture-nav inset
  is required.
- The active destination expands into a filled pill with **icon + label**; inactive items are
  icon-only but always have an accessibility label. Never icon-only without a name.
- **Four destinations only** — Home, Transactions, Budgets, Calendar. The monthly Sankey is
  **not a tab**; it opens from a "View flow" card on Home. Five tabs plus a quick-add button
  is too crowded on a phone.
- A circular **+** at the dock's trailing edge (or centred) opens quick-add from anywhere.
  It adds a **transaction**, not an account; adding an account is secondary on Accounts.
- The dock is persistent. It may hide for the keyboard, never for scroll.
- No glass/blur in v1: contrast and performance matter more than the effect.
- Quick actions under the hero: **Add expense, Add income, Transfer, Reconcile** — the four
  things a manual tracker actually does.

## Reference teardown

- **Balancebook:** oversized display type, segmented ranges (`W · M · 3M · 6M · Y · ALL`),
  soft off-white canvas, floating dock. Take all of it. Its Sankey cashflow diagram is
  beautiful but hard to read precisely — defer it as a post-1.0 experiment, never the main
  chart.
- **Minimal finance mock:** hero balance card, quick-action row, account cards, clean
  transaction rows, floating circular **+**. Take all of it; replace its gradient card with
  our accent surface to stay inside Quiet Ledger.
- **DirectLending reference:** not reviewed — the URL returned an HTML block page, not an
  image.

## Charts

| Type | Use |
|---|---|
| Sparkline | Inline trend in a KPI card |
| Line / area | Spending trend over time, overall and per category |
| Bar | Category comparison, top merchants — sorted descending, horizontal on mobile |
| Donut | Composition with **2–3 parts only**; otherwise sorted bars or 100% stacked bar |
| Sankey | Category-wise monthly flow on a dedicated **Flow** screen; exploration, not comparison |
| Progress ring / bar | Budget and goal progress |
| Calendar heatmap | Daily debit intensity (Phase 7) |

Rules:

- Bars always start at zero. Line charts may use a non-zero baseline only with a clear label.
- No 3D, no dual axes, no chartjunk, no drop shadows under lines.
- **One hero number per screen**; no competing totals above the fold.
- **Repeat the period and total on every drill-down.** Never require the user to remember a
  number from the previous screen.
- A sparkline sits beside every balance and category row; it is the cheapest trend cue.
- Direct-label series and bar tips. Delete legends and gridlines where possible.
- A chart's title states its takeaway ("Dining up 18% vs. your 3-month average"), not just
  its metric name.
- **Sankey is a drill-down, not the default.** Home shows a "View flow" card; the Flow screen
  shows income → categories for one month, with labelled nodes/ends and a data-table
  fallback. Tap a flow to filter the transactions behind it.
- Empty states do three jobs: say what will appear, teach the feature, offer one action.
- Trust is rendered, not claimed: "your data stays on this device", tap-through from any
  total to its source transactions, and delete-all-data in Settings.
- Every chart has a title, timeframe, empty state, and an **accessible text summary**
  plus a data-table alternative for screen readers.
- Animation 150–250ms, purposeful, and disabled when the system requests reduced motion.
- **Privacy mode masks chart values and axis labels too**, not only text.

## Core components

- **KpiCard** — label, `AmountText` hero value, delta, sparkline.
- **ChartCard** — title, timeframe selector, chart, caption.
- **CategoryRow** — icon, name, proportional bar, amount.
- **BudgetRing** — spend vs cap, with the remaining amount in the centre.
- **EmptyChart** — a designed empty state with one clear next action.
- **FloatingDock** — four destinations + quick-add; active pill expands.
- **QuickAddFab** — circular accent button; opens transaction entry.
- **HeroBalanceCard** — one amount, label, comparison, optional sparkline.
- **RangeSegmentedControl** — `W / M / 3M / 6M / Y / ALL`.
- **QuickActionRow** — expense, income, transfer, reconcile.
- **TransactionRow** — category mark, merchant, time, tabular amount.
- **SankeyFlow** — monthly income → categories, labelled ends, tap-to-filter, accessible table.

## Category & tag marks

- **Classification left, money right.** The leading 36dp disc is the category; tag marks sit
  inline after the account · category supporting line. Nothing stacks under the amount.
- Category disc: 36dp, colour at 16% alpha, 19dp glyph. No icon → a one- or two-letter
  monogram; no category → a neutral `#737373` disc with a dash.
- Tag marks: 18dp discs, at most two visible, then `+N`. No icon → a tinted text pill with
  `onSurface` text.
- Glyph tone is contrast-adjusted (darker in light, lighter in dark) to clear 3:1 against the
  disc. Colour is never the only cue: the shape or the entity name carries the meaning.
- The category mark is decorative next to its name. Tag marks announce “`name` tag”; overflow
  announces “`N` more tags”.
- Privacy mode masks money only. Marks stay visible.

## Motion

- 150–250ms, ease-out, no bounce. Motion explains a change; it never decorates.
- Respect reduced motion. Haptic feedback only for confirmation or destructive actions.

## Copy

- Plain, specific, non-judgmental. "₹12,400 left this month", not "You're overspending!".
- Empty states say what to do next. Errors say what happened and how to recover.

## Anti-patterns

- Chartjunk, gradients everywhere, more than one green family.
- Tiny grey text, mystery icons, truncated money, colour-only meaning.
- Four equally loud cards with no hierarchy.
- Charts that require a legend and a caption to be understood.
- Sankey, tree-map, or 3D as the **default** chart: the Sankey lives on its own Flow screen.
- Glassmorphism/blur in the dock: worse contrast and performance for no information gain.
- Icon-only navigation without accessibility labels.

## Verification

- **5-second test:** can someone say where the money went without scrolling?
- **Squint test:** is the intended hero the only thing that stands out?
- **Grayscale test:** does every chart still make sense with colour removed?
- **Contrast:** 4.5:1 text, 3:1 non-text, in both themes.
- **Screenshot matrix:** light / dark / privacy / empty, per screen.
- **Reconcile:** dashboard totals match the ledger exactly.

## How this is enforced

- Phase 5 is visualization-first: the chart component system ships before the reports.
- Screenshot tests cover light, dark, privacy, and empty states.
- UI review checks this document, not taste.
