# ADR-0011: Encrypt the local Room database with SQLCipher

- **Status:** Accepted
- **Date:** 2026-12-14
- **Deciders:** t4ngentt

## Context

Chiu 1.0 shipped a plaintext Room database guarded by `allowBackup=false` and an optional
biometric app lock. The lock controls the UI, not the file: anyone with app-private file
access (root, a debuggable backup, a forensic image) could read transactions directly. The
post-1.0 threat model keeps lost/stolen devices and casual device access in scope, and
treats a fully compromised unlocked device as out of scope.

## Decision

Encrypt the Room database with **SQLCipher 4.21.0**
(`net.zetetic:sqlcipher-android` + `androidx.sqlite` `SupportOpenHelperFactory`).

- The passphrase is a random 32-byte value generated on first launch, not derived from a
  user secret.
- The passphrase is wrapped with a non-exportable **Android Keystore** AES-256-GCM key and
  stored in `noBackupFilesDir`. The wrapping key is intentionally **not** auth-bound so
  WorkManager reminder jobs can open the database while the app is locked.
- An existing plaintext `chiu.db` is migrated once on first open: checkpoint WAL, export to
  a new encrypted database with `sqlcipher_export`, validate non-empty output, then replace
  the original and delete stale WAL/SHM files. The original is only deleted after success.
- CSV exports stay plaintext by design; the export UI says so and the file is the user's
  responsibility.
- No database backup is added. Losing the key (uninstall, device loss without migration)
  loses the data, which matches the existing no-backup decision.

## Consequences

- At-rest data is unreadable without the Keystore key; backup/adb extraction no longer
  exposes transactions.
- A downgrade to 1.0.0 cannot read the encrypted database. Version must move forward.
- The app grows by the SQLCipher native library; ABI packaging must be verified in CI and
  in the release APK.
- The wrap key is not user-authentication-bound, so an attacker already executing code as
  the app while the device is unlocked can still open the database. This is accepted; the
  biometric lock remains the UX gate.
- CSV exports remain outside the encryption boundary.
- DataStore preferences and the local crash log remain plaintext. They intentionally carry
  no transaction amounts, merchant names, or account numbers.
- The one-time migration runs on a background dispatcher before the first database open, so
  the first launch after upgrading may take slightly longer.

## Alternatives rejected

1. **No encryption / defer again.** Leaves the plaintext-file gap documented in the 1.0
   threat model.
2. **User passphrase.** Stronger against a compromised device, but adds a second secret to
   remember and a recovery failure mode; not appropriate for a calm daily expense app.
3. **Auth-bound Keystore key.** Locks background reminders and widgets out of the database,
   or forces a prompt for every background read.
