# Chiu 1.0 — Feature analysis from Sure and the 2026 market

**Date:** 2026-12-13
**Chiu commit:** `82da1af`
**Sure commit:** `7174d84` (2026-12-12)
**Purpose:** decide what belongs in 1.0, what belongs in 1.0.x/1.1, and what should
stay deferred. This is product analysis, not a code port. Sure is AGPLv3; Chiu is
MIT. Feature ideas are fair to study, but no Sure code should be copied into Chiu.

> **Implementation status (2026-12-13):** the approved slice — CSV export, screenshot
> protection, recents privacy/lock timeout/re-auth, net worth, advanced filters, local
> reminders, and recurring bills v1 — is implemented. CSV import, budget rollover, fiscal
> year/payday, subscription audit, and the summary widget remain next.

---

## 1. Executive summary

- **Sure is not the benchmark for Chiu's mobile experience.** Sure is a
  server-first Rails wealth platform with 1,147 Ruby files under `app/models`,
  245 controllers, 927 views, roughly 28 account providers, 13 insight types,
  10 rule conditions, 15 rule actions, and 14 import types. Its Flutter mobile
  app is intentionally minimal: login and account balances. Chiu is already the
  more complete native mobile app. Benchmark against Sure's **web feature set**,
  not its mobile client.
- **The transferable ideas are specific.** Recurring bills and subscriptions,
  net worth, budget rollover, goals 2.0, proactive local insights, CSV
  import/export, smart defaults, and better search/filtering. Those fit a
  local-first Android app. Provider sync, investments, retirement, AI chat,
  family sharing, and MCP/API do not fit the 1.0 architecture.
- **The 2026 market treats recurring money and net worth as table stakes.**
  Monarch, Copilot, Lunch Money, and India's Fold all foreground recurring
  charges, net worth, goals, and flexible budgets. The differentiator at the top
  is now design plus proactive intelligence, not another transaction list.
- **India changes the capture problem, not the tracking problem.** UPI processed
  over 24,162 crore transactions in FY 2025–26, averaging about 66 crore a day.
  Indian trackers win with SMS parsing, Account Aggregator links, credit-card/EMI
  awareness, and family sharing. Chiu cannot do bank sync locally, but it can do
  a privacy-preserving share-sheet capture and, later, opt-in SMS parsing.
- **Chiu's real 1.0 gaps are trust, completeness, and capture.** There is no
  backup/restore or export, no recurring bills, no net worth report, no
  notifications, and no summary widget. The app is feature-rich for manual
  tracking, but a 1.0 finance app without data portability is hard to recommend.
- **Recommendation:** make 1.0 a **trust release**: backup/restore, CSV export,
  security hardening, release engineering, and a current README. If the schedule
  can absorb two or three more weeks, add **recurring bills v1** and **net
  worth**. Do not add SMS, AI, family sharing, investments, or a full rules
  engine before 1.0.

**If you add only one feature before 1.0:** backup/restore.
**If you add two:** backup/restore, then recurring bills.
**If you add three:** backup/restore, recurring bills, then net worth.

---

## 2. Method and limits

### What was inspected

- Sure repository: `README.md`, `docs/roadmap.md`, `docs/clients.md`,
  `config/routes.rb`, `db/schema.rb`, `app/models`, `app/controllers`,
  `app/views`, `app/helpers/application_helper.rb`, `mobile/README.md`,
  `mobile/docs/OFFLINE_FEATURES.md`, `mobile/pubspec.yaml`, and the key models
  for accounts, entries, transactions, budgets, goals, recurring transactions,
  rules, insights, imports, merchants, and splits.
- Chiu repository: `docs/Chiu.md`, `docs/DESIGN.md`, `docs/UI_AUDIT.md`,
  `README.md`, `CHANGELOG.md`, `progress.md`, `HANDOFF.md`, the Room schema,
  domain models, screens, settings, manifest, and the widget package.
- Market sources listed in the appendix, including Monarch, Copilot, Lunch
  Money, Fold, UPI/NPCI data, Google Play SMS policy, Android security guidance,
  and 2026 budgeting-app reviews.

### Limits

- No emulator or device on this machine. Widget, biometric, notification, and
  visual behavior still need device smoke.
- No user interviews or Chiu analytics. The prioritization is based on the
  product's stated principles, competitor patterns, and the codebase.
- Effort estimates are relative and assume the existing test discipline. They
  are not commitments.

---

## 3. What Sure actually is

Sure is a community fork of the abandoned Maybe Finance codebase. It is a
Rails/PostgreSQL/Redis/Sidekiq application, web-first, with a macOS Tauri shell,
a minimal Flutter mobile client, an HTTP API, an MCP endpoint, and a large
provider-sync surface. It is designed to be self-hosted and family-shared.

Measured from the repository at `7174d84`:

| Measure | Count |
|---|---:|
| Ruby files under `app/models` | 1,147 |
| Controllers | 245 |
| View files | 927 |
| Account providers / integrations | ~28 |
| Insight generators | 13 |
| Rule condition filters | 10 |
| Rule action executors | 15 |
| Import types | 14 |

The important product lesson is not the count. It is that Sure treats personal
finance as a **connected, collaborative wealth picture**: accounts, transactions,
budgets, goals, bills, investments, retirement, family sharing, and AI. Chiu is
deliberately the opposite: **local, single-user, manual, phone-first**. That is a
valid product, but it means Chiu should borrow only the parts that survive
without a server, a bank feed, or a family account.

---

## 4. Sure feature inventory and transferability

### 4.1 Accounts

Sure supports depository, investment, crypto, property, vehicle, credit card,
loan, other asset, and other liability accounts. It has multi-currency balances,
opening-balance anchors, reconciliation, account statements, account sharing,
logos, and an "exclude from reports" flag.

**Transfer to Chiu:** partial. Chiu already has bank, cash, wallet, credit card,
and loan accounts, per-account currency, opening balances, reconciliation
adjustments, credit-card cycles, and loan terms. The missing pieces worth
considering are a **net worth report**, an **exclude from reports** flag, and
statement-level reconciliation. Multi-currency FX is a later feature.

### 4.2 Transactions

Sure models an `Entry` (date, amount, account, currency, notes, exclusion,
reconciliation) with an `Entryable` subtype: `Transaction`, `Trade`, or
`Valuation`. Transactions carry a kind (`standard`, `funds_movement`,
`cc_payment`, `loan_payment`, `investment_contribution`, `one_time`), category,
merchant, tags, splits, attachments, transfer links, duplicate detection, and
manual reconciliation states.

**Transfer to Chiu:** partial. Chiu already has expense, income, transfer-out,
transfer-in, P2P classification, optional categories, tags, merchant text,
notes, saved templates, bulk categorize, and linked transfers. The missing
pieces worth considering are **recurring transactions**, **duplicate
detection**, **attachments/receipts**, **splits/reimbursements**, and a
**merchant entity** rather than a free-text field. A full rules engine is
overkill for manual entry; smart defaults are enough for 1.x.

### 4.3 Budgets

Sure has monthly and custom-period budgets, category budgets, rollover, envelope
moves between categories, expected income, available cash, personal and
household budgets, copy-previous-month, and budget performance reporting.

**Transfer to Chiu:** high. Chiu already has per-category monthly limits, an
overall cap, safe-to-spend, committed recurring input, and upcoming dues. The
highest-value additions are **rollover**, **expected income**, **copy previous
month**, and **envelope moves**. A full zero-based/envelope mode is a different
budgeting philosophy and should not replace the current simple plan.

### 4.4 Goals

Sure goals can be one-off or maintained, fixed-target or "months of expenses,"
linked to accounts, funded by pledges, measured by balance or contributions, and
paused, completed, archived, reopened, or partially consumed. A maintained goal
is a floor to hold, not a finish line.

**Transfer to Chiu:** high. Chiu already has savings goals with target amount,
target date, contributions, progress, and archive. The next step is **linked
accounts**, **months-of-expenses targets**, **pause/complete states**, and
**automatic contributions** from recurring transfers. Pledges are a
multi-account/family concept and can wait.

### 4.5 Bills and recurring transactions

Sure's Bills subsystem is the strongest direct lesson. It has recurring series
with bill/subscription/installment/income/transfer types, occurrence rows,
fixed/average/last amount strategies, weekend adjustment, end dates/counts,
autopay, trials, price changes, payment URLs, and a bills calendar. It supports
overview, all-bills, calendar, and paycheck views; due/overdue/partial/paid/
snoozed states; an ICS feed; detection from history; and AI review.

**Transfer to Chiu:** very high. This is the biggest functional gap in Chiu.
The manual version fits perfectly: a recurring series, generated upcoming
occurrences, a due list/calendar, mark paid/skip/snooze, reminders, and
safe-to-spend integration. Historical detection and AI review can wait.

### 4.6 Reports

Sure has net worth, balance sheet, income statement, cash-flow Sankey, spending
vs normal, biggest expenses, budget performance, investment flows/performance,
trends/insights, print, CSV, and Google Sheets export.

**Transfer to Chiu:** high for **net worth**, **spending vs normal**, **biggest
expenses**, **budget performance**, and **CSV export**. Investment reports do not
fit 1.0. Print/PDF can be a share-sheet export later.

### 4.7 Imports and exports

Sure supports CSV, PDF, QIF, Mint, Monarch, YNAB, Actual, Sure, trade, account,
category, rule, and merchant imports, with column mapping, preview, publish,
revert, templates, and AI PDF extraction.

**Transfer to Chiu:** high for **CSV import**, **CSV export**, and **JSON
backup/restore**. Mint/YNAB/Monarch migrations are not relevant to most Indian
users; PDF/QIF can wait. The important design is mapping, preview, duplicate
detection, and undo.

### 4.8 Rules

Sure has 10 condition types (name, amount, type, merchant, category, tag,
details, additional detail, notes, account) and 15 actions (category, tags,
merchant, name, notes, append notes, investment label, exclude, transfer/payment,
split, email, fill similar merchants, Bayes categorize, auto-categorize,
auto-detect merchants), plus groups, runs, and AI.

**Transfer to Chiu:** partial. A full rules UI is too much for a manual-entry
1.0. A **smart defaults** feature is enough: remember the category, tags, and
account used for a merchant, suggest them on the next entry, and offer "apply to
past entries." This captures most of the value with far less surface area.

### 4.9 Proactive insights

Sure generates 13 insight types: spending anomaly, cash-flow warning, net-worth
milestone, subscription audit, savings-rate change, idle cash, budget at risk,
budget on track, maintained goal depleted, bill not covered, loan payment
change, bank fees, and fixed commitments ratio.

**Transfer to Chiu:** high. These can be deterministic local rules over Room
data. Start with five: **budget at risk**, **spending anomaly**, **subscription
audit**, **cash-flow warning**, and **fixed commitments ratio**. No AI, no
network, no privacy compromise.

### 4.10 Family, security, integrations, and UX

Sure has family sharing, account shares, budget shares, invitations, roles,
MFA, passkeys, SSO, API keys, MCP, web push, PWA, a desktop shell, a customizable
dashboard, settings search, keyboard shortcuts, privacy mode, and localisation.

**Transfer to Chiu:** low for family/SSO/API/AI. High for **privacy mode**
(already done), **security hardening**, **dashboard customization** (later), and
**search/filtering** (soon). Sure's mobile app is not a feature benchmark.

---

## 5. Chiu today

### 5.1 Shipped

| Area | What exists |
|---|---|
| Accounts | Bank, cash, wallet, credit card, loan; opening balances; archive; reconciliation adjustment; credit limit; statement/due days; minimum due; loan principal/EMI/tenure |
| Transactions | Expense, income, transfer out/in; P2P spend class; amount/date/account/category/tags/merchant/note; edit/delete/undo; saved templates; bulk categorize; ledger; search text, type filter, tag filter |
| Organizing | User-owned categories and subcategories with 40 icons and 10 colours; optional categories; tags with icons/colours; archive/restore; starter categories |
| Reports | Dashboard net cash flow, category breakdown/trends, top merchants, account cards/sparklines, month/year/custom ranges; Flow Sankey; calendar month/day |
| Planning | Per-category budgets, overall cap, safe-to-spend, manual committed recurring, upcoming dues; savings goals with target/date/contributions/progress/archive |
| Platform | Light/dark/system theme; privacy mode; biometric lock; delete all; quick-add widget; onboarding; settings for currency/grouping |
| Quality | Room schema v12; 414 JVM/Compose tests, 0 failures; lint 0 errors / 31 warnings; debug APK 24.9 MB |

### 5.2 Strengths to protect

- **Local-only and offline.** No account, no server, no network calls. This is
  the product's clearest differentiator and should not be diluted with a cloud
  AI feature or a bank-sync dependency.
- **Indian semantics.** INR grouping, UPI P2P classification, credit-card
  cycles, loan EMI/tenure, and safe-to-spend are already deeper than most
  Western apps.
- **Privacy and security.** Fail-closed blur, biometric lock, delete-all, and
  one `AmountText` primitive are strong foundations.
- **Visual system.** The calm, premium, light-first design is a real advantage.
  Feature additions must not turn it into a settings-heavy utility.
- **Test discipline.** 414 tests is a credible base for a 1.0.

### 5.3 Gaps that matter

| Gap | Why it matters | Recommended timing |
|---|---|---|
| No backup/restore or export | Data loss on uninstall/device loss; no portability; `allowBackup=false` | **1.0** |
| No recurring bills/subscriptions | Safe-to-spend uses a manually entered committed amount; calendar has no future events; the biggest daily-use gap | **1.0 or 1.0.x** |
| No net worth report | Accounts and loans exist, but the complete picture is missing; table stakes in 2026 | **1.0 or 1.1** |
| No notifications | Credit-card/EMI/recurring due dates are passive; users must open the app | **1.0.x/1.1** |
| No summary widget/shortcuts | Quick-add exists, but no at-a-glance value or long-press actions | **1.1** |
| No CSV import | Switching from a spreadsheet or another app is manual | **1.1** |
| No budget rollover | Users expect unused budget to carry; current model resets monthly | **1.1** |
| No local insights | The dashboard reports the past but does not flag the future | **1.1** |
| No fiscal year/payday cycle | Indian users plan April–March and salary-day months | **1.1** |
| No screenshot protection | Sensitive amounts can be captured in the recents/screenshot flow | **1.0** |
| No duplicate detection | Manual entry can create duplicates; transfers can be double-counted | **1.1** |
| No attachments/receipts | Receipts live outside the app | **1.2** |
| No splits/reimbursements | Shared expenses are common, but this conflicts with the no-split-categories decision | **1.2** |
| No SMS/share-sheet capture | UPI-heavy users want less typing | **1.1 share-sheet, 1.2 SMS** |
| No multi-currency FX | INR/USD accounts exist, but no consolidated view | **1.2** |
| No investments/retirement | Out of scope for a manual tracker | **2.0** |
| No family/cloud sync | Architectural change; not needed for 1.0 | **2.0** |

### 5.4 A note on the README

`README.md` still says "Phases 0–6 code-complete" and "245 tests pass." That is
stale. Phase 10 already includes a README update; it should be treated as a
release blocker, not a nice-to-have, because the README is the first thing a
new user or contributor sees.

---

## 6. Market scan: what 2026 users expect

### 6.1 Table stakes at the top end

| Expectation | Evidence | Chiu response |
|---|---|---|
| Recurring bill and subscription intelligence | Monarch's bill calendar and recurring detection; Copilot's "recurrings"; reviewers call recurring recognition a reason to stay | Recurring bills v1 |
| Net worth across assets and liabilities | Monarch, Copilot, and Fold all foreground net worth | Net worth report |
| Goals with progress and deadlines | Monarch goals; YNAB method; Sure goals | Goals 2.0 |
| Flexible budgets and rollover | Copilot budgets with rollover; YNAB; Sure envelope moves | Budget rollover |
| Proactive insights | 2026 AI trend pieces emphasize predictive cash flow and alerts; Sure has 13 deterministic generators | Local insights |
| Data portability and backup | Reviewers advise testing CSV export before committing a month of data | Backup/restore + CSV export |
| Low-friction capture | Abandonment research points to complexity, too many taps, and guilt, not a missing chart | Shortcuts, widget, share-sheet, later SMS/OCR |
| Privacy and no data selling | Local-first and no-bank-login apps use this as a selling point | Keep local-only; add screenshot protection |
| Design quality | Copilot is explicitly design-led; reviewers reward polish | Protect the current visual system |

### 6.2 India-specific expectations

- **UPI is the default rail.** 24,162 crore transactions in FY 2025–26, about
  66 crore a day. Any Indian tracker that ignores UPI feels foreign.
- **SMS parsing is the established shortcut.** Money View, Axio, and ET Money
  read bank/UPI SMS locally; the trade-off is a broad permission and cash still
  needs manual entry. Google Play explicitly lists "SMS-based money management"
  as an eligible use for `READ_SMS`, but approval is case-by-case.
- **Account Aggregator is the compliant bank-data route.** It is becoming more
  interoperable, but it is a server/consent architecture, not a local-only 1.0
  feature.
- **Credit cards and EMI are first-class.** Due dates, minimum due, statement
  cycles, EMI, and prepayment are everyday concerns. Chiu already has a strong
  start here.
- **Fiscal year is April–March.** Reports and budgets that only understand the
  calendar year are less useful for salaried users.
- **Family sharing is common.** Monarch-style household access is a big draw,
  but it conflicts with local-only single-user storage. Keep it for 2.0.
- **Cash still exists.** SMS/AA capture misses cash; manual entry remains
  necessary. A good app must make cash entry fast, not pretend it is automatic.

### 6.3 The 2026 AI shift

The credible 2026 pattern is not a chatbot bolted onto a dashboard. It is:

- multi-modal input: type, say, or snap a receipt;
- automatic categorization that learns from corrections;
- predictive cash flow and proactive alerts;
- on-device processing for privacy.

Chiu can adopt the **deterministic** and **on-device** parts without adding a
cloud dependency:

- natural-language quick add ("chai 40") parsed locally;
- receipt OCR with ML Kit later;
- local insights over Room data;
- share-sheet text parsing.

A cloud AI assistant would contradict the local-only promise and is not a 1.0
feature.

### 6.4 Why users abandon budgeting apps

The recurring themes are complexity at setup, too many taps per entry, guilt
when the app shows a bad month, and sync/categorization errors that create more
work. The lesson for Chiu is not "add more features." It is:

- keep quick add genuinely quick;
- make the first week useful without a 30-minute setup;
- avoid shame-heavy copy and streak pressure;
- make recurring/bills automatic enough that the user does not have to remember
  them;
- make the app reliable and portable, so a bad week does not become data loss.

---

## 7. Deferred backlog re-evaluation

The original backlog is in `docs/Chiu.md` under Phase 11. Here is the verdict for
each item, plus the new items this analysis surfaced.

| Item | Verdict | Timing | Reason |
|---|---|---|---|
| #4 Income vs expense vs transfer | Already shipped | — | Data model and UI exist |
| #6 Receipt photos | Keep, raise priority slightly | 1.2 | Useful, but adds storage/backup complexity |
| #16 Payment method/channel | Pull forward | 1.1 | Small schema/UI win for UPI/card/cash reporting |
| #19 UPI-linked RuPay card | Keep deferred | Later | No special handling needed for manual tracking |
| #20 GST/business tagging | Keep deferred | Later | Tags can approximate; not core |
| #21 Multi-currency FX | Keep deferred | 1.2 | Manual rates are a large feature; INR-only users do not need it yet |
| #25 Net worth tracker | Pull forward | 1.0/1.1 | Incremental over existing accounts/loans; high value |
| #28 Export CSV/PDF | Pull forward | 1.0 | Data portability and trust; CSV first, PDF later |
| #31 Budget rollover | Pull forward | 1.1 | High demand; fits the current budget model |
| #32 Envelope/zero-based | Keep deferred | Later | A different method; do not replace the simple plan |
| #34 Debt payoff planner | Keep, schedule | 1.2 | Good fit with loans/EMI; not 1.0 |
| #37 Backup & restore | Pull forward | 1.0 | The biggest trust gap in a local-only app |
| #40 SMS parsing | Keep, but sequence after share-sheet | 1.2 | High India value, but permission review and parser maintenance |
| #41 CSV/PDF import | Pull CSV forward; keep PDF | 1.1 CSV / later PDF | CSV unlocks switching; PDF is much harder |
| #42 Home-screen summary widget | Pull forward | 1.1 | High retention; Glance already in place |
| #43 Shared family access | Keep deferred | 2.0 | Architectural change; not local-only |
| Reminders/notifications | Pull forward | 1.0.x/1.1 | Natural with recurring bills and dues |
| Tag merge/reassign, bulk tag edit | Keep, schedule | 1.1 | Small quality-of-life win |
| **New:** Recurring bills/subscriptions | Add | 1.0 or 1.0.x | The biggest daily-use gap |
| **New:** Fiscal year + payday cycle | Add | 1.1 | India-specific planning gap |
| **New:** Share-sheet capture | Add | 1.1 | Low-permission alternative to SMS |
| **New:** Local insights | Add | 1.1 | High perceived value, no cloud |
| **New:** Smart defaults | Add | 1.1 | Captures most rule-engine value for manual entry |
| **New:** Security hardening | Add | 1.0 | Screenshot protection, lock timeout, re-auth |
| **New:** Year in review | Add | 1.1/1.2 | Delight and shareability, privacy-safe |
| **New:** Wishlist/cooling-off | Add | 1.2 | Slice-of-life, low risk |
| **New:** Receipt OCR | Add | 1.2 | On-device, privacy-friendly |
| **New:** Splits/reimbursements | Add carefully | 1.2 | Shared expenses are common; frame as reimbursement, not category split |
| **New:** VAT/GST/tax tags | Keep deferred | Later | Tags already provide a workaround |
| **New:** Investments/holdings | Keep deferred | 2.0 | Different product surface |
| **New:** Family/cloud sync | Keep deferred | 2.0 | Different architecture |

---

## 8. Recommended 1.0 scope

### Option A — Trust release (recommended if 1.0 is close)

Ship what exists, plus the things a 1.0 cannot responsibly omit:

1. **Backup/restore** — JSON export/import, schema version, checksum, preview,
   replace/merge, optional passphrase encryption, restore from onboarding.
2. **CSV export** — transactions, accounts, categories, tags, budgets, goals.
3. **Security hardening** — optional `FLAG_SECURE`/screenshot block, hide
   sensitive content in recents, lock timeout, re-auth before export/delete.
4. **Release engineering** — `versionName 1.0.0`, `versionCode 1`, signing,
   migration tests, performance at 5k transactions, crash log, lint, README.
5. **README/screenshots/feature list** — current, honest, and release-ready.

**Effort:** roughly 1–2 weeks on top of the existing Phase 10 work.
**Risk:** low. No new data model beyond the backup format.
**Outcome:** a trustworthy 1.0 that can be recommended without caveats.

### Option B — Complete-the-loop release (recommended if you can absorb 2–3 weeks)

Option A plus:

6. **Recurring bills v1** — manual recurring series, upcoming occurrences,
   due/overdue/paid/skip/snooze, reminders, safe-to-spend integration.
7. **Net worth** — assets minus liabilities, trend, breakdown, per-currency.
8. **Fiscal year + payday cycle** — April–March reporting, custom budget month
   start, salary-day alignment.
9. **Notifications** — bill/EMI/card due, monthly review, backup reminder.

**Effort:** roughly 3–5 weeks on top of Phase 10.
**Risk:** medium. Recurring bills add schema, scheduling, timezone, and
notification edge cases.
**Outcome:** the app feels complete for a salaried Indian user, not just a
well-built manual ledger.

### Option C — Ambitious pre-1.0 (not recommended)

Option B plus CSV import, summary widget, budget rollover, and three insights.
This is 6–8 weeks and turns 1.0 into a feature-programme. It increases migration,
notification, and UI risk without improving the core promise enough to justify
the delay.

**Recommendation:** choose **A** if 1.0 is measured in days; choose **B** if you
can protect 2–3 weeks and want the release to feel complete. Do not choose C
before 1.0.

---

## 9. Detailed specs for the highest-value additions

### 9.1 Backup and restore (1.0, P0)

**Problem:** Chiu is local-only with `android:allowBackup="false"`. Uninstalling,
losing the phone, or clearing app data destroys everything. There is no export.
For a finance app, that is the largest trust gap.

**Behavior:**

- Settings → Data → **Back up** and **Restore**.
- Export a single JSON file through the Storage Access Framework
  (`ACTION_CREATE_DOCUMENT`), with a human-readable filename and date.
- Include: accounts, transactions, categories, tags, joins, saved templates,
  budgets, goals, contributions, preferences (excluding biometric enrollment),
  schema version, app version, created timestamp, and a checksum.
- Import through `ACTION_OPEN_DOCUMENT`; validate schema version, checksum,
  required fields, and referential integrity before writing.
- Show a preview: counts per entity, date range, and warnings. Offer **Replace
  all** or **Merge** (skip existing IDs, add missing).
- Optional passphrase encryption: AES-GCM with a key derived from the
  passphrase; store salt/IV in the file header; never store the passphrase.
- Remind the user to back up after N days or N new transactions; optionally
  schedule a backup to a user-picked folder with persisted SAF permission.
- Add **Restore from backup** to onboarding so a new phone can start from a
  previous file.

**Edge cases:** empty database; archived accounts/categories/tags; transfers
with two legs; saved templates with tag joins; goals with contributions;
preferences; a file from a newer schema; a truncated/corrupt file; duplicate
IDs in merge mode; a backup taken mid-write.

**Tests:** round-trip every entity; corrupt checksum; newer schema refused;
older schema migrated; merge dedupe; replace on a non-empty database; restore
from onboarding; large dataset; encryption wrong passphrase.

**Effort:** M–L (3–5 days). **Timing:** 1.0.

### 9.2 Recurring bills and subscriptions v1 (1.0.x/1.1, P1)

**Problem:** Chiu's safe-to-spend subtracts a manually entered "committed
recurring" number. The calendar only shows the past. Users must remember rent,
SIPs, EMIs, card bills, and subscriptions themselves. Sure's Bills subsystem is
the clearest evidence that this is core, not a nice-to-have.

**Behavior:**

- Add a **Bills** surface, reachable from Home/Calendar or the dock overflow.
- A recurring series: name, merchant, account, category, type
  (bill/subscription/installment/income/transfer), amount, currency, cadence,
  anchor date, end date/count, weekend adjustment, auto-pay flag, notes,
  payment URL, reminder lead time.
- Generate upcoming occurrences for the next 12 months (or compute on read and
  store only exceptions; choose one and document it).
- List views: **Due soon**, **Overdue**, **Paid**, **All**; month calendar with
  bill chips; detail sheet.
- Actions: **Mark paid** (creates the transaction and links it), **Skip**,
  **Snooze**, **Edit**, **Pause**, **End**.
- Safe-to-spend subtracts unpaid occurrences in the current budget period.
- Reminders: days-before and overdue notifications; per-bill toggle.
- Optional: "Make this recurring" from an existing transaction.
- Subscription audit: monthly/annual total, upcoming trials, price change
  history, cancellation URL/notes.

**Edge cases:** month-end dates (31st in February), leap years, weekly/biweekly
cadence, weekend adjustment, end-after-count, timezone, currency, a bill paid
early/late, partial payment, editing a series without rewriting history,
deleting a series with paid occurrences, archived account/category.

**Tests:** cadence generation, month-end/leap day, weekend adjust, end
conditions, mark-paid idempotence, safe-to-spend, notification scheduling,
timezone, edit/delete history.

**Effort:** L (8–12 days for v1). **Timing:** 1.0 if schedule allows; otherwise
the first 1.0.x feature.

### 9.3 Net worth (1.0.x/1.1, P1)

**Problem:** Chiu shows account balances and dues, but not the whole picture:
assets minus liabilities over time. Monarch, Copilot, and Fold all make this a
headline feature.

**Behavior:**

- A **Net worth** card on Home and a dedicated report screen.
- Assets: bank, cash, wallet. Liabilities: credit card owed, loan remaining.
- Show current net worth, month-over-month change, and a 12-month trend.
- Breakdown by account type and by account; tap through to the account.
- Per-currency sections; no FX conversion. Optionally a base-currency total only
  when all accounts share a currency.
- Exclude archived accounts by default; offer a toggle.
- Compute history from opening balances + transactions, or store monthly
  snapshots. Start with computation; add snapshots if performance requires it.

**Edge cases:** accounts with no transactions; reconciliation adjustments;
credit-card owed vs net; loan remaining; archived accounts; multiple currencies;
empty state.

**Tests:** net worth equals assets minus liabilities; history across months;
archived excluded; currency grouping; empty state; large dataset.

**Effort:** M (3–5 days). **Timing:** 1.0 if schedule allows; otherwise 1.0.x.

### 9.4 Fiscal year and payday cycle (1.1, P1 for India)

**Problem:** Indian users plan April–March and often budget from salary day, not
the 1st. Chiu's reports are calendar-year/month-based.

**Behavior:**

- Settings → Planning: **Fiscal year start** (April default for INR, January
  for USD), **Budget month start day** (1–28), **Salary day** (optional).
- Reports: "This FY," "Last FY," and custom ranges that respect the fiscal year.
- Budgets: month periods start on the configured day; copy-previous and rollover
  use the same period.
- Calendar: mark payday and fiscal-year boundaries.
- Tests: April–March boundaries, leap year, custom start day, report totals.

**Effort:** S–M (2–3 days). **Timing:** 1.1.

### 9.5 CSV import and export (1.1, P1)

**Problem:** Users switching from a spreadsheet or another app have no path in;
users who want their data out have no path out. Reviewers explicitly advise
testing CSV export before committing.

**Behavior:**

- Export transactions, accounts, categories, tags, budgets, and goals as CSV;
  offer a single ZIP or a JSON backup for full fidelity.
- Import a CSV through the file picker; map columns for date, amount,
  description, debit/credit, category, account, tags, notes; preview the first
  N rows; detect duplicates by date + amount + merchant; create missing
  categories/accounts with confirmation; publish as a batch with undo.
- Support Indian date formats, comma/lakh separators, negative amounts, and
  separate debit/credit columns.
- Tests: mapping, parse, dedupe, undo, round-trip export/import, malformed rows.

**Effort:** M–L (4–6 days). **Timing:** 1.1.

### 9.6 Notifications, summary widget, and app shortcuts (1.1, P1)

**Problem:** The app is passive. Users must remember to open it, and the only
widget is quick-add.

**Behavior:**

- Notification channels: bills/dues, budget alerts, monthly review, backup
  reminder. Respect `POST_NOTIFICATIONS`; schedule with WorkManager; reschedule
  on boot.
- Summary widget (4×2): net worth or safe-to-spend, next due, quick-add button;
  privacy-masked by default; tap to open the relevant screen.
- App shortcuts (long-press icon): Add expense, Add income, Transfer, Search.
- Optional Quick Settings tile: Add expense.
- Tests: scheduling, channel creation, permission denied, reboot, widget
  masking, shortcut intents.

**Effort:** M (3–5 days). **Timing:** 1.1.

### 9.7 Local insights (1.1, P1)

**Problem:** The dashboard explains the past; it does not flag what needs
attention. Sure's 13 generators show the pattern; most can be deterministic.

**Behavior:** start with five:

1. **Budget at risk** — projected spend exceeds the cap or a category limit.
2. **Spending anomaly** — a category's pace is >25% above its 3-month baseline.
3. **Subscription audit** — a recurring charge is overdue or a trial is ending.
4. **Cash-flow warning** — projected balance dips below a threshold before
   payday.
5. **Fixed commitments ratio** — recurring commitments exceed a share of median
   income.

Show an **Insights** card on Home with 3 items; a full list screen; acknowledge/
dismiss; no push in v1. Mask amounts under privacy mode. All calculations local.

**Tests:** each generator with fixtures; no false positives on sparse data;
dismissal persists; privacy masking; empty state.

**Effort:** M–L (4–6 days for five). **Timing:** 1.1.

### 9.8 Share-sheet capture (1.1, P2 but high delight)

**Problem:** UPI users copy payment confirmations or receive bank messages.
Typing the amount/merchant again is friction. SMS permission is broad and
policy-reviewed; a share target avoids it.

**Behavior:**

- Register Chiu as a share target for `text/plain`.
- Parse amount, merchant, date, and direction from common UPI/bank text patterns.
- Open the quick-add sheet prefilled; never save automatically.
- Show a short "we found ₹X at Y" confirmation; let the user edit.
- Keep a local parser library with tests from redacted samples.
- No network, no SMS permission, no background reading.

**Effort:** S–M (2–3 days). **Timing:** 1.1, before SMS.

### 9.9 SMS import (1.2, P2, high value/high risk)

**Problem:** SMS is the established Indian capture shortcut. Google Play lists
"SMS-based money management" as an eligible use for `READ_SMS`, but approval is
case-by-case and the permission is broad.

**Behavior:**

- Opt-in onboarding with a clear explanation: local parsing only, no upload,
  bank sender allowlist, review queue, disable/delete imported messages.
- Parse debit/credit, amount, merchant, bank, last-4, date; dedupe against
  existing transactions; require confirmation before saving.
- Parser versioning and a redacted test corpus.
- Fallback to share-sheet/manual if permission is denied.

**Effort:** L (10–15 days plus policy review). **Timing:** 1.2, after
share-sheet and CSV import prove the capture pipeline.

### 9.10 Budget rollover, goals 2.0, and smart defaults (1.1, P2)

- **Rollover:** carry unspent/overspent per category; show "rolled over"; allow
  envelope moves; reset at the configured month boundary.
- **Goals 2.0:** link accounts, months-of-expenses target, pause/complete/
  archive, automatic contribution from a recurring transfer.
- **Smart defaults:** remember merchant → category/tags/account; suggest on the
  next entry; "apply to past entries"; no complex rule builder.

These are high-value but secondary to backup, recurring, and net worth.

---

## 10. Slice-of-life ideas

Small features that make the app feel alive without turning it into a game.
Prioritize the calm ones; avoid pressure and shame.

| Idea | Why it fits | Effort | Timing |
|---|---|---|---|
| Summary widget with net worth/safe-to-spend/next due | At-a-glance value; Android users expect widgets | M | 1.1 |
| Long-press app shortcuts | One-tap expense/income/transfer; reduces friction | S | 1.1 |
| Share-sheet capture | UPI text → prefilled entry; no broad permission | S–M | 1.1 |
| Notification quick add | Add from a reminder without opening the app | S–M | 1.1 |
| Payday reset + move leftover to goal | Salary-day ritual; makes budgets feel intentional | S | 1.1 |
| Month in review | A short recap card: spent, saved, top category, one win | S–M | 1.1 |
| Year in review | Shareable, privacy-safe recap; December delight | S–M | 1.1/1.2 |
| Wishlist / cooling-off | Add a planned purchase, wait N days, decide; no budget impact until bought | S | 1.2 |
| Bill calendar ICS export | Share upcoming bills with a partner/calendar | S | 1.1 |
| Subscription cancellation notes + URL | Makes the subscription audit actionable | S | 1.1 |
| Receipt inbox | Snap now, categorize later; attachments + OCR | M–L | 1.2 |
| Weekly money date | A gentle 3-card review reminder (spent, safe to spend, upcoming) | S | 1.1 |
| Festival budget | Temporary Diwali/festival envelope; India-specific | S–M | 1.2 |
| Goal celebration | Subtle haptic/animation when a goal completes | S | 1.1 |
| Merchant marks/emoji | Local, no network; makes lists scannable | S | 1.1 |
| EMI prepayment calculator | What-if for loans; fits credit-card/loan depth | M | 1.2 |
| Tax tags/report | Tags for 80C/HRA/deductible; India-specific | M | 1.2 |
| No-spend streak (opt-in) | Gentle habit nudge; avoid shame | S | 1.2 |
| Round-up jar (virtual) | Motivational, but can confuse real balances | S | Later |

**Avoid:** leaderboards, social comparison, loot boxes, aggressive streaks, and
anything that makes a bad money month feel like a failure.

---

## 11. Risks, non-goals, and legal notes

### Risks

- **Scope creep.** Every feature adds schema, migrations, edge cases, and test
  surface. 1.0 should not become a 12-feature programme.
- **Migration risk.** Backup/recurring/net worth each add schema versions. The
  full 1→12 migration test is green, but every new version needs the same
  discipline.
- **Notification risk.** Exact alarms, Doze, reboot rescheduling, and
  `POST_NOTIFICATIONS` are easy to get subtly wrong.
- **SMS policy risk.** `READ_SMS` is a restricted permission; approval is
  case-by-case. Do not make it the only capture path.
- **Parser maintenance.** Indian bank/UPI message formats change. A parser is a
  product commitment, not a one-off.
- **Privacy contradiction.** A cloud AI assistant or analytics SDK would
  undermine the local-only promise. Keep insights deterministic and on-device.
- **Backup security.** A plain JSON backup contains every amount. Offer
  encryption and warn clearly; re-auth before export.
- **Design drift.** Sure's density works on a 13-inch web app; Chiu's calm
  mobile surface should not become a settings maze.
- **Multi-currency complexity.** FX rates, rounding, and consolidated net worth
  are a large feature. Do not smuggle them into 1.0.
- **Data loss.** The current `allowBackup=false` plus no export is the single
  biggest reputational risk.

### Non-goals for 1.0

- Bank sync, Plaid/SimpleFIN, Account Aggregator.
- Investments, crypto, retirement, property/vehicle valuation.
- Family sharing, cloud sync, multi-user roles.
- AI chat, MCP, API, SSO, passkeys (beyond the existing biometric lock).
- Full rules engine, envelope-only budgeting, splits by category.
- SMS parsing, receipt OCR, voice entry.
- Heavy gamification or social features.

### Legal

- Sure is AGPLv3. Chiu is MIT. Studying behavior and reimplementing ideas is
  fine; copying Sure source, templates, or assets is not.
- The watermarked source WebP was deleted; only derived brand assets remain.
  Licensing of the original mark still needs to be settled before distribution.
- Do not ship real financial data, screenshots with real amounts, or keystores
  in the public repository.

---

## 12. Recommended sequence

### Now

1. Decide 1.0 scope: **A (trust)** or **B (trust + recurring + net worth)**.
2. Freeze new feature work once the scope is chosen.
3. Write the release checklist and the backup format spec.

### 1.0

- Backup/restore + CSV export.
- Security hardening: `FLAG_SECURE` option, recents privacy, lock timeout,
  re-auth before export/delete.
- Phase 10 engineering: performance at 5k, lint/format gates, full migration
  chain, crash log, signing, `versionName 1.0.0`, `versionCode 1`.
- README, screenshots, feature list, install/upgrade smoke.

### 1.0.x

- Recurring bills v1 + notifications.
- Net worth report.
- Fiscal year/payday cycle.
- Summary widget + app shortcuts.

### 1.1

- CSV import.
- Budget rollover.
- Goals 2.0.
- Local insights (5).
- Smart defaults.
- Share-sheet capture.
- Search/filter improvements (account, date, amount, category).
- Payment method field.
- Duplicate detection.

### 1.2

- SMS import (opt-in, policy review).
- Receipt attachments + on-device OCR.
- Splits/reimbursements (framed as shared expenses, not category splits).
- Debt payoff planner.
- Year in review.
- Wishlist/cooling-off.
- Multi-currency FX (manual rates).

### 2.0

- Investments/holdings and manual valuations.
- Family sharing / cloud sync (only if the local-only promise is deliberately
  expanded).
- Tax/business reporting.
- Optional on-device assistant.

### Decision points

- **1.0 date:** if it is within two weeks, choose A. If you can protect three
  to five weeks, choose B.
- **Recurring bills:** the one feature that most improves daily utility. If it
  cannot make 1.0, it should be the first 1.0.x feature, not a "someday" item.
- **SMS:** only after share-sheet and CSV import. Budget for policy review and
  parser maintenance.
- **Backup encryption:** decide before building the format; retrofitting
  encryption is painful.
- **FX:** only if real users have INR and USD accounts they want consolidated.

---

## Appendix A — Sources

### Sure repository

- Repository: <https://github.com/we-promise/sure>
- Commit: `7174d84` (2026-12-12)
- Key files: `config/routes.rb`, `db/schema.rb`, `app/models/account.rb`,
  `app/models/entry.rb`, `app/models/transaction.rb`, `app/models/budget.rb`,
  `app/models/goal.rb`, `app/models/recurring_transaction.rb`,
  `app/models/rule.rb`, `app/models/insight.rb`, `app/models/import.rb`,
  `app/views/bills/*`, `app/views/reports/*`, `app/views/goals/*`,
  `app/views/budgets/*`, `docs/clients.md`, `mobile/README.md`.

### Market and policy sources

- Monarch: <https://www.monarch.com/>
- Monarch review, 2026:
  <https://www.startdoingwell.com/resource/monarch-app-review>
- Copilot: <https://www.copilot.money/>
- Copilot review, 2026: <https://getfinny.app/blog/copilot-money-review-2026>
- Lunch Money: <https://lunchmoney.app/>
- Fold (India): <https://fold.money/>
- India budgeting apps, 2026:
  <https://huntervault.app/budgeting-apps/best-budgeting-apps-india/>
- SMS tracker comparison, 2026:
  <https://trei.dev/blog/best-sms-expense-tracker-apps-india-2026>
- UPI 10-year statistics, PIB:
  <https://www.pib.gov.in/PressReleasePage.aspx?PRID=2302657>
- NPCI UPI product statistics:
  <https://www.npci.org.in/product/upi/product-statistics>
- Google Play SMS/Call Log policy:
  <https://support.google.com/googleplay/android-developer/answer/10208820>
- Android `FLAG_SECURE` guidance:
  <https://developer.android.com/security/fraud-prevention/activities>
- Google Play security flags guidance:
  <https://support.google.com/googleplay/android-developer/answer/14638385>
- 2026 AI personal-finance trends:
  <https://getfinny.app/blog/ai-personal-finance-trends-2026>
- Why users abandon budgeting apps:
  <https://www.cashjot.com/blog/why-budgeting-apps-fail>
- Budgeting-app privacy audit:
  <https://thebrinklabs.com/notes/budgeting-app-privacy-audit/>

### Chiu references

- `docs/Chiu.md` — phase plan, locked decisions, deferred backlog.
- `docs/DESIGN.md` — visual language, chart rules, motion.
- `docs/UI_AUDIT.md` — design audit and remaining polish.
- `README.md` — stale status (needs Phase 10 update).
- `CHANGELOG.md`, `progress.md`, `HANDOFF.md` — current evidence.
- `app/src/main/kotlin/com/chiu/finance/data/ChiuDatabase.kt` — schema v12.
- `app/src/main/kotlin/com/chiu/finance/domain/preferences/UserPreferences.kt`
  — current settings surface.
- `app/src/main/AndroidManifest.xml` — `allowBackup=false`, no notification or
  screenshot-protection permissions.
- `app/src/main/kotlin/com/chiu/finance/widget/` — quick-add widget.

---

## Appendix B — Quick decision table

| Decision | Recommendation |
|---|---|
| Match Sure's feature set before 1.0 | No |
| Benchmark against Sure mobile | No; benchmark against Sure web |
| 1.0 new user-facing feature | Backup/restore + CSV export |
| 1.0 if time | Recurring bills v1, net worth |
| First 1.0.x feature | Recurring bills + notifications |
| First 1.1 feature | CSV import, budget rollover, local insights |
| SMS parsing | 1.2, after share-sheet and CSV |
| AI assistant | No for 1.0; optional on-device later |
| Family/cloud sync | 2.0 |
| Investments/retirement | 2.0 |
| Full rules engine | No; smart defaults instead |
| Envelope-only budgeting | No; keep the simple plan |
| Screenshot protection | Yes, optional in 1.0 |
| Backup encryption | Yes, decide before format |
| README update | Release blocker |
