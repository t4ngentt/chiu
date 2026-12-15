# Chiu — Design, UX, and Motion Recommendations

Snapshot: **2026-12-14**, after shipping 1.0.2. No application code was changed for this review.
This is the working backlog for the next design/UX pass.

Evidence set: 26 rendered Compose previews generated from the current source and copied to
[`docs/design-review-2026-12-14/previews/`](design-review-2026-12-14/previews/). The path
prefix `$UI` below means
`docs/design-review-2026-12-14/previews/com/chiu/finance/ui/`.

Method: four independent specialist reviews — visual identity / anti-generic audit,
interaction & motion audit, UX/IA & product personality audit, and external reference
research — each reviewing the rendered screens plus the relevant source and design docs
([`DESIGN_AGENT_BRIEF.md`](DESIGN_AGENT_BRIEF.md), [`DESIGN.md`](DESIGN.md),
[`DESIGN_RESEARCH.md`](DESIGN_RESEARCH.md), [`UI_AUDIT.md`](UI_AUDIT.md),
[`DESIGN_REVIEW_1.0.2.md`](DESIGN_REVIEW_1.0.2.md)).

**Integrated 2026-12-15:** all recommendations are now scheduled as **Phases 12–16** in
[`docs/Chiu.md`](Chiu.md), with checkbox deliverables, tests-first lists, and exit criteria:

| Phase | Focus | Source mapping |
|---|---|---|
| 12 — Truth, hierarchy & trust | Home answer-first, Budgets honesty/double-count, Flow Sankey rebuild, dark hero, undo/mark-paid/save-dismiss/lock-state bugs, error/progress/privacy correctness, widget account/undo | §4 P0, §5 V-H1–V-H3, §6 U-H1–U-H8/M-M6–M-M8, §7 M-H3–M-H6 |
| 13 — Statement surface & identity | Two-tier surfaces, remove repeated dash, dock accent/Plan rename/fit, money hierarchy/type ramp/colour discipline, onboarding brand/selection/CTA/fields, calendar heatmap, row polish, 200% fixes | §4 P1, §5 V-H4/V-M1–V-M7/V-L1–V-L4, §6 U-M1–U-M4/U-M12/U-M13/U-L1–U-L5 |
| 14 — Motion, navigation & state resilience | Motion tokens, Nav3/predictive-back specs, system back, sheet continuity, transition guard, focus/IME, saveable filters/forms/ViewModels, snackbar/dock insets, dock indicator/semantics, reduced motion | §4 P2, §7 M-H1/M-H2/M-M1–M-M5/M-M9–M-M11/M-L1–M-L6 |
| 15 — Language, journeys & depth | Vocabulary/copy, Transactions context/chrome/transfers/bulk undo, add-sheet ordering/defaults, Bills/Calendar/Settings/Net Worth journeys, local-only contract, depth candidates/guardrails | §6 U-H5–U-H7/U-M5–U-M12/U-L3–U-L6, §8 five decisions, §9 decisions |
| 16 — Design QA, screenshots & release | Preview truth/matrix, Roborazzi goldens, accessibility/contrast/grayscale/5-second checks, test audit, full suite/lint, release docs/smoke | §4 P1 preview, §5 V-L3, §7 M-L7, §10–§11 |

---

## 1. Verdict and design POV

Chiu already has a real identity. The warm-paper / deep-ink palette, one emerald family,
IBM Plex Sans with tabular numerals, category marks, flat ledger rows, and fail-closed
privacy are coherent and do **not** read as a default Material template.

The gaps are execution gaps:

- Home has become an attic of modules; “Where it went” does not appear until roughly
  **1,400dp** down the page.
- Every section is wrapped in the same 20dp card, and every section heading carries the same
  emerald dash. When everything is a card, nothing is a card.
- Flow’s Sankey is visually broken: labels sit on flow bands, collide, and fall below
  contrast requirements.
- Dark-mode Home has an inverted hierarchy: the hero is **1.04:1** against the page while
  secondary cards stand out more.
- Several trust-critical states are wrong: delete/undo can restore the wrong transaction,
  mark-paid writes the wrong date without undo, dismiss-while-saving loses errors, and
  locking resets the navigation shell.
- Onboarding lacks the Chiu mark, uses a generic wallet glyph, mixes three selection
  grammars, and floats CTAs mid-screen.

**Recommended POV: “A statement, not a dashboard.”**

Chiu should feel like a beautifully typeset personal account statement from a calm,
local-first clerk. One answer dominates the first viewport; the data is loud; chrome
disappears; interaction is quiet and predictable. Personality comes from precision,
rhythm, and plain Indian-finance language — not mascots, jokes, gradients, or decoration.

**Next move:** a single “first-viewport statement pass” on Home, Budgets, Flow, Calendar,
and Welcome, plus the trust/state fixes below. No new colours, fonts, or component rewrite.

---

## 2. What is working and must be protected

1. **Quiet Ledger palette and typography.** Warm paper `#F6F3EC`, white object cards,
   forest `#103B32`, emerald `#0F6B57`, sage washes; dark ink `#0E1116` with mint
   `#5FD3BC`; IBM Plex Sans with tabular numerals. No gradients, glass, emoji, or novelty
   decoration (`ui/theme/Color.kt`, `ui/theme/Type.kt`).
2. **The light forest Home hero.** Strongest branded moment in the product
   (`$UI/dashboard/DashboardScreenKt/DashboardContentPreview_800f05c6_0.png`).
3. **Classification-left / money-right row anatomy.** Category disc, merchant title, muted
   support line, right-aligned amount, inline tag marks. Privacy masking keeps marks visible
   while masks amounts (`$UI/transactions/TransactionsScreenKt/`).
4. **Rows on paper, not rows in cards.** Transaction rows and the Calendar day sheet are the
   most “ledger” parts of the app; extend this instinct
   (`$UI/calendar/CalendarScreenKt/CalendarDaySheetPreview_f3522472_0.png`).
5. **Redundant budget status.** Colour + explicit “Near limit” / “Over budget” wording, plus
   calm rounded progress bars (`$UI/budgets/BudgetsScreenKt/`).
6. **Settings radio rows.** Title + description rows are scannable and human; reuse this
   selection grammar in onboarding (`$UI/settings/SettingsScreenKt/`).
7. **Onboarding skeleton.** Four skippable steps, progress dots, live theme preview,
   plain trust copy, controls kept on paper below the forest cover.
8. **Interaction foundations.** Dock concept, pill active state, 48dp targets, calendar and
   onboarding directional state changes, sparse `Confirm` haptic on successful persistence,
   global confirmation/undo architecture, fail-closed privacy, single-target widget.
9. **India-specific mechanics.** Lakh/crore grouping with live preview, UPI-vs-spend
   distinction, credit-card cycles, EMI reservation, SIPs/rent as bills, reconcile.

---

## 3. Guardrails: avoid generic AI-finance-app patterns

1. **No AI as destination, mascot, or personality.** No “Ask Chiu” tab, orb, assistant
   parked by the dock, or personality selector. If assistive intelligence ever appears, make
   it an inline verb on a task (“suggest category”, “find duplicates”, “explain this
   change”) with an inspectable reason.
2. **No unsourced verdicts.** No financial-health score, money mood, streak, or coaching
   card. If showing a change, name the baseline and make the underlying rows tappable.
3. **No autopilot ledger writes.** Suggestions are staged proposals with source (rule,
   import row, SMS text), visible diff, explicit confirmation, and one-step undo. Nothing
   leaves the device by default.
4. **No aggressive notification or engagement patterns.** No fake urgency, no shame copy,
   no confetti for spending, no streaks, no recommendation pings via Live Updates.
5. **No template chrome.** Avoid equal-weight icon-tile grids, Material default icons on
   brand moments, card-for-every-section layouts, repeated accent dashes, nested cards,
   gradients/glass, and every-radius-the-same.
6. **No bank-circular jargon as primary copy.** “P2P transfer”, “Net cash flow”,
   “Classification”, “Committed”, “Reconcile”, and “series” belong in exports/help if
   anywhere — not in the main UI.
7. **No silent one-tap ledger writes.** Mark-paid, widget save, bulk categorize, and delete
   need visible confirmation and an undo path.
8. **No guilt before opt-in.** Never show a red negative safe-to-spend before a plan/cap
   exists.

---

## 4. Prioritized overview

### P0 — Trust, answer-first hierarchy, and broken surfaces

| Area | Finding | Smallest intentional change |
|---|---|---|
| Home hierarchy | “Where it went” starts ~1,400dp down; hero is net cash flow, not the screen’s question | Make **Spent this period** the hero with delta/sparkline; move Where it went directly under it; demote net cash flow detail to Flow |
| Home density | 4-tile quick-action grid + Net worth + Upcoming + Bills + Accounts before insights | Collapse quick actions to a slim inline row; hide Net worth until liability/multiple accounts; merge Upcoming + Bills into one **Coming up** section |
| Budgets honesty | New users see red negative safe-to-spend before setting a cap; committed + bills can double-count; upcoming bills subtracted invisibly | Add cap-unset setup state; show reconcilable breakdown including bills or auto-compute; stop asking for bills twice |
| Budgets duplication | Budget alerts card and separate Monthly plan card repeat values and both offer Edit plan | Remove alerts card + separate plan card; status on category rows; one aligned Edit plan |
| Flow Sankey | Labels overlap bands/each other; contrast 3.2–3.8:1; index colours repeat blues; data table always open | Label gutters, full-height label spacing, on-surface ink, stable colours, Other bucket, disclosure table, period + privacy controls, 200% preview |
| Dark-mode hero | Hero is 1.04:1 against page/cards in dark; secondary cards look primary | Use `ForestDark #102A24` or a distinct elevated hero surface; dark mode must pass squint test |
| Delete/Undo | Deleting A then B can make A’s Undo restore B; failed undo silently discarded | Pass specific deleted transaction through snackbar; suspend undo before clearing; surface failure |
| Mark bill paid | Writes transaction dated today instead of occurrence due date; silent failure; duplicate controls; no undo | Due date; one action; visible failure; snackbar Undo; allow un-pay |
| Save + dismiss | Swiping/backing add sheet during save hides error; widget can hide sheet while blocking dismissal | Block dismissal while saving; keep form/error visible until save resolves |
| Lock state | Locking removes `MainNavigation`; unlock always lands on Home and drops stack, filters, open context | Preserve shell state behind lock or document reset policy; never re-trigger keyboard focus after unlock |
| Error states | Every screen says “Could not load accounts” with no retry; Budgets empty state uses Dashboard copy | Shared `ChiuErrorState` with Retry; correct screen-specific empty state + action |
| Widget quick-add | Only haptic before closing; no visible confirm/undo; cold-start account race; zero-account dead end; theme flash | Defer open until accounts load; show no-account state; brief “Saved · Undo” state; read theme before showing sheet |
| Onboarding brand | Welcome uses generic wallet glyph; no Chiu mark/wordmark | Sparrow-C mark + “Chiu” on Welcome and Lock |
| Privacy | Hide animates blur 180ms (partial legibility); eye missing on Budgets, Calendar, Flow, Ledger | Snap hide in one frame; add privacy eye to every money screen |
| 200% text | Preview truncates “Cust…”, “HDFC …”; dock hides active label | Two-line names, shorter/wrapping range labels, non-colour active indicator/label |
| Preview truth | Standard previews inherit privacy blur; currency preview smudge; missing 200%/dark variants | Explicit real values in standard previews; dedicated privacy variants; add missing matrix cases |

### P1 — Statement surface pass / identity polish

- Two-tier surfaces: cards only for objects/charts/hero; paper + whitespace + hairlines for
  secondary sections and settings groups.
- Remove repeated 16×2dp emerald dash from every section heading.
- One dock accent: FAB owns filled accent; active pill quieter tonal; replace `DonutLarge`;
  match icon optical weights.
- Money hierarchy: amounts SemiBold tabular (or one step larger) outrank merchant/category
  titles; apply across rows, day sheet, accounts, budgets.
- Welcome/brand, onboarding selection grammar, bottom-anchored CTA, one Skip; inline card/loan
  fields.
- Calendar heatmap contrast/legend/event dot; add “Tap a day to see its entries.”
- Row cleanups: duplicate category line, account edit pencil, ledger precision/running
  balance.
- Dock: 360dp fit for Transactions/Calendar labels, single moving active indicator, selected
  tab semantics; active tab clickable (scroll-to-top/today).
- Fix `bodySmall` 13sp used for multi-line explanatory copy; respect 14sp body floor.
- Preview matrix: real values default, dedicated privacy renders, 200% for Onboarding,
  Settings, Budgets, Flow, Calendar; dark for onboarding steps 2–4 and Accounts.

### P2 — UX clarity, motion system, depth

- Vocabulary pass (P2P → UPI phrase, reconcile → match balance, series → bill, etc.).
- Transactions chrome reduction; filtered context header; selected row wash + semantics;
  scroll-to-top on criteria change; transfer row treatment.
- Add sheet ordering/defaults/focus; category placement; P2P out of default path.
- Rename Budgets tab to **Plan**; keep four tabs.
- Bills presets, sticky Save + IME, day/month pickers.
- Calendar “Add expense on {date}”, future bill markers.
- Settings organisation: Manage group, preview under grouping, collapsible lock-after.
- Flow aggregate/Other, tappable data table, period selector, privacy eye.
- Motion token system + explicit Nav3 transition specs + system back + lock retention + sheet
  continuity + reduced motion; haptics unchanged (Confirm on persistence only).
- Remaining depth ideas: “Needs review” queue for uncategorized/duplicates/pending entries,
  UPI receipt metadata (VPA/UTR/status) without claiming PSP status, saved scopes like
  “Track from”, interactive Flow/Net Worth rows.

---

## 5. Visual identity & aesthetics — detailed findings

Evidence basis: full-screen previews at 411dp wide (some 900–1700dp tall); 200% renders at
360dp. File references relative to `app/src/main/kotlin/com/chiu/finance/`.

### High

#### V-H1. Home buries its answer
- **Evidence:** `$UI/dashboard/DashboardScreenKt/DashboardContentPreview_800f05c6_0.png`
  (411×1700dp). First 900dp: header, month/range, forest cash-flow hero, Spent/In/Out/P2P,
  four quick actions, Net worth card, top of Upcoming. Accounts follow. **Where it went**
  starts around **1401dp**; Upcoming starts around 800dp
  (`ui/dashboard/DashboardScreen.kt:337-449`).
- **Why:** Brief says Home answers “where did it go?”; the 5-second test fails; two
  hero-weight cards (Net cash flow + Net worth) compete.
- **Fix:** Make Spent this period the hero (with delta/sparkline); move **Where it went**
  directly after it/quick actions; then Net worth/Coming up/Accounts. Keep the forest hero.
  Do not add another summary card.

#### V-H2. Flow Sankey is visually broken
- **Evidence:** `$UI/flow/FlowScreenKt/FlowContentPreview_7c0f57d6_0.png` and dark:
  - “Salary” and “Rent” drawn on top of the top flow band; right labels sit inside bands.
  - “Shopping” and “Saved” collide; amounts touch.
  - Vertical rule advances labels by one line (`labelTextSize + 4dp`) while each node draws
    two lines (`ui/flow/FlowScreen.kt:317-337`).
  - Muted `₹••••` captions on coloured 32%-alpha bands are **3.60–3.83:1 light** and
    **3.21–3.76:1 dark** at 12sp — below 4.5:1 (`FlowScreen.kt:281,328-337`).
  - Colours assigned by list index (`FlowScreen.kt:254`): Rent `#0072B2` and Saved `#2E7FA3`
    are both blue in light; `#56B4E9` / `#8CD3F0` in dark; bands go muddy olive/slate in
    dark while nodes stay vivid.
  - Fixed 340dp canvas with manual label positions (`FlowScreen.kt:164,220-339`), no 200%
    preview.
- **Fix:** Reserve label gutters outside bands, space labels by full height, use
  `onSurface` ink for text over bands, stable colours per category (never rank-indexed),
  aggregate beyond 5–6 into Other, data table one disclosure away, add 200% preview.

#### V-H3. Dark-mode hero disappears
- **Evidence:** `$UI/dashboard/DashboardScreenKt/DashboardContentPreview_Dark_002a125d_0.png`.
  Hero `heroSurface = #12161B` (`ui/theme/Theme.kt:165`) vs page `#0E1116` and card
  `#161A21` (`ui/theme/Color.kt:25-26`): hero vs background **1.04:1**, hero vs card
  **1.04:1**. Hero reads as a hole; lighter Net worth card looks primary.
- **Fix:** Use distinct hero surface such as `ForestDark #102A24` already defined at
  `Color.kt:35` or another elevated dark surface. Do not lighten regular cards above hero.

#### V-H4. First-run onboarding has no Chiu brand
- **Evidence:** `$UI/onboarding/OnboardingScreenKt/OnboardingWelcomePreview_7c0f57d6_0.png`
  and dark: generic wallet glyph (`ui/onboarding/OnboardingScreen.kt:256-267`), “Your money,
  in focus.”, no “Chiu” wordmark or sparrow-C. Brand mark exists at
  `app/src/main/res/drawable-nodpi/ic_launcher_foreground.png` and is specified in
  `docs/DESIGN.md:73-79`.
- **Fix:** Replace wallet glyph on Welcome cover with sparrow-C + compact “Chiu” wordmark.
  Keep forest cover, type, controls-on-paper structure. Optionally use mark in Accounts
  empty state too.

### Medium

#### V-M1. Budgets repeats numbers and hides part of arithmetic
- **Evidence:** `$UI/budgets/BudgetsScreenKt/BudgetsContentPreview_2cbfac9a_0.png` (+dark):
  Safe-to-spend card shows spent/cap, committed, loan EMIs, long hint, Edit plan. Budget
  alerts card repeats Food/Rent status; category rows repeat same; Monthly plan card repeats
  cap/committed/EMIs with second Edit plan (`ui/budgets/BudgetsScreen.kt:311-400,453-503`).
  Safe-to-spend subtracts upcoming bills (`domain/budget/BudgetCalculator.kt:94-96`) but no
  visible line accounts for them. Edit plan indented ~12dp vs card content edge
  (`BudgetsScreen.kt:368` vs `332-366`). Hint “Loan EMIs are reserved separately. Do not
  include them in Committed.” reads like developer copy (`res/values/strings.xml:93`).
- **Fix:** One plan card with complete breakdown (Spent + Committed + EMIs + Upcoming bills
  → Safe to spend). Remove alert card + separate plan card; show status inline on category
  rows. One Edit plan aligned to content edge. Rewrite hint in user terms.

#### V-M2. Every section is a 20dp card; every heading gets an emerald dash
- **Evidence:** Settings shows four stacked white cards in first viewport; Budgets six;
  Home many. All `shapes.medium` 20dp (`ui/theme/Theme.kt:139-145`). `SectionHeading`
  puts 16×2dp emerald dash above title (`ui/components/SectionHeading.kt:15-26`) on
  Dashboard, Budgets, Settings.
- **Why:** Surface hierarchy collapses; layout reads as configured Material template; dash
  is decorative chrome; brief bans card-for-every-section.
- **Fix:** Two-tier surfaces: cards for real objects/charts/hero only; Settings groups and
  secondary sections on paper with whitespace + hairline. Use emerald rule only where it
  marks real ledger boundary (one per screen max) or remove. Protect non-card transaction
  list and day sheet.

#### V-M3. Dock has two primary accents and ambiguous Budgets icon
- **Evidence:** All `$UI/navigation/FloatingDockKt/` renders. Active pill filled
  forest/emerald; FAB filled emerald/mint; in dark both are `#5FD3BC`
  (`ui/navigation/FloatingDock.kt:81,136-141`; `ui/theme/Theme.kt:174`). Both 48dp
  circles compete. Mixed icon weights: filled Home, outline-ish receipt, segmented
  `DonutLarge` (reads as loading spinner), top-filled calendar (`ui/icons/ChiuIcons.kt:114-122`).
- **Fix:** FAB only filled accent; active destination quieter tonal pill (sage/emerald
  container light; dark container + mint icon dark). Replace `DonutLarge` with
  unmistakable budget/plan glyph; match optical weights.

#### V-M4. 200% font truncates labels and removes active dock name
- **Evidence:** `$UI/dashboard/DashboardScreenKt/DashboardContentPreview_200% font_44daa0f2_0.png`
  shows “Cust…” and “HDFC …”; code forces single-line ellipsis
  (`ui/dashboard/DashboardScreen.kt:760-771,832-836`). Dock preview
  `$UI/navigation/FloatingDockKt/FloatingDockPreview_200% font_23a84913_0.png` drops active
  “Home” label at font scale ≥1.5 (`FloatingDock.kt:60,99-117`); active/inactive become
  same-size circles distinguished mainly by fill.
- **Fix:** Allow account names two lines and move amount below; shorter/wrapping range
  control; keep active label visible at large text or add persistent non-colour indicator.
  Keep successful 2×2 quick-action reflow.

#### V-M5. Onboarding selections look like input fields; two selection languages; CTAs float
- **Evidence:** `$UI/onboarding/OnboardingScreenKt/` Currency/Account/Ready/Welcome.
  Currency/account options are large tinted/bordered cards with no radio/check; selected INR
  reads as filled text field. Grouping chips leave Western alone; account chips leave Loan
  alone. Welcome theme chips use tint-only state (`OnboardingScreen.kt:281-333,351-419,449-456`)
  while Settings uses radio dots (`SettingsScreen.kt:642-668`) and Home segmented control
  shows check (`DashboardScreen.kt:752-775`). Primary buttons end at 511dp (Welcome),
  610dp (Currency), 507dp (Account), 536dp (Ready) on 900dp screen — 32–44% blank below.
- **Fix:** One selection pattern across Welcome/Currency/Account — compact title + description
  rows or cards with visible radio/check. Keep CTA anchored near bottom safe area with
  content scrolling above. Avoid lone-chip wraps; stack grouping rows or use segmented
  control.

#### V-M6. Calendar heatmap levels indistinct, legend invisible, event dot unexplained
- **Evidence:** `$UI/calendar/CalendarScreenKt/CalendarContentPreview_7c0f57d6_0.png` and
  dark. Four opacity steps span only `0.14–0.32` (`ui/calendar/CalendarScreen.kt:609`);
  light fills ~1.25–1.84:1; legend swatches 1.22–1.63:1 light / 1.30–2.08:1 dark. Tiny
  emerald dot under Dec 7 only appears for events with zero spend
  (`CalendarScreen.kt:447-450`), unexplained. No hint day opens sheet. Card ends mid-screen
  leaving blank below.
- **Fix:** Three clearly separated intensity steps (or pair intensity with stronger
  marker); legend swatches with enough contrast/outline; explain or drop event dot; add
  quiet line “Tap a day to see its entries.” Keep day sheet + today ring.

#### V-M7. Amounts tie with merchant/category titles
- **Evidence:** `$UI/transactions/TransactionsScreenKt/TransactionRowPreview_748aa731_0.png`,
  `$UI/calendar/CalendarScreenKt/CalendarDaySheetPreview_f3522472_0.png`,
  `$UI/accounts/AccountsScreenKt/AccountCardPreview_748aa731_0.png`: merchant/account name
  and amount both `titleMedium` (17sp Medium). In Budgets category names `titleMedium` while
  spent `bodyMedium` and limit `bodySmall` (`ui/budgets/BudgetsScreen.kt:415-436`). Code:
  `TransactionsScreen.kt:759-807`, `CalendarScreen.kt:565-591`,
  `AccountsScreen.kt:258-296`.
- **Fix:** One money hierarchy: amounts SemiBold tabular (or one step larger), titles
  Regular/Medium; apply to transaction rows, day sheet, account cards, budget rows; keep
  right alignment.

### Low

- **V-L1. Filled Edit pencil on Account cards** reads like “edit amount” and is strongest
  icon in row; row primary tap goes to ledger with no chevron
  (`AccountsScreen.kt:271-298`). Use muted outlined edit after account name or in overflow;
  add clearer ledger affordance.
- **V-L2. Over-budget bars clamp silently at 100%** (`BudgetsScreen.kt:295-308`; 130%
  overage looks identical to 100%). Show overage beyond track or state “133% of budget.”
- **V-L3. Preview evidence gap:** `LocalPrivacy` defaults hidden, so most standard previews
  blur values; onboarding Currency “Preview” is a smudge. Fresh-install default is privacy
  off (`DataStorePreferencesRepository.kt:147`, `MainActivity.kt:117,146-147`). Standard
  previews should show real values; add dedicated privacy variants. Missing matrix: 200% for
  Onboarding, Settings, Budgets, Flow, Calendar; dark for onboarding steps 2–4 and Accounts.
- **V-L4. Small copy/type/icon drift:** fixed “A clear view of this month.” subtitle on
  Year/Custom (`DashboardScreen.kt:274`, `strings.xml:325`); `bodySmall` 13sp used for
  multi-line paragraphs below 14sp body floor (`Type.kt:50`); `travel` tag icon maps to
  `Luggage` and reads like trash can at 18dp (`ChiuIcons.kt:93`).

---

## 6. UX, IA, and product personality — detailed findings

### Product personality statement

**Chiu is a private, quiet ledger for one person's Indian money.** Warm paper and deep
forest green, IBM Plex tabular rupees, a floating dock, charts next to exact numbers, and no
account, cloud, or telemetry. It takes Indian money seriously rather than cosplaying a
Western budgeting app: lakh/crore grouping, “money sent to a person isn't spending”,
credit-card statement/due/minimum-due, EMI reserved before safe-to-spend, SIPs/rent as
bills, reconcile to bank balance. Tone: calm, non-judgmental (“What you own minus what you
owe”, “No spending yet”).

Where it slips into generic finance product: Home stacks every module; 4-up sage-circle
icon tiles look like any template; Lock/onboarding use Material/wallet icons instead of
sparrow-C; copy uses back-office jargon (“Net cash flow”, “P2P transfer”, “Classification”,
“Committed”, “Reconcile”, “series”).

### Current IA / shell

- Launch → fail-closed preferences wait → **Lock** (auto biometric) → **Onboarding**
  (Welcome+Appearance → Currency+Grouping → Account → Ready+biometrics) → **Main**.
- **Dock (4 tabs + `+`):** Home, Transactions, Budgets, Calendar. Dock disappears on pushed
  routes.
- **Pushed routes:** Accounts → Ledger; Settings → Categories/Tags/Bills; Flow, Net Worth,
  Bills from Home. Add transaction is one overlay sheet above navigation
  (`Navigation.kt:74-277`).
- **Widget:** quick-add-only Activity with no navigation; finishes on save
  (`MainActivity.kt:163-175`, `AddTransactionHost.kt:30-34`).

Dock screens, top to bottom:

| Screen | Order |
|---|---|
| Home (`DashboardScreen.kt:258-514`) | Header + eye/gear → month pill + prev/next + Month/Year/Custom → currency chips → Net cash flow hero + sparkline → Spent delta → In/Out/P2P excluded → 4 quick actions → Net worth → Upcoming → Bills → Accounts → Where it went → Spending trend → Top merchants → View flow |
| Transactions (`TransactionsScreen.kt:150-443`) | Top bar + eye → search + Filters + Select → All/Expense/Income → Clear N filters → Spent this month → permanent tag chips → selection bar → day-grouped rows (transfer rows inert). Filters: account/category/tag/date/min/max; bulk categorize |
| Budgets (`BudgetsScreen.kt:153-292`) | Month picker + currency chips → Safe to spend + Edit plan → Budget alerts → Category budgets + Set budget → Monthly plan + Edit plan → Savings goals + Add goal |
| Calendar (`CalendarScreen.kt:159-226`) | Month picker → Spent in month + Less/More legend → heat grid → day bottom sheet (date, spent, net, rows; tap edits; no add action) |

Pushed: Accounts (back, eye, transactions, overflow, FAB, cards→Ledger, pencil→edit;
type-specific credit card/loan fields), Bills (grouped overdue/due soon/later/paid/paused;
mark paid, skip, snooze 3 days, edit/pause/delete), Settings (Appearance, Widget, currency,
grouping, Categories, Tags, Bills, orphaned grouping preview, Security 5 toggles + 5 lock
radios, Reminders, Data crash log/export/delete all), Flow (in/out summary, Sankey, table),
Net Worth (summary, 12-month trend, non-interactive account breakdown).

### High

#### U-H1. Home leads with the wrong number and buries its answer
See V-H1. “In / Out / P2P excluded” (`DashboardScreen.kt:932-956`) is a spreadsheet row,
not an answer. Subtitle “A clear view of this month.” (`DashboardScreen.kt:273-277`,
`strings.xml:325`) is false on Year/Custom/other months. Smallest change: hero **Spent ·
Dec 2026** with delta + sparkline; In/Out context line; Where it went directly under it;
net cash flow detail lives in Flow. Drop or period-adjust subtitle.

#### U-H2. Budgets first-run is a red negative “Safe to spend” and arithmetic hides deduction
`OverallBudgetCard` always renders (`BudgetsScreen.kt:216-218`). With `cap = 0`,
`safeToSpend = 0 − spending − committed − dues − bills` (`BudgetCalculator.kt:73-76,94-96`),
so one logged expense shows “Safe to spend −₹250” in `displaySmall` red
(`BudgetsScreen.kt:321-326`) before any budget exists. Card lists Spent, Committed, Loan EMIs
(`331-367`) but omits upcoming bills also subtracted (`BudgetsViewModel.kt:134-157`).

Smallest change: when `capMinorUnits == 0`, show “Set a monthly cap to see what's safe to
spend” + Edit plan. When set, add “Bills this month” line and reconcilable breakdown (cap −
spent − bills − EMIs − committed).

#### U-H3. Manual “Committed” and recurring bills double-count in safe-to-spend
`BudgetCalculator.kt:94-96` subtracts both `plan.committedRecurringMinorUnits` and
`upcomingBillsMinorUnits`. Home says “Add rent, subscriptions, or SIPs to see them here and
in safe-to-spend” (`strings.xml:340`) and plan form asks for “Bills you already know are
coming this month…” (`strings.xml:433`). Following both prompts subtracts rent twice
silently. Only loan EMIs get “do not include” warning, and only when loans have dues
(`strings.xml:93`).

Smallest change: when active recurring bills exist for the month, stop asking for them
again — auto-compute Committed from bills and keep manual field only for “other
commitments”, or show both components explicitly (“Manual ₹12,000 + Bills ₹8,500”).

#### U-H4. Recurring bill editor is not keyboard-safe; most planning sheets bury Save
`AddTransactionSheet` has `imePadding` + sticky footer (`AddTransactionSheet.kt:159,401-428`).
`BillEditorSheet` has `verticalScroll` with no `imePadding` and Save at end of ~12-field
scroll (`BillsScreen.kt:539-546,700-713`). Budget/Plan/Goal/Contribution forms also Save at
bottom (`BudgetsScreen.kt:579-597,631-645,673-679,717-723,788-794`). Account form has
`imePadding` but no sticky footer (`AccountsScreen.kt:355-363`).

Smallest change: apply AddTransactionSheet sticky footer + `imePadding` to BillEditorSheet
first, then budget/goal/account forms.

#### U-H5. Transactions stacks five chrome layers; drill-down context invisible; summary contradicts filter
Above list: search/filter/select row (`TransactionsScreen.kt:170-221`, placeholder truncates),
All/Expense/Income (`223-234`), “Clear N filters” naming no criteria (`236-255`), “Spent this
month” (`257-276`), permanent tag-chip row duplicating Tag dropdown inside Filters
(`278-301`, `488-494`). Home category bars open Transactions with categoryId + date range
(`Navigation.kt:143-154`), but screen shows only “Clear 1 filter” and an **unfiltered
current-month** spending total (`TransactionsViewModel.kt:76-89`), so Nov Food drill-down
shows current-month spend above Nov-only list.

Smallest change: with filters active, replace spending row with context header from filtered
rows: “Food · Nov 2026 · ₹X across N transactions · Clear”. Remove permanent tag-chip row.
Shorten search placeholder to “Search transactions”. Keep Select visible (single-pointer
path) but avoid consuming search width (toolbar/overflow or icon-only with label; note the
1.0.2 fix deliberately made Select visible for accessibility).

#### U-H6. “Mark paid” is an irreversible one-tap ledger write with silent failure, wrong date, duplicate controls
Row `TextButton` (`BillsScreen.kt:413-416`) and overflow (`425-430`). `BillsViewModel.markPaid`
(`219-240`) immediately creates transaction dated **today** (not occurrence due date, so
overdue bill lands wrong day/month), swallows failures (`236-238`), no snackbar/undo; global
undo only wired to `AddTransactionViewModel` (`Navigation.kt:88-101`). Paid occurrences
cannot be un-paid.

Smallest change: one primary action; transaction date = occurrence due date; surface
failure; success snackbar **Undo** that deletes created transaction and reopens occurrence;
also allow “Undo paid” from Paid row.

#### U-H7. Onboarding hides credit-card/loan setup and has two different “Skip”s
AccountStep (`OnboardingScreen.kt:423-488`) asks only name/type/opening balance even for
Credit card or Loan; skips cycle/due/minimum due and EMI/tenure fields from
`AccountFormSheet` (`AccountsScreen.kt:412-468+`). User adding HDFC card gets no Home
Upcoming due card, minimum due, or EMI reserve. Top-right **Skip** (`OnboardingScreen.kt:161-165`)
calls `complete()` and exits (`OnboardingViewModel.kt:165`) while **Skip for now**
(`484-486`) advances to Ready/biometrics (`163`).

Smallest change: reveal type-specific fields inline when Credit card/Loan chosen; one skip
semantics per step (hide top-right Skip on Account or make both advance and Ready is only
exit).

#### U-H8. Every error state is wrong noun + dead end; Budgets empty uses another screen's copy
All failures render `error_load_failed` = “Could not load accounts” (`strings.xml:112`) with
no Retry: `BudgetsScreen.kt:122-125`, `CalendarScreen.kt:133-136`, `BillsScreen.kt:122-125`,
`SettingsScreen.kt:139-142`, `NetWorthScreen.kt:79-82`, `TransactionsScreen.kt:372-375`,
`AccountsScreen.kt:214-223`, `CategoryScreen.kt:125`, `TagScreen.kt:90`;
`FlowScreen.kt:101-104` collapses Error into “No flow to show for this period”.
`BudgetsUiState.Empty` renders `dashboard_empty_body` (“Add an account, then log a
transaction…”) with no action (`BudgetsScreen.kt:114-121`).

Smallest change: shared `ChiuErrorState` (“Couldn't load this right now” + Retry) and proper
Budgets empty state (“No accounts yet” + Add account).

### Medium

#### U-M1. Budgets repeats itself three ways and speaks in spec voice
`AlertsCard` (“Food · 86% · Near limit”; “Rent · 100% · Over budget”, `BudgetsScreen.kt:374-400`)
duplicates status in rows immediately below (`402-451`). `OverallBudgetCard` (`312-371`) and
`MonthlyPlanCard` (`454-503`) both list cap/committed/loan EMIs and both have Edit plan. Loan
hint (`strings.xml:93`) is data-entry instructions.

Smallest change: delete AlertsCard (keep one-line summary only if needed), fold
MonthlyPlanCard into one Edit-plan row, replace hint with “EMIs are already set aside.”

#### U-M2. “Budgets” tab is really Plan
Holds safe-to-spend, category budgets, monthly plan, savings goals
(`BudgetsScreen.kt:258-290`); screen already says “Monthly plan” / “Edit plan”. Goals are
not budgets and sit at bottom of misnamed tab.

Smallest change: rename dock label to **Plan** (no screen rework). Keep goals there and
eventually absorb Bills into same “what's committed” story.

#### U-M3. Settings opens with least-used control; missing Manage heading; orphaned preview
Order: Appearance → Widget → Currency → Number grouping → Categories → Tags → Bills →
**Preview card** → Security → Reminders → Data (`SettingsScreen.kt:285-587`). Preview
(`398-417`) belongs to Number grouping (`348-372`) but sits after three unrelated cards.
Lock-after radios (`468-491`) always expanded even with biometric lock off, making Security
~10 rows.

Smallest change: put Categories/Tags/Bills under **Manage** heading at top; move Preview
directly under Number grouping; show Lock-after as one summary row expanding only when
biometric lock is on.

#### U-M4. Privacy eye missing from half the money screens
`PrivacyToggleButton` only on Home, Transactions, Accounts, Settings, Bills, Net Worth;
missing on Budgets and Calendar (two of four dock tabs) and Flow, Ledger, Categories, Tags.
Breaks audited “1 tap to hide/reveal on money screens”.

Smallest change: add eye to Budgets, Calendar, Flow, Ledger top bars or shared Chiu top bar.

#### U-M5. Calendar days have no “add on this day”; calendar ignores bills
Day sheet shows Spent/Net + rows or “No transactions on this day.”
(`CalendarScreen.kt:456-496`); no action, no FAB on screen. Receipt from the 8th requires
close sheet → + → More details → Date → picker. Bills never appear on month grid.

Smallest change: add “Add expense on 8 Dec” button opening add sheet with `date =
selected.date`; draw future bill occurrences as hollow markers and list them under “Due” in
day sheet.

#### U-M6. Widget quick-add closes instantly with no visible confirmation/undo
Only feedback is haptic; `AddTransactionHost` calls `onQuickAddFinished()` on `saved`
(`AddTransactionHost.kt:30-34`); `MainActivity` finishes (`163-175`); snackbar host only
inside `MainNavigation` (`Navigation.kt:270-275`). Mistyped ₹250 → ₹2500 unrecoverable
without opening app.

Smallest change: compact “Saved · Undo” state in sheet ~1s (or keep activity until Undo
dismisses), then finish. Don't rely on haptic alone.

#### U-M7. Transfer rows look tappable but do nothing
`TransactionRow` disables click for transfer legs (`TransactionsScreen.kt:738-744`), same
in `LedgerScreen.kt:246`, `CalendarScreen.kt:544`; `openEdit` silently returns
(`AddTransactionViewModel.kt:114-116`). No edit/delete path for transfer anywhere.

Smallest change: read-only transfer sheet with “Delete transfer” + Undo (both legs
atomically), or at minimum visible non-editable marker/explanation. Visually identical inert
row is worst option.

#### U-M8. Add sheet defaults to wrong account and front-loads jargon
Default `accounts.value.firstOrNull()` (`AddTransactionViewModel.kt:100-112`), not most
recently used — correctness trap for credit card + bank. Every expense opens Type chips →
Classification (“Spending / P2P transfer”) → Account → Category (`AddTransactionSheet.kt:202-241,243-288`);
category sits below least-common choice and jargon; date not visible. Saved chips don't
clear keyboard focus.

Smallest change: default to most recently used account; move Category directly under
Amount/Type; move P2P classification into More details or single human-worded “Paid a
person” toggle next to Account; clear focus when saved chip fills form.

#### U-M9. “P2P” / “net cash flow” / “reconcile” / “series” vocabulary
No “UPI” in product strings, only “P2P transfer” (`strings.xml:314-316`) and “P2P excluded”
(`385`). India mental model is “sent to a person on UPI” vs “paid a merchant”; P2P is
regulator/industry language. Also “Reconcile” (`99-104`), “Net cash flow” (`326`), “series”
(`349-352`), “Committed” (`420`), “Flow” (`411-413`). “Spend”/“UPI” appear on Home only in
negative.

Smallest change: copy pass — “P2P transfer” → “Sent to a person (UPI)”; hint “Money sent to
a person isn't counted as spending”; “Reconcile account” → “Match to bank balance”;
“Edit/Pause series” → “Edit/Pause bill”; “Flow” → “Income → spending”; keep “P2P” only in
exports/help.

#### U-M10. Home's three “what's coming” concepts scattered; Bills vanishes when paid; Net worth duplicates
“Upcoming” card due + loan EMI (`DashboardScreen.kt:356-360`, non-clickable), “Bills”
(`362-400`), Budgets “Committed” are three views of one timeline. When all bills are
paid/skipped/paused, `billRows` empty and `noBills` false (`362-370`), so Bills section
vanishes from Home; only Settings → Bills. Net worth card renders for single savings account
when equal to Accounts section below.

Smallest change: merge dues + bills into date-ordered **Coming up** section that stays
visible whenever bills exist (“All caught up this month” when none open); hide Home Net
worth card until liability or >1 account (still reachable from Accounts).

#### U-M11. Flow Sankey is static picture over fixed 12sp canvas text
`FlowScreen.kt:209-339` draws labels at 12.sp with raw Paint, forces right labels into
running baseline (`316-319`), no interaction, not scalable with font size, no period
controls on screen (`80-93`), no eye toggle.

Smallest change: aggregate beyond 5–6 categories into Other; derive label size from
`LocalDensity.fontScale` with data-table fallback; make data-table rows tappable into
filtered Transactions; add prev/next period to top bar.

#### U-M12. Free-text day/month numbers and duplicate day handling
Statement/day/EMI/bill/year-month fields are raw number inputs validated only at Save
(`AccountsScreen.kt:425-462`, `BillsScreen.kt:619-659`, `BillsViewModel.kt:170-187`). “31”
in February or “13” month discovered after filing whole form; bill editor requires account
and category through long chip walls.

Smallest change: day pickers (1–31, “last day” if supported) and month-name picker; validate
inline.

#### U-M13. 200% font truncates key Home labels
`$UI/dashboard/DashboardScreenKt/DashboardContentPreview_200% font_44daa0f2_0.png` shows
“Cust…” in range segment and “HDFC …” in Upcoming. Quick-action/account large-text branches
exist (`DashboardScreen.kt:592-629,961-1000`) but `PeriodHeader` keeps maxLines=1,
softWrap=false, Ellipsis (`759-771`) and Upcoming row maxLines=1 (`832-837`).

Smallest change: fontScale ≥1.5 short range labels (Month/Year/Custom scrollable/compressed)
and allow Upcoming names two lines as account card does.

### Low

- **U-L1. Icon semantics:** quick actions use `ArrowOutward` (↗) for Add expense and
  `ArrowDownward` (↓) for Add income (`ChiuIcons.kt:114-115`); ↗ reads as open/external.
  Budgets dock icon `DonutLarge` (`121`) reads as loading spinner at 20dp. Use ledger-native
  ± or arrows-to/from-line; wallet/calendar-with-coin for Plan.
- **U-L2. Brand mark absent at trust moments:** Lock uses `Icons.Rounded.Lock`
  (`LockScreen.kt:41-46`), Welcome uses wallet icon (`OnboardingScreen.kt:256-261`). Use
  sparrow-C mark.
- **U-L3. Net Worth leaks enum names + dead end:** `account.type.name.lowercase().replace('_',' ')`
  (`NetWorthScreen.kt:213`) bypasses strings; rows not tappable (`202-226`); trend takeaway
  is definition “What you own minus what you owe.” (`180-193`). Reuse `typeLabel`, open
  Ledger on tap, real takeaway (“Up ₹X since Jan”).
- **U-L4. Category duplicated when no merchant:** title = category and support line =
  “Account · Category” (`TransactionsScreen.kt:727-730,775-783`; same in
  `CalendarScreen.kt:517-539`, `LedgerScreen.kt:226-241`). Omit category from support line
  when title == category name.
- **U-L5. Ledger precision inconsistent:** Ledger always shows paise (`showMinorUnits = true`,
  `LedgerScreen.kt:206`) while Accounts/Home hide them; running balance under amount
  unlabelled (`281-285`). Use shared default and “Bal.” cue or only show balance where it
  aids reconciliation.
- **U-L6. Domain builds English sentences:** `ReportCalculator.kt:233-242` and
  `BudgetCalculator.kt:123-126` return hardcoded English summaries; violates strings
  externalisation and blocks localisation. Dead `budgets_placeholder` remains
  (`strings.xml:415`). Move summary construction to resources/UI.
- **U-L7. Active tab semantics:** active pill is non-clickable Surface, icon
  `contentDescription = null` (`FloatingDock.kt:75-119`), so TalkBack exposes no “selected”
  tab. Add `selected` semantics.

### Journey table

| Journey | Current path | Main friction | Smallest intentional change / missing state |
|---|---|---|---|
| **Unlock** | Auto prompt on Lock; Unlock button with spinner; error line (`LockScreen.kt:25-84`, `MainActivity.kt:176-184`) | Generic lock icon, no Chiu identity | Brand mark + lock copy; otherwise keep 0-tap flow |
| **Widget → expense** | 1 tap + Save; closes to launcher (`MainActivity.kt:163-175`, `AddTransactionHost.kt:30-34`) | First-account default; no visible success; no undo | Recent-account default; brief Saved·Undo; missing failure/success outside haptic |
| **Home/dock → expense** | FAB/tile → sheet: Amount → Type → Classification → Account → Category → More details → sticky Save | Jargon/order; 4 tiles duplicate FAB; no date/account glance | Category above classification; P2P out of default path; recent-account default; slim inline quick actions |
| **Edit/delete** | Tap row → expanded edit sheet → Delete; global undo snackbar (`Navigation.kt:85-101`) | Transfers not editable/deletable; editing from filtered list makes row vanish | Read-only transfer sheet + delete/undo; delete snackbar names filter context |
| **Bulk categorize** | Select icon → checkboxes → Categorize → dialog | No undo, no select-all | “N transactions categorized · Undo” via global snackbar |
| **Set budget** | Budgets → Set budget → category wall → limit → Save | Negative first-run hero; double-count; duplicate cards | Unset-plan state; auto-committed from bills; remove alerts + plan duplication |
| **Add recurring bill** | Home Bills Add → Bills + → 12-field sheet → Save | Long unpadded sheet, free-text days, no presets, no mark-paid safety | Sticky Save + IME; Indian presets; day pickers; visible failure/undo |
| **Calendar day** | Dock → month → day → sheet → row → edit | No add-on-day, no bills, empty day dead end | “Add expense on {date}”; hollow future-bill markers; empty-day action |
| **Mark bill paid** | One tap row/overflow | Silent failure, wrong date, no undo, no un-pay | Due date; snackbar Undo; paid-detail state |
| **Export** | Settings → Data → Export CSV → biometric → picker | Buried under long Settings scroll; state only card title change (`Export saved.`) | Place Data/Export near Security or top shortcut; show “Saved to <file>” |
| **Settings/manage** | Long single scroll | Organizing cards no heading; orphaned preview; lock-after always open | Manage group first; preview under grouping; collapse lock-after |

### Additional missing states

- **Onboarding:** failed account save error exists (`OnboardingScreen.kt:470-476`) but no
  “you can add this later” recovery when skipping currency/account; two skip outcomes; no
  way to re-run number format except Settings.
- **Widget:** no success/undo; failure only inline error.
- **Budgets:** no “plan unset” state; goal target-date-passed exists but no goal empty action
  if cap also unset.
- **Bills:** empty action exists only in one of two empty branches
  (`BillsScreen.kt:126-132` vs `270-280`); mark-paid failure invisible; paid occurrence
  cannot be undone.
- **Calendar:** empty day/month states have no action.
- **Flow/Net Worth/Transactions/Accounts/Category/Tag:** errors have no Retry.
- **Partial/permission states:** notifications-denied and biometric-unavailable dialogs exist
  (`SettingsScreen.kt:242-253,229-240`) — keep as pattern for blocked states.

---

## 7. Motion and interaction — detailed findings

### High

#### M-H1. Nav3 defaults make every screen change a 700ms crossfade; predictive back mismatches pop
`Navigation.kt:113-117` uses `NavDisplay` with no transition specs; `switchTab`
(`Navigation.kt:103-106`) mutates backstack so tab switches use same path. In
`navigation3-ui-android:1.0.1` (cached AAR), `defaultTransitionSpec` and
`defaultPopTransitionSpec` are `fadeIn(tween(700)) togetherWith fadeOut(tween(700))`, while
`defaultPredictivePopTransitionSpec` is spring fade + `scaleOut(0.7)`. Result: every push
(Home→Accounts/Flow/Bills/Settings), pop, and dock tab switch takes 700ms — ~3× Quiet
Ledger ceiling (`docs/DESIGN.md:151,185`) — while dock pill responds in 180ms. On back-gesture
release, scaleOut preview jumps into 700ms fade.

**Fix:** explicit specs. Push: fade + ≤24dp horizontal shift, 220ms enter / 160ms exit. Pop
and predictive-pop settle share same target spec. Dock tabs: 120ms crossfade or instant
swap (pill gives continuity), no directional page slide.

#### M-H2. System back / predictive back breaks Android contract in three places
- **Onboarding:** `OnboardingScreen.kt:144-198` has no BackHandler/navigation-event handler;
  `OnboardingViewModel.back()` exists (`151-161`) wired only to top-bar arrow
  (`OnboardingScreen.kt:152-157`). System back on Currency/Account/Ready finishes
  `MainActivity`; reopening restarts Welcome and loses staged theme/currency/account input.
- **Top-level tabs/drill-downs:** `switchTab` replaces single root entry
  (`Navigation.kt:103-106`), so back on Transactions/Budgets/Calendar — and after Home
  category-bar drill-down → filtered Transactions (`Navigation.kt:143-154`) or Accounts →
  Transactions (`161`) — finishes app instead of returning Home. On single-entry tabs Nav3
  back handler disabled (verified in 1.0.1 bytecode), so Activity `finish()` runs.
- **Manifest opt-in:** `AndroidManifest.xml:6-16` lacks
  `android:enableOnBackInvokedCallback="true"`. Target SDK 36 gets predictive back on
  Android 15+, but Android 13/14 won't show previews.

**Fix:** BackHandler on onboarding steps 2–4; system back from non-Home tab returns Home (or
push drill-downs so they pop Home); add manifest opt-in. Handle predictive back before
committing destructive edits.

#### M-H3. Locking tears down whole main shell; unlocking lands on Home and drops state
`MainActivity.kt:176-221` removes `MainNavigation` from composition when locked.
`rememberNavBackStack(Home)` (`Navigation.kt:74`) and every `rememberSaveable`/scroll state
inside shell are forgotten (removed from composition, not activity-saved). Default
`LockTimeout.IMMEDIATE` (`UserPreferences.kt:26`): leaving Chiu briefly (e.g., copy UPI ref)
and returning locks, prompts biometrics, lands Home even from Settings/Bills/Flow/filtered
Transactions/half-filled add sheet. Add sheet ViewModel form survives, but sheet re-enters
composition and auto-focus `LaunchedEffect` runs (`AddTransactionSheet.kt:143-148`),
popping keyboard after unlock.

**Fix:** preserve nav/local state across lock overlay (hoist backstack + saveable holder
outside `locked` branch while keeping sensitive content out of composition/snapshots) or
explicitly accept reset as security policy and document. Either way, don't re-trigger
keyboard focus when sheet re-enters after unlock.

#### M-H4. Undo can restore wrong transaction; failed undo silently discarded
`Navigation.kt:88-101` collects `lastDeleted` and suspends in `showSnackbar`;
`AddTransactionViewModel.lastDeleted` is conflating `MutableStateFlow`
(`AddTransactionViewModel.kt:94-95`). Delete A then B while A snackbar visible →
`lastDeleted` becomes B; tapping Undo on A calls `undoDelete()` (`282-292`) which reads
`lastDeleted.value` = B and restores B; `clearLastDeleted()` wipes state, so A permanently
lost and B snackbar never appears. Separately `undoDelete()` launches coroutine and returns
immediately; `Navigation.kt:98` calls `clearLastDeleted()`; if restore fails, catch at
`288-290` claims it keeps transaction for retry but already nulled — silent data loss.

**Fix:** pass specific deleted transaction id/object through snackbar/action result to undo
and clear; suspend undo before clearing; surface failure in snackbar.

#### M-H5. Dismissing entry sheet during save hides failures or leaves empty modal
`AddTransactionHost.kt:49-58` gates `onDismiss` on `isSaving` only for widget path; normal
path calls `viewModel.close()` unconditionally. Material3 1.4 `ModalBottomSheet` hides sheet
first then invokes `onDismissRequest` (verified in AAR), so swipe/back while saving closes
normal sheet mid-save. If save fails, `_formState.update { it?.copy(isSaving = false,
error = SaveFailed) }` (`AddTransactionViewModel.kt:350-352`) is no-op on `null`, so error
never shown. Widget path ignores `onDismissRequest` while saving, but sheet has already
animated hidden — invisible dialog window until save completes and activity finishes.

**Fix:** block sheet dismissal while `isSaving` in both paths (or show blocking “Saving…”
state/keep sheet open); never `close()` until save resolves; handle failure by restoring/
composing form or emitting error event if sheet already gone.

#### M-H6. Hiding money animates blur, leaving values partially legible
`AmountText.kt:103-119` uses `animateFloatAsState(tween(180))` for both directions of
`blurRadius`. On hide, amount blurs 0→full over 180ms, digits partially readable; every
`AmountText` on dashboard simultaneously runs `Modifier.blur` each frame — expensive.
Contradicts “privacy masks immediately”.

**Fix:** when hidden flips true, apply target blur in same frame (snap, 0ms). Reveal may be
instant or ≤120ms fade-in. Never animate hide.

### Medium

#### M-M1. Filter sheet not IME-safe; loses draft on rotation
`TransactionsScreen.kt:455-557`: `TransactionFilterSheet` has no `imePadding()`, no sticky
action row; min/max amount fields (`509-528`) open numeric keyboard over Clear/Apply row
(`529-555`). Same missing `imePadding()` in `BillsScreen.kt:539-547`; Accounts/Budgets/
Categories sheets have `imePadding` but Save at end of scrolling content rather than sticky
footer. `draft`, `minInput`, `maxInput` use `remember`, not `rememberSaveable`; rotation
discards selections.

**Fix:** same `imePadding` + sticky footer as AddTransactionSheet; `rememberSaveable` for
draft filters or ViewModel state.

#### M-M2. Sheet exits inconsistent: gesture dismissals slide, programmatic closes pop
`AddTransactionHost.kt:36-78` conditionally composes `AddTransactionSheet` while `form !=
null`; save (`AddTransactionViewModel.kt:348,381`), delete (`275`), close (`133`) set null
immediately, removing `ModalBottomSheet` with no hide animation. Swipe/back/scrim use M3
hide. `CalendarScreen.kt:219-222`: tapping day row sets `selectedDay = null` and opens edit
sheet same frame, swapping two `ModalBottomSheet`s with no transition.

**Fix:** programmatic closes run through `sheetState.hide()` before clearing form state
(closing flag or host-held sheet state); let day sheet hide before opening edit sheet. For
widget path, immediate close after save acceptable but shouldn't jump cut.

#### M-M3. Dock: active label truncates at 360dp; pill exit asymmetric; no selected semantics
`FloatingDock.kt:59-147`:
- At 360dp, outer padding 32dp + inner padding 16dp leaves Row 312dp. Three inactive items
  (3×48) + spacer 4 + FAB 48 + gaps 10 = 206dp, leaving ~106dp for weighted active item;
  active pill needs ~48 icon/padding + 8 gap + ~84 for “Transactions” (14sp medium) ≈ 140dp.
  `labelLarge` has `maxLines = 1, overflow = Ellipsis`, so “Transactions” (and likely
  “Calendar”) ellipsizes at primary 360dp. Only Home-active previews exist. At 1.0–1.49×
  labels still shown and worse.
- Old active item falls into `else` branch (`120-133`) and collapses instantly; only new
  pill expands (`79,99-107`). Outer Surface wraps content center-aligned, so dock width
  jumps as old label disappears/new grows.
- Active branch has no `onClick` and no `Role.Tab` / `selected` semantics (`75-119`); inactive
  branch clickable Surface with content description. TalkBack can't tell selected tab;
  re-tapping active tab does nothing.

**Fix:** verify/measure 360dp previews for each active destination; reduce active padding/
label size or dock outer padding so Transactions/Calendar fit (test 1.3–1.4× too). Animate
one indicator (old pill shrinks while new grows, or single moving pill). Add
`Modifier.semantics { role = Role.Tab; selected = active }`, merge label semantics, make
active tab clickable (scroll-to-top/today).

#### M-M4. Keyboard/focus handling in entry sheet
`AddTransactionSheet.kt`:
- Saved-entry chips (`176-186`) call `onUseSaved` without clearing focus; amount keeps focus
  and keyboard stays after template fills form.
- Date button (`321-327`) and Add-tag chip (`341-345`) open nested dialogs/sheets without
  `LocalFocusManager.clearFocus()`; amount keyboard can remain under date picker/tag sheet.
- Auto-focus uses hardcoded `delay(300)` / `delay(120)` (`143-155`); after rotation or H3
  lock/unlock re-entry effect re-runs and reopens keyboard even if user dismissed it.

**Fix:** clear focus after `onUseSaved` and before opening date/tag pickers; request focus
once per sheet opening (keyed on transactionId/open event + user hasn't dismissed focus
flag), or after sheet settle rather than magic delay.

#### M-M5. Selection feedback thin; list position not reset on criteria change
- `TransactionRow` (`TransactionsScreen.kt:719-755`) gets `selected` but only uses it for
  checkbox; row itself no selected background/semantics. Selected row easy to lose in long
  list.
- `TransactionList` (`671-692`) no hoisted `LazyListState`, never scrolls to top when
  query/type/tag/advanced filters change. Applying filter while scrolled deep leaves viewport
  at old index/clamped bottom of shorter results.
- `combinedClickable(enabled = !isTransfer)` (`739`) makes transfer rows silently inert (no
  checkbox, no edit, no explanation) while looking identical; same in `LedgerScreen.kt:246`
  and `CalendarScreen.kt:544`. Disabled state invisible.
- Bulk categorize (`409-418`, `TransactionsViewModel.kt:203-222`) closes dialog and exits
  selection; on validation/repository failure exception swallowed and selection silently
  remains. No confirmation/undo for bulk mutation.

**Fix:** quiet sage row wash + `selected` semantics; reset list to top on criteria change
(snap or ≤150ms, not long fling); visible disabled treatment for transfer rows or allow
editing; surface bulk-categorize failure and confirm success (“3 transactions
categorized”), ideally with Undo.

#### M-M6. Error, disabled, loading, destructive states under-informative
- Error states bare centered “Couldn't load your data” with no retry/recovery:
  `DashboardScreen.kt:151-154`, `TransactionsScreen.kt:372-375`, `SettingsScreen.kt:139-142`,
  `CalendarScreen.kt:133-136`, `AccountsScreen.kt:215-223`, `BudgetsScreen.kt:118-121`.
  Misses `DESIGN.md:190-191` (“Errors say what happened and how to recover”).
- Settings export (`SettingsScreen.kt:511-554`, `SettingsViewModel.kt:116-131`):
  “Exporting…”/“Export complete”/“Export failed” text-only no spinner/icon/colour; card
  remains clickable (re-triggering sensitive auth + picker before VM guard returns);
  `resetExportState()` never called, so complete/failed sticks forever.
- Delete-all card (`SettingsScreen.kt:555-585`) stays clickable while `Deleting` with no
  progress; tapping reopens dialog whose confirm/dismiss/`onDismissRequest` all disabled
  while `Deleting` (`198-227`) — trapped until deletion finishes.
- Save/primary buttons in `AddTransactionSheet.kt:421-427`, `OnboardingScreen.kt:477-483,
  579-585` and budget/category/account sheets only gray via `enabled = !isSaving`; unlike
  `LockScreen.kt:68-82` no inline spinner/label change. `isCreatingCategory` disables Save
  with no indication on sheet.
- Inline form errors only footer text (`AddTransactionSheet.kt:406-412`,
  `LockScreen.kt:59-67`) without `isError` on field or `liveRegion` semantics, so TalkBack
  doesn't announce and field not flagged.

**Fix:** retry on load errors; Save/Export/Delete inline progress + disabled state; reset
export state after acknowledgment; prevent opening delete dialog while deleting; mark
invalid fields and announce inline errors politely.

#### M-M7. Lock prompt cancellation reported as failure; unlock hard cut
`BiometricGate.kt:50-59` treats every `onAuthenticationError` except NO_BIOMETRICS/
HW_NOT_PRESENT as failure — including `ERROR_USER_CANCELED` and negative-button dismissal —
so cancelling automatic cold-start prompt shows “Could not unlock. Try again.”
(`MainActivity.kt:282-286`, `LockScreen.kt:59-67`). Error text inserted above button (pushes
it down) without live-region semantics. Lock → content instantaneous swap
(`MainActivity.kt:176-221`).

**Fix:** map user cancellation to non-error idle state; keep hard failure for real errors;
mark error text polite live region (or focus it); add short 120–150ms content fade-in after
unlock only (never fade content out when locking).

#### M-M8. Widget quick-add: cold-start account race, no-account dead end, theme flash
`MainActivity.kt:104-107,163-175,225-227`: widget path skips preference wait and posts
`addTransactionViewModel.open()` on first layout. `AddTransactionViewModel.open()`
(`100-112`) snapshots `accounts.value`, whose `stateIn` initial value is empty (`53-56`); if
Room hasn't emitted yet, form opens `accountId = null` and nothing backfills it, so Save
fails “Account required” until user taps account. If zero active accounts (e.g., delete-all
while widget remains), quick-add-only surface has no accounts/navigation and Save can only
error — dead end. `startupTheme` never set in preferences collector (`MainActivity.kt:130-136`),
so widget sheet can render system theme then flip after DataStore emits.

**Fix:** defer `open()` until `accounts.first()` (or backfill default account when accounts
load and none selected); render compact “Add an account in Chiu first” state instead of
save-only form when no accounts; read theme before showing sheet or use stored/system theme
consistently.

#### M-M9. State restoration gaps across rotation and process death
- Rotation drops transient UI: filter sheet + draft (`TransactionsScreen.kt:130-132,
  455-457`), selectionMode/dialogs, calendar day sheet (`CalendarScreen.kt:169`), settings
  dialogs (`SettingsScreen.kt:97-99`), add-sheet date/tag/new-category pickers
  (`AddTransactionSheet.kt:100-102`; `newCategoryName` saveable, `showNewCategory` not — rotation
  closes dialog yet keeps typed text). `CalendarScreen.kt:115` (`entryMonthApplied`) shows
  pattern to follow.
- ViewModels use no `SavedStateHandle`: in-progress entry (`AddTransactionViewModel.kt:91-92`)
  and onboarding step/fields (`OnboardingViewModel.kt:60-62`) lost on process death;
  returning to sheet destination after process restore finds `formState == null` and silently
  discards draft. Search/filter state (`TransactionsViewModel.kt:48-58`) resets too.

**Fix:** make dialog/sheet visibility + filter draft `rememberSaveable` or ViewModel state;
move in-progress transaction and onboarding content into `SavedStateHandle`.

#### M-M10. Snackbar host ignores nav-bar and IME insets
`Navigation.kt:270-275`: `SnackbarHost` sits at `BottomCenter` with only
`padding(bottom = if (dockDestination != null) 96.dp else 16.dp)` — no
`navigationBarsPadding()` or `imePadding()`. On detail screens (`dockDestination == null`:
Settings, Accounts, Ledger, Flow, Bills, Categories, Tags) 16dp bottom offset puts snackbar
under 3-button nav bar or gesture area. Undo snackbar globally relevant when no dock shown.
On rapid saves, `showSnackbar` without `SnackbarDuration.Short`/dismissal can queue stale
confirmations (`Navigation.kt:85-87`).

**Fix:** apply `navigationBarsPadding().imePadding()` and anchor dock offset to dock's
measured height (or shared bottom-inset token); dismiss/replace stale “saved” snackbars.

#### M-M11. Onboarding step content remains interactive during `AnimatedContent`; saving has no feedback
`OnboardingScreen.kt:168-196`: both outgoing/incoming steps composed during 260ms
transition; outgoing CTA calls `viewModel::next`, advancing from current state
(`OnboardingViewModel.kt:139-149`). Fast double tap can advance twice (skipping Currency).
Default `SizeTransform` animates container height between steps while page is
`verticalScroll`; 25%-width slides (~90dp on 360dp) louder than Quiet Ledger. Saving on “Add
account”/“Start tracking” only disables buttons (`OnboardingScreen.kt:477-483,579-585`) no
progress. Top-bar Skip present on Account alongside “Skip for now” (`161-163,484-486`) and
completes onboarding discarding typed account.

**Fix:** guard step actions while transition running (or make CTA target step it belongs to
and disable during transition); use ≤24dp shift + fade; add inline spinner to saving
buttons; clarify/remove dual Skip on Account.

### Low

- **M-L1. Theme flash at cold start/widget path.** `MainActivity.kt:144-150,159-162` uses
  system theme while `preferencesReady == false`; spinner can show dark for Light-preferring
  user then flip. Visible every cold start for cohort.
- **M-L2. Dock disappears on details despite persistent-dock rule.** `Navigation.kt:244-251`
  only renders dock for Home/Transactions/Budgets/Calendar; Accounts, Settings, Flow, Bills,
  Net Worth, Ledger hide it. `DESIGN.md:103` says persistent (“may hide for keyboard, never
  for scroll”). Either keep dock on details or update design doc; snackbar bottom offset
  also jumps 96→16dp with no continuity.
- **M-L3. ThemeCard selected state has no semantics beyond border/background.**
  `OnboardingScreen.kt:299-333`; add `selected` semantics via `selectable`/`Role.RadioButton`
  to match Settings ChoiceRow (`SettingsScreen.kt:641-668`).
- **M-L4. Manifest `windowSoftInputMode` on `<application>` instead of `<activity>`**
  (`AndroidManifest.xml:15`). Effectively inert with edge-to-edge + Compose insets; move/
  remove.
- **M-L5. Chart motion inconsistency.** `CategoryBarRow` animates `tween(200)`
  (`ChartComponents.kt:204-205`) while `BudgetBar` snaps (`BudgetsScreen.kt:295-309`);
  `TrendChart` (`ChartComponents.kt:162-191`) passes no animation spec to Vico, unverified.
  Apply one rule (change-only ≤200ms, snap on first frame, respect scale); verify Vico
  doesn't run its own longer default.
- **M-L6. Calendar cell ripple shape + day-sheet state.** `CalendarScreen.kt:418-425` puts
  clickable on outer square while visible heat cell is inner padded/clipped 12dp rounded box,
  so ripple is square. `selectedDay` (`169`) not saveable so rotation dismisses sheet.
- **M-L7. Test coverage gaps.** `FloatingDockTest.kt` only asserts labels/quick-add, never
  selected semantics or Transactions-active 360dp layout; `OnboardingScreenTest.kt` no
  system-back/step-guard test; `LockScreenTest.kt` no error/cancel/spinner state test; no
  tests for tab back → Home, lock/unlock state retention, dismiss-while-saving,
  overlapping-delete undo, rotation of filter sheet draft, reduced-motion
  (`MotionDurationScale = 0`) snapping, snackbar insets. Add Robolectric/Compose tests and
  previews for dock each destination active (normal + narrow).

### Proposed Quiet Ledger motion token system

Keep semantic and tiny (one `ChiuMotion` object, not per-screen numbers). Directional,
interruptible.

| Token | Duration | Curve / spec | Use |
|---|---|---|---|
| `snap` | 0ms | — | Privacy hide; lock appearance; theme/appearance change; checkbox/radio/switch; error/disabled appearance; selected-row wash if not using `micro` |
| `micro` | 100–120ms | `Enter` (decelerate) | Selected row wash, icon tint swap, dock label crossfade, small validation/indicator changes |
| `inline` | 180ms | `Enter` expand / `Exit` collapse | “More details” expand/collapse, dock pill, auto-added fields, chip-row insertion, amount reveal if kept |
| `screenIn` / `screenOut` | 220ms / 160ms | `Enter` / `Exit` | Push/pop, calendar month, onboarding step, sheet content; translate + fade |
| `tab` | 120ms (or 0ms) | `Enter` | Dock top-level switch; content crossfade only, no slide |
| `max` | ≤240ms | — | Hard ceiling; nothing in product should exceed this |

Easing principles:
- Two curves only:
  - `Enter = CubicBezier(0.16, 1.0, 0.30, 1.0)` — decelerate, settles softly, no overshoot.
  - `Exit = CubicBezier(0.40, 0.0, 1.0, 1.0)` — accelerate, ~0.7–0.75× enter duration.
- No bounce/overshoot. Only spring allowed: critically damped settle for gesture-driven
  surfaces (dock indicator, sheet drag, predictive-back settle), `dampingRatio = 1f`,
  stiffness tuned so settle ≤220ms. Not for data, money, or navigation content.
- Distance tokens, not fractions of screen width: `shift.inline = 8dp`, `shift.screen = 24dp`.
  Replace `width / 4` (onboarding ~90dp) and `width / 6` (calendar ~60dp) with ≤24dp + fade.
- One moving thing per change: animate container height/growth, not each child; never delay
  next action for choreography.
- Predictive back contract: pop settle uses same target spec as predictive preview
  (`screenOut`, 160ms), so release continues from preview progress without curve/duration jump.
- Reduced motion: all motion through Compose animation APIs so system animator scale
  (including “Remove animations” = 0) snaps everything. Never sequence UI state with
  `delay()` (300ms/120ms focus delays must become state/sheet-settle driven so 0-duration
  still works). Add tests with `MotionDurationScale` at 0 and 0.5.
- Sheets: let Material 3 own drag/enter/hide physics (don't reimplement), but programmatic
  closes must run through `sheetState.hide()` so all dismissal routes share duration/curve;
  never gate snackbar/state commit on animation.
- Haptics are not motion: `Confirm` only on saved/confirmed write, optional `Reject`/
  destructive cue on delete confirmation; none on navigation, tabs, filters, selection,
  scrolling.

### What must explicitly not be animated

1. Money values, totals, percentages, axis labels — no count-up, odometer, rolling digits,
   flip, per-digit stagger. Intermediate numerals look like real balances, break trust,
   read badly in TalkBack, destabilize tabular alignment. Values swap with card/screen.
2. Hiding privacy mode and locking — mask lands same frame; no blur/fade-out. Animating
   content away risks readable frame in thumbnails/recording. ≤120ms content fade-in after
   unlock acceptable; hiding always instant.
3. Theme/appearance selection and onboarding appearance preview — apply immediately.
   Animating colour tokens is flashy, expensive, passes through low-contrast intermediate
   states, delays judging choice. Standard ripple/radio feedback is enough.
4. Dock tab switches as page slides and per-visit entrance animations — tabs lateral, not
   hierarchical; short fade/instant swap + pill continuity. Never replay entrance on return
   to tab/pop to preserved scroll.
5. List insert/remove/reorder during search/filter/selection-mode changes — query debounced
   150ms; animating items slows scanning, feels laggy, unsettles selection toggles. Update
   in place; only reset scroll-top on criteria change as single jump, not long fling.
6. Errors, validation, snackbars, destructive dialogs — no shake/bounce/pulse/loop. Errors
   appear immediately with semantics/live region. Snackbars/dialogs keep standard M3
   enter/exit so Undo stays reachable.
7. Charts on every visit — no draw-on line, looping shimmer/skeleton, sparkline replay,
   animated baseline rescale. Only data changes animate bars ≤200ms ease-out.
8. Choreography delaying next action — don't hold Save/Delete commit, success snackbar,
   widget `finish()`, or sheet dismissal behind custom animation.
9. Scrolling, fling, overscroll, drag physics, press-scale on every row/card — never replace
   or duplicate Android scroll/gesture physics or add bounce. Material ripple is correct
   quiet press feedback.
10. Glance widget and system surfaces — no widget animation, no custom biometric prompt
    choreography, no custom splash sequence beyond platform splash → first frame.

---

## 8. External design reference research

Research date: 14 Dec 2026. Public design docs/release notes/guidelines reviewed, not
hands-on builds. Strongest material is ledger discipline, Indian payment-receipt vocabulary,
editorial chart rules, and Android state-change mechanics.

### References

1. **Actual Budget — “The Home Office” design system**
   - URLs: [DESIGN.md](https://github.com/actualbudget/actual/blob/master/DESIGN.md) ·
     [PRODUCT.md](https://github.com/actualbudget/actual/blob/master/PRODUCT.md) ·
     [Vision](https://actualbudget.org/docs/vision/)
   - **Borrow:** “The numbers are the interface.” Tabular figures, right-aligned amounts,
     semantic colour roles, one accent under 10% of a screen, flat surfaces separated by
     1px rules, shadows only on transient overlays, “fast routine, gentle depth.” Positive/
     negative never colour-alone. Anti-references: fintech gloss (gradient heroes,
     glassmorphism, neon) and corporate-banking density.
   - **Don't copy:** desktop table/sidebar layout, purple header, Inter tokens, 40px mobile
     touch targets (below Android 48dp minimum). Actual says native mobile app not planned,
     so no mobile interaction model to lift.
   - **Fit:** closest written articulation of Quiet Ledger: local-first honesty, calm density,
     one accent. Take rules, not layout.

2. **Fold Money — release notes, 2025–2026**
   - URL: https://fold.money/releases
   - **Borrow:** consolidation with memory. Nov 2026 retired Spending Summary, moved
     outgoing/incoming/investment breakdowns into Cash Flow widget with persistent filters.
     Sep 2026 added “Track from” to start at recent date instead of importing whole history.
     Transaction cards show notes; Refund Center handles partial repayments/shared expenses.
   - **Don't copy:** Radar AI assistant above tab bar with three personalities that can
     review/tag/group/split/create transactions. Assistant-as-destination wrong for local-only
     ledger.
   - **Fit:** solving same Indian data conditions — long histories, UPI noise, refunds,
     partial repayments. “Track from”, saved scopes, fewer/deeper widgets useful; AI boundary
     example Chiu must draw.

3. **Jupiter 2.0 redesign + “Put Numbers in the Spotlight”**
   - URLs: [Jupiter 2.0 community post](https://community.jupiter.money/t/jupiter-2-0-redesign-introducing-a-new-experience/51018) ·
     [Design write-up](https://life.jupiter.money/put-numbers-in-the-spotlight-2ff555e71d1a)
   - **Borrow:** warm beige paired with white to reduce glare; key numbers/insights
     foregrounded; explicit “transparent relationship with money.” More characterful face
     used only at two largest sizes — useful discipline for hero amounts.
   - **Don't copy:** “bolder illustrations,” multiple accent colours, big-bang palette
     rollout. Community thread polarised: brightness complaints, missing dark mode, old
     screen felt more decluttered. Warm paper is not automatically calm if contrast, dark
     theme, density wrong.
   - **Fit:** validates warm paper + numbers-first, also failure mode: beige becomes wash,
     brand boldness crowds ledger, multi-accent fractures identity. Chiu’s single emerald
     family more disciplined.

4. **CRED — card management case study**
   - URLs: [cards-study.pages.dev](https://cards-study.pages.dev/) · context:
     [Atul Khola, “Four years at CRED”](https://atulkhola.com/cred)
   - **Borrow:** press-and-hold “peek.” Holding a card reveals balances, limits, recent
     activity without leaving card view; swiping reveals payment history/offers; smart
     navigation switches cards. For Chiu: long-press a ledger row to preview source (SMS/CSV/
     manual), account, split, notes, UPI reference, plus 2–3 quick actions, preserving scroll
     position/context.
   - **Don't copy:** core actions hidden behind undocumented gestures, offer/reward
     placements, NeoPOP 3D/depth. Android horizontal edge swipes compete with system back/
     gesture insets; long-press needs visible affordance + accessibility action.
   - **Fit:** one-handed ledger browsing benefits from peek-and-act, but interaction must be
     discoverable and Android-native, not CRED gesture imitation.

5. **NPCI — BHIM-UPI brand guidelines (Nov 2026) + UPI Help guidelines**
   - URLs: [BHIM-UPI Brand Guidelines](https://www.npci.org.in/uploads/BHIM_UPI_Brand_guideline_November_2026_075e44f4af.pdf) ·
     [UPI Help Brand Guidelines](https://www.npci.org.in/uploads/UPI_Help_Brand_Guidelines_86c8c28922.pdf)
   - **Borrow:** transaction vocabulary Indian users already reconcile against. NPCI requires
     transaction history split All / UPI / Card; receipts show beneficiary UPI ID; detail
     carries payee name, payee/payer UPI ID, transaction ID, date, time, remarks, amount;
     status distinguishes Success/Pending/Failed. UPI Help reachable from detail; pending
     can update later.
   - **Don't copy:** “Powered by UPI,” UPI Sonic, mandated success green/tick, payment-success
     celebration. Chiu is not a PSP; manual/imported entries cannot claim rail-confirmed
     success. Don't import NPCI green as brand emerald.
   - **Fit:** Chiu is where users look after payment app moved on. Preserve UTR/UPI reference,
     VPA, status, instrument; distinguish pending/failed local states; filter by instrument.
     Trust through completeness, not compliance theatre.

6. **Material 3 Expressive — Compose theming + MotionScheme**
   - URLs: [M3 Expressive overview](https://m3.material.io/blog/building-with-m3-expressive) ·
     [Compose Material 3](https://developer.android.com/develop/ui/compose/designsystems/material3) ·
     [MotionScheme API](https://developer.android.com/reference/kotlin/androidx/compose/material3/MotionScheme)
   - **Borrow:** two motion schemes — `standard()` for utilitarian recurring interactions,
     `expressive()` for prominent/hero moments; spatial specs for shape/bounds changes,
     effects specs for colour/alpha. Emphasized type roles and shape morphing; Compose lets
     you supply custom color scheme/typography instead of defaults.
   - **Don't copy:** wallpaper-derived dynamic color, 35-shape decorative library, bouncy
     springs everywhere. “Expressive” is not licence for more animation; higher-volume
     setting for rare moments.
   - **Fit:** Android-native behavior/accessibility without generic Material look. Standard
     motion for rows/filters/chips; expressive only for month change, import completion,
     similar thresholds.

7. **Android 16 behavior changes — adaptive layouts, edge-to-edge, text height**
   - URL: https://developer.android.com/about/versions/16/behavior-changes-16
   - **Borrow:** edge-to-edge and adaptive from start. API 36 ignores orientation/resizability/
     aspect-ratio restrictions on displays ≥600dp; predictive back animations on by default;
     edge-to-edge opt-out removed; `elegantTextHeight` ignored; test layouts in Tamil,
     Gujarati, Kannada, Malayalam, Odia, Telugu and other scripts.
   - **Don't copy:** portrait-locked, fixed-height tables, temporary opt-outs. API 36
     orientation/resizability opt-out won't apply targeting API 37.
   - **Fit:** dense finance rows overfit portrait phones. Flexible rows/labels now avoid
     rewrite for regional languages, split-screen, foldables, large text.

8. **Android 16 Live Updates**
   - URL: https://developer.android.com/design/ui/mobile/guides/home-screen/live-updates
   - **Borrow:** finite, user-initiated, trackable experiences with clear end. Alert only for
     critical status changes, not minor variable adjustments; consistent timestamps between
     collapsed/expanded; progress legible at glance; users can dismiss/demote.
   - **Don't copy:** recommendations, always-on financial-health pings, bundled data from
     multiple apps, bespoke animations. Android guidance explicitly says recommendations bad
     fit.
   - **Fit:** CSV/SMS batch import, backup/export, restore, closing a month are finite
     journeys. Quiet progress card appears only when needed and ends cleanly.

9. **Android predictive back design**
   - URL: https://developer.android.com/design/ui/mobile/guides/patterns/predictive-back
   - **Borrow:** preview destination before commit. Full-screen surfaces scale to 90%,
     cross-fade at 35% gesture progress, cancel back to original if released early.
     Decelerating interpolation feels immediate; keep 8dp from edges.
   - **Don't copy:** applying 90% scale/fade to every surface or dense table; don't put swipe
     actions inside gesture insets; no hidden horizontal swipes for core actions. Shared
     elements not universally supported across nav setups; don't depend for basic safety.
   - **Fit:** detail → ledger and edit → detail common back paths; predictive back tells
     where going and protects unsaved edits — more valuable than decorative transitions.

10. **IBM Plex Sans — specs and foundry notes**
    - URLs: [IBM Plex specs](https://www.ibm.com/plex/specs) ·
      [Foundry issue #418](https://github.com/IBM/plex/issues/418) ·
      [Beautiful Web Type specimen](https://www.beautifulwebtype.com/ibm-plex-sans/)
    - **Borrow:** ₹ glyph present in Plex Sans. Lining figures tabular by default; foundry
      says figures all tabular width with no proportional versions. Oldstyle figures
      (`onum`) exist but not for balances. If adding Plex Mono, reserve for identifiers
      (UTRs, UPI IDs, account references).
    - **Don't copy:** full eight-weight/100-language maximalism, Plex Mono for amounts/body,
      second display face, cargo-culting `tnum` without testing bundled font.
    - **Fit:** existing identity sufficient. Weight/size/spacing carry hierarchy; digits align
      without extra OpenType tricks; ₹ native.

11. **Financial Times Visual Vocabulary**
    - URL: https://github.com/Financial-Times/chart-doctor/tree/main/visual-vocabulary
    - **Borrow:** pick chart by question, not decoration. Deviation for budget vs actual
      (diverging bar, surplus/deficit filled line); ranking for category totals (ordered bar);
      change over time for balance trend (line) and monthly spend (column); part-to-whole
      with care (stacked bar, not default pie); flow for money movement (waterfall incl.
      negative components).
    - **Don't copy:** full chart zoo, scatter/bubble maps for consumer ledger, dual-axis
      line-plus-column charts. FT notes pies hard to compare accurately and stacked columns
      difficult with many components.
    - **Fit:** Chiu needs small repeated visual grammar — ideally 3–4 forms app-wide.
      Waterfall for “salary → rent/SIP/EMI → spending → saved” and ordered bars for categories
      feel editorial/calm without chart gallery.

12. **Datawrapper — colour rules for data visualization**
    - URL: https://www.datawrapper.de/academy/what-to-consider-when-choosing-colors-for-data-visualization
    - **Borrow:** grey is most important color — context, unselected items, secondary
      annotations. Same color for same variable. Gradients imply order and must not encode
      categories. Keep categories ≤7; use lightness differences for colorblind readability;
      explain what colour encodes.
    - **Don't copy:** multi-hue categorical rainbows; single-hue gradient for categories;
      status by colour alone; don't let one emerald family become six-step emerald category
      palette.
    - **Fit:** keeps one emerald family from becoming emerald rainbow. Warm grey/ink carry
      context; emerald marks focus, selection, confirmation; labels, order, position, +/−
      signs carry category/direction.

### Five concrete design decisions from research

1. **Aesthetics — 90/10 rule and one meaning for emerald.** Paper/ink ≥90% of every screen;
   emerald <10%. Three paper/ink levels + one emerald ramp: emerald-ink for primary
   action/focus, emerald-wash for selected/active rows, emerald-hairline for focus edge.
   Emerald = interaction + confirmation, not “good news.” Direction via +/−, weight,
   alignment, labels. Red only for destructive/errors/over-budget, never ordinary spending.
   Persistent surfaces flat; shadows only sheets/menus/popovers. Dark mode is a warm-black
   ledger, not darkened beige; own paper/ink steps and non-glowing emerald.
2. **IA — Home answers one question; review becomes a queue.** (Researcher proposed three
   jobs-based destinations — Ledger/Plan/Insights — but see recommended call below: keep four
   tabs for now.) Home: period → one hero net/spent figure → in/out line → “Needs review” count
   → ledger rows; no KPI wall, no carousel, ≤2 summary modules before actual ledger. Exception
   queue: uncategorized, suspected duplicates, pending/unsettled, missing cash entries. One
   tap opens review stack with “why this is here” + one resolve action. Persist scope across
   Ledger/Insights; one period definition everywhere.
3. **Motion — explain state changes; do not perform wealth.** Standard M3 motion for
   recurring interactions; expressive reserved for rare threshold moments (month change,
   yearly view, import/reconcile completion). No count-up tickers, coin sounds, confetti,
   celebration haptics. On amount edit, crossfade old/new in place and mark row edited; never
   slot-machine digits. Predictive back for detail → ledger / edit → detail; dirty edit
   previews sheet then asks discard; clean edit returns with system scale/fade. Live Updates
   only for finite jobs (import/backup/export/restore/monthly reconciliation): named
   milestones, alert only completion/needs-review, dismiss after. Never for insights.
   Reduced motion shows final states immediately.
4. **Type — five-role ledger ramp + separate identifier face.** All IBM Plex Sans: Hero
   40/44 SemiBold; Section 22/28 SemiBold; Row title/amount 16/22 Medium; Meta 13/18 Regular;
   Label 11–12/16 Medium with slight tracking. Long prose in settings/help reuses Row role
   at Regular. Don't import all 15 Material styles or second display face. Money right-aligned
   with default lining figures; verify shipped cut with `111111` over `666666` rather than
   assuming `tnum`. Exact amounts in ledger/detail; abbreviate only axis ticks/headline
   (`₹1.2L`). Indian grouping + ₹. Plex Mono only identifiers (UTR/UPI ref/account last-four/
   import filename). Ramp survives 200% font scale and Indian scripts; no fixed-height rows
   or single-line clipping labels.
5. **Personality — the careful clerk; local-only visible.** Declarative, sourced,
   non-judgmental. No exclamation marks, emoji, mascots, streaks, “Oops!”. Examples:
   “₹6,200 on food across 14 entries. ₹900 above your three-month median.” / “3 entries need
   a category. Imported from SMS on 12 Dec.” / “No entries yet for November. Add one, or
   import a CSV.” Not “Looks like you’re a foodie! 🍕”. Show basis: period, entry count,
   account scope, last-updated near summaries or one tap away. Local-only visible contract in
   Settings → Data, backup/export, last-backup time/location, export/restore first-class; no
   fake cloud icons/sync spinner. If SMS import exists, state what is read and nothing leaves
   device. No scores/streaks/urgency.

### Three generic AI-finance patterns to avoid

1. **AI as destination/mascot/personality** — Fold Radar example; no assistant tab/floating
   orb/character. Inline verbs only, visible reason.
2. **Unsourced verdicts** — financial-health score, money mood, coaching card. No moralising
   or unauditable claims; anchor to named baseline + drill-down.
3. **Autopilot ledger** — auto-categorisation/merge/split/refund matching/entry creation that
   writes straight to ledger. Stage proposals with source, visible diff, confirmation,
   one-step undo; deterministic on-device rules; no LLM write without inspectable proposal;
   nothing leaves device by default.

---

## 9. Recommended decisions / open calls

1. **Keep four dock destinations for the next pass; rename Budgets → Plan.** The external
   researcher’s three-tab Ledger/Plan/Insights cut is a bigger rehaul than needed now and
   would disturb recently shipped navigation/test expectations. Revisit after the statement
   pass.
2. **Home hero:** make **Spent this period** the hero. The screen’s question is “where did
   it go?”; cash-flow/net detail is already a dedicated Flow screen and a compact In/Out line
   keeps context.
3. **Lock behavior:** prefer preserving the nav/saveable shell behind the lock overlay so
   unlock returns where the user was. If security requires resetting composition, document
   it explicitly and at minimum stop keyboard auto-focus from re-firing.
4. **Dark hero:** use `ForestDark #102A24` (already defined) or equivalent elevated dark
   surface rather than introducing a new color family.
5. **Emerald semantics:** emerald = action/focus/selection/confirmation/resolved; direction
   and category carried by +/−, labels, position, and stable chart colors. Keep semantic
   warning/danger for over-budget/errors with words.
6. **Preview policy:** standard previews render real amounts (privacy off); dedicated privacy
   previews cover masked states; add 200% and dark variants systematically.
7. **Widget confirmation:** a 1-second “Saved · Undo” inline state before closing is worth the
   extra beat; keep widget quick-add-only architecture and no biometric prompt in widget.

---

## 10. Suggested implementation order

### Pass 1 — Truth, hierarchy, trust (highest user impact)

1. **Home first viewport:** Spent hero, Where it went directly under hero/quick actions,
   compact In/Out; collapse quick actions; Net worth conditionally; merge Upcoming + Bills
   into Coming up; period-aware subtitle.
2. **Budgets truth/tone:** cap-unset setup state; reconcilable breakdown incl. upcoming bills;
   eliminate Committed/bills double-count prompt; remove alerts + separate plan cards; one
   Edit plan aligned; rewrite EMI hint.
3. **Flow Sankey:** label gutters/no overlap, full-height label spacing, contrast fixes,
   stable category colors, Other aggregation, disclosure data table, period + privacy
   controls, 200% preview.
4. **Dark hero:** visible dark hero surface.
5. **Trust/state correctness:** overlapping-delete undo + failed undo; mark-paid due date +
   failure + undo; block dismiss while saving; preserve lock state; shared error state with
   Retry; widget account race/dead-end/theme/confirm-undo; privacy hide snap + eyes on all
   money screens.
6. **Onboarding brand/flow:** sparrow-C + Chiu on Welcome/Lock; single selection grammar;
   bottom-anchored CTA; one Skip; inline card/loan fields; guard double-tap; saving spinners.
7. **200% + preview truth:** Home range/account labels, dock active state; fix preview
   privacy default/variants and missing matrix entries.

### Pass 2 — Statement surface discipline

1. Two-tier surfaces; remove repeated emerald section dash.
2. Dock: one filled accent (FAB), quieter active pill, Plan/budget icon, 360dp fit, single
   moving indicator, selected tab semantics, active tab clickable.
3. Money hierarchy across rows/day sheet/accounts/budgets; typography ramp + body floor;
   type/icon drift.
4. Calendar heatmap contrast/legend/dot/hint; cell ripple; saveable day sheet.
5. Row cleanups: duplicate category line, account edit pencil/chevron, ledger precision/
   balance cue.
6. Welcome/onboarding composition polish; Settings grouping (Manage, preview placement,
   collapse lock-after).
7. Snackbar insets + stale dismissal; loading/error/disabled feedback; state restoration
   (`rememberSaveable`/`SavedStateHandle`).

### Pass 3 — Motion, language, and depth

1. Motion tokens + explicit Nav3 transition/pop/predictive specs; system back handlers +
   manifest predictive-back opt-in; sheet hide-before-close continuity; onboarding slide
   distance/transition guard; chart motion consistency; reduced-motion tests.
2. Vocabulary/copy pass (UPI phrasing, match balance, bill vs series, Committed explanation,
   Flow naming); remove spec-writer instructions.
3. Transactions chrome reduction, filtered context header, selected row wash, scroll reset,
   transfer read-only sheet, bulk categorize undo/confirmation.
4. Add sheet recent-account default, Category placement, P2P out of default path, focus
   fixes.
5. Bills sticky Save/IME, India presets, day/month pickers; Calendar add-on-day + bill
   markers; widget Saved·Undo.
6. Depth candidates after polish: “Needs review” queue, UPI metadata (VPA/UTR/status), saved
   scopes/“Track from”, interactive Flow/Net Worth, consistent privacy eye, local-only
   contract readability.

---

## 11. Verification for the next pass

- Render the full preview matrix before/after; use `android preview list` and
  `android preview render --build-working-dir app -o <dir> --fqn <FQN>...`. Preserve the
  current evidence under `docs/design-review-2026-12-14/previews/`.
- Every changed surface gets normal + privacy variants; dock previews for every active
  destination at 360dp and 200%; dark variants for all screens/steps; 200% for Onboarding,
  Settings, Budgets, Flow, Calendar.
- Add/extend Robolectric/Compose tests for: dock selected semantics + 360dp active labels,
  system back from onboarding and tabs, dismiss-while-saving, overlapping delete undo, filter
  sheet rotation save, snackbar insets, reduced motion snapping, widget account/zero-account
  states, mark-paid due date/undo.
- Re-run `./gradlew testDebugUnitTest` and `./gradlew lintDebug`; report real test counts and
  lint findings.
- Manual 5-second/squint/grayscale checks on Home, Budgets, Flow, Calendar, Welcome; 200% font
  and TalkBack pass on changed flows.

---

## 12. Source file map

Key files referenced above, under `app/src/main/kotlin/com/chiu/finance/`:

- `Navigation.kt`, `MainActivity.kt`, `ui/navigation/FloatingDock.kt`,
  `ui/theme/Color.kt`, `ui/theme/Theme.kt`, `ui/theme/Type.kt`
- `ui/dashboard/DashboardScreen.kt`, `ui/dashboard/DashboardViewModel.kt`
- `ui/transactions/TransactionsScreen.kt`, `TransactionsViewModel.kt`,
  `AddTransactionSheet.kt`, `AddTransactionViewModel.kt`
- `ui/budgets/BudgetsScreen.kt`, `domain/budget/BudgetCalculator.kt`,
  `ui/budget/` budgets VM
- `ui/flow/FlowScreen.kt`, `ui/calendar/CalendarScreen.kt`
- `ui/accounts/AccountsScreen.kt`, `ui/ledger/LedgerScreen.kt`
- `ui/bills/BillsScreen.kt`, `BillsViewModel.kt`
- `ui/settings/SettingsScreen.kt`, `SettingsViewModel.kt`
- `ui/onboarding/OnboardingScreen.kt`, `OnboardingViewModel.kt`
- `ui/security/BiometricGate.kt`, `ui/security/LockScreen.kt`
- `ui/components/Marks.kt`, `SectionHeading.kt`, `ChartComponents.kt`, `AmountText.kt`
- `ui/icons/ChiuIcons.kt`, `widget/ChiuQuickAddWidget.kt`, `widget/QuickAdd.kt`
- `domain/report/ReportCalculator.kt`
- `res/values/strings.xml`, `app/src/main/AndroidManifest.xml`
- Tests: `app/src/test/` matches package layout; previews under `docs/design-review-2026-12-14/previews/`.

Docs:
- [`DESIGN.md`](DESIGN.md) — tokens and Quiet Ledger rules.
- [`DESIGN_RESEARCH.md`](DESIGN_RESEARCH.md) — sources/rationale.
- [`DESIGN_AGENT_BRIEF.md`](DESIGN_AGENT_BRIEF.md) — review charter.
- [`DESIGN_REVIEW_1.0.2.md`](DESIGN_REVIEW_1.0.2.md) — prior state/feedback pass.
- [`UI_AUDIT.md`](UI_AUDIT.md) — UI/tap/accessibility audit.
- [`DESIGN_RECOMMENDATIONS.md`](DESIGN_RECOMMENDATIONS.md) — this document.
- [`SCREENSHOT_MATRIX.md`](SCREENSHOT_MATRIX.md) — screenshot coverage.
- [`FEATURE_ANALYSIS_2026.md`](FEATURE_ANALYSIS_2026.md) — feature prioritisation.
