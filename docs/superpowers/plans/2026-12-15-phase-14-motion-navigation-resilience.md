# Phase 14 — Motion, Navigation & State Resilience Implementation Plan

> **Status:** Complete, 2026-12-15. **Verification:** 554 tests, 0 failures; `lintDebug`
> 0 errors / 29 warnings. Device-only checks remain Phase 16.
>
> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [x]`) syntax for tracking.

**Goal:** Make Chiu's motion quiet, Android-native and reduced-motion safe; make system/predictive back, sheets, focus/IME and transient UI state survive navigation, rotation and process death.

**Architecture:** Add one `ChiuMotion` token object and route existing Compose transitions through it. Add explicit Navigation 3 transition specs and root-tab back handling. Keep ViewModels as the owners of drafts/filters via `SavedStateHandle`, keep Compose-only visibility flags in `rememberSaveable`, and keep the sheet composed until `sheetState.hide()` finishes.

**Tech Stack:** Kotlin, Jetpack Compose Material 3, Navigation 3 1.0.1, Vico 2.4.4, Robolectric Compose tests.

**Spec:** [`docs/Chiu.md`](../../Chiu.md) Phase 14 + [`docs/DESIGN_RECOMMENDATIONS.md`](../../DESIGN_RECOMMENDATIONS.md) §7/M-H1–M-M11.

## Global Constraints

- No schema, dependency, permission, network, palette or font-family change.
- No bounce/overshoot; two curves only (`Enter` 0.16,1,0.30,1; `Exit` 0.40,0,1,1); max routine motion 240ms; shifts 8dp/24dp, never screen-width fractions.
- All routine motion uses Compose animation APIs so `MotionDurationScale` applies; no hardcoded state-sequencing `delay()`.
- Privacy hide and lock appearance snap; unlock fade-in only.
- Preserve 48dp targets, tab/selected semantics, quiet dock and existing Phase 12–13 behavior.
- Write failing tests first for each slice; keep the app buildable and commit coherent slices.

## Review Focus

- Double-tapping onboarding CTA mid-transition must advance at most one step.
- Back on a non-Home root tab returns Home; back on Home still exits normally; detail routes pop.
- Rotation/lock must not re-open the keyboard after focus was dismissed; amount focus happens once per sheet opening.
- System back or scrim during a save must not discard failure feedback.
- Sheet save/delete/close must animate through `hide()` before state is dropped; snackbar/Undo must not wait on animation or target stale data.
- Reduced motion (`scaleFactor = 0`) must snap transitions without breaking state sequencing; `0.5` still completes.

---

### Task 1: Motion tokens and consistency

**Files:** Create `ui/motion/ChiuMotion.kt`; modify `OnboardingScreen.kt`, `CalendarScreen.kt`, `ChartComponents.kt`, `BudgetsScreen.kt`, `LockShell.kt`, `AmountText.kt`, `AddTransactionSheet.kt`.

- [x] Add `ChiuMotion` with durations (`snap 0`, `micro 120`, `inline 180`, `screenIn 220`, `screenOut 160`, `tab 120`, `max 240`), `Enter`/`Exit` cubic curves, inline/screen dp shifts, and reusable tween builders. Spring only for dock gesture settle.
- [x] Replace onboarding/calendar fraction slides with `≤24dp` + fade; guard onboarding CTA while `updateTransition(...).isRunning`; remove default height `SizeTransform`; add inline spinner + disabled label while saving.
- [x] Make chart bars (category + budget) change-only `inline` ≤200ms; verify Vico does not run a longer default by setting animation spec / disabling first-frame animation; animate Add-sheet "More details" at 180ms.
- [x] Keep unlock fade but ensure lock/hide snaps; add `ChiuMotionTest` and reduced-motion Compose tests at scale 0 and 0.5.

### Task 2: Navigation transitions, predictive/system back and manifest

**Files:** Modify `Navigation.kt`, `AndroidManifest.xml`, `docs/Chiu.md` constraints; create navigation tests.

- [x] Add explicit `transitionSpec`, `popTransitionSpec`, `predictivePopTransitionSpec`: push fade + 24dp shift (220/160), pop/predictive share target spec, root tab switch 120ms crossfade with no slide.
- [x] Handle back: pop drill-downs; non-Home root tab returns Home; Home root remains normal activity exit. Add `BackHandler` for root tab fallback.
- [x] Add `android:enableOnBackInvokedCallback="true"` on `<application>`; remove `<application android:windowSoftInputMode>` (use Activity’s default edge-to-edge/IME padding).
- [x] Tests: `back_from_non_home_tab_returns_home`, `navigation_transition_specs_are_bounded`, manifest opt-in assertion.

### Task 3: Onboarding resilience

**Files:** Modify `OnboardingScreen.kt`, `OnboardingViewModel.kt`, `OnboardingScreenTest.kt`, `OnboardingViewModelTest.kt`.

- [x] Add `BackHandler` on steps 2–4 (`back()`), guarded while saving; keep one Skip outcome (Welcome/Currency only).
- [x] Add `SavedStateHandle` to `OnboardingViewModel` (default `SavedStateHandle()` for tests), persisting step, staged choices and fields; restore draft on process death and clear on completion.
- [x] Guard `next()` during transition via `AnimatedContent` transition state; test `onboarding_system_back_steps_back_without_finishing_activity` and `onboarding_double_tap_during_transition_does_not_skip_a_step`.
- [x] Inline saving spinner; remove `SizeTransform` height animation; 24dp shift.

### Task 4: Sheet continuity, focus/IME and saveable UI

**Files:** Modify `AddTransactionSheet.kt`, `AddTransactionHost.kt`, `TransactionsScreen.kt`, `CalendarScreen.kt`, `SettingsScreen.kt`, `TagPickerSheet.kt`, `Bill`/`Budget`/`Account` sheets where needed, `TransactionsViewModel.kt`, `AddTransactionViewModel.kt`.

- [x] Host keeps last form while `sheetState.hide()` runs on programmatic close; block dismiss while saving in both normal and widget paths; calendar day sheet hides before opening edit sheet.
- [x] Clear focus on saved-entry chip and before date/tag pickers; request amount focus once per opening after sheet is visible via `sheetState`/`rememberSaveable` flag, no 300/120ms delays; avoid refocus on rotation/lock.
- [x] `TransactionFilterSheet`: `imePadding()` + sticky action row, `rememberSaveable` draft/min/max; tests `filter_sheet_draft_survives_rotation` and `saved_chip_clears_focus_and_date_picker_does_not_leave_keyboard_open`.
- [x] Make add-sheet picker visibilities, transactions dialogs/selection mode, calendar selected day, and settings dialogs `rememberSaveable`; transfer `TagPickerSheet` query/editor visibility where reasonable.
- [x] Add `SavedStateHandle` restoration for `AddTransactionViewModel` form draft and `TransactionsViewModel` search/type/advanced filters; tests for process-death restore.

### Task 5: Snackbar insets and dock interaction

**Files:** Modify `Navigation.kt`, `FloatingDock.kt`, `DockMetrics.kt`, tests.

- [x] Snackbar host: `navigationBarsPadding().imePadding()`, dock clearance on root tabs, nav-bar-safe detail spacing; dismiss/replace stale save snackbars; use `collectLatest` + targeted Undo id for deletes.
- [x] Dock: one animated moving active indicator (measured bounds, `ChiuMotion.tab`), merged label + `Role.Tab`/`selected` semantics, 48dp targets, active reselect clickable (Calendar always today; root tabs reselect root/scroll reset token where available); test moving indicator tag + semantics + 360dp/200%.

### Task 6: Docs and verification

**Files:** Update `docs/Chiu.md`, `progress.md`, `HANDOFF.md`, `docs/superpowers/plans/...`, module READMEs.

- [x] Run `testDebugUnitTest`, `lintDebug`; record counts and any remaining device-only checks. Commit slices and update handoff to Phase 15.
