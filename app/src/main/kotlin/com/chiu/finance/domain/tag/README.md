# domain/tag

User-owned, cross-cutting transaction labels.

- `Tag(id, name, icon, color, archived)`: no kind, no parent, no manual order.
- Tags are optional and many-to-many with transactions (the join lives in `data/tag`).
- Archiving hides a tag from pickers while keeping it on history; restore reverses it.
- `TagRepository` is the contract; the data layer implements it.
- `TagPalette` owns the fixed 10-colour order shared with categories.

No Android imports.
