# ui/settings

Settings screen for app-wide display preferences.

- Default currency for new accounts (INR / USD).
- Number grouping: Automatic, Indian (`1,00,000`), Western (`100,000`).
- Live preview through `AmountText` with the effective grouping.
- The chosen grouping is provided app-wide via `LocalGrouping`, so every amount respects it.

`SettingsViewModel` exposes `Loading / Content / Error`; preferences come from
`domain/preferences`.
