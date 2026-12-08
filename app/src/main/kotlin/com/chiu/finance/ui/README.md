# ui

Compose screens, state, and the theme. Screens are thin: they render `UiState` and send
events to a ViewModel. No business rules live here.

| Package | Responsibility |
|---|---|
| `accounts/` | Account list, add/edit form, balances |
| `transactions/` | Quick-add transaction sheet |
| `settings/` | Currency and grouping preferences |
| `theme/` | Material 3 theme, colours, type |

Rules:

- Collect with `collectAsStateWithLifecycle`; never touch a repository from a composable.
- Money only through `core/ui/AmountText`.
- All user-facing text from `strings.xml`.
