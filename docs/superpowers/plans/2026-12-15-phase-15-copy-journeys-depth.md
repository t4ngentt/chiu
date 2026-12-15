# Phase 15 — Copy, Journeys & Depth Implementation Plan

> **Status:** Complete, 2026-12-15. **Verification:** 574 tests, 0 failures; `lintDebug`
> 0 errors / 26 warnings. Localized vocabulary pass and localized preset names deferred by
> user decision for global copy; depth candidates explicitly deferred in ADR-0012. Device-only
> checks remain Phase 16.
>
> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [x]`) syntax for tracking.

**Goal:** Make Chiu speak like a careful Indian-money clerk, tighten the Transactions/Add/Bills/Calendar/Settings journeys, make the local-only contract visible, and evaluate depth candidates with an explicit ADR.

**Architecture:** UI/copy-first phase on top of Phase 14: string resources + small pure helpers for vocabulary/report summaries; screen/ViewModel events for transfer delete, bulk categorize undo, calendar due bills, and settings/export state. No schema, dependency, permission, or network change. Depth candidates that need new schema/preferences are scoped and deferred in ADR-0012 per the Phase 15 exit criteria.

**Tech Stack:** Kotlin, Compose Material 3, Navigation 3, Room 13, Robolectric Compose tests.

**Spec:** [`docs/Chiu.md`](../../Chiu.md) Phase 15 + [`docs/DESIGN_RECOMMENDATIONS.md`](../../DESIGN_RECOMMENDATIONS.md) §9.

## Global Constraints

- No schema/dependency/permission/network change; keep local-only contract and no AI/score/mascot patterns.
- Money only through `AmountText`; privacy mode hides every amount.
- Preserve 48dp targets, 200% behavior, sticky/IME-safe forms, Phase 14 back/sheet/focus behavior, and quiet motion tokens.
- Global copy only: do NOT change or add localized vocabulary (e.g. UPI or country-specific terms) yet; keep existing terms unchanged and defer the vocabulary pass to a later localization phase. New copy uses neutral English.
- Depth items must be implemented with tests/migrations or explicitly deferred by ADR/issue.
- TDD: add tests for each named Phase 15 behavior; update older tests affected by intentional UI changes.

## Review Focus

- Filter context header count/total matches the current filtered rows and clears all criteria.
- Transfer delete/undo restores both legs atomically; no orphan leg ever remains.
- Bulk categorize requires explicit confirmation; success/failure and Undo preserve the original categories.
- Add sheet defaults to the most recently used active account, keeps category under Amount/Type, and keeps date/account context visible.
- Bill day/month pickers cannot submit invalid values and presets prefill sensible defaults.
- Calendar day action opens Add with the selected date, and future open bill occurrences render hollow markers + Due rows only in the month/currency shown.
- Settings Manage is near the top, Preview is adjacent to grouping, Lock-after collapses when biometrics are off, and local-only/last-export copy is visible.
- Net Worth uses string-resource type labels, tappable rows into the Ledger, and a real trend takeaway.

---

### Task 1: Copy cleanup (vocabulary pass deferred)

- [x] Leave localized vocabulary unchanged for now (explicit user decision: global app). Do not add UPI or country-specific wording; record the deferral in ADR-0012.
- [x] Remove dead strings and spec/backend phrasing; keep new copy neutral and careful.
- [x] Move English summary construction out of domain (`ReportCalculator`, `BudgetCalculator`, `FlowCalculator`) into UI string resources/helpers; update tests/previews.
- [x] Add copy-tone tests (no banned AI/score/streak/mood wording; no developer/spec instructions).

### Task 2: Transactions journey

- [x] Remove permanent tag-chip row; shorten search placeholder to “Search transactions”; keep Select visible.
- [x] Add filtered context header with criteria label, filtered count/total, and Clear; hide “Spent this month” while criteria active.
- [x] Add selected-row sage wash + `selected` semantics; keep criteria scroll reset.
- [x] Add read-only transfer detail sheet + atomic transfer delete (both legs) + Undo restoring both legs; name deleted transaction/context in snackbar.
- [x] Add bulk-categorize confirmation dialog, success/failure snackbar, Undo restoring original categories; keep selection on failure.

### Task 3: Add-sheet journey

- [x] Default new entry to most recently used active account; keep first-account fallback.
- [x] Move Category directly under Amount/Type; keep account/date context visible at a glance.
- [x] Move P2P classification into More details as a human-worded “Paid a person” toggle with hint; keep edit classification.
- [x] Add date entry method `openForDate(date)` for Calendar.

### Task 4: Bills and Calendar journeys

- [x] Add neutral starter bill presets (Rent, Savings, Credit card bill, Broadband, Mobile recharge, TV, Electricity) prefilling name/cadence/day; defer localized preset names.
- [x] Replace free-text bill day/month fields with pickers (1–31/last day, month names) and inline validation; keep sticky Save/IME/mark-paid.
- [x] Calendar day sheet: “Add expense on {date}” hides day sheet and opens Add with that date; empty day has the action.
- [x] Calendar shows future open bill occurrences as hollow markers and lists them under Due; empty/account states keep actions.

### Task 5: Settings, local-only, Net Worth and Flow

- [x] Reorder Settings: Manage near top (Categories/Tags/Bills); Preview directly under grouping; Lock-after only when biometric lock is on; Data/Export next to Security.
- [x] Add local-only card (“On this device”, no cloud/SMS/bank connection, nothing leaves device), last export time, and explicit “Saved to <file>” after export.
- [x] Net Worth: string-resource type labels, tappable account rows → Ledger, real trend takeaway; Flow labels updated and drill-down kept.

### Task 6: Guardrails, depth ADR, verification and docs

- [x] Create ADR-0012 scoping/deferring Needs-review queue, payment metadata fields, saved scopes, ledger peek/chart grammar, the localized-vocabulary deferral, guardrails, and Live Updates policy.
- [x] Update `docs/Chiu.md`, `progress.md`, `HANDOFF.md`, `README.md`, module READMEs, and `CHANGELOG.md` after full verification.
