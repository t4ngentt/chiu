# domain/saved

Reusable transaction templates for quick repeat entry.

- A `SavedTransaction` stores account, category, amount, type, merchant, note, and tags.
- `toTransaction(id, date)` produces a normal transaction for today; the template is never
  a second source of financial truth.
- Only expenses and income can be saved; transfers are rejected.

Tests: `app/src/test/kotlin/com/chiu/finance/domain/saved/`.
