# domain/preferences

App-wide preferences, pure Kotlin.

- `UserPreferences(defaultCurrency, groupingOverride)`.
- `groupingOverride == null` means automatic: INR → Indian, USD → Western.
- `PreferencesRepository` is the contract; the data layer implements it.

No Android imports.
