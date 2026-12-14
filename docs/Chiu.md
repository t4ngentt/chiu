# Chiu

Date: 2026-12-07
Status: Design settled — phased implementation plan below. Code principles, TDD, and privacy mode included.

## How to use this document

- This is the single source of truth. **Locked decisions** (end of document) override anything else.
- **Live status lives in `progress.md`.** This document defines what "done" means; it is not a status report. Never mark a phase done here — record it in `progress.md` with evidence.
- **Visual language is governed by `docs/DESIGN.md`.** UI review checks that document, not taste; evidence and sources live in `docs/DESIGN_RESEARCH.md`.
- Read in this order: Context → Selected features → Test strategy → the active phase → Project Rules.
- Never change a locked decision without an ADR and explicit approval.
- Expand only the **active** phase into task-level red→green steps. Update this document when reality diverges from it — a stale bible is worse than none.
- If two rules conflict, stop and ask; do not silently pick one.

## Glossary

- **Minor units** — 1/100 of a currency unit: paise for INR, cents for USD. All money is stored as an integer count of minor units.
- **Grouping** — Indian (`₹1,00,000`) or Western (`$1,000,000`). Each currency defaults to one, and the user may override it.
- **Lakh / Crore** — 100,000 and 10,000,000. Indian grouping: `₹1,00,000`, `₹1,00,00,000`.
- **UPI** — Unified Payments Interface; instant bank-to-bank transfer via apps like GPay/PhonePe.
- **P2P** — person-to-person UPI transfer. Money moving to a person, not a purchase; excluded from spending.
- **Self-transfer** — moving your own money between your own accounts; never spending.
- **SIP** — Systematic Investment Plan; a recurring mutual-fund investment.
- **EMI** — Equated Monthly Instalment; a loan repayment.
- **RuPay credit card on UPI** — a credit card used through UPI; behaves as a liability account.
- **Account Aggregator (AA)** — RBI consent framework for bank data; business-only, not used in v1.
- **AmountText** — the single Compose component through which every money value is rendered.
- **Privacy mode** — an app-wide display blur for money values; not encryption.

## Context

- Personal, single-user, phone-only. Native Android APK from the start.
- Indian financial context: UPI, SIP/EMI, credit cards, Indian number formatting (₹1,00,000 / lakh / crore).
- Start with **manual entries** only. Bank sync / SMS parsing / statement import deferred.
- No bank sync is possible via Plaid in India; Account Aggregator is business-only for now.
- Design inspiration: **Sure** (`we-promise/sure`) — transactions/tags, and its privacy-mode blur.
- **Design direction:** visualization-first, premium and scannable. Charts, typography, and spacing are part of the product, not decoration. See "Design system & visualization".

## Selected features

### Accounts & entry
- [x] 1. Multiple accounts: bank, credit card, **and loans**
- [x] 2. Fast manual transaction entry (amount → account → category → note)
- [x] 3. Edit/delete transactions + full ledger per account
- [x] 5. Opening balance / reconcile account to actual bank balance
- [x] 7. Notes & tags on transactions
- [x] 8. Tags on transactions — **but NOT split categories**. One transaction = zero or one category, plus optional managed tags. (Change from earlier option "split across categories".)
- [x] 11. Merchant/payee field with autocomplete from past entries
- [x] 12. Saved/favourite transactions for quick repeat entry (e.g. daily chai)
- [x] 13. Bulk edit / bulk categorize

### Organizing
- [x] 9. User-managed categories & subcategories plus optional tags, all with icons/colors
- [x] 10. Search & filter (date, amount, category, account, text)

### Indian specifics
- [x] 14. Indian number formatting (₹1,00,000 / lakh / crore) everywhere
- [x] 15. Classify UPI as spend vs P2P vs self-transfer (paying a friend back ≠ spending)
- [x] 17. Finance calendar — a **month expense map with "debit" events**. Basic Google-Calendar-like month view, but only finance events. Reminders not necessarily required; the calendar/heat-map view is the point.
- [x] 18. Credit card billing cycle, due date, and "amount due" tracking

### Reports & insight
- [x] 22. Monthly dashboard: total in, total out, net savings, by category
- [x] 23. Category breakdown (pie/bar) and month-over-month comparison
- [x] 24. Spending trend over time (line chart) — **per category as well as overall**
- [x] 26. Top merchants / where money actually goes
- [x] 27. Custom date ranges and yearly view

### Budgeting
- [x] 29. Per-category monthly budget with progress bars
- [x] 30. Overall monthly spend cap / "safe to spend" remaining
- [x] 33. Savings goals with targets and progress

### Platform / polish
- [x] 36. Dark mode / themes
- [x] 38. Android biometric lock (integrated with device biometrics)
- [x] 39. One home-screen widget for quick add
- [x] 44. **Privacy mode** — a hide/reveal toggle that blurs every money value app-wide (inspired by Sure's privacy mode).

## Ignored for now (may revisit)

- [ ] 4. Income vs expense vs transfer distinction — *the data model still needs a transaction type, even though this line was unticked.*
- [ ] 6. Attach photo/receipt to transaction
- [ ] 16. UPI app / payment method field (GPay, PhonePe, Paytm, card, cash, netbanking)
- [ ] 19. UPI-linked RuPay credit card handling
- [ ] 20. GST / business-expense tagging
- [ ] 21. Multi-currency with FX rate
- [ ] 25. Net worth tracker (assets − liabilities over time)
- [ ] 28. Export to CSV / PDF
- [ ] 31. Rollover unused budget to next month
- [ ] 32. Envelope / zero-based budgeting (YNAB-style)
- [ ] 34. Debt payoff planner
- [ ] 37. Backup & restore (local file or cloud)
- [ ] 40. Bank SMS parsing (APK-only magic)
- [ ] 41. CSV / PDF statement import
- [ ] 42. Home-screen summary widget (only quick-add widget #39 was chosen)
- [ ] 43. Shared access with family member

## Resolved questions

1. ~~Confirm #2 and #3~~ — resolved: both in.
2. ~~Self-transfer needs a true transfer type?~~ — resolved: yes, transfers link two accounts.
3. ~~Calendar separate screen?~~ — resolved: dedicated screen, entered from the dashboard month selector.
4. ~~Storage: local vs backend?~~ — resolved: local-only on device.
5. ~~Build target~~ — resolved: native Android from the start.

---

# Implementation Plan

## Agreed baseline

All of these are confirmed. The authoritative list is **Decisions (locked)** at the end of this document.

- **Platform:** native Android. Kotlin + Jetpack Compose + Material 3.
- **Storage:** local-first, on-device only. Room/SQLite database. No backend, no account, no network calls.
- **Build:** Gradle from the command line. GitHub repo with CI producing a debug APK; release APK built manually and signed.
- **Scope of v1:** manual entry only. SMS/CSV/PDF import, bank sync, and multi-user are post-1.0.
- **Data safety:** backup/restore (#37) is **NOT required for v1** (user decision). Data lives only on the phone and will be lost on uninstall/lost device until backup is added later. Risk accepted; backup stays in the deferred backlog.
- **App identity:** display name **Chiu**; application id `com.chiu.finance` (locked; changeable only before the first release build); `minSdk 26`.

## Phase overview

| Phase | Name | Ships |
|------|------|-------|
| 0 | Foundations & tooling | Buildable app skeleton, repo, CI |
| 1 | Data core & accounts | Accounts with real balances |
| 2 | Manual entry engine | Log / edit / delete / browse transactions |
| 3 | Organizing | Categories, tags, merchants, saved entries, bulk edit |
| 4 | Indian semantics | UPI classification, transfers, account-on-every-entry |
| 5 | Dashboard & visual reports | Visualization-first dashboard and charts |
| 6 | Budgets & goals | Category budgets, safe-to-spend, goals |
| 7 | Finance calendar | Debit-event month map |
| 8 | Credit cards & loans | Cycles, dues, EMI depth |
| 8.5 | Optional onboarding | Skippable first run |
| 8.6 | Category & tag catalog | User-owned categories, tags, icons, colors, history marks |
| 9 | Platform polish | Dark mode, privacy mode, biometrics, widget |
| 10 | Hardening & release | 1.0.0 APK |
| 11 | Deferred backlog | Post-1.0 ideas |

Phases are ordered by dependency, not by excitement. Each phase must leave the app **buildable, runnable, and usable** — no phase ends with a half-migrated database or a dead screen.

## Test strategy (TDD)

**The Iron Law: no production code without a failing test first.** Write the test, watch it fail for the expected reason, write the minimum code to pass, then refactor with the test staying green. Code written before its test is deleted and rewritten, not kept as a reference.

**Test layers (fast to slow):**

| Layer | What | Command |
|---|---|---|
| JVM unit | Money math, classification, budgets, dates — the bulk of tests | `./gradlew testDebugUnitTest` |
| Room DAO | Real queries and migrations against an in-memory DB | `./gradlew testDebugUnitTest` |
| Compose UI | One smoke test per screen; ViewModel + state via Turbine | `./gradlew testDebugUnitTest` (Robolectric) |
| Screenshot | Roborazzi JVM screenshots, light/dark/privacy | `./gradlew verifyRoborazziDebug` |
| Instrumented | Only where a device is required: biometrics, widget | `./gradlew connectedDebugAndroidTest` |

**Conventions:**
- Test names state behaviour: `adding_expense_reduces_account_balance()`.
- One behaviour per test. If the name needs "and", split it.
- Assert observable behaviour, not implementation. Mock only at boundaries (clock, biometrics, system services).
- Every bug fix starts with a failing regression test.
- Coverage is not a target; the **money path is**.

**CI gate:** unit + Room + screenshot tests must pass on every push. Instrumented tests run before each release tag.

**Per phase:** the tests to write first are listed under each phase. Exit criteria are checks that can be run or observed — if a criterion can't be verified, it isn't done.

**Task-level expansion:** immediately before a phase starts, it is expanded into ordered red→green tasks with exact files, signatures, test names, and commits. Only the active phase needs that detail; planning all eleven up front would go stale.

---

## Phase 0 — Foundations & tooling

**Goal:** a repo that builds, installs, and has guardrails before any feature exists.

Deliverables
- Git repo initialised; `.gitignore` for Android/Gradle/keystores.
- Android project scaffold: application id `com.chiu.finance`, `minSdk 26`, `targetSdk` latest, Kotlin, Compose, Material 3 theme with light + dark wired (theming itself polished in Phase 9).
- Module layout decided once (single `:app` is fine at this size; avoid premature modularisation).
- Base dependencies: Compose, Navigation, Room, DataStore, **Hilt (KSP)**, coroutines, **Vico** (charts), WorkManager, Glance.
- Package layout: `ui/`, `domain/` (no Android imports), `data/`, `core/` (AmountText, formatters, `Clock`).
- `android:allowBackup="false"` with `dataExtractionRules`; `FLAG_SECURE` applied to money screens.
- `docs/adr/` with a template and ADR-0001 recording the stack decisions.
- Gradle version catalog (`libs.versions.toml`), wrapper committed.
- CI: GitHub Actions running `./gradlew build lint test` on push/PR; artifact = debug APK.
- Static analysis: Android lint in CI. ktlint + detekt move to Phase 10 hardening — their Gradle 9 / AGP 9 support lags this build.
- `README.md`, `CHANGELOG.md`, `.editorconfig` (add a `LICENSE` only if the repo ever goes public).
- App skeleton: single Activity, nav host, empty "Accounts" screen, theme toggle stub.

Tests first (TDD)
- `project_builds_a_debug_apk` — `assembleDebug` produces an installable APK from a clean clone.
- `static_analysis_is_clean` — Android lint reports zero errors; ktlint/detekt arrive in Phase 10.
- `app_launches_to_the_accounts_screen` — Compose smoke test, empty state visible.
- `room_schema_v1_is_exported` — schema JSON is generated and committed.
- `cloud_backup_is_disabled` — manifest has `allowBackup=false` and extraction rules.

Exit criteria
- `./gradlew assembleDebug` succeeds from a clean clone.
- App installs and opens on emulator/device.
- CI is green.
- Database schema v1 drafted (entities listed, not necessarily migrated).

- [ ] Phase 0 complete

> Status 2026-12-08: scaffold builds (`app-debug.apk`, ~12 MB), unit tests and lint green,
> headless Compose preview renders. CI workflow is tracked as `docs/ci/android.yml` and is
> not yet active — the GitHub token lacks the `workflow` scope; see `docs/ci/README.md`.
> See `docs/adr/0001-stack.md` for AGP/SDK decisions and `progress.md` for the full status.

## Phase 1 — Data core & accounts

**Goal:** the financial vocabulary of the app exists and balances are correct.

Deliverables
- Domain model: `Account` (bank, cash, wallet, **credit card**, **loan**), `Transaction`, `Category`, `Tag`, `Merchant`. UUID v7 IDs, `Long` minor units, per-account `currency` (INR or USD), injected `Clock`.
- Balance semantics: assets add, liabilities subtract; credit card = amount owed + limit; loan = principal + EMI schedule fields.
- Room entities, DAOs, repositories, migrations scaffolding.
- Account CRUD UI: list, add, edit, archive.
- Opening balance (#5) and reconcile (#5): set true balance, record adjustment.
- **Currency-aware formatting utility (#14):** symbol and grouping per currency — INR lakh/crore (`₹1,00,000`) and USD Western (`$1,000,000`), with the grouping selectable. Configurable minor units, negative/positive handling. Unit-tested — this is used everywhere, so it must be right before anything renders money.
- **Single amount-rendering primitive (#44 groundwork):** one `AmountText` composable that every money value in the app uses. It reads a global privacy state and can blur itself. Building this now means the privacy toggle later is a switch, not a refactor of every screen. No screen may render money outside this component.

Tests first (TDD)
- `formats_inr_lakh_and_crore_grouping` — `₹1,00,000` and `₹1,00,00,000`.
- `formats_usd_western_grouping` — `$1,000,000`.
- `grouping_can_be_overridden_per_currency` — Indian grouping for USD and Western for INR.
- `formats_negative_zero_and_minor_units` — signs, zero, and optional paise/cents are correct.
- `amount_text_blurs_when_privacy_is_on` — the single money primitive honours privacy state.
- `asset_balance_adds_income_and_subtracts_expense`
- `credit_card_balance_is_amount_owed` — spend increases owed; payment decreases it.
- `loan_balance_reflects_outstanding_principal`
- `reconcile_adjusts_balance_by_the_delta` — including reconcile-to-zero.
- `archived_account_remains_in_history_but_not_the_picker`

Exit criteria
- Create a bank account, credit card, and loan; see correct current balances.
- Reconcile changes balance by the right delta.
- Formatting tests pass for lakh/crore/negative/zero.

- [ ] Phase 1 complete

## Phase 2 — Manual entry engine

**Goal:** daily logging is fast enough that the user actually does it.

Deliverables
- `Transaction` with: amount, date, account, category, type, note, merchant. Tags arrive
  with Phase 3. **One category per transaction** (per decision on #8).
- **Global quick-add (#2):** the floating **+** in the dock opens an amount-first keypad → category chips → save from anywhere. Target: under ~5 seconds for a routine expense.
- Edit and delete (#3); undo on delete.
- Account ledger (#3): chronological list with running balance.
- Global transaction list with **search & filter (#10)**: date range, amount range, category, account, text.
- Basic transfer: two linked legs (source → destination) so account balances stay correct. (Full UPI semantics in Phase 4.)

Tests first (TDD)
- `adding_an_expense_reduces_the_account_balance`
- `editing_an_amount_adjusts_balance_by_the_delta`
- `deleting_a_transaction_reverts_the_balance`
- `undo_restores_a_deleted_transaction`
- `transfer_creates_two_linked_legs_and_is_not_an_expense`
- `ledger_running_balance_is_correct_after_each_entry`
- `search_filters_by_text_date_and_amount`
- `entry_is_rejected_without_an_amount_or_account`

Exit criteria
- Add, edit, delete, and browse transactions without data corruption.
- Transfers move money between accounts and do not count as spending in raw totals.

- [ ] Phase 2 complete

## Phase 3 — Organizing

**Goal:** the app stays usable once there are hundreds of transactions.

Deliverables
- **Custom categories & subcategories (#9)** with icon and colour, reorderable, archive-safe (never hard-delete a category in use).
- **Tags (#7):** create, apply, filter by tag.
- **Merchant field with autocomplete (#11)** from history; normalise duplicates.
- **Saved / favourite transactions (#12)** — one-tap repeat entry.
- **Bulk edit / bulk categorize (#13)** from the transaction list.

Tests first (TDD)
- `subcategories_group_under_their_parent`
- `a_category_in_use_cannot_be_hard_deleted`
- `tag_filter_combines_with_date_and_account_filters`
- `merchant_autocomplete_returns_recent_matches`
- `saved_transaction_repeats_with_todays_date`
- `bulk_recategorise_updates_every_selected_transaction`

Exit criteria
- Recategorise 20 transactions at once.
- Repeat a saved transaction in one tap.
- Tag filtering works alongside existing filters.

- [ ] Phase 3 complete

## Phase 4 — Indian semantics

**Goal:** the app understands how money actually moves in India.

Deliverables
- **UPI classification (#15):** expenses carry `SpendClass` `spend` or `p2p`; income is a
  transaction type; self-transfer uses the two-leg transfer model. P2P, self-transfer, and
  income are excluded from spending totals; P2P is surfaced separately. One
  `SpendingCalculator` owns the definition (ADR-0007).
- **Transfer type** formalised: links two accounts in one action.
- **Account selection on every transaction** — which account the money came from / went into. This is core, not optional.
- **NO payment-method/channel field** (#16 dropped): no GPay / PhonePe / Paytm / cash channel tracking in v1. Classification uses the transaction subtype only. (Account is always recorded; the channel is not.)
- Spending calculations updated everywhere to respect subtype rules.

Tests first (TDD)
- `p2p_transfer_is_excluded_from_spending_totals`
- `self_transfer_is_not_counted_as_an_expense`
- `income_does_not_count_as_spending`
- `spending_total_sums_only_the_expense_subtype`
- `every_transaction_belongs_to_exactly_one_account`
- `classification_defaults_to_expense_when_unspecified`

Exit criteria
- Paying a friend back does not inflate monthly spending.
- Reports consistently exclude non-spend transactions.

- [ ] Phase 4 complete

## Phase 5 — Dashboard & visual reports

**Goal:** answer "where did my money go?" at a glance.

Deliverables
- **Visualization-first dashboard (#22):** the primary insight is visual — the biggest number plus its chart — total in, total out, net savings, month selector. Totals grouped by currency; no FX.
- **Category breakdown (#23):** ranked horizontal bars by default; month-over-month deltas. A donut only for 2–3 parts; never for 6+ categories.
- **Trends (#24):** line/area over time, overall **and per category**; a sparkline on each account card.
- **Top merchants (#26).**
- **Monthly Flow screen:** category-wise income → expense **Sankey** for one month, reached
  from a "View flow" card on Home. Labelled ends, tap a flow to filter, accessible data table.
  It is **not** a dock tab.
- **Floating dock:** four destinations (Home, Transactions, Budgets, Calendar) plus a
  quick-add **+**; the active destination expands into a labelled pill.
- **Custom date ranges & yearly view (#27).**
- **Chart component system first:** `KpiCard`, `ChartCard`, `CategoryRow`, `BudgetRing`,
  `EmptyChart` — shared, themed, accessible. Reports are composed from these, never ad-hoc.
- **Design tokens:** type scale with tabular numerals, spacing, colour, and a colour-blind-safe
  chart palette, per `docs/DESIGN.md`.
- Every chart has a plain-language takeaway and an accessible text/table equivalent.
- Empty states and sensible loading for large datasets.

Tests first (TDD)
- `monthly_dashboard_totals_match_the_ledger`
- `category_breakdown_sums_to_the_total_expense`
- `month_over_month_handles_an_empty_previous_month`
- `trend_series_renders_for_a_category_with_sparse_data`
- `top_merchants_are_sorted_by_descending_amount`
- `custom_range_includes_both_boundaries`
- `yearly_view_sums_twelve_months`
- `long_series_is_downsampled_without_changing_its_shape`
- `every_chart_has_an_accessible_text_summary`
- `drilldown_repeats_the_period_and_total`
- `charts_remain_readable_in_grayscale`
- `sankey_nodes_sum_to_the_month_total`
- `sankey_handles_uncategorized_spending`
- `sankey_has_an_accessible_data_table`
- `flow_screen_opens_from_home`
- `dock_has_four_destinations_and_quick_add`
- `dashboard_screenshot_matches_light_dark_and_privacy` (Roborazzi)

Exit criteria
- Dashboard numbers reconcile exactly with the raw ledger for a chosen month.
- Per-category trend chart works for a category with sparse data.
- Every chart passes the `docs/DESIGN.md` checklist: title, timeframe, empty state,
  accessible summary, privacy masking, no chartjunk.
- The Flow screen reconciles exactly with the month total and remains readable with 8 categories.

- [ ] Phase 5 complete

## Phase 6 — Budgets & goals

**Goal:** turn tracking into planning.

Deliverables
- **Per-category monthly budget (#29)** with progress bars, over/under states.
- **Overall monthly cap / safe-to-spend (#30):** remaining = cap − spent − committed recurring.
- **Savings goals (#33):** target amount, target date, contributions, progress.
- Alerts when a category or the overall cap is exceeded (in-app, not push yet).

Tests first (TDD)
- `budget_progress_equals_spend_over_limit`
- `over_budget_state_is_set_when_spend_exceeds_the_cap`
- `safe_to_spend_subtracts_committed_recurring_amounts`
- `budget_alert_fires_at_its_threshold`
- `goal_progress_sums_contributions`
- `goal_is_complete_at_its_target`
- `budget_with_no_spend_shows_zero_progress`

Exit criteria
- Budget progress matches spend for the month.
- Safe-to-spend updates as transactions are added.

- [ ] Phase 6 complete

## Phase 7 — Finance calendar

**Goal:** a month view of money events, calendar-style.

Deliverables
- **Month map with debit events (#17):** month grid, each day shows debit activity (amount/heat indicator).
- Tap a day → bottom sheet with that day's transactions.
- Navigation between months; jump to today.
- Dedicated calendar screen, entered from the dashboard's month selector. Reminders explicitly out of scope for v1.

Tests first (TDD)
- `transaction_is_placed_on_its_correct_day`
- `calendar_day_total_matches_the_ledger`
- `month_boundaries_and_leap_day_are_handled`
- `day_with_no_events_renders_cleanly`
- `tapping_a_day_opens_that_days_transactions` (Compose UI)

Exit criteria
- Calendar reflects the ledger exactly.
- Days with no events render cleanly.

- [ ] Phase 7 complete

## Phase 8 — Credit cards & loans

**Goal:** liabilities are tracked properly, not just as negative numbers.

Deliverables
- **Credit card billing cycle & due date & amount due (#18):** statement period, due date, minimum/paid status.
- Loan tracking: principal, EMI amount, tenure, remaining balance (deepen Phase 1 basics).
- Upcoming-dues surface (drives safe-to-spend).

Tests first (TDD)
- `amount_due_sums_transactions_in_the_current_cycle`
- `billing_cycle_boundary_assigns_a_transaction_correctly`
- `due_date_rolls_to_the_next_month`
- `loan_remaining_decreases_after_each_emi`
- `upcoming_dues_feed_into_safe_to_spend`

Exit criteria
- A card's "amount due" matches transactions in the current cycle.
- Loan remaining balance decreases correctly per EMI recorded.

- [ ] Phase 8 complete

## Phase 8.5 — Optional onboarding

**Goal:** a calm, skippable first run that sets appearance, currency/grouping, and the first
account, then gets out of the way.

Deliverables
- One-time onboarding, shown only before `onboardingCompleted`; **Skip** top right on every
  step, Back on steps 2–3, and four progress dots.
- Welcome with a forest cover and a Light / System / Dark appearance choice (Light is the new
  install default; the choice previews live).
- Currency and grouping with a live sample amount using the existing formatter.
- First account saved immediately on the step; Ready summarizes it.
- Ready hides the first-transaction link when no account exists (quick-add cannot save
  without one).
- Atomic preference completion: theme, currency, grouping, and the completed flag in one
  DataStore edit. Existing installs with an account are backfilled complete with System
  theme and never see the flow.
- No resume surface; Settings remains the home for every preference.

Tests first (TDD)
- `new_install_defaults_to_light_and_onboarding_incomplete`
- `existing_install_with_an_account_is_backfilled_complete_with_system_theme`
- `existing_install_without_an_account_shows_onboarding_in_light`
- `skip_persists_staged_choices_and_completes`
- `completion_writes_theme_currency_grouping_in_one_edit`
- `theme_choice_previews_without_persisting`
- `account_step_creates_an_account_and_shows_it_in_ready`
- `welcome_skip_reaches_home`
- `flow_survives_200_percent_font_scale`

Exit criteria
- A fresh install can skip in under 5 seconds and land on Home.
- The chosen appearance, currency, and grouping survive relaunch.
- Existing installs never see the flow and keep following the system theme.
- Days with no account or no transactions still render cleanly on Home.

- [ ] Phase 8.5 complete

## Phase 8.6 — Category & tag catalog

**Goal:** the user owns the organizing model. Categories are the expected subdivision but are
optional; tags are optional cross-cutting labels. Both carry a curated icon and colour, and
both appear as quiet marks in history.

Design: [`docs/superpowers/specs/2026-12-11-category-tag-catalog-design.md`](superpowers/specs/2026-12-11-category-tag-catalog-design.md).

Deliverables
- Nullable transaction category; “No category” entry; “Uncategorized” report bucket.
- First-class `tags` table with transaction and saved-template joins; rename/recolour updates
  history; archive hides from pickers but keeps history; restore supported.
- Shared 40-icon grid and 10-colour Sure palette for both categories and tags.
- Five starter categories on fresh installs; existing installs keep every category. No
  starter tags. Old pipe-delimited tag text migrates into catalog tags (schema v12).
- Icon/colour editors for Categories and a new Tags screen; live mark preview.
- Category and tag marks in transaction list, ledger, and calendar day sheet: classification
  left, money right; up to two tag marks plus `+N`; text/monogram fallbacks.
- ADR-0010 and DESIGN.md mark rules.

Tests first (TDD)
- `category_is_optional_on_a_transaction`
- `starter_categories_seed_five_on_a_fresh_database`
- `existing_install_keeps_its_categories`
- `migration_v11_to_v12_converts_csv_tags_to_rows`
- `migration_v11_to_v12_preserves_saved_template_tags`
- `renaming_a_tag_updates_every_transaction_row`
- `archiving_a_tag_hides_it_from_pickers_but_keeps_history`
- `archived_tags_remain_available_in_history_filters`
- `tag_filter_uses_tag_ids`
- `uncategorized_spending_is_its_own_report_bucket`
- `row_shows_at_most_two_tag_marks_and_an_overflow`
- `marks_fall_back_to_text_without_an_icon`
- `privacy_mode_leaves_category_and_tag_marks_visible`

Exit criteria
- Add a transaction with no category and two new tags, then find it by tag and see the marks
  in list, ledger, and calendar.
- Rename and recolour a tag; every historical row updates without touching transactions.
- A v11 database migrates with all transactions, saved templates, and tags intact.
- A fresh install starts with five categories and zero tags.
- Marks remain legible in light, dark, 200% font scale, and privacy mode.

- [x] Phase 8.6 complete

## Phase 9 — Platform polish

**Goal:** it stops feeling like a dev build.

Deliverables
- **Dark mode / themes (#36):** full audit of every screen, not just a toggle.
- **Privacy mode (#44):** app-wide hide/reveal toggle that blurs every `AmountText`. Persisted; fails closed on launch; one-tap toggle reachable from the main screens. Design detailed below.
- **Delete all local data** in Settings, behind an explicit confirmation. Export is deferred; deletion is the minimum control users must have. It clears categories, tags, joins, and preferences together.
- **Android biometric lock (#38):** BiometricPrompt, graceful fallback to PIN/device credential.
- **Home-screen quick-add widget (#39):** Glance widget → opens fast-add.
- **Design polish audit:** typography scale, spacing, colour, elevation, and motion reviewed on every screen — premium, calm, approachable, scannable. Category/tag marks reviewed on dashboard category rows, Flow, budgets, filters, and empty states. Screenshots in light/dark/privacy.
- Accessibility pass: touch targets, content descriptions, contrast.
- Motion/transitions kept minimal and consistent.

Tests first (TDD)
- `privacy_toggle_blurs_every_amount_text`
- `privacy_state_survives_a_restart`
- `privacy_fails_closed_before_the_preference_loads`
- `biometric_lock_blocks_access_when_enabled`
- `biometric_failure_falls_back_to_device_credential`
- `widget_quick_add_creates_a_transaction` (instrumented)
- `every_screen_has_light_dark_and_privacy_screenshots` (Roborazzi)

Exit criteria
- Lock engages on launch and resume.
- Widget adds a transaction in under 10 seconds.

### Privacy mode (#44) — design notes

Reference implementation: Sure (`we-promise/sure`). Its web CSS blurs every `.privacy-sensitive` element by 8px, disables pointer events, and animates over 0.2s; the toggle persists in `localStorage`. Its Flutter mobile client uses a `PrivacyProvider` + `MoneyMasker` and **fails closed** — it assumes masked until the saved preference loads, so balances never flash on launch.

Chiu's version:

- A **hide/reveal eye toggle** in the top bar of the main screens (dashboard, accounts, transactions) and in Settings.
- When on, every amount rendered by `AmountText` is blurred (~8dp) and non-selectable. Only **money values** are masked — merchant names, dates, and categories stay readable.
- Toggle is **global and instant** with a 150–200 ms blur transition. No per-field reveal — one switch, so amounts can't be un-blurred by accident.
- Preference persisted in DataStore and **read before the first frame** (fail closed) so there is never a flash of real balances at cold start.
- Explicitly **not** encryption: it's a display mask. The real access control is biometric lock (#38). The plan must not pretend otherwise.

Exit criteria
- Toggling privacy mode blurs every money value on every screen, including charts' labels and the calendar.
- The state survives relaunch with no flash of real numbers on cold start.

- [x] Phase 9 complete

TalkBack traversal was explicitly skipped by the user on 2026-12-13. Automated Roborazzi
goldens and device smoke for biometrics/widget move into Phase 10; the on-demand preview matrix
lives in [`SCREENSHOT_MATRIX.md`](SCREENSHOT_MATRIX.md).

## Phase 10 — Hardening & release

**Goal:** a signed, installable, trustworthy 1.0.0.

Deliverables
- [x] Performance pass on 5k+ transactions; 5k report smoke is **118 ms**.
- [ ] **ktlint + detekt enabled in CI** — deliberately deferred; Android lint is the gate
      and the plugins lag AGP 9 / Kotlin 2.3.
- [ ] Edge cases: timezone/date boundaries, currency rounding, concurrent edits, empty/oversized datasets.
- [x] Database migration test from every prior schema version (1→13).
- [x] Crash handling / local error log (no telemetry).
- [x] Release signing config (keystore **outside** the repo); `versionName 1.0.0`, `versionCode 1`.
- [x] Release APK/AAB built, documented install steps. Device install/upgrade smoke pending.
- [ ] README updated with screenshots and feature list.

### 1.0 feature slice (approved 2026-12-13)

- [x] CSV export (accounts, ledger, categories, tags, budgets, goals; zip + manifest)
- [x] Screenshot protection, recent-apps privacy, configurable lock timeout, re-auth before
      export/delete
- [x] Net worth (assets − liabilities, 12-month history, Home card, detail screen)
- [x] Advanced transaction filters (account, category, tag, date, amount)
- [x] Local reminders (dues, budgets, monthly review, backup) via WorkManager, with
      `POST_NOTIFICATIONS` requested only when enabled
- [x] Recurring bills v1 (manual monthly/weekly/yearly series, occurrences, mark paid/skip/
      snooze, pause/resume, Home summary, safe-to-spend, reminders, CSV export)
- [ ] Recurring bill auto-detection, transfers, subscription audit, and ICS export
- [ ] CSV import (deferred to 1.1)
- [ ] Budget rollover, fiscal year/payday cycle (deferred to 1.1)

### 1.0.1 polish (2026-12-14)

- [x] SQLCipher database encryption, Keystore-wrapped random passphrase, one-time plaintext
      migration (ADR-0011); CSV exports documented as plaintext/user-managed.
- [x] Onboarding step transitions and animated progress dots; optional biometric-enable step.
- [x] Biometric enable **and** disable require confirmation; onboarding uses the same gate.
- [x] Widget quick-add skips biometrics by opening a quick-add-only surface, then closes to
      the launcher; the whole app is never unlocked by a widget tap.
- [x] Widget appearance option: signature green (default) or app light/dark theme colors.
- [x] Sticky add-transaction Save/Delete footer above the keyboard; 200% font-scale test.
- [x] Home category bars open filtered transactions; uncategorized rows are not clickable.
- [x] Calendar day rows open the edit sheet; global save confirmation and delete undo snackbars.
- [x] Bills entry point in Settings when no bills exist; lock button label retained while
      authenticating; transaction row click labels for screen readers.
- [x] Version bumped to `1.0.1` (`versionCode` 2).
- [ ] Device smoke: SQLCipher migration/cold start, Keystore across reboot, widget quick add
      with biometric on/off, TalkBack pass, 320dp/200% forms.

Tests first (TDD)
- `migration_from_every_prior_schema_preserves_data`
- `app_handles_5000_transactions_within_the_budget` (performance test)
- `timezone_boundary_keeps_a_transaction_on_its_local_day`
- `rounding_never_loses_a_paise`
- `release_apk_installs_and_launches` (CI artifact + manual smoke)
- `every_phase_exit_criterion_has_a_regression_check`

Exit criteria
- Signed APK installs on a clean device and survives a restart.
- Upgrade from a pre-1.0 build preserves data.
- No crashes in a manual regression pass of every phase's exit criteria.

- [x] Phase 10 complete

User-reported clean-install and upgrade smoke on 2026-12-14; not independently verified on
this build box. Play Store upload and public release tagging are release operations outside
the codebase.

## Phase 11 — Deferred backlog (post-1.0)

Not scheduled. Pull into a phase only when the earlier ones are solid.

- Bank SMS parsing (#40) — the big India win, APK-only.
- CSV / PDF statement import (#41).
- Backup & restore (#37) — full JSON restore remains deferred; CSV export covers portability.
- Budget rollover (#31), envelope/zero-based budgeting (#32).
- Debt payoff planner (#34).
- Multi-currency with FX (#21).
- Receipt photos (#6), GST/business tagging (#20), RuPay credit card (#19).
- Cloud sync / shared family access (#43).
- Home-screen summary widget (#42).
- Tag merge/reassign, bulk tag edit, and name-based icon suggestions.
- Recurring bill auto-detection, transfers, subscription audit, and ICS export (v1 is manual
  monthly/weekly/yearly series).
- Fiscal year/payday cycle and CSV import (1.1 candidates).

---

# Project Rules

## Core principles (non-negotiable)

These apply to every line, at every phase, not just at review time.

**Readable**
- Optimise for the next reader: clear names, small functions, no clever one-liners.
- Comments explain *why*, never *what*. If code needs a comment to say what it does, rename things instead.
- No dead code, commented-out blocks, or TODOs left on `main`. TODOs are tracked as issues.
- A reviewer should understand a file top-to-bottom without running it.

**Modular**
- Ui → domain → data. Compose screens never touch the database directly; repositories own data access.
- One responsibility per class/file. If a file needs "and" to describe it, split it.
- Feature code stays in its feature package; shared primitives (`AmountText`, money formatting, date utils) live in a `core` package and are the only allowed cross-feature dependencies.
- Dependencies point inward. Domain has no Android imports.
- Keep `core/money` and `domain` pure Kotlin. A future iOS/KMP client should be able to reuse them. Do not plan iOS now; just do not put Android types in shared logic.
- Prefer interfaces at the boundary (repository contracts) so logic is testable without the DB.

**Secure**
- Local-only, no network permission unless a shipped feature needs it. Any addition of `INTERNET` is a reviewed decision.
- No analytics, tracking, or third-party SDKs that phone home.
- Secrets never in the repo: keystore, `local.properties`, signing configs stay out and are git-ignored.
- Validate and bound all input at the boundary; never trust amounts, dates, or IDs blindly.
- Database opened only by the app; the Room database is encrypted with SQLCipher and its
  random passphrase is wrapped by an Android Keystore key (post-1.0; see ADR-0011). The
  biometric lock (#38) remains the UI gate.
- Privacy mode is a display mask, not encryption — never document it as security.
- Dependencies pinned in the version catalog; new dependencies require a reason and a check of maintenance/footprint.

## Development workflow (per task)

Every task in a phase follows the same loop. No task skips a step.

1. Write one failing test for the next behaviour.
2. Run it; confirm it fails **for the right reason** (feature missing, not a typo or compile error).
3. Write the minimum code to make it pass.
4. Run the test, then the full suite; confirm everything is green.
5. Refactor with the suite staying green. Add no new behaviour.
6. Commit with a Conventional Commit message.
7. Repeat for the next behaviour.

A task is done only when its tests are green **and** the full suite and CI are green.

## Versioning

- **SemVer** for `versionName`: `MAJOR.MINOR.PATCH`.
  - `0.x.y` during development (pre-1.0, breaking changes allowed freely).
  - `1.0.0` at the first usable release.
  - Bump `MINOR` for each shipped phase, `PATCH` for fixes.
- `versionCode` is a monotonically increasing integer, incremented on every release build. Never reused.
- Tag releases in git as `vX.Y.Z`; a tag must correspond to a signed APK.

## Git & GitHub

- `main` is always buildable and installable. Never commit directly to `main` once CI exists; use short-lived branches.
- Branch names: `feat/<phase>-<topic>`, `fix/<topic>`, `chore/<topic>`, `docs/<topic>`.
- **Conventional Commits** (`feat:`, `fix:`, `refactor:`, `test:`, `docs:`, `chore:`). One logical change per commit.
- Squash-merge feature branches. Delete branches after merge.
- PRs even when solo: they give CI a target and a place to write the "why".
- Keep `CHANGELOG.md` (Keep a Changelog format), updated per phase/release.
- No force-push to `main`, no rewriting shared history.
- `.gitignore` must exclude keystores, `local.properties`, build output, and any real financial data exports.

## Code quality

- Language: Kotlin only; Compose for UI; no XML layouts except where unavoidable.
- Formatting/static analysis: Android lint now; ktlint + detekt enforced from Phase 10. CI fails on violations.
- Public-facing domain logic (money math, classification, budgets) lives outside UI and is **unit-tested**.
- Money is `Long` minor units (paise or cents) — never `Float`/`Double`/`BigDecimal` for storage.
- No secrets or API keys in the repo.
- Prefer small, named functions over comments; comments explain *why*, not *what*.

## Architecture & state

- **MVVM + unidirectional data flow.** A screen is a stateless composable plus a ViewModel exposing an immutable `UiState` through `StateFlow`. Events go up, state comes down.
- No business logic in composables. A composable may format for display; it may not decide what a transaction means.
- Every screen's `UiState` models **Loading, Empty, Error, and Content**. None may be omitted.
- One ViewModel per screen. Collect with `collectAsStateWithLifecycle`.
- Multi-step operations (add transaction, transfer, reconcile, close billing cycle) live in a **use case**, not a ViewModel and not a DAO. ViewModels call use cases.
- Repositories own Room access and expose **domain models**, never entities. Map entity ↔ domain at the data boundary.
- Domain layer has no Android imports and takes `Clock`/dispatchers as parameters, so it is testable without a device.
- Structured concurrency only: `viewModelScope` or `lifecycleScope`. Never `GlobalScope`, never fire-and-forget.
- One source of truth: Room is it. UI state is derived, never a second copy of financial truth.

## Kotlin & Compose conventions

- `val` by default; immutable data classes; no mutable collections in `UiState`.
- Sealed interfaces for finite states; exhaustive `when` with no `else` escape hatch.
- No `!!`. Handle null explicitly. No exceptions for expected failures.
- Compose: small stateless composables, hoisted state, pass lambdas — never pass a ViewModel down.
- `LazyColumn` items always have stable `key`s. Avoid allocation and work inside composition.
- Material 3 tokens only. No hardcoded colours, dimensions, or typography; use the theme.
- All user-facing text in `strings.xml` with plurals. No string literals in composables.
- Type-safe Navigation Compose routes; no string route concatenation.
- Every screen has `@Preview`s using fake data — never the database.

## Visual design

- `docs/DESIGN.md` is the visual source of truth: typography, colour, spacing, charts,
  components, motion, copy.
- **Visualization first.** Show the shape before the number; charts lead, tables support.
- Money uses **tabular numerals** and never truncates. Shrink the type scale, not the data.
- One accent colour. Semantic colours carry meaning; never colour alone.
- Charts: bars start at zero, no 3D, no dual axes, no chartjunk, 5–7 categorical colours.
- Every chart has a title, timeframe, empty state, accessible text summary, and a data-table
  alternative.
- Privacy mode masks chart values and axis labels, not just text.
- Screenshot tests cover light, dark, privacy, and empty states.

## Money, dates, and data model

- **Money is `Long` minor units (paise/cents). Never `Float`/`Double`.** Each account has a `currency` from a data-driven registry (`Currency` + `Currencies`), persisted by code. Adding a currency is data, not a formatter change. There is **no FX conversion** in v1: amounts are never converted, and cross-currency totals are shown per currency.
- Store a non-negative amount plus a `TransactionType` (`INCOME`, `EXPENSE`, `TRANSFER`). The sign is derived once, never stored twice.
- Rounding is half-up to the minor unit at input boundaries only; never round intermediate sums. Documented in one place.
- IDs are client-generated **UUID v7**, not auto-increment — safe for future sync and merges.
- Accounting date is a `LocalDate`; audit timestamps are instants. Use `java.time` (minSdk 26). A transaction keeps the local date it was recorded on.
- Enums persist as stable string codes via `@TypeConverters`, never ordinals. Renaming an enum value is a migration.
- A transfer is one atomic `@Transaction` with two linked legs. It must never be represented as two unrelated rows.
- Foreign keys and indices on `accountId`, `categoryId`, `date`. Writes on the IO dispatcher; reads via `Flow`.
- Soft-delete accounts and categories (so history survives); hard-delete transactions with an undo buffer.

## Error handling

- Expected failures are values (`Result` or a sealed `DomainError`), not exceptions.
- Map domain errors to user-facing messages in the UI layer. Never surface raw exception text.
- Never catch and ignore. Log locally (no telemetry) with enough context to reproduce.
- Validate at the domain boundary: amount > 0, account exists, category exists, date within sane bounds.
- A failed operation leaves the database unchanged — no partial transfer legs, no orphaned rows.

## Design system & visualization

**Direction:** premium, refined, approachable, scannable. Visualization-first: when a chart
communicates a pattern better than a list, lead with the chart. The app should feel calm and
expensive — not busy.

**Visualization rules**
- One primary insight per screen. The biggest number answers the screen's question.
- Default to a visual: account sparklines, category bars, monthly trend line, budget rings,
  calendar heat map.
- Chart choice: bars for comparison, lines for change over time, rings/progress for targets,
  heat maps for calendar density. Pie only at ≤ 5 slices; otherwise ranked bars.
- Bars start at zero. Never truncate an axis to exaggerate change. Always label units and
  currency.
- Every chart is paired with a plain-language takeaway and an accessible text/table
  equivalent. Charts are not the only way to read the data.
- Chart values go through `MoneyFormatter`; privacy mode blurs chart labels and tooltips
  too.
- Downsample long series; never render thousands of points.

**Typography**
- One type family. Three or four sizes with a clear hierarchy.
- Large, tabular-figure numbers for money; right-align amounts in lists and align decimals.
- Intentional weights, tracking, and line height. No default-looking screens.
- A custom font is allowed only with a licence that permits app bundling; evaluate in Phase 5.

**Layout & interaction**
- Generous whitespace, clear grouping, progressive disclosure. Scannable in two seconds.
- Material 3 tokens only. A restrained palette with one accent. Colour carries meaning,
  never decoration.
- Motion is functional: 150-250 ms, interruptible, respects reduced-motion.
- Every screen has Loading, Empty, Error, Content. Empty states teach, not scold.
- Contrast meets WCAG AA; font scale to 200%; chart palettes are colour-blind safe.

**Anti-patterns**
- No 3D charts, gauges, or dual-axis trickery.
- No colour-only meaning, no wall of numbers, no chart without a takeaway.
- No animation that delays the user; no trend effect that hurts clarity.

## Accessibility & localisation

- Icon-only buttons need content descriptions; decorative icons get `null`.
- Touch targets ≥ 48dp. Layouts survive font scale up to 200% without clipping.
- Contrast verified in light and dark using Material 3 tokens.
- Never encode meaning in colour alone — pair with text, icon, or shape.
- All strings externalised with plurals; no concatenation for sentences.
- Currency, dates, and numbers go through locale-aware formatters. Indian grouping comes from the one money formatter.

## Performance

- Release builds use R8 and a baseline profile.
- Transaction lists use Paging 3 or windowed queries — never load every row.
- Index hot queries; measure with `EXPLAIN` before optimising.
- Stable keys and `remember` to avoid recomposition; no heavy work in composition.
- Budgets: cold start under ~1.5s on a mid-range device, no frame over 16ms during scroll. Measure, don't guess.

## Testing

- **TDD is mandatory.** No production code without a failing test first: write the test, watch it fail for the right reason, write the minimum to pass, then refactor.
- Tests written after the code are not accepted as TDD; delete and rewrite from the test.
- Unit tests cover: currency formatting, transaction classification, budget math, balance/reconcile logic, date boundaries.
- Room DAO tests cover queries and migrations, using an in-memory database.
- At least one UI smoke test per shipped screen, plus ViewModel/state tests.
- Screenshot tests (Roborazzi) cover each screen in light, dark, and privacy modes.
- Every bug fix begins with a regression test that fails before the fix.
- Test names state behaviour; one behaviour per test; assert observable behaviour, not implementation.
- A phase is not "done" if it broke an earlier phase's exit criteria.
- The full suite must pass before any commit that claims a task is complete — run the project command, not just the new test file.
- **Prefer fakes over mocks.** Hand-written in-memory repositories are clearer and less brittle than mock frameworks; mocks are reserved for external boundaries.
- Inject a fixed `Clock` and a `TestDispatcher`; tests must be deterministic and never depend on the wall clock.
- Test our behaviour, not the framework's. Do test our queries, our ViewModel state, and our screen behaviour; do not test Room's or Compose's own internals.
- Room migration tests use `MigrationTestHelper` against every prior schema version.
- Tests run in the JVM by default; instrumentation is only for what genuinely needs a device.
- One assertion per behaviour; a failing test must point at one cause.

## Data & migrations

- Room schema exported; every schema version committed.
- Once a schema ships in a release, it is immutable — add a new migration, never edit the old one.
- Migration tests required before any release that changes the DB.
- If/when backup (#37) is built, its format must be versioned and forward-compatible.

## Privacy & security

- Local-only by default; **no network permission** unless a feature explicitly requires it.
- No analytics, crash reporting, or tracking SDKs.
- `android:allowBackup="false"` and `dataExtractionRules` configured so the database is never cloud- or adb-backed up.
- `FLAG_SECURE` on money screens prevents screenshots and hides the recents thumbnail.
- Biometric lock protects access. The Room database is encrypted with SQLCipher; its random
  passphrase is wrapped by a non-exportable Android Keystore AES-GCM key stored in
  `noBackupFilesDir` (ADR-0011). The wrapping key is not auth-bound so background reminders
  can still open the database.
- CSV exports are plaintext by design and are the user's responsibility once saved or shared.
- Every component declares `android:exported` explicitly; only the launcher is exported.
- Android 12+ `PendingIntent`s use `FLAG_IMMUTABLE`.
- No `WebView`, no dynamic code loading, no reflection outside vetted libraries.
- Never commit real transaction data, screenshots with real amounts, or the release keystore.
- Users can delete all local data from Settings; deletion is explicit and irreversible.
- Prefer AndroidX/Google libraries; unknown SDKs are rejected.

**Threat model (v1):**
- Lost/stolen device → biometric lock (#38).
- Shoulder surfing in public → privacy mode blur (#44).
- Screenshots / recents thumbnail → `FLAG_SECURE`.
- Cloud or adb backup leaking the DB → `allowBackup=false`.
- Logs leaking finances → never log amounts, merchant names, or account numbers; log IDs and error types only.
- Rooted device or a malicious app reading app-private storage → mitigated at rest by
  SQLCipher + Keystore-wrapped passphrase (ADR-0011); a process actively running as Chiu on
  an unlocked device is still out of scope.

## Anti-patterns — never do these

- Never store money as `Double`/`Float`.
- Never format money outside `AmountText`/the single formatter.
- Never hardcode user-facing strings, colours, or dimensions.
- Never touch the database from the main thread.
- Never use `GlobalScope` or unstructured coroutines.
- Never use `!!`.
- Never catch and ignore an exception.
- Never put business logic inside a composable.
- Never call `System.currentTimeMillis()` in domain code — inject `Clock`.
- Never add the `INTERNET` permission without an ADR.
- Never edit a Room migration that has shipped.
- Never use `fallbackToDestructiveMigration()` in a release build.
- Never write production code before its failing test.
- Never mark work done without running the full suite.

## Architecture decision records (ADR)

- Hard-to-reverse or surprising decisions get an ADR in `docs/adr/NNNN-title.md`: context, options, decision, consequences.
- An ADR is required before: adding a dependency, adding a permission, changing the money representation, choosing DB encryption, or changing the storage model.
- ADRs are append-only. Supersede an old one; never rewrite it.

## Pull request & review checklist

- [ ] Tests were written first, watched fail, and now pass; full suite green.
- [ ] The change does one thing and the diff is small.
- [ ] No money outside `AmountText`; privacy mode still covers new money UI.
- [ ] Loading, Empty, Error, and Content states all present.
- [ ] Strings externalised; content descriptions added; 48dp targets.
- [ ] No new permission or dependency without an ADR.
- [ ] Schema change has a migration and a migration test.
- [ ] `CHANGELOG.md` updated.

## Definition of Done (per phase)

A phase is done only when all of these are true:

- [ ] Features implemented and match the selected list.
- [ ] App builds and installs from a clean clone.
- [ ] Unit tests written and passing for new logic.
- [ ] Every new behaviour has a test that was watched failing before the implementation.
- [ ] Full test suite green (`./gradlew testDebugUnitTest`), not only the new test.
- [ ] Previous phases' exit criteria still pass (manual smoke check).
- [ ] `CHANGELOG.md` updated.
- [ ] CI green; changes merged to `main`.
- [ ] No new lint/detekt warnings.
- [ ] All money rendered through `AmountText`; no ad-hoc formatting anywhere.
- [ ] New money UI is covered by privacy mode (blur) where applicable.
- [ ] Every touched screen handles Loading, Empty, Error, and Content.
- [ ] User-facing strings externalised; icon buttons described; touch targets ≥ 48dp.
- [ ] Any new dependency, permission, or schema change has its ADR/migration.

## Decisions (locked)

1. **Storage:** local-only, fully on device. No server, no account, no network.
2. **Platform:** native Android from the start (Kotlin + Compose).
3. **Entry & edit:** phases 2 and 3 are in — fast manual entry, edit/delete, ledger.
4. **Payment method (#16):** dropped. Account is always recorded; payment channel is not.
5. **Backup/restore (#37):** not required for v1; deferred.
6. **App identity:** display name **Chiu**; application id `com.chiu.finance`; `minSdk 26`.
7. **Phone-only for v1.** No web app, Electron, or desktop client. Native Android is the single codebase; keep money/domain logic platform-agnostic so a desktop Compose client stays possible later.
8. **Privacy mode (#44)** is a display mask, not encryption. Biometric lock (#38) is the real access control.
9. **Dependency injection:** Hilt with KSP. Not manual DI — one standard, consistently applied.
10. **Charts:** Vico (Compose-native, maintained). Rejected: MPAndroidChart (View-based, stale).
11. **Money:** `Long` minor units (paise/cents), non-negative amount + `TransactionType`. Currency is per account, **data-driven** (`Currency` + `Currencies`; INR and USD enabled now, more can be added without formatter changes), with selectable Indian or Western grouping. No FX conversion in v1.
12. **IDs:** client-generated UUID v7.
13. **Dates:** `java.time`; `LocalDate` for accounting, instants for audit.
14. **Data safety defaults:** `allowBackup=false`, `FLAG_SECURE` on money screens.
15. **DB encryption:** SQLCipher with a Keystore-wrapped random passphrase (post-1.0,
    ADR-0011). The 1.0.0 build was plaintext; the first launch of this build migrates it.
16. **Visual direction:** visualization-first and premium/refined/scannable, governed by `docs/DESIGN.md` and ADR-0004. Charts are first-class, not decoration.
16. **Design:** visualization-first, premium and scannable. Charts are product, not decoration; every chart has a takeaway and an accessible text equivalent. See "Design system & visualization".
