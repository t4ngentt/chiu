# ADR-0002: Support INR and USD with selectable grouping

- **Status:** Accepted
- **Date:** 2026-12-08
- **Supersedes:** part of ADR-0001's "single currency" consequence, and locked decision 11

## Context

The original plan assumed a single currency, INR. The user wants INR and USD from the
start, with a choice between Indian lakh/crore grouping and Western thousands grouping.
The formatter and `AmountText` were already the only money-rendering path, so the change
is contained.

## Options considered

1. **One currency, INR.** Simplest, but wrong for the actual requirement.
2. **Currency per account, no conversion.** Each account and amount carries a currency.
   Totals are reported per currency. No exchange rates.
3. **Currency per account plus FX conversion.** Requires rate sources, historical rates,
   and a base currency. Out of scope for a local-only personal app in v1.

## Decision

- Add a `Currency` enum with `INR` and `USD`, each carrying a symbol and default
  `Grouping` (`INDIAN` for INR, `WESTERN` for USD).
- `MoneyFormatter.format(amountMinorUnits, currency, showMinorUnits, grouping)` accepts an
  optional grouping override, so the user can select either comma style.
- Amounts stay integer minor units (paise or cents, both two decimals).
- `AmountText` requires a `Currency`, so no screen can render money without one.
- Currency belongs on the **account** in the domain model. A transaction inherits its
  account's currency.
- **No FX conversion in v1.** Amounts are never converted; reports group totals by
  currency. A cross-currency total is not shown because it would be meaningless.

## Consequences

- Every money call site now names its currency; this is intentional.
- Adding a third currency later is enum + grouping + fixture work, not a redesign.
- Converting or netting across currencies requires a new ADR (FX rates, base currency,
  historical data). Do not fake it by summing minor units.
- The user-facing currency/grouping selector is a settings feature, not part of this
  slice; the formatter and state hook are ready for it.
