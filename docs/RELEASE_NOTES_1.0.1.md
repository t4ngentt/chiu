# Chiu 1.0.1

A focused polish and security update. No new accounts, sync, or network access.

## Security

- **The local database is now encrypted with SQLCipher.** The random passphrase is wrapped
  by an Android Keystore key, so the plaintext `chiu.db` is converted once on first launch
  and cannot be read by a backup, adb pull, or file manager.
- Enabling **or disabling** the biometric lock now asks for biometric/device-credential
  confirmation at that moment.
- The home-screen widget no longer unlocks the app. It opens a quick-add-only sheet, skips
  the biometric prompt by design, and closes after saving.
- CSV exports are still plaintext by design; the export hint says so explicitly.

## Faster entry

- The Save/Delete actions in the add-transaction sheet are pinned above the keyboard, and
  the sheet opens fully expanded; a quick expense no longer needs a scroll to save.
- The widget can optionally follow the app's light/dark theme instead of the signature
  green card: **Settings → Quick-add widget → Use app theme colors**.
- Dashboard category bars now open the matching transactions for the report period.
- Calendar day transactions can be edited directly.
- Saving shows a confirmation snackbar; deleting shows one undo snackbar everywhere.

## Accessibility

- Transaction rows expose “Edit transaction” and “Select transaction” accessibility
  labels.
- Switch rows toggle from the whole row; onboarding progress dots announce the step.
- The add sheet's amount auto-focus is skipped when TalkBack touch exploration is on.
- The lock button keeps its “Unlock” label while the prompt is running.
- Onboarding step changes animate, the progress dots animate width, and calendar month
  changes slide/fade. Compose animations follow the system animation scale.
- The add sheet and onboarding are tested at 200% font scale.

## Upgrade notes

- Version `1.0.1` (`versionCode` 2) installs over `1.0.0` and migrates the existing
  plaintext database on first launch. Do not downgrade after opening 1.0.1.
- The SQLCipher and Keystore paths need a real-device smoke test; see `docs/RELEASE.md`.
