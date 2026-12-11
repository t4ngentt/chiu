# domain/preferences

App-wide preferences, pure Kotlin.

- `UserPreferences(defaultCurrency, groupingOverride, themeMode, onboardingCompleted, privacyMode)`.
- `groupingOverride == null` means automatic: INR → Indian, USD → Western.
- `themeMode == null` means follow the system (existing installs before the appearance setting).
- `privacyMode` masks every `AmountText`; `bootstrapPrivacyMode(null)` fails closed so a
  cold start never flashes balances before DataStore loads.
- `PreferencesRepository` is the contract; the data layer implements it.

No Android imports.
