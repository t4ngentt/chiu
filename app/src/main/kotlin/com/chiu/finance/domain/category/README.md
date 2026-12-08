# domain/category

The category catalog used by transactions.

- `Category(id, name, kind)`; `CategoryKind` is expense or income.
- Phase 2 uses a static `Categories` catalog. Phase 3 replaces it with a user-editable table.
- Transactions store only `categoryId`, so the catalog can change without touching the
  transaction schema.
