# Architecture decision records

Append-only. Supersede an old record; never rewrite one.

| ADR | Decision |
|---|---|
| [0001](0001-stack.md) | Native Android stack, AGP 9, JDK 21, compile/target SDK 36 |
| [0002](0002-multi-currency.md) | INR + USD, selectable grouping, no FX conversion in v1 |
| [0003](0003-extensible-currencies.md) | Currencies are a data-driven registry, not an enum; pure-Kotlin money core |
| [0004](0004-visualization-first.md) | Visualization-first, premium UI governed by `docs/DESIGN.md` |
| [0005](0005-transfers.md) | Transfers are two linked legs with a shared group id, written atomically |
| [0006](0006-organizing-model.md) | Editable categories, a denormalized tag column, and saved templates |
| [0007](0007-spending-classification.md) | Expenses carry Spend/P2P; self-transfers stay two-leg transfers |
| [0008](0008-reporting-charts-dock.md) | Report periods/calculators, Vico charts, Home dock, Quiet Ledger tokens |
| [0009](0009-budgets-goals.md) | Per-currency recurring budgets, safe-to-spend, and goal contributions |
| [0010](0010-tag-catalog.md) | Tag catalog with joins, optional categories, and mark rules |
| [0011](0011-database-encryption.md) | SQLCipher at rest with a Keystore-wrapped random passphrase |
| [0012](0012-phase-15-global-copy-depth-guardrails.md) | Global-neutral copy (localized vocabulary deferred), Phase 15 depth deferrals, guardrails, Live Updates policy |

Write an ADR before changing a locked decision, adding a dependency or permission, changing
the money representation, or choosing database encryption.
