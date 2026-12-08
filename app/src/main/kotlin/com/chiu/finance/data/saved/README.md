# data/saved

Persistence for saved transaction templates.

- `saved_transactions` holds the template fields, including `tagsCsv`.
- A repeat creates a normal `transactions` row; templates do not affect balances.
- Schema versions 7 (templates) and 8 (template tags) are exported and migrated.

Tests: `app/src/test/kotlin/com/chiu/finance/data/saved/`.
