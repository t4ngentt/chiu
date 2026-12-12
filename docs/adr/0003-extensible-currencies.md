# ADR-0003: Data-driven currencies, not an enum


- **Status:** Accepted
- **Date:** 2026-12-08
- **Supersedes:** the `Currency` enum in ADR-0002

## Context

ADR-0002 added INR and USD as an enum. The intent is broader: keep the money layer open to
more currencies as needed, without touching the formatter, `AmountText`, or every call site
each time. Currencies also differ in precision: JPY has no minor unit, KWD has three.

## Decision

- `Currency` is a **data class**: `code`, `symbol`, `minorUnits` (0-4), `defaultGrouping`.
- `Currencies` is the **single registry**. Adding a currency means constructing one and
  adding it to `Currencies.all`; no formatter or UI change.
- `MoneyFormatter` derives precision from `currency.minorUnits`; nothing hardcodes `100`.
- Persist currencies by **`code`** (`"INR"`), never by ordinal or display name.
- Only INR and USD are enabled today. No other currency is added speculatively.
- Shared money logic is **pure Kotlin** with no Android imports. A future iOS/KMP client
  could reuse it. No iOS work is planned now.

## Consequences

- Adding EUR/GBP/JPY later is data plus tests, not a refactor.
- Precision is correct per currency: zero-decimal currencies render without a decimal point.
- Unknown persisted codes can be detected (`Currencies.byCode` returns null) rather than
  silently falling back to a wrong symbol.
- Still no FX conversion; cross-currency totals remain per currency (ADR-0002).
