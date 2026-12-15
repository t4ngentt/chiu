# Chiu 1.1.0

A statement-like design and UX release: clearer answers, honest numbers, quieter chrome,
stronger Chiu identity, and more resilient entry/recovery flows.

## Home & reports

- Home now leads with **Spent this period** and its trend; net cash-flow detail lives in Flow.
- **Where it went** category bars appear above the fold; quick actions sit in a quiet inline
  row; Net worth is hidden until meaningful; card/loan dues and bills merge into one
  date-ordered **Coming up** section that stays visible even when everything is paid.
- Period-aware Home subtitle and a distinct dark-mode hero (`ForestDark`), so the hero is
  clearly the primary surface in both themes.
- Flow Sankey labels live in reserved gutters with no collisions; captions use readable ink;
  category colours are stable and unique; more than six categories collapse into **Other**.
- Flow’s data table is behind a disclosure, rows are tappable to filtered Transactions, and
  the screen has period controls, a privacy eye, a 200% preview, and a Retry error state.

## Budgets & planning

- Budgets no longer show a red negative before a cap exists; a setup state explains how to
  start.
- Safe-to-spend shows a full breakdown: **Spent / Other commitments / Bills this month /
  Loan EMIs / Safe to spend**.
- Duplicate Budget alerts and Monthly plan cards are gone; status lives on category rows.
- Planning forms (bills, budgets, goals, contributions, accounts) keep Save above the
  keyboard with sticky footers and inline progress/disabled states.

## Trust & recovery

- Overlapping delete/Undo restores the specific transaction named by the snackbar; failed
  undos keep the transaction available and surface an error.
- Marking a bill paid uses the occurrence due date, has one primary action, supports visible
  failures, and allows Undo/un-pay.
- The add-transaction sheet cannot be dismissed during a save; failures stay visible.
- Unlocking preserves navigation/UI state behind a blocking lock overlay; biometric user
  cancellation returns to idle rather than showing an error; unlock fades in gently.
- Widget quick-add waits for accounts, handles zero accounts (`Add an account in Chiu first`),
  uses the stored theme, and shows **Transaction saved · Undo/Done** before closing.
- Shared **Couldn’t load this right now** error state with Retry across screens; Budgets and
  Bills empty states offer actions; export/delete show progress and reset safely.
- Privacy hiding snaps in one frame; Budgets, Calendar, Flow, and Ledger gained privacy eyes;
  invalid fields and inline errors are marked and announced.

## Identity, type & surfaces

- Budgets dock destination renamed **Plan** with a clearer `StackedBarChart` glyph.
- FAB is the only filled accent; active dock destination is a quiet tonal pill with tab and
  selected semantics; at large text the dock uses an icon-only layout plus an active dot
  instead of clipping labels.
- Removed the repeated emerald tick from every section heading; Settings groups, organizing
  rows, and budget rows sit on paper with hairlines instead of card walls.
- Added SemiBold tabular `moneyRow` / `moneyInline` styles for ledger amounts; body copy
  floor raised to 14sp; ledger balance labelled **Bal.**; account edit pencil muted.
- Onboarding Welcome and Lock use the sparrow-C mark + **Chiu** wordmark. Theme, currency,
  grouping, and account choices use one radio/check selection grammar; primary CTAs anchor in
  a bottom footer; duplicate Account-step Skip removed.
- Credit cards reveal credit limit, statement day, due day, and minimum due %; loans reveal
  EMI amount, tenure, and EMI day inline, with validation and a skip-for-now retry hint on
  save failure.
- Calendar uses three clearly separated heat levels, an outlined legend, a “Tap a day to see
  its entries.” hint, rounded ripple with 48dp cells, and no unexplained dot.
- Quick-action icons use minus/plus; travel has a clearer glyph; duplicated category text is
  removed from support lines; over-budget rows show explicit >100% status; large text wraps
  range and Coming up labels.

## Verification

- **535 unit/Compose tests, 0 failures**
- `lintDebug`: **0 errors / 28 warnings**
- Preview evidence: `docs/design-review-2026-12-15/previews/` and
  `docs/design-review-2026-12-15/phase13-previews/`
- Signed release artifacts: `chiu-release.apk` (**25,025,293 bytes**) and
  `chiu-release.aab` (**20,621,283 bytes**), both signed with the existing Chiu certificate
  and containing `libsqlcipher.so` for all four packaged ABIs.
- Device smoke for this build (especially new onboarding fields, lock overlay, widget
  confirmation, and large-text/TalkBack behavior) remains a recommended manual check; the
  prior 1.0.2 device check was clean.

## Release

- Version `1.1.0`, `versionCode` 4.
- SHA-256: APK `9e821f7b88257ac35546c8f3a3e21521f1a4b7937d33634a797693f593606bfd`;
  AAB `3c6c2a2800c84cc3060a2618ed35b9df342c2170ea82d67e74a936a13150b860`.
