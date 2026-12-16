# Chiu — Production Polish & Craft Review (2026-12-16)

**Snapshot:** 2026-12-16, after 1.1.1 + Phase 15 landed on `main` (unreleased).
**Scope:** UI/UX only — visual craft, composition, typography, iconography, motion, microinteraction, UX clarity, accessibility, Android production polish, and external benchmark research. No app code changed.
**Method:** Six independent specialists reviewed `docs/DESIGN_AGENT_BRIEF.md`, `docs/DESIGN.md`, `docs/DESIGN_RESEARCH.md`, the prior 2026-12-14 review, Phases 12–15, ADR-0012, the 28 Phase 13 rendered previews, and current source at `00fc876`. External research used primary design/platform sources. No Android SDK/device was available, so no new renders, runtime measurements or TalkBack passes were performed.

Specialist reports:
- [`01-art-direction.md`](design-review-2026-12-16/01-art-direction.md) — art direction, composition, surface rhythm, color experiments
- [`02-typography-iconography.md`](design-review-2026-12-16/02-typography-iconography.md) — type ramp, money fit, icons, selection controls, micro-alignment
- [`03-motion-interaction.md`](design-review-2026-12-16/03-motion-interaction.md) — motion coverage, microinteractions, sheet continuity, feedback
- [`04-ux-accessibility.md`](design-review-2026-12-16/04-ux-accessibility.md) — journeys, ease of access, clutter, semantics, accessibility
- [`05-production-android-craft.md`](design-review-2026-12-16/05-production-android-craft.md) — window/lock safety, privacy, lifecycle, adaptive layout, system surfaces
- [`06-external-research.md`](design-review-2026-12-16/06-external-research.md) — sourced benchmarks on production polish and AI blind spots

---

## 1. Verdict

Chiu does **not** read as generic AI slop or a template. It has a real identity: warm paper, forest hero, one emerald family, IBM Plex tabular numerals, ledger rows, category marks, the wordmark/sparrow-C, quiet dock, and restrained motion tokens. Home's answer-first order, the rebuilt Flow, Transactions' filtered header/selection/transfer/undo work, Settings' Manage/local-only structure, and the onboarding selection/footer grammar are all strong product foundations.

What still reads **slightly underbaked / demo-like** is not a lack of decoration. It is the absence of a fully enforced last-mile system:

1. **A money-rendering bug makes the whole app feel soft.** `AmountText` starts a blur-to-clear reveal on first composition (`AmountText.kt:115-121`), so visible amounts on screen load, sheet open and lazy-row scroll briefly blur then sharpen (with a blur layer per amount). This contradicts the locked “values swap, never animate” rule and is independently flagged by motion + production Android craft.
2. **Trust surfaces leak outside the main window.** Lock overlay lives in the Activity content window and does not cover open `Dialog`/`ModalBottomSheet`/`DropdownMenu` windows; privacy mode masks numbers but still shows chart bars, budget progress, Sankey widths and calendar heat geometry; rotation re-locks and re-prompts biometrics (`LockShell.kt`, `MainActivity.kt`, `ChartComponents.kt`, `BudgetsScreen.kt`, `CalendarScreen.kt`, `FlowScreen.kt`).
3. **Composition is still card-default.** Home stacks eight full-width cards; Flow ends in an orphan “Data table” card; Plan/Bills/Accounts/Settings/Calendar are unevenly composed; Welcome/Calendar/Flow end with large dead tails. Cards have become the default container instead of reserved objects.
4. **Craft grammar drifts.** The type ramp has 12 sizes/aliases instead of the documented five roles; amounts tie or lose to row names in Bills/Budgets/Coming up/Net Worth/Charts; Flow truncates at 200%; Home range control wraps mid-word at 200%; icon families mix Filled/Outlined/Default/Rounded; emerald is used decoratively on badges/empty states; selection rows have three different left rails; pickers and calendar cells miss 48dp and radio/selected semantics.
5. **State changes and feedback are under-choreographed or inconsistent.** The dock moves only its pill while label/width snap; conditional fields, Flow table, Lock-after, onboarding fields and P2P hint hard-cut; selected chips are colour-only; multiple editor sheets hard-cut on save, lack `skipPartiallyExpanded`, and skip dirty/saving guards; save progress is text-only outside onboarding.
6. **Quiet dead ends and silent failures remain.** Home Coming up truncates at 3 with no Bills link; transfer rows are inert in Calendar/Ledger; editing an archived-account transaction silently no-ops; bill skip/snooze/pause/delete swallow failures; widget Saved·Undo auto-closes in 1.5s; several picker Confirm buttons are dead when nothing is selected.
7. **Page-level accessibility and adaptive layout are still thin.** Zero `heading()` semantics; missing live regions on onboarding/Settings status/errors; Calendar cells ~43dp at 360dp (smaller at 320dp); some centered states don't scroll; no max-width/adaptive-width strategy; default M3 `TopAppBar` paints a white/dark slab on paper.
8. **The design system is documented but not enforced.** No design lint, real-value preview matrix/golden guard, or automated checks for tokens/icon families/48dp/money fit. That is why polished intent keeps leaking at component call sites.

**Bottom line:** keep the Quiet Ledger identity. The next pass is not a redesign or an animation carnival; it is a **finish-and-systematize pass** across money rendering, window/privacy correctness, type/icon/selection grammar, composition, state choreography, form safety, adaptive layout and rendered verification.

---

## 2. What production-grade polish actually means (research synthesis)

The external research is unusually consistent about the difference between “good college project” and shipped product:

- **Craft is local consistency.** Production apps align every label, icon, control and amount to one geometry. Linear’s redesign was largely aligning sidebar labels, icons, tabs and buttons; users feel it within minutes (Linear, 2024; Figma/Karri Saarinen, 2025). AI prototypes often pass macro layout and fail the 2–14dp rhythm, optical alignment, contrast and grouping (NN/g AI prototyping study, 2025).
- **The unattended state is the product.** First-run, empty, sparse, loading, error, partial, disabled, destructive, permission and completed states carry perceived quality; filtered-empty and sparse months must be designed, not placeholders (NN/g empty-state guidance; Vercel/Salesforce agent-design posts, 2026).
- **Typography is the data architecture.** In a ledger the number column *is* the interface. IBM Plex Sans has tabular-width figures; hierarchy must come from size, weight, spacing and alignment, not a new font. Android 14+ nonlinear scaling to 200% breaks fixed-height/single-line assumptions (IBM Plex specs; Android font scaling).
- **Motion is causal punctuation, not decoration.** Material 3 separates spatial (bounds/shape) from effects (color/alpha) motion and standard from expressive; Chiu’s 0–240ms ceiling is a defensible quiet system — the defect is missing application, not too-short timing. Predictable predictive-back is a platform contract (Material 3 Expressive; Android predictive back).
- **Feedback is a system, not a sprinkle.** Haptics should be infrequent, consistent and tied to meaning; visible confirmation/Undo is primary; never haptic-only. Monzo’s design team frames attention as a scarce currency (Android haptics principles; Monzo magic moments).
- **Perceived speed is interaction design.** 0.1s feels direct; 1s preserves flow; first content/stable layout matter more than decorative loading. Startup TTFD/Baseline Profiles belong in the release checklist (NN/g response limits; Android Compose metrics).
- **Platform fluency is brand.** Predictive back, edge-to-edge/IME/insets, TalkBack state semantics, adaptive/window-size behavior, 48dp targets and system surfaces make an Android app read native. Android 16 ignores phone-only orientation/resizability restrictions on ≥600dp screens (Android adaptive behavior changes).
- **Trust is interactional.** Predictability, visible control, good friction at destructive moments and local-only evidence matter more than a trust badge. Actual Budget’s design doc — flat persistent surfaces, shadows only on transient overlays, one accent under 10% — is a good reference family for Chiu.

**AI blind-spot summary:** agents tend to copy what a finished UI *looks like* but not *why*: state choreography, micro-rhythm, default-component taste, motion physics, feedback mapping, platform edges and rendered verification. The fix is not a longer prose brief — Chiu already has a strong one. It is **token enforcement + real rendered checks + a short critique rubric**.

---

## 3. P0 — Fix before anything expressive (trust, perception, correctness)

These are small-to-medium code changes that will remove the biggest “unfinished” signals immediately.

| # | Finding | Evidence | Smallest production fix |
|---|---|---|---|
| P0-1 | **`AmountText` first-frame blur-shimmer** | `core/ui/AmountText.kt:115-121`; motion H1 + production H1 | Track previous hidden state (`wasHidden`/saved flag); animate only on real hidden→visible reveal. Hide still snaps. Add a zero-advance test that visible first composition has zero blur layer. |
| P0-2 | **Lock doesn't cover Compose Dialog/Popup/Sheet windows** | `LockShell.kt:49-73`, `MainActivity.kt:180-225`, `Navigation.kt:361`, all `ModalBottomSheet`/dialogs/menus; production C1 | Provide `LocalLocked`/locked flag and suppress modal/dialog/popup composition while locked (state stays in VMs/SavedStateHandle), or host lock in a topmost full-screen window. Test: open add sheet/picker then lock. |
| P0-3 | **Privacy mode still leaks geometry** | `ChartComponents.kt:116-123,174-192,206-247`; `BudgetsScreen.kt:320-338,447-505`; `FlowScreen.kt:301-360`; `CalendarScreen.kt:445-490`; production H2 | In privacy mode render neutral masked geometry (flat track / neutral placeholder / no band widths or heat levels) and masked summaries. Test every chart/bar/heatmap. |
| P0-4 | **Rotate/resize re-locks + re-prompts biometrics** | `MainActivity.kt:73,111,124,226-262`; production H3 | Hold unlocked/lock state in an Activity-scoped ViewModel (survives config changes, not process death); keep fail-closed cold start and background timeout. Test rotation with biometric lock on. |
| P0-5 | **Sheet contract is incomplete** | Add sheet dirty guard bypassed by swipe/scrim (`AddTransactionSheet.kt:200-208`); dirty baseline lost on rotation (`:122-128`); save-close jump-cut because retained form stays `isSaving` (`AddTransactionHost.kt:51-56`); Account/Bill/Budget/Category/Tag sheets hard-cut and lack `skipPartiallyExpanded`/saving guards (`AccountsScreen.kt:356`, `BillsScreen.kt:582`, `BudgetsScreen.kt:598`, `CategoryScreen.kt:261`, `TagEditorSheet.kt:47`); motion H2/H3, UX H4, production M1/M2/M8 | One shared retained-sheet close controller (`requestDismiss` dirty check → `sheetState.hide()` → `onHidden` clear), `skipPartiallyExpanded = true`, saving blocks dismiss, persist dirty baseline, set retained form `isSaving=false` when hiding. Apply to every creator/edit sheet. |
| P0-6 | **Onboarding window insets + transition/error continuity** | `OnboardingScreen.kt:180-191,251-266` (no status-bar/IME padding); shared scroll state across steps; errors lack live-region/focus; production H4, UX M4 | `statusBarsPadding()`/Scaffold top + `imePadding()` footer; scroll state keyed to step; live-region + focus + `isError` on onboarding fields; make Welcome/Ready composition deliberate. |
| P0-7 | **Quiet dead ends and silent failures** | Coming up caps at 3 no Bills link (`DashboardScreen.kt:879-965`); archived-account edit no-op (`AddTransactionViewModel.kt:58-61,172-175`); bill skip/snooze/pause/delete swallow errors (`BillsViewModel.kt:284-323`); widget Saved·Undo 1.5s (`AddTransactionHost.kt:46,72-79`); UX H1–H3/H5, production M5 | Add “All bills”/tappable Due rows; add Net Worth entry in Accounts; fix archived edit (or read-only archived sheet); emit failures + skip Undo/confirmation; widget confirmation waits for explicit Done/Undo (no 1.5s timer; live region). |
| P0-8 | **TopAppBar slab / header drift** | Ten screens use bare M3 `TopAppBar` surface on paper; Home uses custom paper header; Flow repeats title; art M1, production M4 | Shared `ChiuTypedTopBar`/`ChiuPageHeader` with `containerColor = background`, consistent 16dp margins/title scale; remove duplicate Flow title. Make month pills consistent (interactive everywhere or plain everywhere). |
| P0-9 | **Dock/label and selection continuity** | Dock pill moves 120ms while label/dock width snaps (`FloatingDock.kt:84-108,151-200`); clip after clickable → square ripple; active icon 18dp vs inactive 20dp; selected FilterChips colour-only (`AddTransactionSheet.kt:258-308`, `BillsScreen.kt:635-678`); motion M1/M3, art L1 | Drive label width/crossfade/dock content from the same `tab()` progress; move `.clip()` before `.clickable()`; 20dp selected/unselected icon, 6dp gap; add check leading icon on selected chips and retained Calendar day selection. |
| P0-10 | **First-run/startup surface truth** | Cold-start unbranded spinner system-themed (`MainActivity.kt:82-84,104-115,147-165`); widget loading square/hard-coded `#0F3D2E`; mark transparent padding/tint; production M6/L1 | Neutral branded first frame independent of system night; update/verify widget wait + loading layout/theme; use trimmed/tinted in-app mark (≈64dp visible) and consistent launcher/widget/notification visual surfaces. |

---

## 4. P1 — Visual identity, composition and type craft

### 4.1 Type system and money hierarchy

- **Keep IBM Plex Sans** — selection is not the problem. Collapse the 12 near-duplicate sizes/aliases in `Type.kt:44-61` into the documented five roles plus explicit money roles:
  - Hero: 40/44 SemiBold (use `displayLarge`; remove `KpiCard` local 40/46 copy in `ChartComponents.kt:103-108`)
  - Section: 20/26 SemiBold (distinct from row titles)
  - Row title: 16/22 Medium
  - `moneyRow`: 16/22 SemiBold; `moneySmall`: 15/21 SemiBold; `moneyInline`: 14/20 SemiBold
  - Meta: 13/18 Regular; body floor 14/20; labels 12/16 Medium
- Fix money-vs-title hygiene everywhere: Bills (`BillsScreen.kt:452-456`), Budgets arithmetic (`BudgetsScreen.kt:471-485`), Goals, Coming up (`DashboardScreen.kt:920-925`), Net Worth rows (`NetWorthScreen.kt:228-241`), `CategoryBarRow` (`ChartComponents.kt:222-235`), `BillsSummaryCard` if retained.
- Add a **money fit policy** in `AmountText`/layout: no uncontrolled single-line truncation; measured fit/min scale or two-line fallback; totals wrap/reflow at large text (`DashboardScreen.kt:1009-1018`, `FlowScreen.kt:201-214`, `NetWorthScreen.kt:179-190`). Add real-value fixtures `₹1,23,45,678.90` / `₹99,99,99,999.99` plus `111111`/`666666` at 320/360dp and 1.0/1.3/1.5/2.0×.
- **Flow at 200%**: switch from Canvas Sankey to the full-label row/table composition at ≥1.5× (or widen/wrap labels); remove duplicate top-bar/card title; remove orphan Data-table card; put disclosure inside chart card.

### 4.2 Composition: de-card the dashboard, finish each screen

- **Home (`DashboardScreen.kt`):** make quick actions one slim paper row (no tile backgrounds) instead of four white cards; fold delta + In/Out into the forest hero/compact support; flatten Coming up to a paper ledger list with hairlines; keep cards for hero, Where it went, accounts/charts only. Remove orphan View-flow card or make it a flat chevron row.
- **Plan/Budgets:** one statement-style safe-to-spend card + flat category/goal rows; “Set plan” when unset, remove duplicate Set budget CTA, parent-aware category labels, single Edit plan action.
- **Bills:** paper ledger rows, amount + one primary action + overflow (not 3 competing actions); remove unused `BillsSummaryCard`; move presets into compact horizontal row/secondary disclosure below name; paused row overflow/FlowRow so 320dp/200% doesn't crush.
- **Accounts:** add a flat summary line (count + total per currency) so the screen answers “what do I have?”; move Edit out of the money rail; add a chevron drill-in cue; fix top-anchored empty state.
- **Calendar:** large card dominates and content ends early; consider calendar header/meta composition, larger month visual anchor or quick "Add today" affordance; fix 43dp cells at 360dp / <48 at 320dp (`CalendarScreen.kt:225,397-399,476-484`); add retained selected day cue, Today semantics.
- **Settings:** one row grammar (trailing radio/switch/check); 16dp screen padding and 24dp section rhythm; Manage icons or chevrons should share the same title rail as rows; remove hints duplicated by row subtitles; collapse Lock-after (already done), gate “Ask before export/delete” when biometric lock is off; reset export state appropriately and mention chosen location.
- **Flow:** one chart card; 16dp card padding; no orphan disclosure card; sparse-month state with action; currency selector/visible currency; period coupling with Home made explicit or Flow-local.
- **Net Worth:** saveable currency selection, label liabilities “Owed”, empty/chart history state, tappable rows already; accessible series table.
- **Onboarding Welcome/Ready:** center short content intentionally in the weight region instead of top + dead tail; keep branded cover dominant, no filler; fix 200% theme-row wrap by stacking choices at large text.
- **Calendar/Flow/Welcome tall-screen check:** no content ending with 300dp dead canvas; composition is UX, not leftover padding.

### 4.3 Icons, marks and affordance language

- Standardize on **one icon family** (Rounded + AutoMirrored Rounded via `ChiuIcons`); replace `Icons.Default.*` (Settings gear, Search, FilterList, Checklist, MoreVert, Edit, Add, Close) and `Outlined.Visibility` with routed equivalents; 24dp app-bar/utility, 20dp dense row.
- Give the dock a **bespoke, unmistakable Plan glyph** (not ambiguous `StackedBarChart`); audit icon fill weight in light/dark; enlarge active icon to 20dp.
- Stop using emerald decoration on informational badges: neutral informational disc tokens (`#EFEAE0`/`#5D6862` light, `#222932`/`#A0A6AF` dark) for account badges, Manage icons, empty glyphs; reserve emerald for action/FAB/selection/progress/positive data. Error states use error/ink, not the empty-state sage template.
- Replace chip walls with a deliberate grammar:
  - 2–3 mutually exclusive options → segmented control (`Expense/Income/Transfer`, cadence, account type).
  - Long lists → single-select row/sheet with mark/icon + selected state (category, account, tags).
  - Add sheet: remove duplicate selected-account caption; category chips lead with mark; account row shows selected account + currency + chevron; classification inside More details as a 2-option segmented/single toggle; saved chips compact.
  - Bill editor presets moved below name/amount; day/month pickers real controls (not free text), inline invalid-day error; pickers ≥48dp radio/selected semantics.
- Selection grammar: one shared `ChiuChoiceRow` (trailing control, 16dp text edge, 48dp min, 12dp radius for full-width choices, control title-aligned at 200%) across Settings, Lock timeout and Onboarding Currency/Grouping/Account; Currency/Account cards share radius/type.
- Pickers: 48dp hit containers around 32–40dp visual swatch/icon cells; remove duplicated Category picker; `TagMark` 20dp disc / 13dp glyph; text tag pills scale/wrap (no pinned `fontScale=1f`).
- Quick actions keep one visual grammar normal ↔ 200%; only reflow to 2×2/taller labels.
- Progress tracks use `progressTrack`, named radii (row-selected 10, control 12, compact card 16, card 20, pill 6), and consistent 16dp screen / 24dp sheet gutters.

### 4.4 Grounded colour experiments (optional, token-only; verify rendered)

Do **not** rewrite the palette or add hue families. Test these as disciplined token experiments after de-carding, with a rendered contrast audit:

| Experiment | Candidate | Why / guardrail |
|---|---|---|
| Warm-paper depth (light) | `PaperLight #F4EFE4` (1.15:1 against white) or max `#F2EDE1` (1.17:1); deepen muted ink if needed (`#55615B` at #F2EDE1) | Only if cards still feel flat after removing excess cards. Keep white surfaces, forest `#103B32`, emerald `#0F6B57`, ink `#121A17`, semantic negative/warning untouched. |
| Dark tonal ladder | page `#0C0F13`, surface `#181E27` (1.15:1), sage wash `#1E332B` (1.41 vs page), hero `#12352C` (1.42 vs page, ~1.27 vs card) | Dark currently `#161A21` on `#0E1116` is only 1.08:1 and dark hero is too close to page. Keep warm-black ledger, no glow/gradients; verified token ratios (ink 13.9:1, muted 6.83:1, emerald 9.2:1, negative 6.88:1). |
| Calendar heat tokens | Light `#D6E4DC` / `#A4C6B8` / `#5F9A87`; dark `#1E3F3A` / `#28554C` / `#326B5E` | Current light levels differ only ~1.18–1.19 between adjacent steps; new steps increase separation (adjacent ~1.41/1.76 light) while keeping date ink ≥5.4:1 and preserving grayscale ordering. Use same tokens in legend; enlarge due marker. |
| Neutral informational disc | `#EFEAE0` on `#5D6862` light (4.84:1); `#222932` on `#A0A6AF` dark (5.99:1) | Frees emerald from decorative badges/Manage/empty/error; no new hue. |
| Do not change | Light forest, light/dark emerald, semantic negative/warning, category mark recipe, hero/card shadow restraint | No gradients, glass, second accent, rainbow category ramps or animated color themes. |

---

## 5. P1 — Interaction, motion and micro-feedback

The motion tokens are sound. The app feels static because several state changes are hard cuts and feedback is sparse. Implement these with existing `ChiuMotion` (Enter/Exit, ≤240ms), respect reduced motion, and never animate money/privacy-hide/lock appearance/theme colors:

- **Dock:** move pill + label/width/dock re-layout on one shared 120ms `tab()` progress; active icon 20dp, inactive 20dp; clipped ripples; deliberate large-text dot (centered underline/3dp mark rather than unread-badge dot).
- **Inline expansions:** use `AnimatedVisibility` 180ms Enter / 120ms Exit + fade for P2P hint, favourite field, transfer destination, onboarding card/loan fields, Settings Lock-after, Flow table, saved-chip row (where useful). Do not animate list insert/reorder during filtering/selection.
- **Selected chips/rows/day:** check icon on selected chips (not tint only); retained selected-day wash/ring in Calendar while sheet open; selected transaction wash already present — keep 120ms wash and `selected` semantics.
- **Sheets/save:** unify dismiss/hide continuity across every creator/edit sheet (P0-5); add inline spinner + label to every Save button while persisting (`AddTransactionSheet`, Bills, Accounts, Budgets, Category, TagEditor); disable picker Confirm with no date/selection or offer Clear; wrap form pickers in `skipPartiallyExpanded=true`.
- **Transfer detail:** share the read-only transfer sheet across Transactions, Calendar and Ledger (currently transfer rows are inert on Calendar/Ledger); keep explicit Delete transfer + Undo.
- **Dialogs/menus/errors:** live-region errors and polite status; no shake/bounce; no auto-dismissing Undo; no hidden gesture-only core actions.
- **Loading/content:** avoid hard cut where cheap — a single 120ms content fade after Loading (no shimmer, no replay on tab return, no fade for privacy/error/empty). Spinners inside buttons, not bare text.
- **Haptics:** centralize one feedback policy — `Confirm` only after successful persistence; consistent subtle cue for confirmed destructive action if adopted; none for navigation, tabs, filters, selection, dialogs, scroll.
- **Flow table drill-down:** animate disclosure properly (180/120), make whole row hit target, show currency. Optional: make Sankey bands tappable to filtered Transactions (docs/DESIGN.md intent) or explicitly record table as the drill-down.

---

## 6. P1 — Accessibility, approachability and adaptive production polish

- **Headings/semantics:** add `heading()` to section titles (`SectionHeading`/settings sections/onboarding step titles); live-region polite for onboarding errors, Settings export/delete statuses, widget confirmation; `isError` on all invalid fields; `onClickLabel`/role for clickable cards/rows; contextual descriptions for bill overflow (“More options for Rent”) and Today day cells.
- **48dp/targets:** pickers/color swatches/icon cells, calendar day cells (≥48dp at 320/360dp; reduce horizontal padding or use min height), dock tabs, chip targets, overflow. Calendar day cells currently ~43dp at 360dp and smaller at 320dp.
- **200%/320dp/landscape/foldable:** add worst-case fixtures and actual layout reflows — Home range control (wraps “Custom” mid-word today), Welcome/Currency theme cards, Settings rows, Accounts card, Paused bill row, Filters min/max, onboarding fields. Wrap centered empty/error/lock states in vertical scroll + safeDrawingPadding.
- **Adaptive width:** add a centered max-width content container (~600–720dp) for long-form screens/sheets on tablets/foldables/landscape; eventually expanded two-pane list-detail/navigation rail; at minimum no full-width stretches on ≥600dp (Android 16 ignores phone-only restrictions there).
- **Navigation/trust polish:** Accounts gets Net Worth entry + summary; Flow/North/Calendar dead ends fixed; make controls behave as they look (month pills consistent, export state not sticky forever, require-auth hidden/disabled when biometric lock off); chart data tables/alternative summaries complete for Dashboard/NetWorth; Today announced.
- **Restoration/state:** persist Add-sheet dirty baseline across rotation; NetWorth currency in `rememberSaveable`/VM; custom range/dialog/menus; move `CrashLogger.read` out of composition; derive widget refresh from change flows rather than every Settings composition.
- **System surfaces:** cold-start branded neutral theme before DataStore; widget loading layout uses tokens/radius/theme; trimmed adaptive launcher mark; notification small icon; consistent widget/launcher/splash visual family.

---

## 7. Selected screen-level punch list

| Screen | Highest-leverage fixes |
|---|---|
| **Home** | Remove `AmountText` shimmer; flatten quick actions + Coming up; fold delta into hero; consistent shared header; wrap range control at 200%; make Coming up rows/overflow link to Bills; show real-value 200% preview; neutral info discs. |
| **Plan/Budgets** | `moneyRow` hierarchy; “Set plan” empty state + one CTA; category picker grammar; flat rows; preview under grouping; proper `money` fit in breakdown; save sheet continuity. |
| **Flow** | Remove duplicate title/orphan card; one card; 200% switches to full-label table/list instead of truncating Sankey; explicit empty/sparse action; currency/period state clarity; disclosure animation. |
| **Calendar** | ≥48dp cells + retained selected state; Today semantics; Due rows open Bills/mark-paid; shared/readable transfer row; meaningful lower-screen composition; day sheet action states. |
| **Accounts/Ledger** | Summary total/count; Edit out of money rail; chevron cue; empty state fills; two-line account name at 200%; Ledger transfer sheet; archived-account edit fix. |
| **Bills** | Paper rows + one primary action/overflow; kill dead summary; presets below name/amount or compact; paused row overflow; snackbar insets; failure events/undo; Save spinner. |
| **Transactions** | Reduce chrome stack above rows; tonal search field; shared transfer sheet; 48dp filter/tale; archived edit; selection chip check/selected semantics; empty header action. |
| **Settings** | One trailing-control row grammar; one title rail; 16dp gutters; Manage near top (already done); Preview under grouping (already done); collapse duplicate hints; gate auth toggle when lock off; export location/state; live regions. |
| **Onboarding** | Status bar/IME insets; stack theme cards at large text; scroll-keyed steps; inline validation/live regions/focus; centered/weighted Welcome/Ready composition; 200% previews; mark decorative semantics. |
| **Add sheet** | Segmented type/classification; list-style category/account pickers with marks; remove duplicate selected-account caption; dirty/save/discard contract across swipe/scrim/back/rotation; inline Save spinner; better 200% overflow. |
| **Dock** | Shared-motion indicator+content; clip/ripple order; 20dp icon; bespoke Plan glyph; selected label/dot polish; 48dp tests at 360/320/1.3×/200%. |

---

## 8. What NOT to do (anti-AI-slop guardrails)

- No gradients, glass/blur panels, neon/extra accent, rainbow category ramps, card-on-card, equal radius everywhere.
- No money count-ups, rolling digits, blur reveals on first composition, shimmer/skeleton fads, looping decorative motion, bounce/overshoot, page-entry animations on every tab return.
- No confetti/streaks/score/mood/mascot/AI assistant/autopilot; no fake urgency or shame copy. Copy stays global-neutral per ADR-0012 (no localized vocabulary changes yet).
- No animation-only fixes that ignore state/accessibility; no hiding failures or destructive actions behind gesture-only paths.
- No new font family or dependency without a recorded reason; keep IBM Plex + existing Compose/Glance/Vico stack.

---

## 9. Proposed implementation sequence (production feel pass)

Recommend a focused **Phase 17 — Production Feel & Craft** after (or folded into the start of) Phase 16 QA. Each slice is independently testable and commit-sized.

### Slice A — “Stop feeling broken” (1–2 days, highest impact/effort ratio)
1. `AmountText` reveal guard + zero-advance test; hide still snaps.
2. Lock/window suppression (`LocalLocked`) + test lock with sheet/dialog/picker open.
3. Privacy geometry masking (charts/bars/heatmap/Sankey) + tests.
4. Unlock state across config changes + rotation/biometric test.
5. Onboarding status-bar/IME insets + live validation semantics.
6. Widget Saved·Undo explicit action/live region instead of 1.5s timer.
7. Fix dirty guard baseline, add `requestDismiss` for swipe/scrim/back, save-close `isSaving=false`, shared sheet state + `skipPartiallyExpanded` for all sheets.
8. Archived-account edit; Bill failure events/skip Undo; Coming up/Accounts/NetWorth/Flow dead ends; picker Confirm/Clear validity.

### Slice B — Type, color, icons & surface grammar (2–3 days)
1. Collapse type ramp; define/apply money roles, section/row/meta hierarchy; money fit policy + long-INR fixtures.
2. Standardize icon family through `ChiuIcons`; neutral informational discs; reserve emerald semantics; bespoke Plan glyph; dock/icon optical sizing.
3. Shared `ChiuChoiceRow`, segmented controls vs list pickers, 48dp picker cells with radio/selected semantics, tag mark scaling.
4. Color token experiments (warm paper/dark ladder/calendar heat) behind render + contrast checks; keep or reject per rendered evidence.
5. Shared paper header/TopAppBar; Flow/Home/Plan/Bills/Accounts/Settings/Onboarding composition cleanup (de-card, rhythm, no dead tails).

### Slice C — Choreography & microinteraction (1–2 days)
1. Dock pill + content synced motion, ripple clip order.
2. Inline `AnimatedVisibility` for conditional fields, Flow table, Lock-after, onboarding details; selected-chip check icons; retained calendar selection.
3. Save spinners across all forms; loading→content fade optional; picker/dialog confirm states.
4. Shared transfer sheet across Transactions/Calendar/Ledger; Flow row/table accessibility; haptic policy centralization.

### Slice D — Adaptive/accessibility/system surfaces (1–2 days)
1. Heading/live-region/target/large-text sweep + 320dp/landscape/foldable tests.
2. Max-width/adaptive content container; scroll-safe centered states.
3. Cold-start branded neutral surface; widget/notification/launcher system polish; restore-state audit.

### Slice E — Rendered verification & release proof
1. Real-value privacy-off previews + privacy variants; full-screen previews with Scaffold/TopAppBar/insets/dialogs; worst-case 200%/320dp/long INR previews.
2. Screenshot/Roborazzi matrix; source design guards (tokens/icon family/≤240ms animation/haptic allowlist/48dp).
3. `testDebugUnitTest`, `lintDebug` 0 errors/no new warnings, optional baseline profile/Macrobenchmark; device/TalkBack smoke checklist on hardware; update `progress.md`/release docs.

---

## 10. Tests & verification checklist (from the six reports)

- `amount_text_does_not_blur_on_first_visible_composition`; hide-one-frame/reveal-scale-0.
- `locked_state_hides_open_sheets_dialogs_and_menus`; `rotation_does_not_relock_with_biometric_enabled`.
- `privacy_mode_masks_chart_bar_heatmap_and_sankey_geometry`.
- `onboarding_applies_status_bar_and_ime_insets`; live-region/focus validation tests.
- `form_sheets_block_dismiss_while_saving_and_hide_before_clear` (Account/Bill/Budget/Category/Tag/Add); dirty-discard across swipe/scrim/back; baseline survives rotation; `skipPartiallyExpanded`.
- `widget_saved_confirmation_waits_for_explicit_action_and_is_live_announced`.
- `calendar_day_cells_are_at_least_48dp_at_320_and_360dp`; selected-day retained cue; Today semantics.
- `icon_and_color_pickers_have_48dp_targets_and_radio_selected_semantics`; tag text scales at 200%.
- `money_fit_at_200_percent_with_long_inr_and_tabular_fixture`; Flow 200% switches to full-label state; no mid-word wrap on Home range/Onboarding.
- `every_money_screen_exposes_real_values_privacy_variant_and_200_percent_preview`; screenshot matrix for light/dark/privacy/empty/200%.
- Dock/ripple/tap-action/haptics/reduced-motion tests extended from Phase 14; real transitions at duration scale 0/0.5.
- Device-only: TalkBack reading order/headings; predictive back + rotation + lock overlay with dialogs; IME/insets in landscape; tablet/foldable resize; cold start theme; widget/launcher/notification surfaces.

---

## 11. One-sentence direction

**“A carefully typeset personal ledger, finished to the last pixel.”**
Keep the warmth, forest cover, emerald discipline, IBM Plex and calm copy. Remove the remaining demo seams by enforcing one type/money system, one icon/selection grammar, deliberate composition, precise state choreography, truthful privacy/lock behavior, and rendered verification — not by adding more decoration.
