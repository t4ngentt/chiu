# ADR-0006: Phase 3 organizing model

- **Status:** Accepted
- **Date:** 2026-12-09

## Context

Phase 3 replaces the static category catalog with user-editable data, adds tags, saved
entries, merchant autocomplete, and bulk categorize. The app is single-user and local-only,
so the simplest correct model beats a normalized design built for multi-user sync.

## Decision

### Categories

- A `categories` Room table is seeded from the existing static catalog **using the same
  stable ids** (`food`, `salary`, ...). Transactions already stored only the id, so no
  transaction migration is needed.
- `parentId` makes subcategories; `archived` hides a category from entry without deleting
  history; `sortOrder` drives ordering.
- `icon` is a small semantic key mapped to Material icons in the UI, and `color` is a hex
  string. Both are data, not enum ordinals.
- Archiving, not deletion, is the only removal path for a category in use.

### Tags

- Tags are stored as a **pipe-delimited column on the transaction** rather than separate
  tag and join tables.
- Rationale: one user, local data, every transaction is already loaded for the list, and
  tag filtering is a cheap in-memory check. This avoids a join and a second migration path
  for an app with no sync.
- Trade-off: renaming a tag means rewriting rows, and there is no global tag entity. If
  tags gain management, colours, or cross-device sync, promote them to tables via a new ADR
  and migration.

### Saved entries

- `saved_transactions` stores a template (account, category, amount, type, merchant, note,
  tags). Repeating one creates a normal transaction on today's date; the template is never
  a second source of financial truth.
- Transfers cannot be saved as templates.

## Consequences

- Schema versions 5–8 add categories, tags, saved templates, and template tags, each with a
  migration and exported schema.
- `Categories` remains as the seed and fallback catalog; UI and ViewModels read the table.
- Bulk categorize updates `categoryId` for selected ids in one SQL query.
- Merchant autocomplete is a `GROUP BY merchant` query over the ledger, not a separate
  merchant table yet.
