# Security & performance audit

Date: 2026-12-14. Scope: the shipped 1.0.1 release (`e82d27b`) — manifest, crypto/key
handling, database migration, export, crash logging, widget/intents, scheduling, ViewModel
flows, Room queries, and release artifacts. Not a penetration test; no network surface was
found to test.

## Verdict

**No critical or high-severity code vulnerability found.** The release build cannot reach
the network, cannot load remote code, and does not expose a content provider. The main risks
are local-data hygiene (a debug APK is tracked in the repo) and performance at scale (heavy
calculations and eager flows run on the main thread). No classic Activity/Context leak or
unbounded cache was found.

## Positive controls verified

- **No network:** release manifest has no `INTERNET` permission. `ACCESS_NETWORK_STATE`
  comes from WorkManager and does not grant network access. No `WebView`, `loadUrl`,
  `Class.forName`, `DexClassLoader`, or reflection.
- **No telemetry:** no analytics/crash SDK, no `Log.*`, no analytics endpoints.
- **Backup:** `allowBackup="false"`, `fullBackupContent="false"`, and
  `data_extraction_rules.xml` excludes root/file/database/sharedpref/external for cloud
  backup and device transfer.
- **Release build:** `chiu-release.apk` is **not** `application-debuggable`; only the
  tracked debug APK is.
- **Export surface:** only the launcher activity and the widget receiver are exported.
  There is no exported `Service`, `ContentProvider`, or additional receiver.
- **Intents:** the notification `PendingIntent` uses `FLAG_IMMUTABLE`; no mutable
  PendingIntent exists.
- **Secrets:** no keystore, `signing.env`, `keystore.properties`, API key, or password is
  tracked in git history. The keystore lives outside the repository.
- **Database:** Room queries are parameterized; the only raw SQL is the fixed migration
  `ATTACH`/`sqlcipher_export` path, with an app-controlled path bound as a parameter. Room
  entities have indices on account, category, and date.
- **Crypto:** SQLCipher with a random 32-byte passphrase; AES-256-GCM Keystore wrapping in
  `noBackupFilesDir`; no passphrase in prefs or logs. The non-auth-bound wrap key is a
  documented trade-off so WorkManager can open the DB.
- **Notifications:** bodies are generic (“Open Chiu to see…”), so they do not leak amounts
  or account names.
- **Delete-all:** clears the Room database and DataStore; exports are user-owned files
  outside the app.

## Security findings

| ID | Severity | Finding | Evidence | Recommendation |
|---|---|---|---|---|
| S1 | **Medium** | A **debuggable** `chiu-debug.apk` is tracked in the repo. Installing it allows `adb run-as com.chiu.finance` on a USB-debugging-enabled device to read app-private files, including the SQLCipher key and DB. | `chiu-debug.apk` is tracked; `aapt dump badging` reports `application-debuggable`. The release APK is not debuggable. | Remove the debug APK from the public repo/releases (keep it local only) and add it to `.gitignore`. Distribute only `chiu-release.apk`. The current GitHub release already attaches only release artifacts. |
| S2 | **Medium** | The widget quick-add extra is an unauthenticated, predictable intent extra. Any app can start the exported launcher activity with `EXTRA_QUICK_ADD=true`, opening the express sheet (account/category names) and writing a transaction without auth. It cannot read balances or navigation. | `widget/QuickAdd.kt:10-24`; `MainActivity.kt:97,109,214-221`; `AndroidManifest.xml:17-25`. | Add a per-install random token to the widget `PendingIntent` and accept quick-add only when it matches; or move quick-add to a dedicated non-exported activity. Keep the normal launcher path unchanged. |
| S3 | Low | CSV fields are not neutralized for spreadsheet formula injection. A merchant/note/category starting with `=`, `+`, `-`, or `@` is interpreted as a formula when opened in Excel/Sheets. | `data/export/CsvWriter.kt:6-12` only quotes commas/quotes/newlines. | Prefix leading `= + - @`, tab, or CR with `'` before quoting, and add a test. This is especially relevant if CSV import is added later. |
| S4 | Low | “Delete all data” clears the DB and prefs but leaves `filesDir/last-crash.txt`. The log can contain stack traces and file paths. | `data/preferences/LocalDataResetter.kt:25-30`; `core/logging/CrashLogger.kt:44`. | Call `CrashLogger.clear(context)` from the resetter (inject application context) or after a successful reset. |
| S5 | Low | `DatabaseKeyManager.deleteKey()` is public and can irreversibly orphan an encrypted DB if called from production code. | `data/security/DatabaseKeyManager.kt:39-44`. It is only used by tests. | Make it `internal`/`@VisibleForTesting`, or move it to a test-only helper. |
| S6 | Low | The biometric prompt is not canceled when the activity is destroyed. The prompt holds the Activity through its callback until it is dismissed. | `ui/security/BiometricGate.kt:17-89` stores callbacks but has no `cancel()`. | Keep the `BiometricPrompt` in a field and call `cancelAuthentication()` from `MainActivity.onDestroy()`. |
| S7 | Low | If biometrics are enabled and the device credential is later removed, Settings refuses to disable the lock (credential check) while the lock screen also cannot authenticate. | `SettingsScreen.kt` `onBiometricChange`; `MainActivity.requestBiometricChange`. | Allow a disable write without a prompt when `!hasDeviceCredential`, or show a recovery path. The current behavior is deliberately fail-closed but can strand a user. |
| S8 | Info | The debug build is intentionally debuggable; the release build is not. Root/compromised-device access is out of scope; SQLCipher raises the bar at rest but the wrap key is non-auth-bound. | ADR-0011. | Keep the threat model explicit; do not claim protection against a live compromised process. |

## Performance and RAM findings

| ID | Severity | Finding | Evidence | Recommendation |
|---|---|---|---|---|
| P1 | **Medium** | Dashboard/Flow/dues/net-worth calculations run inside the flow collector on the **main dispatcher** (`stateIn(viewModelScope, …)` without `flowOn`). The 5k report smoke test measures **92 ms**, which is a visible frame drop at 5k and grows with data. | `ui/dashboard/DashboardViewModel.kt:43-83`. | Add `.flowOn(Dispatchers.Default)` before `stateIn` (and adjust tests to a real dispatcher). Keep the final state collection on Main. |
| P2 | **Medium** | `TransactionsViewModel` filtering, grouping, spending, and used-tag scans run on Main and are triggered on every keystroke. No debounce. | `ui/transactions/TransactionsViewModel.kt:58-80,96-139`. | `flowOn(Dispatchers.Default)`, debounce the query by ~150 ms, and replace the used-tag/spending scans with SQL aggregates if the dataset grows. |
| P3 | **Medium** | Several screen-scoped flows are `SharingStarted.Eagerly` and are created at app startup, so they keep observing and recomputing even when the screen is not visible. | `TransactionsViewModel.kt:52-80` (4 eager flows); `BudgetsViewModel.kt:170`; `AddTransactionViewModel.kt:52-73`; `BillsViewModel.kt` eager; `MainActivity.kt:79-90` creates every ViewModel. | Use `WhileSubscribed(5_000)` for screen-scoped flows; create ViewModels per destination rather than passing all of them at startup. Bills’ Home summary is the one exception that needs to stay warm. |
| P4 | **Medium** | `AddTransactionHost` collects accounts, categories, tags, recent merchants, and saved templates even while the sheet is closed, keeping those flows and lists resident. | `ui/transactions/AddTransactionHost.kt:21-26`. | Collect the five lists inside `form?.let`, or expose a single combined `AddTransactionOptions` state that starts when the sheet opens. |
| P5 | Low | Startup blocks the main thread up to **750 ms** on a DataStore read for theme/privacy before the first frame. The widget path skips it, but normal launches still do. | `MainActivity.kt:98-105`. | Move the bootstrap to a splash/loading state, or render with the system theme and let the DataStore collector correct it. |
| P6 | Low | The one-time SQLCipher migration runs in a `runBlocking(Dispatchers.IO)` inside a Hilt provider, so the first frame waits for a whole-DB copy. | `di/DatabaseModule.kt:32-38`; `data/security/DatabaseEncryptionMigrator.kt`. | Keep the IO off-main but show an explicit “Encrypting local database” state, or pre-migrate in a startup task. This is one-time per install. |
| P7 | Low | CSV export materializes every table as a `String` in a `Map` and only then zips it. Peak memory is the sum of all CSV text plus the zip buffer. | `data/export/ChiuCsvExporter.kt:49-78`; `AndroidCsvDataExporter.kt:46-70`. | Stream rows into `ZipOutputStream` entry-by-entry, or chunk the transaction CSV. At 5k this is fine; at 100k it is a spike. |
| P8 | Low | Every Room change produces multiple full transaction-list copies because `TransactionViewModel` subscribes to `observeAll()` three times (ui, spending, tags) and Dashboard/Budgets subscribe separately. | `TransactionsViewModel.kt:60,73,99`; `DashboardViewModel.kt:46`; `BudgetsViewModel.kt:94`. | Share one `transactions` StateFlow/DB flow per ViewModel, and prefer SQL aggregates for spending/used tags. |
| P9 | Low | Search and filters run over all rows; Room returns full lists with no paging. | `TransactionDao.observeAll()`; UI grouping. | Add paging or SQL-side date/account filtering if history grows beyond the 5k target. |
| P10 | Low | `WidgetRefresh.refresh()` runs on every normal app launch and Settings open, even when appearance has not changed. | `MainActivity.kt:210-213`; `SettingsScreen.kt` `LaunchedEffect`. | Refresh only after a persisted appearance change, or compare the last rendered palette. |

## Leak and retention review

- **No static Activity/Context fields, no unbounded caches, no bitmap/WebView pools.** The
  only application-scoped context holders are `DatabaseKeyManager`, `AndroidCsvDataExporter`,
  `AndroidReminderScheduler`, and `CrashLogger`, all using `applicationContext`.
- **Not a leak, but retained work:** the ViewModels live for the activity’s lifetime and
  several eager flows keep full transaction lists in memory. This is the main RAM cost at
  scale; see P3/P4/P8.
- **Short-lived retention:** `BiometricPrompt` holds the Activity until dismissed (S6).
  `MainActivity`’s `window.decorView.post` holds the Activity for one frame; harmless.
- **No cursor/file-handle leaks found:** raw query uses `use`, file streams use `use`,
  SQLCipher statements and databases are closed in `finally`.
- **Scheduling:** the reminder worker is a single unique daily `PeriodicWorkRequest` at
  09:00; it returns early when notifications are disabled. No tight polling or wake-lock
  loop.

## What I would fix first

1. **S1** — stop publishing the debuggable APK; keep only the signed release artifacts.
2. **P1–P4** — move heavy flows off Main and stop eager/background recomputation; this is
   the difference between “fine at 5k” and “smooth at 50k.”
3. **S2** — add the widget token or a non-exported quick-add entry point.
4. **S3–S6** — CSV escaping, crash-log clear on reset, prompt cancellation, test-only key
   deletion. These are small and low-risk.
5. **P5–P10** — startup/migration loading states, streaming export, shared transaction flow,
   paging, and refresh de-duplication as the data set grows.

## Evidence

- Full suite: **479 tests, 0 failures**.
- Lint: **0 errors / 32 warnings**.
- Release APK: 24,933,301 bytes, not debuggable, no `INTERNET`; AAB: 20,536,619 bytes.
- `apksigner verify` and `jarsigner -verify` pass.
- Manifest, merged permissions, Room schema indices, and git secret scan reviewed on
  2026-12-14.

## 1.0.2 remediation

Fixed in the 1.0.2 pass:

- **S1:** `chiu-debug.apk` is no longer tracked; it is local-only/ignored. Historical tags
  still contain the old file.
- **S2:** widget quick-add now requires a per-install random token.
- **S3:** CSV formula prefixes are neutralized; negative numbers stay numeric.
- **S4:** delete-all clears `last-crash.txt`.
- **S5:** `DatabaseKeyManager.deleteKey()` is `internal`/test-only.
- **S6:** `BiometricGate.cancel()` runs from `MainActivity.onDestroy()`.
- **S7:** a user without a device credential can disable the lock instead of being stranded.
- **P1/P2:** report/filter/aggregation flows use an injected `Dispatchers.Default`; search is
  debounced by 150 ms.
- **P4:** the add sheet collects its option lists only while the sheet is open.
- **P5:** startup no longer blocks on DataStore; a short fail-closed loading surface waits
  for the first preference emission.
- **P7:** CSV export streams entries into the zip.
- **P8:** Transactions shares one Room feed instead of three subscriptions.
- **P10:** widget refresh is no longer triggered on every normal app launch.

Still deferred (larger structural work): P3 for Budgets/Bills (their actions read
`uiState.value`; switching to `WhileSubscribed` needs a state-holder refactor), P6 visible
SQLCipher migration progress, P9 paging/SQL aggregates, lazy per-destination ViewModels, and
streaming the database cursor itself.
