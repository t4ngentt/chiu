# Chiu — Design Research & Language

Research notes behind [`DESIGN.md`](DESIGN.md). This explains **why** the rules exist, what
best-in-class finance apps do, and how psychology translates into concrete UI decisions.

Status: research synthesis + chosen direction. Not every number here is a hard rule; the
rules live in `DESIGN.md`.

**Evidence quality:** "verified" means stated in a primary/official source; "opinion" is
practitioner analysis. The sources do **not** establish that Indian and US users respond
differently to these patterns — localisation needs its own testing, not assumptions.

---

## 1. What the best finance apps actually do

| App | What works | What we take |
|---|---|---|
| **Copilot Money** | Charts are the primary interface, not decoration. Dashboard shows a summary first; details reveal on tap. Layered navy surfaces, native motion. | Chart-first hierarchy, progressive disclosure, layered dark surfaces. |
| **Monarch Money** | Dashboard as a modular command center; density without clutter; one anchor metric (net worth). | One anchor metric per screen; cards that answer one question. |
| **Jupiter (India)** | "Put numbers in the spotlight"; bold typography; one question per screen; clutter removed. | Hero numbers, bold hierarchy, one-question screens. |
| **CRED (India)** | Premium perception through dark minimalism, calm language, deliberate pacing. | Restraint, calm copy — but **not** gatekeeping or mystery. |
| **Fi / Jupiter (India)** | Whitespace, conversational language, digestible cards. | Plain language, generous spacing. |

**Synthesis:** the premium feeling comes from *hierarchy, typography, spacing, and
restraint* — not gradients, shadows, or more colour. Charts are the product, not an
afterthought.

**Verified details worth copying:**

- Copilot was a **2024 Apple Design Award finalist** (Innovation), praised for
  "colorful, elegant, easy-to-parse charts" — a finalist, not a winner.
- CRED's **NeoPOP** system is monochrome with high-contrast accents and treats motion as a
  first-class asset.
- Wise publishes **semantic colour tokens** across light/dark and a 4→8pt spacing scale.
- A PhonePe accessibility study found unlabelled controls and unannounced modals break
  screen-reader use — the kind of debt we must avoid.

Sources: [Copilot · Apple](https://developer.apple.com/articles/copilot-money/),
[ADA 2024](https://developer.apple.com/design/awards/2024/),
[CRED NeoPOP](https://resources.indiefolio.com/how-the-design-team-at-cred-is-pushing-boundaries/),
[Wise design](https://wise.design/design-at-wise/get-started),
[PhonePe accessibility study](https://doi.org/10.37602/ijssmr.2025.8307).

Sources: [Copilot design analysis](https://blakecrosley.com/guides/design/copilot-money),
[Monarch UX analysis](https://www.priori.dev/999_Projects/app-salesfield/01_research/Personal%20Finance%20App%20Deep%20Dive%20Analysis.html),
[Jupiter design principles](https://medium.com/life-at-jupiter/design-principles-at-jupiter-f783457c976d),
[Jupiter bold typography](https://life.jupiter.money/be-bold-and-confident-cfbca73ba624),
[CRED analysis](https://www.linkedin.com/pulse/business-status-what-cred-teaches-us-trust-behaviour-fintech-singh-vvqdc),
[quiet finance](https://www.billcut.com/blogs/the-rise-of-quiet-finance-minimalist-app-design).

---

## 2. Psychology that should shape the UI

| Principle | What it means | Translation into Chiu | Guardrail |
|---|---|---|---|
| **Cognitive load / working memory** | People hold ~4 chunks at once. Dense screens freeze decisions. | Max 3 hero metrics per screen; progressive disclosure; details on tap. | Never hide *context* (month, currency) while simplifying. |
| **Hick's law** | More choices = slower decisions. | ≤4 bottom-nav tabs; one primary action per screen. | Don't remove necessary choices — group them. |
| **Fitts's law** | Big, close targets are faster. | 48dp minimum; primary actions in the thumb zone. | No tiny icon-only actions. |
| **Preattentive processing** | Length, position, and colour are read before words. | Bars for magnitude, lines for trend; numbers secondary. | Colour is never the only encoding. |
| **Gestalt (proximity, similarity, closure)** | The eye groups by spacing and alignment. | 8dp rhythm; group related items; no card-in-card. | Whitespace carries meaning; don't add borders to compensate. |
| **Change blindness** | People miss changes they didn't see happen. | Animate transitions; keep the month label visible. | Respect reduced motion. |
| **Mental accounting (Thaler)** | People bucket money by purpose, not by account. | Categories and budgets mirror real buckets; one category per transaction. | Don't force a US envelope model. |
| **Loss aversion** | Losses feel ~2× gains. | Show "remaining" and "committed" honestly; avoid alarm-red everywhere. | No shame copy; no fake urgency. |
| **Goal-gradient effect** | Motivation rises as a goal gets close. | Progress rings/bars; "₹X to go" rather than only "X%". | Never fake progress or streak pressure. |
| **Present bias** | Future costs feel unreal. | Surface upcoming bills and committed spending. | Don't auto-scare with projections. |
| **Money anxiety / avoidance** | People avoid checking money when it feels bad. | Calm language, privacy mode, no judgment, one clear next step. | Never punish or moralise. |
| **Trust & control** | Safety beats delight in finance. | Local-only, no surprises, consistent numbers, undo, explicit confirmations. | Security theatre is worse than none. |
| **Peak-end rule** | The last moment dominates memory. | Calm confirmations and clean empty states. | No confetti for spending. |

**Framing rule:** use psychology to reduce friction and anxiety, never to manipulate. No
dark patterns, no artificial urgency, no hidden defaults.

**Sources by principle (verified unless marked):**

- Cognitive load, working memory, Hick, Fitts, touch targets:
  [NN/g cognitive load](https://www.nngroup.com/articles/minimize-cognitive-load/),
  [working memory](https://www.nngroup.com/articles/working-memory-external-memory/),
  [psychology guide](https://www.nngroup.com/articles/psychology-study-guide/),
  [Fitts](https://www.nngroup.com/articles/fitts-law/),
  [touch targets](https://www.nngroup.com/articles/touch-target-size/).
- Preattentive processing and chart choice:
  [NN/g dashboards](https://www.nngroup.com/articles/dashboards-preattentive/),
  [Knaflic chart chooser](https://www.storytellingwithdata.com/blog/2013/04/chart-chooser).
- Gestalt and change blindness:
  [NN/g visual design](https://www.nngroup.com/articles/principles-visual-design/),
  [change blindness](https://www.nngroup.com/articles/change-blindness-definition/).
- Mental accounting: [Thaler 1999](https://onlinelibrary.wiley.com/doi/abs/10.1002/(SICI)1099-0771(199909)12:3%3C183::AID-BDM318%3E3.0.CO;2-F).
- Loss aversion / anchoring: [NN/g prospect theory](https://www.nngroup.com/articles/prospect-theory/),
  [Tversky & Kahneman 1974](https://www.science.org/doi/10.1126/science.185.4157.1124).
- Goal gradient: [Kivetz et al. 2006](https://doi.org/10.1509/jmkr.43.1.39).
- Present bias: [review](https://pmc.ncbi.nlm.nih.gov/articles/PMC8328350/).
- Financial avoidance: [Hilbert et al. 2022](https://doi.org/10.1016/j.joep.2021.102459).
- Trust in fintech: [Microsave](https://www.microsave.net/wp-content/uploads/2025/07/250725_Building-trust-through-design_MSC.pdf),
  [fintech UX](https://www.yujdesigns.com/blog/fintech-ux-design).
- Calm interfaces (practitioner): [calm UI](https://frprotech.com/blog/calm-ui-design-for-fintech-and-health-apps),
  [financial anxiety](https://qubstudio.com/blog/emotional-ux-design-fintech).

---

## 3. Chosen design language: **Quiet Ledger**

**Idea:** money as a calm, precise ledger — warm paper in light, deep ink in dark, one
emerald accent, editorial type, data as the only loud element.

Why it fits Chiu:

- Works for both INR and USD without an "Indian" or "American" stereotype.
- Premium through restraint, not decoration (Copilot/CRED lesson).
- Calm enough for anxious users; precise enough for a finance tool.
- Light + dark are equal citizens.

### Typography

**IBM Plex Sans** (the "Financial Trust" match) for everything; tabular numerals for money.

- Trust + data legibility; open licence, bundleable on Android.
- Numerals: `tnum` (tabular) so columns and cards align.
- Scale: display 34sp / headline 26sp / title 20sp / body 15sp / label 12sp.
- Body line height 1.45×; labels are muted and smaller than values.
- Never truncate money. Shrink the size, not the information.

Fallback if bundling is too heavy: system Roboto with tabular numerals. Do not ship a
novelty font.

### Colour tokens (measured)

Light — warm paper:

| Token | Hex | Contrast |
|---|---|---|
| background | `#F7F5F0` | — |
| surface | `#FFFFFF` | — |
| ink | `#14161A` | 16.62:1 on bg |
| muted ink | `#5B616B` | 5.72:1 on bg |
| border | `#E4E0D8` | — |
| primary / positive | `#0E6B5C` | 5.88:1 on bg · white on it 6.41:1 |
| negative | `#B3402F` | 5.22:1 on bg |
| warning | `#8A5A00` | 5.44:1 on bg |

Dark — deep ink:

| Token | Hex | Contrast |
|---|---|---|
| background | `#0E1116` | — |
| surface | `#161A21` | — |
| ink | `#ECEAE4` | 15.72:1 on bg |
| muted ink | `#A0A6AF` | 7.72:1 on bg |
| border | `#262B33` | — |
| primary / positive | `#5FD3BC` | 10.38:1 on bg · on-primary `#06251F` 8.92:1 |
| negative | `#F08A7A` | 7.76:1 on bg |
| warning | `#E0B45C` | 9.77:1 on bg |

Rules: one accent, semantic colours only for meaning, never colour alone, 4.5:1 text
contrast, no pure white or pure black.

### Chart palette

Bars and lines use the **single accent**; comparison is carried by length/position, not a
rainbow. Categorical colour is reserved for composition with **2–3 parts only**; more than
three parts use sorted bars or a 100% stacked bar. Preattentive research is clear: length
and position are judged accurately, area and angle are not — so bars beat donuts.

**Sankey exception:** a monthly income → category Sankey is allowed because it shows *flow*
and proportion in one picture, which bars cannot. Keep it on a dedicated Flow screen, label
the ends, limit it to one month and ≤8 categories, and always provide the data table.

Categorical palette (Okabe–Ito derived, all ≥4.5:1 on their surface):

| Hue | Light | Dark |
|---|---|---|
| blue | `#0072B2` | `#56B4E9` |
| orange | `#A85F00` | `#E69F00` |
| green | `#007A5A` | `#56D6B0` |
| pink | `#A85C8A` | `#E39BC9` |
| sky | `#2E7FA3` | `#8CD3F0` |
| vermillion | `#B34700` | `#F08A5D` |

Every chart also gets a direct label or data-table alternative; colour is never the only
signal.

### Layout, shape, motion

- 4dp grid, 8dp rhythm; 16dp screen gutter; 12dp card radius; 1px hairline dividers.
- No shadows except one level for floating actions; separation by surface + spacing.
- Bottom navigation: Home, Transactions, Budgets, Calendar (4). Add is a FAB.
- Motion 150–250ms, ease-out, shared-axis; reduced-motion honoured.
- Icon family: one set, 24dp, consistent stroke; no emoji, no mixed filled/outline levels.

### Density rule

**One screen, one question.** 3 hero metrics maximum, then one chart, then a list or
detail. If a screen needs a scroll to answer its question, the hierarchy is wrong.

---

## 4. How this translates to screens

| Screen | The one question | Visual hierarchy |
|---|---|---|
| **Home** | Where did my money go this month? | Net cash flow hero + delta + sparkline → spent / saved / committed chips → category bars → trend → "View flow" card → upcoming bills |
| **Flow** | Where did it flow? | Month selector → income → categories Sankey, labelled ends, tap a flow to filter |
| **Accounts** | What do I have and owe? | Grouped assets/liabilities, each with balance + sparkline; per-currency totals |
| **Add transaction** | How do I record this fast? | Amount-first keypad → account chips → category chips → save; <5s |
| **Transactions** | What happened? | Day-grouped list, right-aligned tabular amounts, category icon, search/filter |
| **Budgets** | How am I doing? | Remaining first, progress bar/ring, over/under state, no shame |
| **Calendar** | When did it happen? | Month heatmap of debits; tap a day for its entries |
| **Settings** | How do I stay in control? | Currency + grouping, privacy mode, biometrics, about |

Empty states: one sentence + one action. Errors: what happened + how to recover.

Privacy mode: blur amounts **and** chart values/axis labels, keep merchant/date/category
readable, hide the value from TalkBack.

---

## 5. Anti-patterns (explicitly banned)

- Fake precision on dashboards (`₹1,23,456.78` where ₹1,23,457 is enough).
- Shame copy ("You overspent again"), streak pressure, confetti for spending.
- Red everywhere; colour-only meaning; rainbow charts; 3D or dual axes.
- Card-in-card, excessive shadows, gradients as hierarchy.
- Mystery icons, truncated money, hidden context (month/currency), tiny grey text.
- Dark patterns: pre-checked options, hidden fees, fake urgency, opt-out consent.
- Dashboards that are tables with a chart bolted on.

---

## 6. The eight rules we enforce

1. **One hero number per screen**, with its comparison and time window attached.
2. **Every chart answers one named question** — sorted bars for comparison, lines for
   trend, text for a single takeaway. No donut beyond three parts.
3. **No colour-only encoding.** Every state carries a second cue; palettes pass 3:1
   non-text contrast and the grayscale test.
4. **Direct labels; sparklines beside balances.** Delete legends and gridlines where a
   label can do the job.
5. **Never require recall across screens.** Repeat the total and period on every drill-down.
6. **No shame language and no red-alert states.** Frame gaps as remaining capacity and time
   ("₹2,400 for 12 days"), never as failure.
7. **Trust is rendered, not claimed:** on-device statement, tap-through from a total to its
   source transactions, and delete-all-data in Settings.
8. **Empty states do three jobs:** say what will appear, teach the feature, offer one action.

## 7. Design QA (how we know it worked)

- **5-second test:** can someone say where the money went without scrolling?
- **Squint test:** is the intended hero the only thing that stands out?
- **Contrast:** 4.5:1 text, 3:1 non-text, verified in both themes.
- **Accessibility:** every chart has a text summary/data table; TalkBack order matches.
- **Screenshot matrix:** light / dark / privacy / empty, per screen.
- **Numbers:** dashboard totals reconcile with the ledger exactly.

---

## 8. Open questions before Phase 5

1. **Resolved:** IBM Plex Sans is bundled (Regular/Medium/SemiBold, OFL). The side-by-side
   against Roboto favored Plex for hierarchy and numerals; cost is ~600 KB.
2. Is one accent enough for 6+ categories, or does the donut need the categorical palette?
   Prototype both.
3. Light-first or dark-first marketing screenshots? Both must be first-class; pick the one
   that shows the design intent best.
4. Do we need a "net worth" anchor on Home, or is monthly cash flow the anchor for a
   personal, manual-entry app? Recommendation: monthly cash flow first; net worth later.
5. Sankey layout: custom Compose paths or a library? Prototype one month with ≥8 categories
   and verify it stays legible; the algorithm must not be the reason the screen ships late.
