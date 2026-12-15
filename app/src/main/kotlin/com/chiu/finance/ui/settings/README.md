# ui/settings

Settings screen for app-wide display preferences.

- Default currency for new accounts (INR / USD).
- Number grouping: Automatic, Indian (`1,00,000`), Western (`100,000`).
- Live preview through `AmountText` with the effective grouping.
- The chosen grouping is provided app-wide via `LocalGrouping`, so every amount respects it.

`SettingsViewModel` exposes `Loading / Content / Error`; preferences come from
`domain/preferences`.

- Phase 15 order: Manage (Categories/Tags/Bills) first; Security and Data/Export next;
  grouping Preview sits directly under Number grouping; Lock-after appears only when
  biometric lock is on.
- Data shows an “On this device” card (no cloud/bank/SMS connection, last export time) and
  keeps “Saved to <file>” after an export; copy stays global-neutral (ADR-0012).
