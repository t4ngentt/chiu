# ui/categories

Manage the editable category catalog.

- `CategoryViewModel` groups top-level categories with their children, validates that a
  parent has the same kind, and persists ordering, icons, colours, and archiving.
- `CategoryScreen` offers add/edit/archive, a live mark preview, the shared 40-icon grid,
  the shared 10-colour palette, parent selection, and up/down ordering. It is reached from
  Settings.
- Categories are archived, never deleted, so transaction history keeps its labels.

Tests: `app/src/test/kotlin/com/chiu/finance/ui/categories/`.
