# Phase 17 — Production Feel & Craft execution ledger

Plan: [`2026-12-16-phase-17-production-feel-craft.md`](2026-12-16-phase-17-production-feel-craft.md)

## Task status

- [x] Task 1 — Money renderer truth (`f22f496`)
  - RED: new `AmountFitTest` / `AmountTextRevealTest` failed to compile for missing fit + reveal APIs.
  - GREEN: visible first composition stays sharp, only hidden→visible animates, hide snaps; fit floor 0.72 + two-line fallback; autoSize applied to `AmountText`.
- [x] Task 2 — Fail-closed lock overlay and privacy geometry (`fde9f77`)
  - `LocalLocked` + `Chiu*` modal wrappers suppress sheets/dialogs/menus while locked; Activity-scoped `AppLockViewModel` retains unlock across config changes and starts locked after process death.
  - `PrivacyGeometry` masks sparkline/trend/category-bar/budget/heat/Sankey geometry; privacy percentage text hidden.
- [x] Task 3 — Sheet/picker contract (`4751d4c`)
  - `sheetDismissDecision`, `rememberRetainedSheetState`, `ChiuSaveButton` spinner; creators retain forms through `hide()` → `onHidden`; `skipPartiallyExpanded = true` by default; saving/closing blocks dismissal; Add dirty guard covers back/swipe/scrim and uses saveable baseline; picker Confirm disabled without selection.
- [x] Task 4 — Dead ends and trust truth (`8c24970`)
  - Coming up → All bills; Calendar due rows → Bills; Accounts overflow → Net Worth; archived-account editing fixed via all-accounts flow; bill failures emit snackbar, skip has Undo; widget Saved/Undo has no timer + live region; Settings auth toggle gated on biometric lock, export state resets on leave + shows location; zero delta says No change; unset plan says Set plan.
- [x] Task 5 — Onboarding and restoration (`023b9e2`)
  - Status-bar/IME insets; step-keyed scroll reset; live-region/isError validation; decorative mark semantics; theme cards stack at 200%; progress dot contrast; LockScreen scroll-safe; NetWorth currency saveable; crash log off main; widget refresh only on pref change; Accounts menu + Bills delete dialog saveable.
- [x] Task 6 — Type ramp and money hierarchy (`b1c177c`)
  - `displayLarge 40/44`, `sectionTitle 20/26`, `titleMedium 16/22`, `moneyRow/moneySmall/moneyInline`, `meta 13/18`; KpiCard uses token; Kpi/Coming up/Bills/Budgets/NetWorth/charts/Flow/Calendar roles applied; Flow switches to full-label rows at ≥1.5×; Home range control wraps as chips at large text.
- [x] Task 7/8 — Icons, selection grammar and surface composition (`735bdcc`)
  - All icons route through `ChiuIcons` (Rounded/AutoMirrored-Rounded); bespoke Plan `DonutLarge` + bills `EventRepeat`; 20dp dock icons; shared `ChiuFilterChip` check icons; `ChiuChoiceRow` trailing radio; 48dp radio-semantic pickers; scalable tag marks; de-duplicated Category pickers; `ChiuTopAppBar` paper bars; de-carded Home quick actions/Coming up/Flow card/Flow table card/Bills rows; Accounts summary + edit rail; Settings gutters/rails; Flow duplicate title removed.
- [x] Task 9 — Color token experiments (`d4c4b99`)
  - Adopted dark tonal ladder (`#0C0F13` / `#181E27` / `#1E332B` / `#12352C`), calendar heat steps, neutral info discs; semantic error-container error state; contrast/ordering test. Light-paper depth deferred until rendered review (documented candidate `#F4EFE4`).
- [x] Task 10/11/12 — Choreography, accessibility and system surfaces (`8283ed3`)
  - Shared `TransferDetailSheet` across Transactions/Calendar/Ledger; inline `AnimatedVisibility` for Add-sheet transfer/P2P/favourite and Flow disclosure; retained Calendar selected-day border; dock content fade + size animation; heading semantics on sections/onboarding; live regions; Today/overflow descriptions; 48dp calendar cell min height; scroll-safe empty/error/lock states; explicit 48dp calendar target min height; branded cold-start frame; trimmed `chiu_mark`; widget loading background + Chiu-mark notification icon.
- [x] Task 13 — Design guards and verification (`a795ce2`)
  - `DesignGuardTest` guards centralized icon family, shared modal wrapper, no forbidden motion/delay/raw font sizes, motion ceiling. Full suite **604 tests, 0 failures**.
  - `lintDebug`: **0 errors / 26 warnings** (same warning count as pre-Phase-17 baseline; no new warnings); rendered preview matrix and device-only checks are carried into Phase 16 QA.

## Deferred / Phase 16 verification

- Real-value privacy-off preview renders + dedicated privacy variants + full-screen/inset/200%/320dp golden matrix.
- Device-only checks: TalkBack reading order, predictive back, lock vs open windows, IME/landscape insets, foldable/tablet resize, cold-start/splash, widget/launcher/notification surfaces, nonlinear 200% scaling.
- Secondary polish follow-ups noted honestly: onboarding day fields still numeric text fields; non-Add editor dirty guards are saving/retain-safe but not dirty-confirm dialogs; adaptive max-width container and full chart-table alternatives are not yet added; dock label/width uses size animation + fade rather than a single measured progress driver.


## Follow-up polish (2026-12-18)

- [x] **Onboarding day pickers:** shared `DayOfMonthPicker` replaces statement/due/EMI day text
      fields; preserves labels when blank, displays selected day, stacks at large text; tested.
- [x] **Dirty-discard guards across editor sheets:** `ChiuModalBottomSheet` now accepts
      `dirtyKey`/`dirtySignature`; Accounts, Bills, Budgets (all four forms), Category and Tag
      editors snapshot their baseline across rotation, intercept scrim/swipe/back, and show a
      Keep editing / Discard dialog; `ModalDirtyContractTest` covers both paths.
- [x] **Adaptive max-width:** `Modifier.chiuAdaptiveWidth(640dp)` centers the app shell
      (`NavDisplay`) and onboarding on wide/tablet windows; `AdaptiveContentTest` verifies
      width and centering at 1000dp.
- [x] **Complete chart alternatives:** `TrendDataDisclosure` collapses/expands a full
      per-point table (plus period total where supplied) for Dashboard and Net Worth trends;
      sparkline descriptions include point counts; `ChartAlternativesTest`.
- [x] **Calendar targets at 320dp:** `BoxWithConstraints` keeps 48dp grid cells; narrow
      widths scroll the month grid horizontally instead of shrinking cells; 320dp/360dp tests
      assert 48dp targets.
- [x] **Restoration & motion polish:** TagPicker new-tag draft is saveable across rotation;
      dock indicator, content-size and label fade all use the same `ChiuMotion.tab()` token.
- [ ] **Still deferred:** rendered real-value preview/golden matrix and hardware QA (Phase 16),
      light warm-paper depth candidate pending rendered contrast review, and optional
      loading-to-content fade / Flow Sankey band hit regions.

## Verification log

- Toolchain restored in box: JDK 21, SDK platform 36, build-tools 36.0.0, 4G swap at `/tmp/chiu-swap`; Gradle cache `/home/codespace/.gradle`.
- `testDebugUnitTest`: **611 tests, 0 failures** (after 2026-12-18 follow-up polish).
- `lintDebug` (2026-12-18 follow-up): **0 errors / 26 warnings** (no errors; same warning count as the 26-warning baseline).
