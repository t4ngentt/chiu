# ui/tags

Manage the optional tag catalog.

- `TagViewModel` combines the catalog with usage counts, separates active and archived rows,
  validates names case-insensitively, and saves UUID v7 ids for new tags.
- `TagScreen` lists active tags with their mark and “Used on N transactions”, with a
  collapsible archived section and Restore.
- `TagEditorSheet` is shared with the transaction picker: name, optional icon, palette colour,
  and a live `TagMark` preview.
- Tags are archived, never deleted; history keeps its labels.

Tests: `app/src/test/kotlin/com/chiu/finance/ui/tags/`.
