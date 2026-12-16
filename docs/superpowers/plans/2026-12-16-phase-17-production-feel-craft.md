# Phase 17 — Production Feel & Craft Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Finish Chiu's production feel by removing trust/render bugs, enforcing one type/icon/selection/composition system, completing state choreography and form safety, and proving the result with rendered/real-value verification — without turning Quiet Ledger into animation-heavy AI-style UI.

**Architecture:** A Compose/design-system hardening phase on top of Phases 12–16. Add small shared primitives (`AmountText` reveal/fit rules, `LocalLocked`, shared retained-sheet guard, `ChiuPageHeader`, `ChiuChoiceRow`, explicit type/color shape tokens, shared transfer sheet, design guard tests) and apply them at every call site. No schema, dependency, permission, network, or localization change.

**Tech Stack:** Kotlin, Jetpack Compose Material 3, Navigation 3, Glance, Robolectric Compose tests, optional Android Baseline Profile/Macrobenchmark (no new dependency without a recorded reason).

**Spec:** [`docs/Chiu.md`](../../Chiu.md) Phase 17 + [`docs/DESIGN_RECOMMENDATIONS_2026-12-16.md`](../../DESIGN_RECOMMENDATIONS_2026-12-16.md) + [`docs/design-review-2026-12-16/`](../../design-review-2026-12-16/).

## Global Constraints

- Preserve Quiet Ledger identity: warm paper, deep ink/dark, one emerald family, IBM Plex Sans (bundled; tabular figures), 14sp body floor, 48dp touch targets, 4dp/8dp rhythm, two-tier surfaces, no gradients/glass/extra accent.
- Preserve locked motion policy: routine motion ≤240ms using `ChiuMotion` Enter/Exit only; no bounce/overshoot; never animate money values, privacy hide, lock appearance, theme colour changes, chart entrance, list filtering/selection reordering or system surfaces. Springs only for gesture-driven surfaces settling ≤220ms. `MotionDurationScale` 0 must snap; never sequence UI state with `delay()`.
- Preserve local-only/privacy/AI guardrails: no network/permission/schema change; privacy mode masks values *and* inferred geometry; no AI assistant/mascot/score/streak/confetti/autopilot.
- Keep copy global-neutral per ADR-0012: no localized vocabulary/preset changes.
- Money only through `AmountText`; all user-facing text from `strings.xml`; no new font family or dependency without recorded reason.
- TDD: failing test first (verified RED), minimum code (GREEN), full suite + lint, commit each coherent slice. Every task updates relevant previews/tests.

## Review Focus

- Visible money on first composition/scroll never blurs or count-ups; worst-case INR fits at 200%/320dp without clipping or mid-word wrapping.
- Unexpected lock always wins over any open sheet/dialog/menu; rotation never re-prompts biometrics; privacy hides charts/heatmaps/bars/Sankey geometry as well as labels.
- Every editor sheet either stays open with error or closes through `hide()`; dirty drafts survive swipe/scrim/back/rotation; save cannot be bypassed/lost.
- Dock/selection/calendar/chip/button feedback is immediate and coherent; no colour-only selection; no dead tap, inert identical row or silent failure.
- All primary screens have clear compositions, headings/semantics, live regions, 48dp targets, readable 200%/320dp/landscape/foldable layouts and accessible chart alternatives.
- Verification includes real-value privacy-off previews + dedicated privacy variants + full-screen/dialog/200% states, design guard tests, full suite green and lint 0 errors/no new warnings; hardware-only checks documented.

---

## 0. Philosophy → critique → fitted fix map

| Philosophy / why it matters | Critique evidence | Fitted fix | Task |
|---|---|---|---|
| **Money is data, not decoration.** In a ledger the number column *is* the interface; animating or soft-focusing values creates hesitation and distrust. | `AmountText` starts blur reveal on every first visible composition (`AmountText.kt:115-121`); 200% long INR has no fit rule; totals can collide; Flow truncates labels. | Gate reveal on real hidden→visible transition; add measured fit/two-line policy; long-INR + 200% fixtures; Flow switches to full-label table at large text. | 1, 6 |
| **Trust surfaces must be fail-closed across the whole system, not just the Activity window.** | Lock overlay doesn't cover Compose Dialog/Sheet/Popup windows; privacy masks numbers but leaks chart/bar/heat/Sankey geometry; rotation re-locks/re-prompts biometrics. | `LocalLocked` suppresses modal composition while locked; Activity-scoped `AppLockViewModel`; neutral masked geometry when privacy hidden. | 2, 3 |
| **A sheet is one contract: draft, safety, animation, error visibility.** | Add dirty guard bypassed by swipe/scrim and lost on rotation; save-close jump-cut; Account/Bill/Budget/Category/Tag hard-cut, partial-expanded, missing saving guards. | Shared retained-sheet close guard (`requestDismiss` → `sheetState.hide()` → `onHidden`), persisted dirty baseline, `skipPartiallyExpanded=true`, saving blocks dismiss, inline progress. | 3, 10 |
| **The unattended path is the product.** Dead ends and silent failures read as amateur more than missing flourishes. | Coming up caps at 3/no Bills link; calendar Due rows inert; archived transaction edit no-op; bill skip/snooze/pause/delete swallow errors; widget Undo closes in 1.5s; dead picker Confirm; Net Worth unreachable from Accounts. | Add exits/actions; emit failure events + Undo; fix archived edit; explicit widget Saved/Undo with live region; invalid picker Confirm disabled/Clear; Accounts entry to Net Worth. | 4 |
| **Quiet Ledger is an editorial system, not a component grab-bag.** Type and money hierarchy must be enforced, not reinterpreted per screen. | 12 size aliases vs documented five roles; amounts tie/lose to names; `KpiCard` local 40/46; Section vs row title drift; 200% wrap in Home range/Welcome cards. | Collapse `Type.kt` to documented roles + explicit money roles; apply across screens/charts/lists; design-rationale checks; stack large-text choices/reflow range control. | 5, 6, 8 |
| **Composition carries meaning; cards are for objects.** A wall of identical cards makes screens feel static/webpage-like. | Home stacks 8+ cards and four white quick-action tiles; Flow orphan Data table card; Bills cards each occurrence; Accounts no summary/Edit interrupts money rail; Welcome/Calendar/Flow dead tails; headers drift. | Shared paper header/TopAppBar; de-card Home/Coming up/quick actions/Flow disclosure; paper Bills rows; Accounts summary/edit rail; finish Welcome/Ready/Calendar tall-screen layout. | 7, 8 |
| **Emerald means action/selection/progress; icon family and selection grammar must be consistent.** | Emerald used decoratively on badges/Manage/empty/error; icons mix Rounded/Default/Filled/Outlined; three Settings left rails; onboarding splits two choice grammars; chips colour-only; pickers 36/44dp no radio semantics; tag text pinned fontScale=1. | Route icons through `ChiuIcons`; neutral informational discs; one `ChiuChoiceRow`; segmented for 2–3 options/list pickers for long lists; 48dp picker cells + radio/selected semantics; tag mark scaling; check icon on selected chips. | 5, 7, 9 |
| **Motion explains state change; static feel is missing choreography, not missing animation.** | Dock label/width snaps before moving pill; inline fields/Flow table/Lock-after hard-cut; save spinners missing; loading hard-cut; transfer sheet only on Transactions; selected day no retained cue. | Sync dock content/pill on one 120ms `tab()`; `AnimatedVisibility` 180/120 for conditionals; retained Calendar selection; shared transfer sheet; save spinner helper; optional single 120ms loading fade; central haptic policy. | 9, 10 |
| **Platform fluency and accessibility are product quality.** | No `heading()` semantics; missing live regions/isError on onboarding/Settings; calendar cells <48dp at 360dp; 36/44dp pickers; centered states not scroll-safe; no max-width/adaptive; default TopAppBar slab; cold-start unbranded spinner; widget/launcher/notification surface drift; restoration gaps. | Add heading/live-region/onClick labels/Today semantics; 48dp cells/pickers; scroll-safe states; centered max-width container; paper TopAppBar; branded neutral first frame; trimmed mark/widget/notification; saveable currency/range/dialog/menu/dirty baseline; move CrashLogger off main. | 8, 10, 11, 12 |
| **Enforcement beats intent.** Polish leaks because tokens/previews are not checked. | No real-value preview matrix, no design guards, synthetic reduced-motion tests, no worst-case long-INR/200%/320dp fixtures. | Real-value privacy-off preview wrappers + privacy variants + full-screen/dialog/200% matrix; source design guard tests; expanded reduced-motion/semantics/48dp tests; Macrobenchmark/Baseline profile plan; device QA checklist. | 5, 6, 13 |

---

## 1. File / component map

| Area | Primary files |
|---|---|
| Money/reveal/fit | `core/ui/AmountText.kt`, `ui/theme/Type.kt`, new `core/ui/AmountFit.kt` (pure fit policy) |
| Lock/privacy | new `ui/security/LocalLocked.kt`, new `ui/security/AppLockViewModel.kt`, `MainActivity.kt`, `ui/security/LockShell.kt`, `ui/theme/Theme.kt`, `ui/theme/Color.kt`, charts/budgets/flow/calendar |
| Sheets | `ui/components/RetainedModalSheet.kt`, `AddTransactionHost.kt`, `AddTransactionSheet.kt`, `AccountsScreen.kt`, `BillsScreen.kt`, `BudgetsScreen.kt`, `CategoryScreen.kt`, `TagEditorSheet.kt`, `TagPickerSheet.kt`, `TransactionsScreen.kt`, `CalendarScreen.kt` |
| Dead ends/failures | `Navigation.kt`, `DashboardScreen.kt`, `CalendarScreen.kt`, `AccountsScreen.kt`, `BillsScreen.kt`, `BillsViewModel.kt`, `AddTransactionViewModel.kt`, `AddTransactionHost.kt`, `SettingsScreen.kt`, `SettingsViewModel.kt`, `FlowScreen.kt`, `NetWorthScreen.kt` |
| Shared UI primitives | new `ui/components/ChiuPageHeader.kt`, new `ui/components/ChiuChoiceRow.kt`, new `ui/components/ChiuSaveButton.kt`, new `ui/transactions/TransferDetailSheet.kt`, `ui/components/SectionHeading.kt`, `ui/components/ChiuEmptyState.kt`, `ui/components/ChiuErrorState.kt`, `ui/components/IconColorPickers.kt`, `ui/icons/ChiuIcons.kt` |
| Motion | `ui/motion/ChiuMotion.kt` (tokens stay), `ui/navigation/FloatingDock.kt`, `DashboardScreen.kt`, `OnboardingScreen.kt`, `SettingsScreen.kt`, `FlowScreen.kt`, `CalendarScreen.kt`, `TransactionsScreen.kt` |
| System/adaptive | `MainActivity.kt`, `AndroidManifest.xml`, `res/layout/chiu_widget_loading.xml`, widget/notification/launcher resources, `ui/components/ChiuErrorState.kt`, `ChiuEmptyState.kt`, `LockScreen.kt`, `res/font` unchanged |
| Tests/previews | existing tests per package + new `AmountTextRevealTest`, `DesignGuardTest`, `PrivacyGeometryTest`, `SheetContractTest`, `ProductionFeelPreviewTest`; `scripts/preview-matrix.sh` |

---

### Task 1 — Money renderer truth: `AmountText` reveal guard + pure fit policy

**Files:** Modify `core/ui/AmountText.kt`; create `core/ui/AmountFit.kt`; test `core/ui/AmountTextPrivacyTest.kt`/new `AmountTextRevealTest.kt`, `AmountFitTest.kt`.

**Interfaces:**
- `fun shouldAnimateAmountReveal(wasHidden: Boolean, hidden: Boolean): Boolean` → true only `wasHidden && !hidden`.
- `data class AmountFitChoice(val fontSizeSp: Float, val maxLines: Int)` + `fun fitAmountText(...)` pure helper (minimum scale floor 0.72, one line preferred; explicit two-line fallback only when policy allows).

- [ ] Write failing tests: visible `AmountText` at `autoAdvance=false` after 16ms has no blur layer; hidden→visible animates when scale >0; hide snaps; long INR fit returns ≥0.72 scale and never clips. Run `./gradlew testDebugUnitTest --tests "*AmountText*"` expecting failures.
- [ ] Implement `wasHidden` tracking (initialised to `hidden`), `shouldAnimateAmountReveal`, and apply fit helper to `Text` (preserve `AmountText` semantics/privacy; no animation).
- [ ] Re-run targeted tests, then full `testDebugUnitTest`; commit `fix: stop amount text shimmering and guarantee money fit`.

---

### Task 2 — Fail-closed lock overlay and privacy geometry

**Files:** Create `ui/security/LocalLocked.kt`, `ui/security/AppLockViewModel.kt`; modify `MainActivity.kt`, `LockShell.kt`, `Navigation.kt`, `AddTransactionHost.kt`, all ModalBottomSheet/dialog hosts, `ChartComponents.kt`, `BudgetsScreen.kt`, `FlowScreen.kt`, `CalendarScreen.kt`, `Theme.kt`/`Color.kt`; tests `LockShellTest.kt`, new `PrivacyGeometryTest.kt`, `MainActivityLockTest.kt`/unit lock-holder test.

**Interfaces:**
- `val LocalLocked = staticCompositionLocalOf { false }`.
- `@HiltViewModel class AppLockViewModel : ViewModel { val lockState: AppLockState }` (Activity-scoped ViewModel survives config; new instance on process death starts locked).
- `object PrivacyGeometry { fun maskFraction(fraction: Float, hidden: Boolean): Float; fun heatLevel(level: Int, hidden: Boolean): Int }` or component-local neutral rendering.

- [ ] Write failing tests: composing `ModalBottomSheet`/`AlertDialog` while `LocalLocked=true` suppresses overlay; `AppLockViewModel` remains unlocked across simulated config recreation but locked on fresh instance; privacy mode hides trend/sparkline/category/budget/heat/Sankey geometry with masked description. Run targeted tests → RED.
- [ ] Implement `LocalLocked` provider in `LockShell`/`MainActivity`, gate modal/dialog/popup composition without clearing ViewModel state; move `AppLockState` into `AppLockViewModel`; wire MainActivity lifecycle/auth to it.
- [ ] Mask chart/bar/heat/Sankey geometry when `LocalPrivacy.current` (flat track, neutral placeholder, no data shape; keep labels/marks); add semantic masked text.
- [ ] Run full suite → GREEN; commit `fix: make lock and privacy fail closed across windows and charts`.

---

### Task 3 — One sheet contract for every editor/picker + picker validity

**Files:** Create `ui/components/RetainedModalSheet.kt`, `ui/components/ChiuSaveButton.kt`; modify `AddTransactionHost.kt`, `AddTransactionSheet.kt`, `AccountsScreen.kt`, `BillsScreen.kt`, `BudgetsScreen.kt`, `CategoryScreen.kt`, `TagEditorSheet.kt`, `TagPickerSheet.kt`, `TransactionsScreen.kt`, `CalendarScreen.kt`, ViewModels where hide state is cleared; tests `AddTransactionHostTest.kt`, `AddTransactionSheetTest.kt`, new `SheetContractTest.kt`, `PickerContractTest.kt`.

**Interfaces:**
- `enum class SheetDismissDecision { Dismiss, ConfirmDiscard, Ignore }`
- `fun sheetDismissDecision(isDirty: Boolean, isSaving: Boolean, closing: Boolean): SheetDismissDecision` (saving/closing → Ignore; dirty → ConfirmDiscard; else Dismiss).
- `@Composable fun RetainedModalSheet(...)` or shared pattern: holds last non-null state while `closing`, `rememberModalBottomSheetState(skipPartiallyExpanded = true, confirmValueChange = ...)`, `LaunchedEffect(closing) { sheetState.hide(); onHidden() }`.
- `@Composable fun ChiuSaveButton(isSaving: Boolean, enabled: Boolean, onClick, modifier, labelRes)` with 18dp spinner + disabled label.

- [ ] Write failing tests for every sheet: saving blocks swipe/scrim/back; dirty swipe/scrim/back shows discard dialog; dirty baseline survives rotation; clean close hides then clears; failure keeps sheet open with live error; Add save hides cleanly (retained form `isSaving=false`); Account/Bill/Budget/Category/Tag sheets do not hard-cut on save; all form sheets use `skipPartiallyExpanded=true`; Confirm disabled/Clear alternative when date/selection missing. Run targeted → RED.
- [ ] Implement `RetainedModalSheet` + decision helper; convert all sheets/hosts; persist dirty baseline in `SavedStateHandle` or a saveable initial snapshot; pass closing form with `isSaving=false` to allow hide; route all dismissals through `requestDismiss`; apply `ChiuSaveButton` to all primary form saves.
- [ ] Fix dirty-discard `BackHandler` duplicate; ensure picker `DatePickerDialog` Confirm disabled until date selected (or Clear), and Apply/Clear action states.
- [ ] Run full suite → GREEN; commit `fix: unify retained sheet dismissal, save guards and pickers`.

---

### Task 4 — Close quiet dead ends, silent failures and undo/trust gaps

**Files:** Modify `Navigation.kt`, `DashboardScreen.kt`, `CalendarScreen.kt`, `AccountsScreen.kt`, `BillsScreen.kt`, `BillsViewModel.kt`, `BillsUiState.kt`, `AddTransactionViewModel.kt`, `AddTransactionHost.kt`, `SettingsScreen.kt`, `SettingsViewModel.kt`, `FlowScreen.kt`, `NetWorthScreen.kt`; tests `NavigationBackTest.kt`, `BillsViewModelTest.kt`, `BillsScreenTest.kt`, `TransactionsScreenTest.kt`, `AddTransactionViewModelTest.kt`, `AddTransactionHostTest.kt`, `SettingsScreenTest.kt`, `DashboardHierarchyTest.kt`, `CalendarScreenTest.kt`, `NetWorthScreenTest.kt`, new `TrustActionsTest.kt`.

- [ ] Write failing tests: Coming up overflow exposes “All bills”/opens Bills; calendar Due row opens Bills; Accounts exposes Net Worth entry; archived-account edit opens read-only archived sheet or succeeds without silent no-op; bill skip/snooze/pause/delete failures emit visible snackbar; skip has Undo; widget Saved/Undo does not auto-finish under touch exploration/uses explicit Done/Undo + live region; Settings require-auth toggle hidden/disabled when biometric lock off; export state resets on leaving/acknowledgement and shows location; zero delta shows “No change” not down arrow; Plan cap-unset uses “Set plan” and one CTA; picker validation. Run targeted → RED.
- [ ] Implement events/actions/links/read-only archived sheet; replace `delay(1_500)` auto-finish with explicit interaction + polite live region; gate Settings toggles and export state; fix copy/affordance states.
- [ ] Run full suite → GREEN; commit `fix: close dead ends and make trust actions truthful`.

---

### Task 5 — Onboarding and state-resilience gaps

**Files:** Modify `OnboardingScreen.kt`, `OnboardingViewModel.kt`, `LockScreen.kt`, `NetWorthScreen.kt`, `SettingsScreen.kt`, `TagPickerSheet.kt`, `DashboardScreen.kt`, `BillsScreen.kt`, `AccountsScreen.kt`; tests `OnboardingScreenTest.kt`, `OnboardingViewModelTest.kt`, `LockScreenTest.kt`, `SettingsScreenTest.kt`, `NetWorthScreenTest.kt`.

- [ ] Write failing tests: onboarding top row respects status bar/IME insets (semantics/insets test or scaffold wrapper); step scroll resets/keyed; invalid fields `isError` + live-region + focus; card/loan day fields use pickers/inline validation; Welcome theme cards stack/FlowRow at 200%; onboarding dots contrast; mark decorative semantics (`contentDescription=null` where wordmark/title names it); Net Worth currency/empty state; custom range/dialog/menu state saveable; widget refresh not recomputed every composition; CrashLogger read not in composition. Run targeted → RED.
- [ ] Implement insets, step-keyed scroll, live validation/focus, day pickers, large-text stacking, decorative mark semantics, restored state and off-main reads/refresh.
- [ ] Run full suite → GREEN; commit `fix: harden onboarding insets, validation and state restoration`.

---

### Task 6 — Type ramp and money hierarchy

**Files:** Modify `ui/theme/Type.kt`, `ChartComponents.kt`, `DashboardScreen.kt`, `BudgetsScreen.kt`, `BillsScreen.kt`, `NetWorthScreen.kt`, `FlowScreen.kt`, `SettingsScreen.kt`, `AccountsScreen.kt`, `TransactionsScreen.kt`, `OnboardingScreen.kt`; tests `TypographyTest.kt`, `DashboardHierarchyTest.kt`, new `MoneyHierarchyTest.kt`, `LargeMoneyLayoutTest.kt`.

- [ ] Write failing tests asserting documented roles exist (`displayLarge 40/44`, `sectionTitle 20/26`, rowTitle 16/22, `moneyRow 16/22 SemiBold`, `moneySmall 15/21 SemiBold`, `moneyInline 14/20 SemiBold`, meta 13/18, label 12/16), no local `fontSize` bypass in KPI, money uses money role on Bills/Budgets/Coming up/NetWorth/CategoryBarRow, and long INR fits at 200%/320dp. RED.
- [ ] Define roles in `Type.kt`; apply across all screens/charts/lists; replace KpiCard local copy; wrap totals rows with weighted/wrapping layouts; replace Home range segmented control with wrapping FlowRow/chips at large text; stack onboarding theme cards at large text; Flow at fontScale ≥1.5 uses full-label row/table composition (no ellipsis).
- [ ] Keep body floor 14sp; do not change IBM Plex; keep tabular figures. Add tabular `111111`/`666666` fixture/assertions if possible. Run suite → GREEN; commit `feat: enforce type ramp and money hierarchy`.

---

### Task 7 — Iconography, selection grammar and picker semantics

**Files:** Modify `ui/icons/ChiuIcons.kt`, `IconCatalog.kt`, `FloatingDock.kt`, `IconColorPickers.kt`, `Marks.kt`, create `ui/components/ChiuChoiceRow.kt`, modify `SettingsScreen.kt`, `OnboardingScreen.kt`, `AddTransactionSheet.kt`, `BillsScreen.kt`, `AccountsScreen.kt`, `BudgetsScreen.kt`, `CategoryScreen.kt`, `TagPickerSheet.kt`, `TagEditorSheet.kt`, `Theme.kt`; tests `FloatingDockTest.kt`, `ThemeContrastTest.kt`, `OnboardingScreenTest.kt`, new `SelectionGrammarTest.kt`, `PickerAccessibilityTest.kt`, `TagMarkTest.kt`.

- [ ] Write failing tests: every icon use routed through `ChiuIcons` (source guard allowlist); dock Plan glyph not `StackedBarChart` and 20dp both states; selected chips include check icon + Selected semantics; all `ChiuChoiceRow` instances use 48dp min and trailing control aligned to title; picker cells have 48dp hit bounds, `Role.RadioButton`, selected semantics; tag marks 20dp/13dp and text mark scales at 200%; emerald informational disc uses neutral tokens; `progressTrack` used by all bars; quick actions same grammar at 150%. RED.
- [ ] Implement icon routing/neutral discs/new Plan glyph/20dp dock/ripple clip order; shared `ChiuChoiceRow`; segmented controls vs list pickers for type/cadence/account/category; remove duplicate selected-account caption; 48dp picker wrappers with semantics; tag mark scaling; radius token table (rowSelected 10, control 12, compact 16, card 20, pill 6) and gutters (screen 16, sheet/footer 24).
- [ ] Replace Category tiny reorder crowding with overflow/reorder mode and Tag empty state with `ChiuEmptyState`; run full suite → GREEN; commit `feat: unify icons, selection grammar and picker accessibility`.

---

### Task 8 — Composition, headers and surface rhythm

**Files:** Create `ui/components/ChiuPageHeader.kt`; modify `DashboardScreen.kt`, `BudgetsScreen.kt`, `BillsScreen.kt`, `AccountsScreen.kt`, `SettingsScreen.kt`, `CalendarScreen.kt`, `FlowScreen.kt`, `NetWorthScreen.kt`, `TransactionsScreen.kt`, `OnboardingScreen.kt`, `Navigation.kt`, `Theme.kt`; tests/previews `DashboardHierarchyTest.kt`, `BudgetsScreenTest.kt`, `BillsScreenTest.kt`, `SettingsScreenTest.kt`, `CalendarScreenTest.kt`, `FlowScreenTest.kt`, `NetWorthScreenTest.kt`, `TransactionScreenTest.kt`, `OnboardingScreenTest.kt`.

- [ ] Write failing tests: root tabs share paper background header/title semantics and consistent eye/actions; top bar uses `background` not white/dark surface slab; Flow has one title/heading and one chart card (no orphan Data table card); Home quick actions have no tile/Surface backgrounds and Coming up is a flat hairline list; Bills rows are not Cards and have one primary action + overflow; Accounts shows summary count/total, Edit out of money rail, chevron drill-in, empty state fills; Settings row titles share one left rail and 16dp gutter; duplicate section hints removed; Welcome/Ready short content weighted/centered intentionally; Calendar content composition finishes screen without dead tail; section/plan copy states truthful (e.g. “Set plan”). RED.
- [ ] Implement header/composition changes including Flow 200% fallback, 16dp gutters, de-card Home/Coming up/Bills/Flow disclosure, Accounts summary, Settings rails, Welcome/Calendar rhythm; keep two-tier surfaces (cards only hero/object/chart).
- [ ] Optionally evaluate color token experiments (see Task 9) only after de-carding; run suite → GREEN; commit `feat: finish screen compositions and surface rhythm`.

---

### Task 9 — Grounded color token experiments & semantic color ownership

**Files:** Modify `ui/theme/Color.kt`, `Theme.kt`, `LocalChiuColors`; tests `ThemeContrastTest.kt`, `MarkColorsTest.kt`, preview suite; docs `DESIGN_RESEARCH.md`/`DESIGN.md` if adopted.

- [ ] Write contrast/pure tests for candidate tokens: light paper `#F4EFE4`/max `#F2EDE1` vs white and muted ink adjustment; dark ladder page `#0C0F13`, surface `#181E27`, sage `#1E332B`, hero `#12352C`; calendar light `#D6E4DC/#A4C6B8/#5F9A87`, dark `#1E3F3A/#28554C/#326B5E`; neutral info discs `#EFEAE0/#5D6862` light, `#222932/#A0A6AF` dark; assert AA/3:1 and ordering in grayscale. RED for missing tokens.
- [ ] Implement tokens behind `LocalChiuColors`/ColorScheme mapping, apply calendar heat/neutral discs; preserve locked light forest/emerald/semantic recipe. Render/check with real-value previews before adopting; if an experiment regresses contrast/identity, revert only that token and record decision.
- [ ] Run contrast + full suite → GREEN; commit `feat: refine tonal depth and semantic color tokens`.

---

### Task 10 — Motion, microinteraction and shared affordance choreography

**Files:** Modify `FloatingDock.kt`, `AddTransactionSheet.kt`, `SettingsScreen.kt`, `FlowScreen.kt`, `OnboardingScreen.kt`, `CalendarScreen.kt`, `TransactionsScreen.kt`, `BillsScreen.kt`, `BudgetsScreen.kt`, `AccountsScreen.kt`, `CategoryScreen.kt`, `TagEditorSheet.kt`, `Navigation.kt`; create `ui/transactions/TransferDetailSheet.kt`, `ui/feedback/ChiuFeedback.kt` (haptic policy) if needed; tests `FloatingDockTest.kt`, `ReducedMotionTest.kt`, `AddTransactionSheetTest.kt`, `TransactionsScreenTest.kt`, `CalendarScreenTest.kt`, `BillsScreenTest.kt`, `SheetContractTest.kt`.

- [ ] Write failing tests: dock active label/pill/dock dimensions move on one 120ms progress (measure semantics/indicator bounds at mid-animation); ripple clipped; inline conditionals exist in animated containers with reduced-motion snap; selected calendar day retained under sheet; shared transfer sheet opens from Transactions/Calendar/Ledger; Flow disclosure expands/announces; save button spinner exists in each form; loading→content optional fade doesn't replay on tab return/privacy/error; haptic calls limited to successful persistence/confirmed destructive (source guard). RED.
- [ ] Implement dock synchronized motion, inline `AnimatedVisibility` 180/120, retained calendar selected cue, shared transfer sheet, Flow disclosure animation/tappable flow rows, `ChiuSaveButton`, optional single loading fade, centralized haptic helper.
- [ ] Keep motion policy/no money animation. Run suite → GREEN; commit `feat: complete interaction choreography and shared transfer feedback`.

---

### Task 11 — Page-level accessibility & adaptive layout

**Files:** Modify `SectionHeading.kt`, `OnboardingScreen.kt`, `SettingsScreen.kt`, `BillsScreen.kt`, `CalendarScreen.kt`, `TransactionsScreen.kt`, `FlowScreen.kt`, `NetWorthScreen.kt`, `DashboardScreen.kt`, `ChartComponents.kt`, `ChiuEmptyState.kt`, `ChiuErrorState.kt`, `LockScreen.kt`, `MainActivity.kt`; new `ui/components/AdaptiveContent.kt` (centered max-width/safe drawing helper); tests `*ScreenTest` targeting large text/320dp, `AccessibilitySemanticsTest`/source guard.

- [ ] Write failing tests: `SectionHeading`/settings/onboarding step titles expose `heading()`; onboarding/Settings errors/statuses live-region; pickers/buttons/rows contextual `onClickLabel`; calendar Today description and 48dp cells at 320/360; paused bill row wraps/overflows at 200%/320; centered Empty/Error/Lock scrollable + safeDrawing insets; max-width applied on wide/tablet window; chart sparkline/trend alternatives expose meaningful summaries/data tables; transfer long-click semantics disabled when not selectable; Flow empty action; Net Worth/Owed label/large-text reflow. RED.
- [ ] Implement semantics, target sizes, large-text reflow, adaptive width/safe drawing/scroll container, chart alternatives; ensure no colour-only cues.
- [ ] Run full suite → GREEN; commit `feat: complete accessibility and adaptive layout polish`.

---

### Task 12 — System surfaces and startup/perceived-speed polish

**Files:** Modify `MainActivity.kt`, `res/values/themes.xml` + v31 splash, `res/layout/chiu_widget_loading.xml`, widget Glance files, `res/drawable/ic_notification.xml`, launcher/adaptive icon/mark resources, `AndroidManifest.xml` only if needed (no new permissions); tests `QuickAddTest.kt`, `WidgetPaletteTest.kt`, new `StartupSurfaceTest.kt`/resource tests.

- [ ] Write failing tests/resource assertions: first Compose frame uses neutral branded surface independent of system night until preferences arrive; widget loading uses token palette/radius and dark/light theme; mark renders ~64dp visible/tinted in Lock/Welcome; notification icon matches Chiu mark; no async preference read on main beyond first() timeout; widget refresh derives from preference change flow not every Settings composition. RED.
- [ ] Implement cold-start surface/brand timing, trimmed/tinted mark, widget loading/theme/notification surfaces, cleanup stale widget comments; consider Baseline Profile/Macrobenchmark only if repository tooling allows (record baseline commands; no new dependency unless justified).
- [ ] Run full suite → GREEN; commit `feat: polish startup, widget and brand system surfaces`.

---

### Task 13 — Rendered verification, design guards & docs

**Files:** Create `app/src/test/.../DesignGuardTest.kt`, `app/src/test/.../PreviewMatrixTest.kt` or preview wrapper `ui/theme/PreviewStates.kt`, update preview annotations across screens, `scripts/preview-matrix.sh` if useful; modify `docs/SCREENSHOT_MATRIX.md`, `docs/Chiu.md`, `progress.md`, `HANDOFF.md`, module READMEs/CHANGELOG after verification.

- [ ] Write source/preview guard tests: no `Icons.Default/Filled/Outlined` bypass outside allowlist (`ChiuIcons` owns); no raw `fontSize` overrides in screens; all animation durations ≤240ms with `ChiuMotion` curves; haptic calls restricted; 48dp target checks; every money screen has asset preview wrapper with `LocalPrivacy=false` plus privacy variant; worst-case long-INR/200%/320dp fixture. Add `DesignGuardTest` failing first for current violations.
- [ ] Add real-value preview wrapper and update previews for Home, Plan/Budgets, Flow, Calendar, Accounts/Ledger, Net Worth, Bills (due/paid/paused/empty), Transactions, Settings, Onboarding steps, Add sheet, Dock, widget/quick-add; add dedicated privacy variants and full-screen Scaffold/dialog previews where possible. Archive new review evidence.
- [ ] Fix guard failures, run `./gradlew testDebugUnitTest lintDebug` (0 failures, 0 errors, no new warnings); optionally run existing preview render flow if SDK available; record device-only checklist (TalkBack, predictive back, rotation lock, IME/insets, tablet/foldable, startup/widget/notification).
- [ ] Update `docs/Chiu.md` Phase 17 checklist/evidence, `progress.md`, `HANDOFF.md`, module READMEs, `CHANGELOG.md`; commit `test: add design guards and rendered production verification` and `docs: record phase 17 completion`.

---

## 2. Verification matrix for Phase 17

- **Unit/Compose:** all new tests above + existing 574-test suite; `testDebugUnitTest` 0 failures.
- **Lint/guard:** `lintDebug` 0 errors, no new warnings; `DesignGuardTest` covers icon family, token/types, motion durations, haptics, 48dp, localized-copy/no-AI guardrails.
- **Render/visual:** real-value privacy-off + privacy variants; light/dark; 200%; 320dp; long INR `₹99,99,99,999.99`; tablets/landscape; full-screen previews with Scaffold/TopAppBar/sheets/dialogs/insets.
- **Motion:** real transitions at `MotionDurationScale` 0 and 0.5; hide/reveal, dock, onboarding, sheets, privacy, charts; no money shimmer.
- **Manual/device (requires hardware or documented deferral):** TalkBack headings/live regions/reading order; lock overlay above open sheets/dialogs/pickers; rotation/resize/process death; predictive back; IME/insets in landscape; cold-start theme; widget/launcher/notification system surfaces; nonlinear 200% scaling.

## 3. Exit criteria

- No money value blurs/count-ups/truncates on first composition or long INR at 200%/320dp; type/money hierarchy matches documented roles.
- Lock/privacy fail closed across windows, geometry, config changes and charts; no silent failure/dead-end in primary journeys.
- Every form/picker sheet follows one safe retained/hide/dirty/saving contract.
- Every primary screen has a deliberate composition, consistent icon/selection/header/surface grammar, and readable dark/light/200%/320dp states without dead tails or colour-only meaning.
- Motion is causal, quiet, reduced-motion-safe and consistent; no forbidden animation/slop.
- Page-level semantics/live regions/targets/chart alternatives pass; accessibility/adaptive layout is explicit rather than deferred.
- Rendered verification/goldens/real-value previews and design guards prevent regressions; full suite/lint green; docs/handoff/evidence updated; device-only checks clearly listed.
