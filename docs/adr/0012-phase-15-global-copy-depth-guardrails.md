# ADR-0012: Global copy, Phase 15 depth scope, guardrails and Live Updates

- **Status:** Accepted
- **Date:** 2026-12-15
- **Deciders:** t4ngentt

## Context

Phase 15 tightens copy, core money journeys, settings/local-only trust, and evaluates four
larger depth candidates. The app is being treated as **global** for now: localized vocabulary
changes (for example UPI/person-payment wording and country-specific preset names) must not
be added yet. Two depth candidates would also require schema migrations or cross-screen scope
state that should not be improvised inside a polish phase.

## Decision

### 1. Vocabulary pass deferred (global copy)

- Do not change or add localized vocabulary yet, including UPI or country-specific terms.
- New Phase 15 copy uses neutral English and no localized labels.
- Existing terms stay unchanged until a localization strategy is agreed; the general
  vocabulary pass is deferred to a later phase.
- Bill starter presets use neutral names (Rent, Savings, Credit card bill, Broadband, Mobile
  recharge, TV, Electricity); localized preset names are deferred.

### 2. Depth candidates — scoped and deferred

All four depth candidates are explicitly deferred; none adds schema, preferences, or
permissions in 1.1.x.

| Candidate | Scope decided | Disposition |
|---|---|---|
| Needs review queue | Could reuse uncategorized entries, but duplicate/pending/unsettled/missing-cash resolution states need persisted fields, a resolution model, and a Home count. Uncategorized entries remain filterable today. | Deferred until a dedicated schema/UX phase; no new columns now. |
| Payment receipt metadata | Optional VPA/UTR/reference, local Success/Pending/Failed state, and instrument (All/UPI/Card) filter would touch transaction schema, migration, CSV columns, entry sheet, filter sheet, and local-only copy. | Deferred; no schema migration in 1.1.x. Existing merchant/note/tags/spend class stay as the manual record. |
| Saved scopes / “Track from” | Needs one shared period/account/filter scope definition across Ledger and reports plus persisted preferences; saved-entry templates already exist in Add and remain first-class. Credit-card dues/cycle fields remain visible from the ledger/dues surfaces. | Deferred until a shared reporting-scope model is designed. |
| Ledger row peek & chart grammar | Existing rows expose merchant/note/tags/account with an explicit edit action; no core action is hidden behind a gesture. Chart grammar stays ordered bars, trend line, budget progress, and Flow Sankey with a data table; no dual axes, 3D, rainbow ramps, or extra chart types. A waterfall evaluation is deferred. | Deferred; keep the current small grammar and accessibility table. |

### 3. Guardrails (verified)

- No AI assistant tab, mascot, orb, personality, or chat surface.
- No financial-health score, mood, streak, gamification, or coaching card.
- No autopilot ledger writes; all writes remain explicit user actions with Undo where
  appropriate.
- Deterministic on-device rules only; no new network permission, hidden upload, or cloud
  account; app remains local-only.
- No fake urgency or shame copy; errors are plain and live-region announced.

### 4. Live Updates policy

Android 16 Live Updates are reserved for finite, user-visible background jobs with named
milestones and completion/dismissal. Chiu currently has none that qualify:

- CSV export is a short foreground document-writer action.
- Reminders are local WorkManager notifications.
- Import/backup/restore and monthly reconciliation long-running jobs are not built.

No Live Updates notification or permission is added. If backup/restore or import jobs are
added later, evaluate Live Updates then — never for insights or recommendations.

## Consequences

- Phase 15 ships global-neutral copy and journey/settings improvements without localization
  churn.
- The four depth candidates have a clear scope record for a later phase; no speculative
  columns or half-built queues exist.
- Guardrail and local-only trust are documented and regression-tested.
