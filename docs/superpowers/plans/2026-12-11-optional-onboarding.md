# Optional Onboarding Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Ship the one-time, skippable four-screen onboarding with appearance, currency/grouping, and first account, backed by an atomic preference completion and an existing-install backfill.

**Architecture:** Add nullable onboarding/theme bootstrap preferences and a Hilt `OnboardingViewModel` that stages choices, creates the first account through the existing repository, and completes in one DataStore edit. Gate `MainNavigation` behind the onboarding state; the flow wraps itself in the staged `ChiuTheme`.

**Tech Stack:** Kotlin 2.3.20, Compose, Hilt, DataStore, Room, JUnit/Robolectric.

**Spec:** [`docs/superpowers/specs/2026-12-10-emerald-editorial-onboarding-design.md`](../specs/2026-12-10-emerald-editorial-onboarding-design.md) (Onboarding sections)

## Global Constraints

- Skip top right on steps 1–3; Back on 2–3; four dots; one-time only; no resume surface.
- All inputs optional; blank/default values remain valid.
- New installs stage Light; existing installs with an account backfill System and never see the flow.
- Complete theme/currency/grouping/completed in one DataStore edit.
- First account saves immediately through `AccountRepository`; Ready shows the real account.
- No new dependencies; strings in `strings.xml`; money through `AmountText`.

## Review Focus

- **Existing installs:** an account-bearing install must never see onboarding and must keep System theme.
- **Skip semantics:** what the user picked before Skip is what persists, not hard defaults.
- **Theme preview:** switching appearance in onboarding changes the flow immediately but not the app until completion.
- **Atomic completion:** a preference-write failure leaves the flow open; the account remains.
- **Large text:** all four steps scroll and actions stay reachable at 200% font.

---

### Task 1: Bootstrap preferences and `OnboardingViewModel`

**Files:**
- Modify: `domain/preferences/UserPreferences.kt`, `PreferencesRepository`, `DataStorePreferencesRepository`, `FakePreferencesRepository`
- Create: `ui/onboarding/OnboardingViewModel.kt`, `ui/onboarding/README.md`
- Test: `ui/onboarding/OnboardingViewModelTest.kt`, `data/preferences/DataStorePreferencesRepositoryTest.kt`

**Interfaces:**
- `UserPreferences.onboardingCompleted: Boolean? = null`
- `PreferencesRepository.completeOnboarding(themeMode, defaultCurrency, groupingOverride)`
- `OnboardingUiState`: `Loading`, `ShowOnboarding`, `App`
- `OnboardingStep`: `WELCOME`, `CURRENCY`, `ACCOUNT`, `READY`
- `OnboardingViewModel` with staged `theme`, `currency`, `grouping`, step, account fields, errors; `next/back/skip/finish`, account setters, `addAccount`.
- New install (no accounts, flag null) → Show, Light staged.
- Existing install (accounts, flag null) → backfill System + App.
- Flag true → App.

Tests: defaults, backfill, skip-persists-staged, complete-atomic, account save/validation failure. Fake records.

### Task 2: Four-screen onboarding UI

**Files:**
- Create: `ui/onboarding/OnboardingScreen.kt`
- Modify: `res/values/strings.xml`
- Test: `ui/onboarding/OnboardingScreenTest.kt`

UI: forest Welcome cover (mark + “Your money, in focus.”), appearance cards, step 2 currency/grouping with live sample, step 3 account form, step 4 Ready summary. Progress dots, Skip, Back. `ChiuTheme(themeMode = staged)` wrapper.

Tests: Skip reaches App callback; appearance changes the flow theme; currency sample updates; account creates and Ready shows it; 200% font displays actions.

### Task 3: Gate the app and close out

**Files:**
- Modify: `MainActivity.kt`; add OnboardingViewModel wiring.
- Modify: `progress.md`, `HANDOFF.md`, `CHANGELOG.md`.

MainActivity collects onboarding state; Loading → paper surface; Show → OnboardingScreen; App → MainNavigation. Verify: full suite, lint, render all four steps light/dark, update Phase 8.5 to Done, next Phase 9.
