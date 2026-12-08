# ADR-0004: Visualization-first, premium UI

- **Status:** Accepted
- **Date:** 2026-12-08

## Context

A finance tracker can easily become a ledger with charts bolted on. The product intent is
the opposite: the user should understand their money at a glance, and the app should feel
premium, refined, approachable, and scannable.

## Decision

- [`docs/DESIGN.md`](../DESIGN.md) is the visual source of truth: typography, colour,
  spacing, chart rules, components, motion, and copy.
- **Visualization first.** Phase 5 ships a chart component system (KPI card, chart card,
  sparkline, bar, donut, progress ring) before individual reports.
- Charts are first-class: every one has a title, timeframe, empty state, accessible text
  summary, and a data-table alternative.
- Premium is defined as restraint and consistency, not decoration.
- Privacy mode masks chart values and axis labels as well as text.
- Screenshot tests cover light, dark, privacy, and empty states.

## Consequences

- Vico is the chart library; charts read pre-aggregated data, never raw rows.
- Design work is scheduled in Phase 5 and polished in Phase 9, not "later".
- A UI review checks `DESIGN.md`; taste arguments are replaced by written rules.
- Chart accessibility is a requirement, which slightly increases component scope.
