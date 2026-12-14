# Chiu 1.0.0

Chiu is a local-only Android personal finance tracker built for Indian finances. No account,
no server, no network calls, and no telemetry.

## Highlights

- Bank, cash, wallet, credit-card, and loan accounts with Indian number formatting.
- UPI-aware expenses: spending, P2P, income, and self-transfers stay separate.
- Fast manual entry, saved templates, merchant autocomplete, categories, tags, and bulk edit.
- Dashboard, category trends, monthly Flow, finance calendar, budgets, goals, and safe-to-spend.
- Credit-card statement cycles, minimum due, loan EMI/tenure, and upcoming dues.
- **Net worth**: assets minus liabilities, 12-month history, and per-account breakdown.
- **Recurring bills**: manual monthly/weekly/yearly series, mark paid/skip/snooze, pause/resume,
  Home summary, safe-to-spend, reminders, and CSV export.
- **Privacy mode**: one toggle masks every amount, fail-closed on launch.
- **Security**: biometric lock with device-credential fallback, optional screenshot blocking,
  recent-apps privacy, lock timeout, and re-auth before export/delete.
- **Local reminders** for dues, budgets, monthly review, and backup.
- **CSV export** of accounts, transactions, categories, tags, budgets, goals, recurring bills,
  and occurrences.
- Quick-add home-screen widget.

## Install

Download `chiu-release.apk` and install it on Android 8.0 or newer. You may need to allow
installation from the browser or file manager you use.

The signed AAB is provided for Play Console upload.

## Privacy

Everything stays on the device. Chiu does not create an account, does not call a server, and
does not include analytics or crash-reporting SDKs. The local crash log stays in app-private
storage and is only shared if you choose **Share last crash log** in Settings.

## Known limits

- Manual entry only; no bank sync, Account Aggregator, or SMS parsing.
- CSV import and full JSON restore are not in 1.0.
- Recurring bills are manual monthly/weekly/yearly series; auto-detection, transfers,
  subscription audit, and ICS export are not in 1.0.
- No multi-currency FX consolidation, investments, family sharing, or cloud sync.
- Device smoke was reported clean by the maintainer on 2026-12-14; Play Store upload is a
  separate release operation.

## Verification

- 464 JVM/Compose tests, 0 failures.
- Android lint: 0 errors / 32 warnings.
- 5k-transaction report smoke: 92 ms on the build box.
- Signed release APK and AAB; `apksigner verify` passes.
