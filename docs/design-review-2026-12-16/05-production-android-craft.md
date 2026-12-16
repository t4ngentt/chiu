# 05 — Production Android craft review

Date: 2026-12-16. Static source review only: this box has no Android SDK/device, so nothing
was built, run, or measured. Material 3 defaults below were checked against the cached
`androidx.compose.material3:material3-android:1.4.0` AAR; runtime feel, lifecycle prompts,
and IME/inset behavior still need device QA (section 4). Paths are relative to
`app/src/main/kotlin/com/chiu/finance/` unless under `app/src/main/res/`.

## 1. Verdict

**Genuinely strong.** Chiu is not a Material template. Custom colour schemes, the IBM
Plex ramp (14sp floor, tabular `tnum`), `AmountText` as the single money renderer, custom
category/tag marks, `ChiuMotion` tokens with two curves and reduced-motion-friendly
Compose animations, explicit Navigation 3 push/pop/predictive-pop specs, `LockShell`
preserving shell state, focus clearing on lock, snackbar insets + `DockMetrics`, sticky
`imePadding` footers on the main add/account/bill/budget sheets, `ChiuErrorState`/
`ChiuEmptyState`, sparse `Confirm` haptic, and fail-closed text privacy are coherent,
deliberate craft. Dock semantics (`Role.Tab`, `selected`), row selection semantics, and
widget token gating are stronger than most shipped finance apps. Nothing here calls for a
rewrite or new dependencies.

**What still reads as a styled demo.** The gaps cluster around system surfaces and
cross-window/lifecycle behavior: the lock overlay only exists in the Activity content
window while Compose `Dialog`/`Popup` windows can sit above it; `AmountText` runs a
blur-to-clear reveal on first composition so money shimmers on every screen/list item;
privacy masks text but not chart/bar/heatmap geometry; rotation re-locks and re-prompts
biometrics; onboarding lacks status-bar and IME insets; several form sheets use default
partial-expanded state, several custom touch targets are under 48dp, and default
`TopAppBar` paints a white/dark `surface` slab on warm paper. The phase previews are
mostly content-only (no Scaffold/TopAppBar/insets/dialogs), which hides these defects.

## 2. Top 5 highest-leverage fixes

1. **Never let another window outlive the lock** (`LockShell.kt:49-73`,
   `MainActivity.kt:180-225`, `Navigation.kt:361`, `AddTransactionSheet.kt:204`).
   Suppress modal/dialog/popup composition while locked (state stays in ViewModels), or
   host the lock in a topmost non-dismissible full-screen window.
2. **Only animate the privacy reveal on a hidden→visible transition**
   (`core/ui/AmountText.kt:115-121`) — removes first-frame blur flicker and per-row blur.
3. **Mask chart geometry, not just captions, under privacy** (`ui/charts/ChartComponents.kt`,
   `ui/calendar/CalendarScreen.kt`, `ui/budgets/BudgetsScreen.kt`, `ui/flow/FlowScreen.kt`).
4. **Retain unlock across configuration changes** (`MainActivity.kt:73,111,124,226-262`);
   keep fail-closed on process death/background timeout.
5. **Fix onboarding window insets/IME** (`ui/onboarding/OnboardingScreen.kt:180-191,251-266`).

## 3. Findings by severity

### Critical

**C1. Lock screen does not cover Compose dialog/popup windows.** `LockShell.kt:49-73`
overlays `LockScreen` in the Activity content window and blocks only that window's
pointers/semantics. `MainNavigation` keeps `AddTransactionHost` (`Navigation.kt:361`) and
all screens composed while locked, so any open `ModalBottomSheet`
(`AddTransactionSheet.kt:204`, `BudgetsScreen.kt:598`, `BillsScreen.kt:582`,
`AccountsScreen.kt:356`, `CategoryScreen.kt:261`, `TagEditorSheet.kt:47`,
`TagPickerSheet.kt:59`), `AlertDialog`, `DatePickerDialog`, or `DropdownMenu` remains a
separate Android window above the lock. After a timeout lock with the add sheet or a
picker open, the sheet stays visible and interactive above the lock; the Activity-window
`clearAndSetSemantics` does not clear that window's accessibility tree.
*Fix:* provide `LocalLocked` (or pass `locked`) and skip composing modal/dialog/popup
windows while locked without discarding ViewModel/SavedStateHandle state; ensure the lock
surface is in a topmost window above any remaining dialog. Add a regression test opening a
sheet/dialog then locking.

### High

**H1. `AmountText` animates blur on every first appearance.** `AmountText.kt:115-121`:
`reveal` starts at `1f` when visible, then `LaunchedEffect(content.blurred)` runs on first
composition (`content.blurred == false`) and calls `snapTo(0f)` then `animateTo(1f,
micro())`. Every amount draws clear, snaps to full blur, then sharpens over 120ms — on each
screen entry and each LazyColumn item that composes while scrolling, with a blur layer per
amount. This violates "no money animation" and risks scroll jank.
*Fix:* track previous hidden state (or a saved first-run flag) and animate only on a real
`true → false` transition; keep hide snapped.

**H2. Privacy leaks chart/budget/heatmap shape.** Only labels/semantics are masked:
`ChartComponents.kt:116-123` sparklines always draw; `174-192` `TrendChart` draws the line
(description only becomes masked); `206-247` `CategoryBarRow` animates/draws the real
fraction; `BudgetsScreen.kt:320-338,447-505` draw real progress bars; `FlowScreen.kt:301-360`
masks labels/amounts but not Sankey band geometry; `CalendarScreen.kt:445-490` still paints
the spending heat level (legend `342-369`). Spending pattern, budget pressure, category mix,
and daily intensity stay visible while amounts read `₹••••`.
*Fix:* when `LocalPrivacy.current`, render neutral masked treatments (flat track / masked
placeholder / `amounts_hidden` caption) or omit geometry; keep semantic summaries masked. Add
tests.

**H3. Rotation/window resize re-locks and re-prompts biometrics.**
`MainActivity.kt:73` keeps `AppLockState` as an Activity field; `onCreate` always calls
`lockState.lock(true)` (`111`) and only unlocks when preferences load with
`biometricLock == false` (`124-125`). With no `configChanges` in the manifest, rotation,
dark-mode/font-scale change, or foldable resize recreates the Activity, leaves `locked =
true`, and `LaunchedEffect(locked)` (`226-228`) calls `authenticate()`, prompting biometry
mid-use.
*Fix:* hold lock/unlocked state in an Activity-scoped ViewModel (survives config changes,
not process death), or otherwise preserve authentication across config changes only; still
lock on cold/process-death start and `onStart` timeout (`253-262`).

**H4. Onboarding ignores status-bar and IME insets.** `OnboardingScreen.kt:180-191` puts
the back/progress/Skip row at the top of a `fillMaxSize` surface with no
`statusBarsPadding()`/Scaffold; edge-to-edge draws it under the status bar/cutout.
The footer (`251-266`) has only `navigationBarsPadding()`, no `imePadding()`, so the
keyboard can cover "Add account"/"Skip for now" on the Account step.
*Fix:* add `statusBarsPadding()` to the top row (or use Scaffold) and `imePadding()` to the
footer/container, keeping content scrollable.

### Medium

**M1. Form/picker sheets open half-height; two lack saving guards.** Only
add/transaction/filter/calendar/transfer sheets pass
`rememberModalBottomSheetState(skipPartiallyExpanded = true)`.
`AccountsScreen.kt:356`, `BillsScreen.kt:582`, `BudgetsScreen.kt:598`,
`CategoryScreen.kt:261`, `TagEditorSheet.kt:47`, `TagPickerSheet.kt:59` use the default
state (`skipPartiallyExpanded = false`), so tall forms can open partially expanded and need
a drag up before editing. `CategoryScreen.kt:261` and `TagEditorSheet.kt:47` also use raw
`onDismissRequest = onDismiss` without `!isSaving`.
*Fix:* share `skipPartiallyExpanded = true` across all form/picker sheets and gate
dismissal on saving.

**M2. Save-close of the add sheet still jump-cuts.** `AddTransactionHost.kt:51-56` retains
the last form while closing; on save success `AddTransactionViewModel.kt:473` sets
`formState = null` while the retained form still has `isSaving = true`.
`AddTransactionSheet.kt:168-175` rejects `SheetValue.Hidden` while saving, so the
`sheetState.hide()` at `194-199` cannot animate when `closing` fires; `onHidden()` removes
the sheet immediately.
*Fix:* make the retained closing form carry `isSaving = false` (or allow `Hidden` once
closing/`form == null`), then hide before clearing retained state.

**M3. Touch targets under 48dp + missing picker selection semantics.**
`IconColorPickers.kt:83-92` uses 36dp colour swatches with direct `clickable` (no
`minimumInteractiveComponentSize`) and `118-132` uses 44dp icon cells; duplicate cells exist
at `CategoryScreen.kt:379-388,455-464`. They expose only `contentDescription`, no
`selected`/`RadioButton` semantics. Calendar day cells (`CalendarScreen.kt:417,476-484`)
are `weight(1f).aspectRatio(1f)` inside 16dp screen + 8dp card + 4dp column padding: at
360dp that is 304/7 ≈ 43dp a side (smaller at 320dp).
*Fix:* wrap picker choices in ≥48dp touch containers (36/44dp visual inside) and use
`selectable(selected, role = Role.RadioButton)`; give day cells `heightIn(min = 48.dp)` or
reduce horizontal padding.

**M4. Default `TopAppBar` fights the paper canvas.** Ten screens use bare `TopAppBar`
(`SettingsScreen.kt:130`, `TransactionsScreen.kt:251`, `CalendarScreen.kt:135`,
`BudgetsScreen.kt:127`, `BillsScreen.kt:133`, `AccountsScreen.kt:106`, `FlowScreen.kt:95`,
`NetWorthScreen.kt:73`, `LedgerScreen.kt:76`, `CategoryScreen.kt:100`, `TagScreen.kt:61`).
Material3 1.4 defaults its container to `surface` (`AppBarTokens.ContainerColor =
ColorSchemeKeyTokens.Surface` = `#FFFFFF`/`#161A21` here) while pages use paper
`#F6F3EC`/`#0E1116`: a default white/dark slab and status-bar band, while Home has no top
bar.
*Fix:* one shared `ChiuTopAppBar` with `containerColor = MaterialTheme.colorScheme.background`
(or transparent over paper) and explicit `TopAppBarDefaults.topAppBarColors`.

**M5. Widget `Saved · Undo` auto-dismiss is too fast/inaccessible.**
`AddTransactionHost.kt:46,72-79` hard-codes 1500ms before `finish()`; the confirmation
screen has no live-region/focus announcement, so TalkBack users cannot reach Undo/Done in
time and a mis-tap becomes unrecoverable.
*Fix:* do not auto-finish with accessibility/touch exploration on (prefer explicit Done),
use a materially longer timeout (e.g. ~4s), and add live-region semantics for "Saved".

**M6. Cold-start loading is unbranded/system-themed; widget comment is stale.**
`MainActivity.kt:82-84,104-115,147-165`: while `preferencesReady == false`,
`startupTheme` is null so `ChiuTheme` follows the system, and the loading `Box` has no
Surface background — a stored-Light user on a dark phone sees the night window
background/spinner flip to paper; the splash (`values-v31/themes.xml`) hands off to a bare
spinner. The widget also does not actually skip the preference wait because
`!preferencesReady` is checked before `quickAddOnly` (`162-166`).
*Fix:* make the first Compose frame a neutral branded surface independent of system night
until prefs resolve; update the comment and confirm widget wait/theme policy.

**M7. Non-scrollable centered states and no adaptive width strategy.**
`LockScreen.kt:39-86`, `ChiuEmptyState.kt:36-69`, `ChiuErrorState.kt:38-71`, and
`AddTransactionHost.kt:87-158` are centered `Column(fillMaxSize())` with no
`verticalScroll` or `safeDrawingPadding`, so 200% font in landscape/split-screen can clip
content/actions. No `WindowSizeClass`, `BoxWithConstraints`, or max content width exists
(only tag marks use `widthIn`): on tablets/foldables/landscape every list, chart, and
7-column calendar stretches full width while Target SDK 36 drops orientation/resizability
restrictions on ≥600dp.
*Fix:* make centered states scrollable + `safeDrawingPadding`; constrain content to a
readable max width (e.g. 720dp centered) or large-window padding; add landscape/tablet
previews. A navigation-rail rewrite is not needed for this pass.

**M8. Dirty-edit guard is lost across rotation.** `AddTransactionSheet.kt:122-128` builds
`initialFields` with `remember { form.copy(...) }`; after rotation the ViewModel restores
the draft via `SavedStateHandle`, recomposition recomputes `initialFields` from the dirty
form, making `isDirty` false, so `BackHandler` (`200-202`) closes without the discard dialog
and drops the draft. *Fix:* persist the baseline snapshot or an `isDirty`/baseline flag in
`SavedStateHandle`/ViewModel.

**M9. Chart accessibility alternatives are incomplete.** Dashboard `TrendChart`
(`DashboardScreen.kt:447`) is followed by a `DataTable` with only one period-total row
(`448-451`), not series values; NetWorth `TrendChart` (`NetWorthScreen.kt:200`) has neither
a data table nor a value-bearing description. Custom `clickable` rows/cells
(`CalendarScreen.kt:481`, `FlowScreen.kt:244`, pickers) omit `role`/`onClickLabel`; and
`TransactionRow` (`TransactionsScreen.kt:1068-1072`) announces "select transaction" on
long-press even for transfer legs where long-press is a no-op.
*Fix:* expose series in a disclosure table or richer summary; add roles/labels; suppress
impossible long-click semantics on transfer rows.

### Low

**L1. Brand/system surface polish.** `LockScreen.kt:44-48` and
`OnboardingScreen.kt:392-397` draw `drawable-nodpi/ic_launcher_foreground.png` (432×432
adaptive canvas; opaque mark bbox ≈209×236px) at 64dp, leaving a visible glyph only
≈31–35dp with large transparent padding; LockScreen also uses untinted `#0E6B5C` on dark
`#0E1116`. Use a trimmed in-app mark or scale it so the mark itself renders ~64dp, and tint
for dark. The widget loading layout (`res/layout/chiu_widget_loading.xml:5-14`) is square,
hard-coded `#0F3D2E`, bold system font vs the 16dp-rounded Glance card
(`ChiuQuickAddWidget.kt:76-86,144-168`); match radius/palette and reuse tokens. The
notification small icon (`res/drawable/ic_notification.xml`,
`data/reminders/ReminderNotifications.kt:69`) is a generic ring with no accent colour.

**L2. Restoration/performance nits.** NetWorth currency selection uses `remember(report)`
(`NetWorthScreen.kt:133`); Bills delete dialog (`BillsScreen.kt:106,220`), Accounts
overflow (`AccountsScreen.kt:101`), TagPicker new-tag draft (`TagPickerSheet.kt:52`), and
dashboard custom-range state (`DashboardScreen.kt:209`) reset on rotation.
`SettingsScreen.kt:111` does synchronous `CrashLogger.read` inside composition, and
`123-125` refreshes widgets on every Settings entry rather than only key changes. Move
these to `rememberSaveable`/VM state and remember/flow-derive the work.

## 4. Device-only QA checklist

- **Lock vs windows:** with lock timeout IMMEDIATE, open add sheet, transfer sheet, filter
  dropdown, date picker, AlertDialog, delete-all dialog; background/return; confirm lock is
  topmost and sheets/dialogs are not visible, tappable, or TalkBack-reachable; unlock
  restores draft. Check recents/screenshot.
- **Config changes:** biometric lock on; rotate, toggle dark mode/font size, split-screen,
  foldable resize; confirm no lock/biometric prompt; background timeout and process death
  still lock.
- **Edge-to-edge/IME:** onboarding top row under cutout/status bar; keyboard on onboarding
  Account, tag search, Transaction search, add/account/bill/budget forms, TagPicker;
  footer/CTA above IME and 3-button/gesture nav at 200% font and landscape.
- **Back/sheets:** predictive back push/pop/tab→Home, onboarding, dirty add sheet, sheet
  and dialog dismiss; verify sheet drag/save/close animation continuity and no double
  prompt.
- **Touch/layout/perf:** measure calendar day cells at 320/360dp and picker swatches;
  TalkBack over custom clickables/pickers/charts; scroll long lists with many `AmountText`s
  before/after H1; tablet/foldable/landscape layouts.
- **System surfaces:** cold start stored-Light on system-dark (splash→first frame), widget
  placement/reboot/theme toggle/loading layout, themed launcher icon, reminder shade
  icon/colour, lock/Welcome mark in dark.
- **Motion/a11y:** Animator scale 0 and 0.5; TalkBack over lock, widget saved screen,
  charts/tables; confirm haptics only on persistence.

## 5. Tests / verification ideas

- `amount_text_does_not_blur_on_first_visible_composition` (pure transition helper + Compose
  clock test; keep hide/show fade coverage).
- `locked_state_hides_open_sheets_and_dialogs`; `rotation_does_not_relock_with_biometric_enabled`
  (Activity recreate or lock-state holder test).
- `privacy_mode_masks_chart_bar_heatmap_geometry` across sparkline/trend/Sankey/budget/
  heatmap using test tags or a shared masked-presentation helper.
- `onboarding_applies_status_bar_and_ime_insets`; `centered_states_scroll_in_landscape`.
- Touch/semantics tests: `calendar_day_cells_are_at_least_48dp_at_360dp`,
  `icon_and_colour_pickers_have_48dp_targets_and_selected_semantics` (reuse
  `FloatingDockTest` patterns).
- `add_sheet_save_close_animates_via_sheet_state`, `add_sheet_dirty_guard_survives_rotation`,
  `form_sheets_skip_partially_expanded_and_block_dismiss_while_saving`.
- `widget_saved_confirmation_does_not_auto_finish_under_touch_exploration` (+ live-region).
- `top_app_bars_use_paper_background` token test; full-screen previews including Scaffold,
  TopAppBar, insets and dialog states rather than content-only previews.
- When SDK available: `./gradlew testDebugUnitTest lintDebug` (0 errors, no new warnings).
  No new permissions, network, or dependencies proposed.
