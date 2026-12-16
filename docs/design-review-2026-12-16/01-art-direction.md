# Art direction review — 2026-12-16

**Lens:** composition/hierarchy, surface rhythm, spacing/micro-positioning, density, light/dark colour, approachability, anti-generic craft.
**Evidence:** `DESIGN.md`, brief/research/recommendations, `Chiu.md` Phases 12–15, ADR-0012, the 28 Phase 13 previews in `docs/design-review-2026-12-15/phase13-previews/`, and current source through Phase 15. No renderer here, so no new renders or device measurements. Contrast ratios are calculated from token hex values (WCAG formula). `$APP` = `app/src/main/kotlin/com/chiu/finance/`.

## 1. Verdict

Strong and worth protecting: warm paper + forest hero + one emerald + IBM Plex tabular numerals; paper ledger rows and day sheet; calendar heat grid and Welcome forest cover with sparrow-C; radio-row onboarding; the tonal dock pill with one FAB; dark Budgets, proving the palette is first-class.

What reads underbaked is systematic application and restraint:

1. **Card-first layout.** Home stacks eight 20dp white cards; Flow adds a near-empty card for one button; Bills cards each occurrence; Accounts/Goals are cards. Uniform radius, gutters and flat elevation make static and tappable surfaces alike.
2. **Type drift, weak money hierarchy.** `Type.kt` has nine nearby sizes instead of the five-role ramp, and Bills/Budgets/Goals/Coming up/Net Worth let labels tie with or outweigh amounts — the strongest "not quite shipped" signal.
3. **One icon-chip template.** "Sage disc + emerald glyph" covers category marks, account badges, quick actions, Settings rows, empty/error states; emerald stops meaning action/focus/selection.
4. **Mixed grammars.** Four root headers; identical month pills behaving differently; FilterChip-wall forms; Filled/Rounded icon mix; several 200% labels still break.

It needs fewer boxes, one type ramp, one accent semantics and one affordance language.

## 2. Top 5 highest-leverage moves (impact / effort)

1. **Finish the type ramp and money hierarchy** — 5/5, 2/5. Five roles in `Type.kt` applied to every amount/label pair (Bills, Budgets, Goals, Coming up, Net Worth, Flow, charts). One file + call sites; lifts every screen.
2. **Turn Home into a statement** — 5/5, 3/5. Quick actions become one slim on-paper row; Coming up flattens to paper + hairlines; delta folds into the forest hero; cards only for hero, Where it went, accounts, charts.
3. **One root header + one affordance language** — 4/5, 2/5. Shared 26sp paper header/actions on Home/Plan/Calendar/Transactions; drop Flow's duplicate title; consistent chevrons and month controls.
4. **Replace form chip walls with a selection grammar** — 4/5, 3/5. Segmented controls for 2–3 options; single-select rows/pickers with category marks for long lists; presets below Amount/Type. Add sheet is the least-"Chiu" surface.
5. **Make emerald mean action; normalise icons** — 4/5, 2/5. Neutral informational badges; one Rounded icon family; emerald only for buttons/FAB/selection/progress/positive data.

## 3. Findings

### High

**H1. Type ramp drift; amounts still tie with labels.**
- `$APP/ui/theme/Type.kt:44-61` defines 12/14/15/16/17/20/22/26/30sp; `titleMedium` is 17/24 and `moneyRow` (`Type.kt:38-39`) 17/24 SemiBold vs `DESIGN.md:17-20` Hero 40/44, Section 22/28, Row 16/22, Meta 13/18, Label 11–12/16. `KpiCard` uses 40/46 (`$APP/ui/charts/ChartComponents.kt:106`).
- Ties: category name/amount 15 Regular (`ChartComponents.kt:222-235`); Bills name/amount 17 Medium (`$APP/ui/bills/BillsScreen.kt:426-456`); budget name 17 Medium vs spent 15 SemiBold (`$APP/ui/budgets/BudgetsScreen.kt:464-485`); goal name 17 vs contributed 15 (`BudgetsScreen.kt:532-547`); Coming up name/amount `titleSmall` (`$APP/ui/dashboard/DashboardScreen.kt:920-925`); Net Worth name/amount `titleSmall` (`$APP/ui/networth/NetWorthScreen.kt:227-241`); Flow total 17 Medium (`$APP/ui/flow/FlowScreen.kt:272-284`).
- **Change:** named roles — Hero 40/44 SemiBold; Section 22/28 SemiBold; Row 16/22 Medium; Meta 13/18 Regular (single-line support only); Label 12/16 Medium; prose ≥14sp; one Statement 30/36 SemiBold for secondary totals. Names Row 16 Medium; amounts `moneyRow` 16 SemiBold (`moneyInline` 15 SemiBold in dense rows). Fix KpiCard line-height 44.

**H2. Home is still a card dashboard; quick actions are four white tiles.**
- `DashboardScreen.kt:272-276` uses uniform 16dp gaps; quick actions are four white `Surface` tiles (`647-681`, surfaceContainerLow = `#FFFFFF`/`#12161B`); Where it went, Net Worth, Coming up (`886-934`), accounts (`1032-1104`), trend, merchants and View-flow (`480-497`) are 20dp cards. Delta and In/Out sit loose on paper (`334-352`), splitting the answer; `KpiCard` already accepts `deltaText`/`deltaColor` (`ChartComponents.kt:85-86,109-115`).
- **Change:** compact quick actions on paper as one 48dp+ row: 20dp primary icon, 13sp Medium `onSurface` label, no tile background (keep 2×2 at large text). Pass delta into `KpiCard` below the amount in `heroMuted` (not red) so Spent + comparison + sparkline form one block; keep In/Out as one paper line. Replace Coming up's card with a paper list (12dp vertical padding, 1dp `outlineVariant` hairlines, 16dp inset). Make View-flow a flat hairline row with chevron. Use 12dp chapter spacing and 24dp before Coming up/Accounts.

**H3. 200% font scale still breaks primary controls.**
- Home range (`DashboardScreen.kt:772-795`) at 2× wraps "Custom" mid-word to "Custo / m" (`DashboardContentPreview_200% font_44daa0f2_0.png`). Welcome keeps three weighted `ThemeCard`s in one Row (`$APP/ui/onboarding/OnboardingScreen.kt:423-432,438-495`); `OnboardingWelcomePreview_200% font_086a3bdf_0.png` shows "System" crowding/clipping tile edges.
- **Change:** at `fontScale >= 1.5f`, make the range selector a `FlowRow` of three 48dp-min single-line FilterChips (or two rows); stack theme choices as full-width radio/check rows like Currency/Grouping when `fontScale >= 1.5f` or width < 340dp; never go below 12sp.

### Medium

**M1. Four root tabs, four headers; identical month pills behave differently.**
- Home uses a custom 26sp `headlineMedium` header on paper with subtitle + eye + gear (`DashboardScreen.kt:279-301`); Plan/Calendar/Transactions use default M3 `TopAppBar` (20sp title) (`BudgetsScreen.kt:126-131`, `$APP/ui/calendar/CalendarScreen.kt:134-138`, `$APP/ui/transactions/TransactionsScreen.kt:250-264`). Flow repeats its title in TopAppBar and card (`FlowScreen.kt:95-109,179-187`). The month pill is clickable only on Home in Month mode (`DashboardScreen.kt:745-757`) but identical/inert on Plan (`BudgetsScreen.kt:214-227`) and Calendar (`CalendarScreen.kt:278-293`).
- **Change:** shared `ChiuPageHeader(title, subtitle, actions)` across dock roots: paper, 16dp horizontal, 8dp top, `headlineMedium` 26/32, eye trailing (settings extra on Home); TopAppBars only on pushed routes. Remove Flow's duplicate title. Make month pills non-interactive headings everywhere or open the same picker everywhere.

**M2. Flow is a chart card plus an orphan disclosure card.**
- `FlowScreen.kt:163-167` uses 20dp padding (16dp elsewhere); `227-267` wraps a lone collapsed "Data table" button in its own 20dp card, then ~300dp blank in the 900dp preview. At 200%, `353-362,430-431` truncate "Transport"/"Shopping" to "Transp…/Shoppi…" (`FlowContentPreview_200% font_086a3bdf_0.png`).
- **Change:** remove the second card; put Data table at the bottom of the chart card below a 1px hairline (16dp padding), or as a flat paper row with chevron. Use 16dp card padding. At 200%, raise the label cap to ~40% or allow wrapping; if still clipped, hide canvas labels and default the table open.

**M3. Entry forms are FilterChip walls; the add sheet is the least "Chiu" surface.**
- `$APP/ui/transactions/AddTransactionSheet.kt`: Saved chips above Amount (`226-239`); Type 3 FilterChips (`257-273`); Category FlowRow wall incl. New/No category (`275-296`); Account chips plus a line repeating the selected account (`298-317`); Classification chips in More details (`381-405`). `BillsScreen.kt:596-611` puts seven preset AssistChips before Name, then type/account/category/cadence/day chip walls (`633-715`); `$APP/ui/accounts/AccountsScreen.kt:381-402` repeats type/currency chips.
- **Change:** `SingleChoiceSegmentedButtonRow` for Expense/Income/Transfer, Cadence (3) and account type (≤4); one select row/picker with `CategoryMark` for longer lists (Account row = name + currency + chevron); delete the duplicate account line (`311-317`); move Saved chips and bill presets to a horizontal `LazyRow` below Amount/Type; make Classification 2-option segmented. Keep labels (ADR-0012).

**M4. Bills turns ledger rows into cards and crowds actions.**
- Each occurrence is a 20dp `Card` (`BillsScreen.kt:420-518`) with amount + "Mark paid" TextButton stacked right plus separate 48dp overflow (`451-470`). `PausedBillRow` (`528-547`) puts Resume/Edit/Delete TextButtons inline with the name in a non-wrapping Row — crush/overflow at 320dp or 200%. `BillsSummaryCard` (`244-282`) is unused.
- **Change:** paper ledger rows (16dp side, 12dp vertical, 56dp min, `moneyRow` amount); one trailing action — "Mark paid" TextButton only for overdue/due-soon, overflow for the rest. Paid: muted "Paid" + Undo. Paused: overflow for Resume/Edit/Delete (or one Resume button). Remove `BillsSummaryCard` if dead.

**M5. Accounts doesn't answer "what do I have"; edit pencil breaks the money rail; empty state isn't centred.**
- `AccountsScreen.kt:231-243` lists cards with no total/grouping. `247-302` places a 48dp Edit IconButton with filled 20dp `Icons.Default.Edit` (`271-278`) between name and balance, with no chevron for tap-to-ledger. Empty (`161-169`) omits `.fillMaxSize()`, so `ChiuEmptyState`'s `fillMaxWidth` leaves it top-anchored (unlike Plan/Calendar).
- **Change:** flat paper summary above the list — "3 accounts" left, per-currency total right in `headlineSmall` 22/28 SemiBold (no new card; group by type if mixed currencies). Move Edit to overflow/muted trailing after balance; add a 16dp muted chevron. Add `fillMaxSize()` to empty. Keep Ledger.

**M6. Settings rows have three different left text rails.**
- `$APP/ui/settings/SettingsScreen.kt:294-301` uses 20dp horizontal padding (16dp elsewhere) and 28dp gaps. `ChoiceRow` (`741-760`) has a leading RadioButton + 12dp padding so titles sit much deeper than `ToggleRow` (`771-791`, titles at 16dp) or `OrganizingCard` (`682-710`, after 24dp icon + 16dp gap); the preview visibly zigzags.
- **Change:** Settings padding 16dp, section gap 24dp. One shared row: 16dp horizontal, 12dp vertical, min 64dp, radio/switch trailing, title/subtitle leading at 16dp so labels share one rail. Keep Manage distinct with a 20dp leading icon + 12dp gap, or chevrons only on the rail.

**M7. Emerald has become decorative; icon families are mixed.**
- Sage disc + emerald glyph appears on empty/error (`$APP/ui/components/ChiuEmptyState.kt:41-52`, `ChiuErrorState.kt:43-54`), account badges (`DashboardScreen.kt:1106-1122`, `AccountsScreen.kt:304-318`), Settings Manage rows (`SettingsScreen.kt:689-693`) and quick actions (`DashboardScreen.kt:665-670,702-714`); error uses the same emerald as empty. Icons mix `Icons.Default.*`/`AutoMirrored.Filled.*` with `Icons.Rounded.*` (`AccountsScreen.kt:26-29`, `DashboardScreen.kt:30`, `TransactionsScreen.kt:31-37`, `$APP/ui/categories/CategoryScreen.kt:26-43`).
- **Change:** neutral informational badges (section 4) for account badges, Manage icons, empty glyphs; error uses `errorContainer`/`onErrorContainer` or ink glyph. Reserve emerald for buttons, FAB, selected/active states, progress, positive data. Standardise Rounded/AutoMirrored.Rounded icons (add Rounded Add/Search/FilterList/MoreVert/Edit/Close/Check/keyboard/back), 20dp in 40dp badges, 24dp in app bars.

**M8. Calendar's light heat levels are still only ~1.18–1.19:1 apart.**
- `CalendarScreen.kt:707-714` uses alpha `0.22/0.32/0.42` emerald on white: 1.40/1.65/1.96:1 vs card, adjacent 1.18/1.19 — low vs medium days read as texture. Legend swatches are 12dp with 1dp `outlineVariant` (`342-369`). Dark separates better (1.63/2.11/2.74).
- **Change:** dedicated level tokens — light `#D6E4DC`/`#A4C6B8`/`#5F9A87` (vs white 1.31/1.85/3.25; adjacent 1.41/1.76; ink 5.45:1 on darkest) and dark `#1E3F3A`/`#28554C`/`#326B5E` (vs `#161A21` 1.52/2.07/2.82; ink 5.13:1). Use them in legend swatches (1.5dp outline). Enlarge the 5dp due marker to 6dp and add "• bill due" to the legend; keep today's ring and day sheet.

**M9. Transactions still stacks four chrome bands before the first row.**
- `TransactionsScreen.kt:250-264` TopAppBar + `268-319` 56dp outlined search pill with Filter/Select buttons + `321-332` full-width segmented control + `334-397` criteria/"Spent this month" line ≈210dp before rows. Phase 15 context/selection logic is good; the surface still feels form-like.
- **Change:** search is a 44–48dp tonal field (`surfaceVariant`/`surfaceContainerHigh`, 12dp radius, no outline) sharing the row with Filters/Select; compact the segmented control; reduce summary/criteria to one 20dp-high line (or fold "Spent this month" into the first day header). Target ~144dp chrome so the first row is visible above the fold.

### Low / P2 polish

- **L1 Dock micro-detail.** At ≥1.3× the 4dp primary dot beside the active icon (`$APP/ui/navigation/FloatingDock.kt:176-185`, `FloatingDockPreview_200% font_23a84913_0.png`) reads like an unread badge; use a centred 12×3dp underline or rely on pill + ink icon. `clickable` precedes `clip` on active/inactive items (`143-150,156,190`), so ripples may be square; move `.clip(...)` before `.clickable(...)`. Keep the tonal pill, one filled FAB, moving indicator and 48dp targets.
- **L2 Onboarding vertical composition.** Welcome's appearance block sits at top with a large dead zone above the footer (`OnboardingScreen.kt:175-245,418-434`); Ready repeats it. Centre short step content vertically in the `weight(1f)` region with the footer pinned; add no filler.
- **L3 Empty/error states are one template.** Both are a 72dp sage disc + 32dp glyph + centred text/Button. Use 64dp disc/28dp glyph, differentiate error (ink/errorContainer disc, no emerald), and show a filled button only with one next step (Flow's empty branch is plain text, `FlowScreen.kt:122-125`).

## 4. Grounded colour experiments (optional, token-only)

Calculated ratios; confirm in rendered previews.

1. **Warm-paper depth (light).** Card/page is `#FFFFFF` on `#F6F3EC` = 1.11:1. Try `PaperLight #F2EDE1` (1.17:1; max `#F0EADD` 1.20), keeping Surface/Ink/Emerald/Forest. There muted `#5D6862` is 4.96:1 (tight; `#55615B` → 5.54), negative 4.87:1, warning 5.07:1, emerald 5.51:1. To leave semantic tokens untouched, use `#F4EFE4` (1.15:1).
2. **Dark tonal ladder.** Card/page is `#161A21` on `#0E1116` = 1.08:1. Try page `#0C0F13`, surface `#181E27` (1.15:1), `SageDark #1E332B` for selection washes (1.41 vs page), hero `ForestDark #12352C` (1.42 vs page, ~1.27 vs new card). Verified: ink 13.9:1, muted 6.83:1, emerald 9.2:1, negative 6.88:1, warning 8.66:1, onHero 11.8:1, heroMuted 6.29:1. Do not brighten cards or add glow.
3. **Calendar heat tokens.** Adopt M8's tokens (adjacent light separation 1.41–1.76). **Neutral discs:** `#EFEAE0`/`#5D6862` light (4.84:1), `#222932`/`#A0A6AF` dark (5.99:1) for account badges, Manage icons, empty glyphs.
4. **Do not change:** light forest `#103B32`, emerald `#0F6B57`/`#5FD3BC`, negative/warning semantics, category mark recipe, shadow restraint, no gradients/glass or second accent; charts stay labelled and non-colour-only.

## 5. Verification for Phase 16

- **Render current truth first.** Regenerate standard previews with privacy off (`LocalPrivacy provides false`) plus privacy variants. Missing current evidence: Transactions, Accounts list/empty, Net Worth, Bills (all states + BillEditorSheet), AddTransactionSheet (default/expanded/transfer), Settings current order, Lock. Phase 13 previews predate Phase 15 changes; don't sign off on stale images.
- **Contrast tests** for text (≥4.5:1; ≥3:1 large) and indicators (selected pill, today ring, due marker, heat tokens, neutral discs ≥3:1); unit-test type roles and assert money roles outweigh titles.
- **Large-text tests** at 360dp, 1.3×/2× for Home, Onboarding, Flow, Bills, AddTransactionSheet, Settings; assert no mid-word wraps/overflow; 320dp stress for PausedBillRow.
- **5-second/squint/grayscale:** Home first viewport reads "Spent this month + comparison + Where did it go" with only hero and Where-it-went as cards; squint must not surface quick actions or badges as heroes. Flow: one chart card, readable labels, no orphan card. Welcome: sparrow-C + headline dominate. Grayscale orders the three heat levels.
- **Goldens/Roborazzi:** Home/Plan/Flow/Calendar light+dark+200%, Welcome 200%, Bills due/paid/paused, AddTransactionSheet, Accounts empty/list, dock active states.

No application code was modified; tests were not run on this box. Vocabulary/localization stays deferred (ADR-0012); no AI/mascot/autopilot or local-only/privacy changes are proposed.
