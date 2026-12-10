# data/preferences

DataStore implementation of `PreferencesRepository`.

- Store name: `chiu_settings`.
- Keys: `default_currency_code`, `grouping_override`, `theme_mode`.
- Unknown or missing currency falls back to INR; an unknown grouping falls back to automatic.
  An unknown theme falls back to System.
- Values are persisted by stable string code/name, never by ordinal.

The `DataStore<Preferences>` instance is provided by `di/PreferencesModule`.
