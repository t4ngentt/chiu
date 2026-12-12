# ADR-0007: Tag catalog and optional categories

- **Status:** Accepted
- **Date:** 2026-12-12
- **Supersedes:** the tag-storage decision in [ADR-0006](0006-organizing-model.md)

## Context

ADR-0006 stored tags as a pipe-delimited column on each transaction because there was no tag
management, colour, or icon. That trade-off is no longer valid: users now create and edit tags,
assign icons and colours, rename them, and expect history to follow. Categories also need to be
optional, so a transaction can be honestly uncategorized instead of being forced into “Other”.

## Decision

### Tags

- Promote tags to a `tags` table with `id`, `name`, optional `icon`, palette `color`, and
  `archived`.
- Link tags through `transaction_tags` and `saved_transaction_tags` join tables.
- Renaming or recolouring a tag is a one-row update; history resolves through the join.
- Archive, never hard-delete, so historical rows keep their labels. Restore is supported.
- No free-text tag entry: the picker is the only creation path.

### Categories

- `transactions.categoryId` and `saved_transactions.categoryId` become nullable.
- Reports bucket null ids into one “Uncategorized” total; budgets still require a real category.
- Categories keep the existing two-level hierarchy, archiving, ordering, and stable ids.

### Migration

- Schema v12 creates the three tag tables, rebuilds `transactions` and `saved_transactions`
  without the CSV columns, and converts every distinct CSV tag into a catalog row and joins.
- Existing categories are untouched. Fresh installs seed five starter categories (Food & Drink,
  Transport, Bills & Utilities, Shopping, Salary) and no tags.

### Presentation

- One shared 40-icon catalog and 10-colour palette serve categories and tags.
- History uses classification left / money right: a leading category mark and up to two inline
  tag marks plus `+N`. Icon-less entities fall back to a monogram or text pill.

## Consequences

- The v12 migration is a one-time table rebuild; tests must cover real v11 data.
- Tag deletion is not exposed; archiving is reversible.
- Delete-all must clear the tag tables and joins.
- Phase 9 owns the screenshot matrix and the broader mark audit; Phase 11 owns tag merge/reassign
  and bulk tag editing.
