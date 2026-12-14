# Chiu 1.0.2

A focused usability, security, and performance update.

## Money entry

- **Live grouping separators** while typing in every money field: transaction, onboarding,
  accounts, bills, budgets, goal contributions, reconciliation, and filters. Indian and
  Western grouping follow the user's Settings choice, including the widget express path.
- The raw value stays ungrouped, so parsing, saving, CSV export, and cursor editing are
  unchanged. Pasted symbols/commas are cleaned, fractions respect currency precision, and
  redundant leading zeroes collapse.
- Optional transaction fields (date, merchant, note, tags, favourite) are collapsed behind
  **More details** for new entries; editing or applying a template expands them.
- A visible **Select** action in Transactions replaces long-press-only bulk selection;
  selection labels and mixed-kind categorization are guarded.
- **New category** can be created directly from the entry sheet; Save is disabled until the
  category is persisted and selected.
- Active filters now show a “Clear N filters” chip, and a filtered-empty list says “No
  matching transactions” instead of implying the ledger is empty.
- A quiet “No recurring bills yet / Add bill” row on Home makes the first bill reachable.
- The widget switches to a compact two-line layout at narrow/large-text sizes and raises
  its minimum cell height.
- Saving a transaction gives a subtle haptic confirmation.

## Security

- The widget quick-add intent now carries a per-install random token; a forged public
  extra is ignored.
- CSV text starting with `=`, `+`, `@`, tab, or CR is neutralized against spreadsheet
  formula injection; negative numbers remain numeric.
- “Delete all data” also removes the local crash log.
- The biometric prompt is cancelled on activity destroy.
- `DatabaseKeyManager.deleteKey()` is test-only (`internal`).
- A user whose device credential was removed can still turn off the biometric lock.
- The debuggable `chiu-debug.apk` is no longer tracked in the public repo; distribute only
  the signed release artifacts. Older tags still contain the historical file.

## Performance

- Report/filter/aggregation flows run on `Dispatchers.Default`; the UI collector stays on
  Main.
- Screen-scoped flows use `WhileSubscribed`; the add sheet only collects its option lists
  while open; Bills is collected only on Home.
- Startup no longer blocks up to 750 ms on DataStore; a short loading surface holds until
  the first preference emission, fail-closed.
- Search is debounced by 150 ms.
- CSV export writes entries directly into the zip instead of retaining every CSV string.
- Transactions share one Room feed instead of subscribing three times.
- Widget refresh no longer runs on every normal app launch.
- `versionName` 1.0.2, `versionCode` 3.
