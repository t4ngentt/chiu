# core

Shared primitives used across features. Nothing here may depend on a feature package.

| Package | Responsibility |
|---|---|
| `money/` | The single money formatter |
| `ui/` | The single money-rendering composable |

Rule: dependencies point inward. `core` depends on the Android/Compose libraries and on
nothing app-specific.
