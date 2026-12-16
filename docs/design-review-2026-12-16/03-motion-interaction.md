# 03 — Motion & Interaction Review

Snapshot: **2026-12-16**. Read-only specialist review; no app code changed.
Evidence: the 28 Phase 13 previews under `docs/design-review-2026-12-15/phase13-previews/` (static states; source wins for Phase 14/15) and current source under `app/src/main/kotlin/com/chiu/finance/` (paths below relative to that root). Android SDK/device was unavailable; no frame measurements were taken. Copy is unchanged (ADR-0012).

## 1. Verdict

The foundation is real: `ui/motion/ChiuMotion.kt` defines the 0–240ms scale and two curves; `Navigation.kt` has explicit push/pop/predictive-pop and 120ms tab specs; Calendar slides months ≤24dp; Onboarding slides steps, animates progress dots and guards its CTA during transition; the Add sheet animates "More details" and hides through `sheetState.hide()`; lock/privacy snap correctly; Vico and bars animate data changes only and snap on first composition; the sole haptic is one `Confirm` after a saved transaction (`AddTransactionHost.kt:62-69`).

Why much of the app still reads static or webpage-like:

- Most state changes are **hard cuts**. Only a handful of sites animate (`Navigation.kt`, `FloatingDock.kt`, `CalendarScreen.kt`, `OnboardingScreen.kt`, `AddTransactionSheet.kt`, `LockShell.kt`, `AmountText.kt`, `ChartComponents.kt`, `BudgetsScreen.kt`); secondary sheets, conditional fields, disclosures, selection and loading→content do not.
- `AmountText` has a **reveal bug** (H1): every newly composed visible amount starts blurred and sharpens for 120ms. This fires on screen entry and lazy-row recycling, not only on privacy reveal.
- The dock animates only the pill; the active label/icon weight and overall dock width snap on the first frame, so the pill chases content that already moved.
- Taps are often acknowledged by ripple only, then state jumps or does nothing (inert transfer rows in Calendar/Ledger, tint-only chip selection, dead Confirm taps).
- Static previews hide Phase 14 gaps; three "done" items do not hold across all screens (H2, H3, M6).

## 2. Top five highest-leverage upgrades

1. **Fix `AmountText` initial reveal (H1).** Gate blur-in on a `wasHidden` guard so it runs only on hidden→visible, not every screen/list composition.
2. **Make all editor sheets close as sheets (H3).** Share the Add-sheet retain/`sheetState.hide()`/`onHidden` pattern with Account, Bill, Budget/Goal/Contribution, Category and Tag forms; block Category/Tag dismissal while saving.
3. **Guard every Add-sheet dismissal (H2).** Route swipe, scrim and back through one dirty-checking `requestDismiss()`; remove the duplicate `BackHandler`.
4. **Move dock pill and content together (M1).** Drive label width/crossfade from the same 120ms `tab()` progress as the indicator.
5. **Finish inline expansion and selection feedback (M2, M3).** Apply 180/120ms inline tokens to conditional fields/disclosures; add check icons to selected `FilterChip`s and a retained Calendar day selection.

## 3. Findings

### High

**H1. `AmountText` blurs visible values on first composition.**
`core/ui/AmountText.kt:115-121` starts `reveal` at `1f` when visible, then `LaunchedEffect(content.blurred)` runs on first composition with `hidden=false` and does `snapTo(0f)` + 120ms `animateTo(1f)`. Every new visible `AmountText` — screen entry, newly scrolled list row, sheet open, day sheet — therefore starts at full blur and sharpens. `AmountTextPrivacyTest.kt` checks only semantics. Fix: `var wasHidden by remember { mutableStateOf(hidden) }`; animate only when `wasHidden && !hidden`; update `wasHidden = hidden`. Hide still snaps via `amountBlurRadiusAt` (`AmountText.kt:74-75,122-133`). Add a test that composes a visible amount with `autoAdvance=false` and asserts no blur frame is scheduled.

**H2. Dirty Add-sheet draft is lost on swipe or scrim.**
`ui/transactions/AddTransactionSheet.kt:200-208` guards system back with `showDiscard`, but `ModalBottomSheet(onDismissRequest = onDismiss)` (line 204) goes to `AddTransactionHost.kt:180-185` → `viewModel.close()`. M3 swipe-down and scrim tap call `onDismissRequest`, so they bypass the guard. Fix: `requestDismiss = { if (isDirty && !form.isSaving && !closing) showDiscard = true else onDismiss() }` passed to `ModalBottomSheet`; keep one `BackHandler` (remove the duplicate outer one at 200-202).

**H3. Account/Bill/Budget/Category/Tag sheets hard-cut on Save/Archive/Delete.**
Phase 14 sheet continuity covers Add (`AddTransactionHost.kt:51-56,194-205`), filters/transfer (`TransactionsScreen.kt:604-609,754-757`) and Calendar (`CalendarScreen.kt:247-260`) only. Elsewhere the ViewModel sets the form/sheet to `null` immediately, removing `ModalBottomSheet` from composition with no hide:
- `ui/accounts/AccountsScreen.kt:185-205`; clears at `ui/accounts/AccountsViewModel.kt:285,342`
- `ui/bills/BillsScreen.kt:189-218`; clears at `ui/bills/BillsViewModel.kt:241,318`
- `ui/budgets/BudgetsScreen.kt:592-655`; clears at `ui/budgets/BudgetsViewModel.kt:249-250,289,302,330,353,385,413`
- `ui/categories/CategoryScreen.kt:261,419-425`; clears at `ui/categories/CategoryViewModel.kt:156,171`
- `ui/tags/TagEditorSheet.kt:47,110-116`; clears at `ui/tags/TagViewModel.kt:108`

Also `CategoryScreen.kt:261` and `TagEditorSheet.kt:47` use `onDismissRequest = onDismiss` without an `isSaving` guard, so swipe/back during save can dismiss and lose the error. Minimal change: shared retained-state sheet host (dismiss → `closing` → `sheetState.hide()` → `onHidden` clears VM state) plus the saving guard on Category/Tag.

### Medium

**M1. Dock pill glides while content and dock width snap.**
`ui/navigation/FloatingDock.kt:84-108` animates indicator bounds with `ChiuMotion.tab()` (120ms Enter), while branches at 151-200 swap label/icon and width instantly; the outer `Surface` (110-116) re-measures at once. New label appears before the pill reaches it and the dock shifts. Fix: animate label width/clip or crossfade labels on the same 120ms `tab()` progress; no spring/overshoot; rapid taps already retarget from current value.

**M2. Inline conditional content snaps.** The Add sheet's "More details" animation (`AddTransactionSheet.kt:375-379`) is the right pattern, but these insert/remove abruptly and shift controls under the finger: P2P hint (`AddTransactionSheet.kt:398-404`), favourite-name field (`467-475`), transfer destination (`319-330`), onboarding card/loan fields (`OnboardingScreen.kt:691-774`), Settings lock-after (`SettingsScreen.kt:401-430`), Flow table (`FlowScreen.kt:233-264`, plain `if`). Use `AnimatedVisibility` with `expandVertically(ChiuMotion.inlineIn()) + fadeIn(ChiuMotion.micro())` / `shrinkVertically(ChiuMotion.inlineOut()) + fadeOut(ChiuMotion.micro())`.

**M3. `FilterChip` selection is colour-only.** Chips at `AddTransactionSheet.kt:258-308,387-396`, `BillsScreen.kt:635-678`, `AccountsScreen.kt:384-399`, `BudgetsScreen.kt:675-679`, `CategoryScreen.kt:336-363` pass labels only; selected state is container/border tint with no check, violating "never colour alone" and reading subtly in dark mode. Add a leading check icon when selected (instant — selection snaps), keeping `selected` semantics.

**M4. Transfer rows are dead in Calendar and Ledger.** `TransactionsScreen.kt:560-625` opens a read-only transfer sheet with delete/undo, but `CalendarScreen.kt:646-651` (`if (isTransfer) Modifier else Modifier.clickable`) and `LedgerScreen.kt:248-253` (`clickable(enabled = !transaction.isTransferLeg)`) make the identical row inert with no action or explanation. Extract the transfer sheet and open it from all three rows (or show a clearly non-interactive marker). Prefer shared sheet.

**M5. Calendar day cells are under 48dp at 360dp and lack a retained selected state.** `CalendarScreen.kt:476-515`: computed cell is ≈43dp (360 − 32 screen − 16 card margin − 8 card padding = 304 / 7), below the 48dp target, and `.padding(2.dp)` shrinks the ripple. No selected outline/wash persists while the day sheet is open. Fix: drive a selected border/wash from `selectedEpochDay` (same frame as sheet start) and enlarge the hit area to 48dp without changing grid look.

**M6. Bills local snackbar lacks insets.** `BillsScreen.kt:131` uses `SnackbarHost(snackbarHostState)` with no padding, unlike `Navigation.kt:398-405` and `TransactionsScreen.kt:244-248`. On pushed Bills, mark-paid/undo snackbars can sit under the nav/gesture bar. Apply `navigationBarsPadding().imePadding().padding(bottom = DockMetrics.detailSnackbarBottom)`.

**M7. Save progress is text-only or invisible outside onboarding.** `AddTransactionSheet.kt:502-508` disables Save while `isCreatingCategory` with no label/spinner; saving only changes text to "Saving". Same text-only pattern in `BillsScreen.kt:776-782`, `AccountsScreen.kt:538-544`, `BudgetsScreen.kt:646-652`, `CategoryScreen.kt:419-425`, `TagEditorSheet.kt:110-116`, while Onboarding (`OnboardingScreen.kt:286-323`), Lock (`LockScreen.kt:71-85`) and Settings export/delete show inline spinners. Use a small shared Save button with an 18dp spinner (and a creating state/label).

**M8. Dead date-picker Confirm taps.** `DashboardScreen.kt:213-224` leaves custom-range Confirm enabled with no range and does nothing on tap; `TransactionsScreen.kt:828-838` and `BillsScreen.kt:926-936` close silently when Confirm is tapped with no date. Disable Confirm until a valid selection exists, or offer Clear.

### Low

- **L1. Loading→content hard cut** on every screen (`DashboardScreen.kt:154-166`, `TransactionsScreen.kt:443-471`, `CalendarScreen.kt:142-169`). A one-time 120ms alpha fade-in on Loading→Content is enough; no shimmer, no money tween, no replay on tab return; keep Error/Empty immediate.
- **L2. Sub-48dp pickers.** Swatches 36dp (`IconColorPickers.kt:88-95`, `CategoryScreen.kt:377-389`) and icon cells 44dp (`IconColorPickers.kt:124-140`, `CategoryScreen.kt:453-468`); add 48dp hit boxes around the smaller visuals.
- **L3. Flow Sankey is inert.** Only table rows are clickable (`FlowScreen.kt:240-247`) though `docs/DESIGN.md:165` says "Tap a flow to filter". Add band/node hit regions to `onOpenRow` or record table drill-down as accepted.
- **L4. Onboarding errors not announced/marked.** `OnboardingScreen.kt:775-788,865-879` lack `liveRegion`; Account name field (`638-644`) lacks `isError` for `NameRequired`.
- **L5. Motion tests overstate coverage.** `ReducedMotionTest.kt:28-65` animates a synthetic `Animatable`, not app transitions; no test covers the H1 regression, sheet closing, or haptic rules.

## 4. Interaction & motion spec table

All specs use `ChiuMotion` (`Enter`/`Exit`, ≤240ms). Compose tweens honour `MotionDurationScale` (0 snaps); do not sequence UI state with `delay()`.

| Trigger | Response | Spec | Target | Reduced motion |
|---|---|---|---|---|
| Home period arrows / ranges | Money + labels swap instantly; category bars/Vico ease to new values; no entrance animation | 180ms Enter (`chart`); first frame snaps | `DashboardScreen.kt:729-797`; `ChartComponents.kt:174-192,206-207`; `BudgetsScreen.kt:321-325` | Snap |
| Home category row tap | 48dp ripple → tab crossfade → filtered Transactions header + top jump | 120ms Enter; no slide | `DashboardScreen.kt:384-390`; `Navigation.kt:160-162`; `TransactionsScreen.kt:167` | Instant |
| Home cards / Coming up / accounts | Ripple; push fade + 24dp shift; pop reverse | 220ms Enter / 160ms Exit | `DashboardScreen.kt:481,508,886-895,1036`; `Navigation.kt:156-177` | Snap |
| Dock tab switch | Pill moves/resizes with active label/icon on same progress (M1); page crossfade; re-tap scrolls top/today; no haptic | 120ms Enter, no spring | `FloatingDock.kt:84-108,151-200`; `Navigation.kt:374-393` | Snap |
| Dock FAB / quick add | Ripple; sheet enters via M3; save → `Confirm` haptic only after persistence; hide before state clears | M3 sheet | `FloatingDock.kt:203-214`; `AddTransactionHost.kt:51-80,167-206` | M3 scale |
| Quick actions | Surface ripple only; no press-scale; sheet opens | Ripple | `DashboardScreen.kt:648-726` | Ripple 0 |
| Transaction row / transfer | Ripple clipped 8dp; edit opens; transfer opens read-only sheet in all three lists (M4) | M3 sheet; no list animation | `TransactionsScreen.kt:1056-1074,560-625`; `CalendarScreen.kt:646-651`; `LedgerScreen.kt:248-253` | Sheet snaps |
| Selection / bulk | M3 checkbox; selected wash micro 120ms colour + `selected` semantics; list updates in place; snackbar + Undo | Wash 120ms Enter; layout snap | `TransactionsScreen.kt:399-440,1039-1140,168-209` | Wash snaps |
| Search / filters | 150ms query debounce; Apply hides before applying; header swaps in place; scroll-top single jump | `sheetState.hide()`; no list animation | `TransactionsScreen.kt:273-332,644-765`; `TransactionsViewModel.kt` debounce | Snap |
| Add sheet / pickers | "More details" expand 180ms + fade; conditional fields same (M2); M3 pickers; Confirm disabled when empty (M8) | 180ms Enter / 120ms Exit; fade 120ms | `AddTransactionSheet.kt:375-379,398-404,467-475,502-508,549-577` | Snap |
| Add sheet dismiss/save | Clean → `sheetState.hide()`; dirty back/swipe/scrim → discard dialog; save keeps sheet with spinner until persisted then hides (H2, H3, M7) | M3 hide | `AddTransactionSheet.kt:194-208,502-508`; `AddTransactionHost.kt:51-56,180-185` | Snap |
| Calendar month arrows | Grid slides 24dp + fade; month label/summary swap instantly (money snaps) | 220/160ms; fade 120ms | `CalendarScreen.kt:205-227` | Snap |
| Calendar day → day sheet | Ripple clipped 12dp → sheet enters; chosen day keeps selected mark under scrim (M5); row tap hides then edits; Add expense uses date | M3 sheet; selection same frame | `CalendarScreen.kt:231-266,476-515,549-599` | Sheet snaps |
| Bills mark paid / editor | Row updates in place + snackbar Undo, no new haptic; sheet hides before clear (H3); Save spinner (M7); inset host (M6) | M3 sheet; list instant | `BillsScreen.kt:112-127,131,189-218,458-465,776-782` | Snap |
| Settings rows / toggles | Full-row ripple; radio/switch standard; theme snaps (locked); lock-after expands 180ms (M2); inline export/delete spinners | 180ms Enter expand | `SettingsScreen.kt:401-430,476-548,735-792` | Expansion snaps |
| Onboarding step / type | Slide ≤24dp + fade; dot width 180ms; CTA disabled while transitioning; saving spinner; card/loan fields expand (M2); theme snaps | 220/160ms; dot 180ms; fade 120ms | `OnboardingScreen.kt:203-244,286-327,339-372,691-774` | Snap |
| Dialogs / snackbars | M3 defaults; no shake/pulse; destructive Confirm disabled while deleting; Undo reachable above insets; discard dialog on dirty dismiss | M3 default | `SettingsScreen.kt:211-240`; `TransactionsScreen.kt:244-248,487-558`; `Navigation.kt:398-405` | M3 scale |
| Empty / loading / error | Spinner; optional one-time 120ms content fade after Loading; Error/Empty instant with Retry; no shimmer or tab-return replay | Fade 120ms Enter | `DashboardScreen.kt:154-166`; `ChiuEmptyState.kt`; `ChiuErrorState.kt` | Snap |
| Lock / privacy | Hide snaps same frame; unlock reveal ≤120ms; lock appearance snaps; unlock spinner; polite errors | 0ms hide; 120ms Enter reveal | `AmountText.kt:74-75,115-133` (fix H1); `LockShell.kt:33-47`; `LocalPrivacy.kt:35-41` | Snap |
| Charts / Flow | Data-change bars/Vico only, never on visit; Flow table disclosure expands 180/120 + fade (M2); no looping | 180ms chart / 120ms Exit | `ChartComponents.kt:174-192,206-207`; `FlowScreen.kt:233-264` | Snap |

No swipe-to-delete or hidden row gesture is proposed (ADR-0012 keeps actions explicit). No haptic is added to navigation, selection, filters, sheets or undo; keep `Confirm` only on successful transaction persistence.

## 5. Tests and verification

1. **AmountText (H1):** compose a visible `AmountText` with `autoAdvance=false`, advance 16ms, assert no full-blur frame; add a pure `shouldPlayReveal(wasHidden, hidden)` test plus hide-one-frame and reveal-scale-0 checks.
2. **Dirty add sheet (H2):** type amount, then back/scrim/swipe — each opens discard dialog and "Keep editing" keeps the draft; clean close hides; save failure keeps form + error.
3. **Sheet close continuity (H3):** for Account, Bill, Budget/Goal/Contribution, Category, Tag: sheet stays composed during hide after save, then disappears; Category/Tag ignore dismiss while saving; failure keeps form and live-region error.
4. **Reduced motion:** wrap real navigation, dock, onboarding, add sheet and calendar in `MotionDurationScale(0f)` and 0.5f; assert every transition completes in one frame at 0 with no `delay()` sequencing.
5. **Haptics:** exactly one `Confirm` after successful save (main + widget); none on cancel/failure/navigation/selection/filter/mark-paid/bulk/dialogs/snackbars.
6. **Geometry/semantics:** dock label stays inside pill through the 120ms move at 360dp/1.3×; selected chip exposes `Selected` + check icon; Calendar cell ≥48dp with retained selection; Calendar/Ledger transfer rows open the sheet with a label.
7. **Insets/a11y:** Bills snackbar clears nav bar; picker Confirm disabled with no selection; errors expose `LiveRegionMode.Polite`; pickers have ≥48dp hit boxes.
8. **No forbidden motion:** source/unit guard — no `rememberInfiniteTransition` or money `animate*`; all tweens ≤240ms using only `ChiuMotion.Enter/Exit`; `delay()` only for the widget undo hold; privacy hide, lock, theme and lock-hide never animated.
