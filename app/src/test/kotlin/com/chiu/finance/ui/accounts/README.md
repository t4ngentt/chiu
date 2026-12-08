# test/ui/accounts

`AccountsViewModelTest` — fake `AccountRepository`, `StandardTestDispatcher`, and explicit
cases for empty state, balance mapping, form validation, create, edit, credit limit, and
archive.

Strings are not asserted: form failures are `AccountFormError` values, mapped to resources
in the UI.
