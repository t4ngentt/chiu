# ui/transactions

Quick-add transaction entry and history.

- `AddTransactionViewModel` — owns the form, defaults to today/first account/expense with no
  forced category, validates, and saves with a UUID v7. The open draft (fields, tags, date,
  transfer flags, favourite label) is persisted in `SavedStateHandle` and restored after process
  death with transient save/error state reset. It exposes the active tag catalog, toggles tag
  ids, and creates a tag inline (duplicate names select the existing tag).
- `AddTransactionHost` keeps the sheet composed while `sheetState.hide()` runs on programmatic
  save/delete/close, blocks dismissal mid-save, and shows the widget confirmation without
  waiting on animation. Snackbar/state commits happen before the hide finishes.
- `AddTransactionSheet` — amount-first field, expense/income chips, account chips, an optional
  category (including “No category”), a tag picker, date picker, and optional merchant/note.
  Saved-entry chips and date/tag pickers clear focus first; amount focus is requested once per
  opening after the sheet is visible (no delay), not on rotation or lock/unlock. “More details”
  expands at 180ms; date/tag/new-category picker visibility and the dirty-edit discard guard
  survive configuration changes.
- `TransactionsViewModel` + `TransactionsScreen` — grouped-by-day ledger, search across
  merchant/note/category/account, type filters, tag-id filters, and category/tag marks.
  Search, type filter and advanced filters are mirrored into `SavedStateHandle`; the filter
  sheet draft is `rememberSaveable`, has `imePadding()` and a sticky Clear/Apply row, and
  hides before applying. Selection mode/dialogs are saveable and the list resets to the top on
  criteria changes or active-tab reselect. Archived accounts are still named via
  `observeAllAccounts`.
- Categories and tags come from their Room catalogs; income/expense switches the visible
  category set. Tags used by history remain filterable even after archiving.

- Phase 15: search placeholder is “Search transactions”; tag chips live in Filters; active
  criteria show a context header with total/count/Clear; selected rows get a sage wash and
  selected semantics. Transfer rows open a read-only sheet whose Delete removes both legs
  atomically with Undo. Bulk categorize confirms, reports success/failure, and restores
  original categories on Undo. Add defaults to the most recently used active account, puts
  Category directly under Amount/Type, keeps date/account context visible, and moves
  classification into More details.
