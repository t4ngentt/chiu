# data/saved

Persistence for saved transaction templates.

- `saved_transactions` holds the template fields (category id is nullable).
- `saved_transaction_tags` joins a template to the tag catalog.
- A repeat creates a normal `transactions` row; templates do not affect balances.
- Schema v12 rebuilds the table without `tagsCsv` and migrates old tag text into joins.

Tests: `app/src/test/kotlin/com/chiu/finance/data/saved/`.
