# Chiu — Design Direction

Visualization-first, premium, refined, approachable, scannable. This document makes those
words concrete so every screen can be judged against them.

## Intent

A person should understand their month in **under five seconds** without reading a table.
Numbers are the detail; shape is the story.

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

- Neutral base + **one** accent. Semantic positive/negative/warning colours are separate.
- Never encode meaning by colour alone — pair with text, icon, or shape.
- AA contrast in light and dark. Dark mode is a first-class theme, not an inversion.
- Charts use a 5–7 colour categorical palette that is colour-blind safe; beyond that,
  group into "Other".

## Layout & spacing

- 4dp grid, 8dp rhythm. Screen padding 16dp; card radius 12–16dp.
- Prefer separators and spacing over shadows. At most two elevation levels.
- Cards are scannable blocks: label, hero value, trend, caption. No nested cards.
- Money never truncates. If it does not fit, reduce the type scale, never the information.

## Charts

| Type | Use |
|---|---|
| Sparkline | Inline trend in a KPI card |
| Line / area | Spending trend over time, overall and per category |
| Bar | Category comparison, top merchants |
| Donut | Composition of a total (max 5 slices + Other) |
| Progress ring / bar | Budget and goal progress |
| Calendar heatmap | Daily debit intensity (Phase 7) |

Rules:

- Bars always start at zero. Line charts may use a non-zero baseline only with a clear label.
- No 3D, no dual axes, no chartjunk, no drop shadows under lines.
- Direct-label where possible; legends only when necessary.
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

## Motion

- 150–250ms, ease-out, no bounce. Motion explains a change; it never decorates.
- Respect reduced motion. Haptic feedback only for confirmation or destructive actions.

## Copy

- Plain, specific, non-judgmental. "₹12,400 left this month", not "You're overspending!".
- Empty states say what to do next. Errors say what happened and how to recover.

## Anti-patterns

- Chartjunk, gradients everywhere, more than one accent.
- Tiny grey text, mystery icons, truncated money, colour-only meaning.
- Four equally loud cards with no hierarchy.
- Charts that require a legend and a caption to be understood.

## How this is enforced

- Phase 5 is visualization-first: the chart component system ships before the reports.
- Screenshot tests cover light, dark, privacy, and empty states.
- UI review checks this document, not taste.
