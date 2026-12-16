# 02 — Typography, Iconography & Component Micro-Craft Review

**Method.** Read the brief, `DESIGN.md`, `DESIGN_RESEARCH.md`, `Chiu.md` Phases 12–15, ADR-0012 and all 28 Phase 13 previews; inspected current source at `00fc876` (source wins where Phase 15 changed a screen). No SDK/device/renderer was available, so no pixel measurements, contrast re-measurements or TalkBack runs are claimed. Fixed Phase 12–15 items are not re-raised; where a Phase 13 checkbox is contradicted by current source or preview, it is marked still open.

## 1. Verdict and what is strong

Chiu has a real identity and is no longer a template. IBM Plex Sans in three bundled weights, tabular figures in `AmountText`, warm-paper/forest surfaces, the sage wash, category marks, semantic dock tabs, the branded onboarding/lock moments, and shared empty/error states form a coherent Quiet Ledger language. Home's hero → totals → ordered bars, Transactions' right-aligned money rows, the rebuilt Flow diagram, two-tier Settings, and onboarding selection already feel typeset rather than assembled.

What still reads “good college project” is the absence of an enforced micro-system: the type ramp has aliases and ad-hoc roles; money fit at 200% is unguarded; selection and icon grammars vary by screen; pickers miss accessibility semantics/targets; and micro-alignment is left to local constants.

## 2. Top five highest-leverage changes

1. **Build one semantic ramp and money-role set.** Make hero `displayLarge = 40/44 SemiBold` and use it in `KpiCard`; add `sectionTitle 20/26 SemiBold` for section/card headings; reset row title to 16/22 Medium and define `moneyRow 16/22 SemiBold`, `moneySmall 15/21 SemiBold`, `moneyInline 14/20 SemiBold`. Apply consistently to Bills, Net Worth, Coming Up, category bars and budget arithmetic.
2. **Give `AmountText` a no-wrap/no-truncation fit policy and make totals wrappable.** Single-line measured down-scale (or explicit two-line fallback only where agreed), floored scale, never clipping digits or currency symbol. Replace unconstrained totals `Row`s with weighted/wrapping layouts at large text.
3. **Treat 200% as a composition, not an afterthought.** Flow still truncates `Transport`/`Shopping` in its own 200% preview; switch to the full-label row/table composition at large text and remove Flow's duplicated top-bar/card heading. Replace the Home range segmented control with wrapping chips (or single-line reduced padding) when “Custom” breaks mid-word.
4. **Unify choice rows.** One `ChiuChoiceRow`: trailing radio/check/switch, 16dp text edge, 48dp minimum, title-anchored control at 200%, 12dp radius for full-width options. Use for Settings, Lock timeout and onboarding Currency/Grouping/Account.
5. **Centralize icons and fix pickers.** One Rounded/AutoMirrored-Rounded family via `ChiuIcons` instead of mixed Default/Filled/Outlined. Pickers become 48dp targets with radio role and selected semantics; text-bearing tag marks scale instead of pinning `fontScale=1f`.

## 3. Findings by severity

### High

**H1 — Type ramp has aliases; sections, rows and money do not separate cleanly.**
`Type.kt:44-60` has unused `displayLarge 42/48`, duplicate `displaySmall`/`headlineLarge` both 30/36, off-spec `titleMedium 17/24`, `titleSmall 15/21`, and five small roles within 1–2sp. `ChartComponents.kt:103-108` bypasses tokens with `displayMedium.copy(40sp, 46sp)`. `SectionHeading.kt:14` and `ChartComponents.kt:67` use `titleMedium`, identical to row titles (`TransactionsScreen.kt:1090`, `AccountsScreen.kt:259`, `BudgetsScreen.kt:466`, `NetWorthScreen.kt:228`); sections rely on spacing alone. Money hierarchy is inconsistent: `moneyRow` is SemiBold 17 (`Type.kt:38-39`), yet Bills uses Medium 17 (`BillsScreen.kt:452-456`), BillsSummaryCard Regular 15 for both name and amount (`BillsScreen.kt:266,273-277`), Coming Up `titleSmall` for both (`DashboardScreen.kt:898-900,920-924`), Net Worth account rows `titleSmall` for both (`NetWorthScreen.kt:228,235-241`), CategoryBarRow `bodyMedium` for both (`ChartComponents.kt:222-234`), and budget arithmetic mixes SemiBold 15/Regular 14 (`BudgetsScreen.kt:471-485`).
*Fix:* adopt §4 roles; apply `moneyRow`/`moneySmall` wherever an amount is a row's primary value.

**H2 — Money fit at 200% and long INR values is unguarded.**
`AmountText.kt:135-140` is plain `Text` with no `maxLines`, `softWrap`, autosize or overflow policy. Hero is 40sp (`ChartComponents.kt:106`); Settings grouping preview renders `₹1,23,45,678.90` at 30sp (`SettingsScreen.kt:618-625`); both double at 200% with no guaranteed single line or card fit. Home/Flow/Net Worth totals use two unconstrained columns in a `Row` (`DashboardScreen.kt:1009-1018`, `FlowScreen.kt:201-214`, `NetWorthScreen.kt:179-190`), so long amounts at large text can collide. Masked short preview values hide this. *Fix:* measured autosize/min-scale in `AmountText`; totals wrap/reflow at ≥1.5×; add the real-value 200% golden.

**H3 — Flow still truncates at 200% and repeats its heading.**
Phase 13's `FlowContentPreview_200% font` visibly shows `Transp…`/`Shoppi…`; source ellipsizes labels into 34%-width gutters (`FlowScreen.kt:353-362,500-509`). Top bar repeats the card heading/period (`FlowScreen.kt:96-102` vs `179-187`), producing a two-line title at 200% and duplicate context normally. *Fix:* at `fontScale >= 1.5f` render the full-label rows/table (`report.rows`) instead of the Canvas Sankey; keep Sankey at normal scale. Drop period from the top-bar title or remove the repeated card title.

**H4 — Selection rows have three text axes and a 200% alignment fault.**
Settings `ChoiceRow` uses a leading radio plus 12dp padding (`SettingsScreen.kt:741-760`), `ToggleRow` starts at 16dp (`776-780`), `OrganizingCard` adds 24dp icon + 16dp spacer before title (`689-701`); row titles share no left edge. The 200% Settings preview centers the radio against the wrapped subtitle (`Alignment.CenterVertically`, line 746) instead of anchoring it to the title. Onboarding trails radios (`OnboardingScreen.kt:541,607,674`) but Currency is 16dp radius/`titleMedium` (`514-543`) while Grouping/Account are 12dp/`bodyMedium` (`584-609,648-676`). *Fix:* shared `ChiuChoiceRow` (48dp min, 16dp text edge, trailing control, 15/21 title + 14/20 subtitle, 12dp radius); anchor control to title at large text.

**H5 — Pickers and marks fall below production accessibility.**
Color swatches are 36dp clickable (`IconColorPickers.kt:82-92`); icon cells are 44dp (`118-132`); `CategoryFormSheet` duplicates both (`CategoryScreen.kt:377-385,453-480`). Both expose only `contentDescription`, with no `Role.RadioButton` or selected state. `TagMark` default is an 18dp disc with an 11.2dp glyph (`Marks.kt:88,109`); Add uses 16dp discs ≈9.9dp glyph (`AddTransactionSheet.kt:413`). `MarkText` pins `fontScale=1f` (`Marks.kt:163-166`) and caps width at 96dp (`122`), so a text tag pill (the tag's name) neither scales at 200% nor avoids truncation. *Fix:* 48dp targets around 40dp icon/32dp swatch visuals; radio role + selected semantics; delete the duplicated Category picker; icon mark 20dp/13dp glyph; text pill scales and wraps to 140dp or row end. Decorative monograms may stay fixed.

### Medium

**M1 — Icon family is mixed, contradicting the one-family rule.**
`ChiuIcons.kt:59` claims one Rounded family, but chrome uses `Icons.Default.Settings` (`DashboardScreen.kt:297`), `Outlined.Visibility(Off)` (`LocalPrivacy.kt:4-5`), `Default.Search/FilterList/Checklist` (`TransactionsScreen.kt:278,293,309`), `Default.MoreVert/Add/Edit` (`AccountsScreen.kt:126,153,273`; `BillsScreen.kt:147,469`) and `AutoMirrored.Filled.ArrowBack` across detail bars. Home shows a solid gear beside an outlined eye. *Fix:* route actions through `ChiuIcons` using Rounded/AutoMirrored-Rounded equivalents; standardize 24dp utility / 20dp dense-row sizing.

**M2 — Dock active tab shrinks and is cramped.**
Active icon is 18dp with 3dp gap and 6dp padding (`FloatingDock.kt:157-172`); inactive icons are 20dp (`188-198`); selected Home also reads heavier than receipt/bars/calendar glyphs. *Fix:* 20dp both states, 6dp gap, 10dp active padding, keep 48dp height and existing large-text dot; audit fill weights in light/dark.

**M3 — Home quick actions use two visual grammars.**
Normal is a flat 12dp tile with 18dp bare icon (`DashboardScreen.kt:654-680`); large text becomes a bordered 20dp card with 40dp sage disc and 20dp icon (`690-724`), doubling the circular icon enclosure. *Fix:* same flat surface/shape/icon treatment at both sizes; only reflow to 2×2 and allow taller labels.

**M4 — Progress track and radii bypass tokens.**
CategoryBarRow uses `surfaceVariant` for its track (`ChartComponents.kt:236-246`) while `BudgetBar` correctly uses `progressTrack` (`BudgetsScreen.kt:327-337`; `Theme.kt:161`). Radii include 8dp selected rows (`TransactionsScreen.kt:1059`), 4dp tag pills (`Marks.kt:118-120`) and 16dp onboarding surfaces (`OnboardingScreen.kt:460-469,515,586`), beyond `Theme.kt:139-146`. *Fix:* always use `progressTrack`; add named shape tokens (`rowSelected 10`, `control 12`, `compactCard 16`, `card 20`, `tagPill 6`) and remove literals.

**M5 — Add-sheet chips are undifferentiated and repeat the chosen account.**
Category chips are text-only (`AddTransactionSheet.kt:276-295`) while tag chips already lead with `TagMark` (`409-414`); account chips are text-only (`302-309`) and the selected account name is repeated as a muted line below (`311-317`). *Fix:* remove the duplicate caption; lead category chips with an 18dp `CategoryMark` and account chips with the account glyph; keep “New category” as the only action chip.

**M6 — Bills rows are heavy and presets dominate the editor.**
`BillOccurrenceRow` stacks name/due/account on the left and amount + 48dp Mark-paid button + overflow on the right (`BillsScreen.kt:420-466`). The editor opens with seven preset chips before the first field (`BillsScreen.kt:600-610`), pushing name/amount down and forming a template wall at 200%. *Fix:* merge due/account into one wrapping meta line (`Due 20 Dec · HDFC Card`), place the primary action consistently after the amount, and move presets into a single horizontally scrolling row or secondary disclosure below the name field.

**M7 — Account cards misalign liability amounts and wedge Edit into the money path.**
The Edit IconButton sits directly between title and balance, 4dp before the amount (`AccountsScreen.kt:269-299`), costing 52dp of title width. Liability cards add `Owed` above the amount (`280-291`) while asset cards do not, so balances sit at different baselines; Home repeats this (`DashboardScreen.kt:1125-1146`). *Fix:* put `Owed` in the supporting meta line or reserve a consistent label slot; move Edit to a trailing action/menu so the balance stays the clean right edge.

### Low / P2

- **L1 — Gutters and sheet insets drift.** Core screens use 16dp; Settings 20dp (`SettingsScreen.kt:299`); onboarding header 16dp (`OnboardingScreen.kt:181`) vs body/footer 20dp (`265,505`); Calendar/Filter sheets 20dp (`CalendarScreen.kt:537`; `TransactionsScreen.kt:672,734`); form sheets 24dp (`AddTransactionSheet.kt:214,483`). Tokenize screen 16, sheet/footer 24 and apply.
- **L2 — Settings helper density.** Every section renders a helper sentence (`SettingsScreen.kt:720-729`) on top of row subtitles; at 200% the Appearance/Widget hints wrap to 2–3 lines. Drop hints duplicated by subtitles; keep them for security/data/grouping.
- **L3 — Onboarding inactive dots nearly vanish.** Dots use `outlineVariant` on paper (`OnboardingScreen.kt:361-369`), a decorative divider token. Use `onSurfaceVariant.copy(alpha=0.35f)` or a contrasting status colour; keep active 20×6 primary and semantics.
- **L4 — Tag empty state bypasses shared grammar.** Plain title/body in the list (`TagScreen.kt:140-152`), no mark and only the FAB action, unlike other empty states. Use `ChiuEmptyState` with one Add-tag action.
- **L5 — Category rows crowd names with permanent reorder buttons.** Two 48dp arrows on every row (`CategoryScreen.kt:232-243`) cost 96dp and rival the name at 200%/320dp. Move reorder into an overflow or explicit reorder mode.

## 4. Production-polish token / component delta

| Area | Before | After | Why |
|---|---|---|---|
| Hero / ramp | `displayLarge 42/48` unused; `KpiCard` copies 40/46; `displaySmall`=`headlineLarge` 30/36 | `displayLarge 40/44 SemiBold`; `headlineLarge 28/34`; `KpiCard` uses token | One documented hero; distinct display/headline |
| Section vs row | Both `titleMedium 17/24 Medium` | `sectionTitle 20/26 SemiBold`; `titleMedium 16/22 Medium` | Sections outrank row titles |
| Money | `moneyRow 17 SemiBold`, `moneyInline 15 SemiBold`, many ad-hoc base styles | `moneyRow 16/22 SemiBold`, `moneySmall 15/21 SemiBold`, `moneyMeta 14/20 SemiBold` | Amounts outrank labels everywhere |
| Meta | `bodySmall 14/20` serves prose and meta | Keep `bodySmall 14/20`; add `meta 13/18 Regular` for one-line ledger metadata | Matches ramp without dropping prose below 14sp |
| Fit | Plain `Text`, no fit policy | Single-line measured autosize/min-scale; explicit wrap only where agreed; no truncation | Long INR and 200% stay legible |
| Choice row | Leading radio, 3 left axes; onboarding 16/12dp split | Shared trailing-control row, 16dp text edge, 12dp radius, 48dp min, title-top control | One selection grammar |
| Icons | Mixed Default/Filled/Outlined/Rounded | Rounded + AutoMirrored Rounded via `ChiuIcons` | Consistent optical weight |
| Pickers | 44/36dp clickable, description-only, duplicated | 48dp targets, 40/32dp visuals, radio role + selected state, shared only | 48dp guardrail + TalkBack |
| Tag marks | 18dp disc/11.2dp glyph; text pinned `fontScale=1f`, max 96dp | 20dp/13dp glyph; text pill scales, wraps to 140dp; 18dp in chips | Readable and scalable |
| Dock / quick actions | 18dp active icon, 3dp gap; quick actions change style at 150% | 20dp both, 6dp gap, 10dp active pad; one quick-action surface, 2×2 reflow only | Stable selection and reflow |
| Track / radii / gutters | `surfaceVariant` track; 8/16/4dp literals; 16/20/24 gutters | `progressTrack`; named shapes; screen 16 / sheet 24 / footer 24 | Tokens replace local drift |

## 5. Tests and verification

1. **Real-value 200% goldens:** Home, Flow, Settings grouping, Plan, Bills, Accounts and Add sheet with `₹99,99,99,999.99` and `₹1,23,45,678.90`, at 320/360dp and fontScale 1.0/1.3/1.5/2.0; assert no money wrap/clip, no Flow label ellipsis (or list fallback shown), no mid-word “Custom”, no totals overlap.
2. **Tabular fixture:** render `111111` over `666666` per money role and compare bounds; `TypographyTest` currently only checks the `tnum` string, not the bundled cut's actual figure widths.
3. **Semantics + targets:** tests for picker radio role/selected state; ≥48dp bounds on pickers, dock tabs and custom clickables; TalkBack announcements for selected icon/colour and full tag names; title-aligned radios at 200%.
4. **Screenshot matrix:** light/dark/privacy plus 200% for Home, Flow, Plan, Calendar, Accounts/Ledger, Bills, Transactions, Settings, onboarding, Add sheet, dock, empty/error. Include long real amounts because current masked previews conceal fit failures.
5. **Guard checks:** lint/grep for `Icons.Default|Filled|Outlined` outside an allowlist, raw `fontSize =`, and hardcoded shape radii outside `Theme.kt`; device pass remains required for TalkBack order, IME and nonlinear scaling.
