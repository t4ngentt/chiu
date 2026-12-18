# Chiu 1.2.0

Chiu 1.2.0 is the production-feel release: it finishes the Quiet Ledger design system,
closes trust and state-continuity gaps, and completes the Phase 15 journey polish. It stays
fully local, keeps the global-neutral copy policy (ADR-0012), and adds no new permissions,
network use, or database schema changes.

## Trust, privacy & state

- **Money rendering is truthful again.** `AmountText` no longer blur-shimmers on first
  composition or lazy-row scroll; blur only reveals on a real hidden → visible transition.
  Long INR values keep a 72% fit floor and a two-line fallback instead of clipping.
- **Lock covers every window.** Compose dialogs, bottom sheets, pickers and menus are
  suppressed while locked instead of rendering above the lock overlay. Unlock state is held
  in an Activity-scoped ViewModel, so rotation/config changes no longer re-lock or re-prompt
  biometrics; a fresh process still starts locked.
- **Privacy hides shape, not only numbers.** Sparklines, trends, category/budget bars,
  calendar heat levels and Flow Sankey geometry render neutral masked treatments while
  privacy mode is on; derived over-budget percentages are hidden too.
- **One retained-sheet contract.** Add/Account/Bill/Budget/Category/Tag editors keep their
  form composed through `hide()` before clearing state, block dismissal while saving, open
  fully (no partial-expanded state), show inline Save spinners, and guard dirty drafts on
  scrim/swipe/back plus rotation. Pickers disable Confirm until a date/selection exists.
- **Quiet dead ends closed.** Coming up offers All bills, Calendar due rows open Bills,
  Accounts exposes Net Worth, archived-account transactions can be edited, bill failures and
  skip actions surface feedback with Undo, widget Saved/Undo waits for explicit action and is
  announced, Settings gates sensitive-action auth on biometric lock, export state resets and
  shows its destination, zero delta says “No change,” and an unset plan says “Set plan.”

## Journeys & copy — Phase 15

- Transactions: filtered context header/total/Clear, selected-row wash and semantics,
  atomic transfer delete with Undo, bulk-categorize confirmation/feedback/Undo, named delete
  snackbars.
- Add sheet: most-recent account default, Category under Amount/Type, visible date/account
  context, classification in More details, and `openForDate` for Calendar.
- Bills: neutral presets, shared day/month pickers with inline invalid-day validation.
- Calendar: add expense on a chosen day, future bill due markers and Due rows.
- Settings: Manage first, grouping Preview under grouping, conditional Lock-after,
  local-only/export card; Net Worth type labels/trend/ledger links.
- English copy lives in UI string resources; localized vocabulary and the four Phase 15
  depth candidates remain explicitly deferred in ADR-0012.

## Production feel, craft & follow-up polish

- **Type & money hierarchy:** documented roles (`displayLarge 40/44`, `sectionTitle 20/26`,
  `titleMedium 16/22`, `moneyRow`/`moneySmall`/`moneyInline`, `meta 13/18`) applied across
  Bills, Budgets, Flow, Coming up, Net Worth, charts and calendar; Flow switches to full-label
  rows at 200%; Home range control wraps as chips at large text.
- **One icon/selection grammar:** all icons route through `ChiuIcons` with a bespoke Plan
  glyph; selected chips show a check icon; shared trailing-control `ChiuChoiceRow`; 48dp
  radio-semantic icon/colour pickers; scalable tag marks; neutral informational discs.
- **Composition & surfaces:** paper `ChiuTopAppBar` across pushed screens; Home quick
  actions/Coming up/Flow card de-carded; Flow table inside the chart card; Bills rows on
  paper; Accounts summary + edit rail; Settings gutters/rails; shared `TransferDetailSheet`
  across Transactions, Calendar and Ledger; adaptive 640dp centered content on wide/tablet
  windows (including onboarding).
- **Motion & microfeedback:** dock indicator, content-size and label fade share
  `ChiuMotion.tab()`; inline expansions animate at 180/120ms; retained Calendar day
  selection; save spinners; Calendar grid keeps ≥48dp cells at 320dp via narrow-only
  horizontal grid scroll.
- **Charts & restoration:** expandable complete per-point trend tables for Home and Net
  Worth; sparkline descriptions include point counts; onboarding card/loan day fields use a
  shared picker; TagPicker drafts survive rotation.
- **Color & system surfaces:** adopted the dark tonal ladder, stronger calendar heat steps
  and neutral information discs; semantic error containers; neutral branded cold-start
  frame; trimmed/tinted `chiu_mark`; themed rounded widget loading card; Chiu notification
  icon. The light warm-paper depth candidate remains deferred pending rendered review.

## Verification

- **Unit/Compose tests:** **611 tests, 0 failures**.
- **Android lint:** **0 errors / 26 warnings** (no new warnings vs. the 26-warning baseline).
- **Build:** `assembleRelease` and `bundleRelease` green; signed with the existing Chiu
  certificate (`SHA-256 553c7b93587a7bd6f58d6dad1d6aa777e5394f582c33ff1abc2f0fa48b848150`).
- **Artifacts:** `chiu-release.apk` **25,187,769 bytes** and `chiu-release.aab`
  **20,751,566 bytes**; `apksigner verify` and `jarsigner -verify` pass; `libsqlcipher.so`
  is present for arm64-v8a, armeabi-v7a, x86 and x86_64.
- **Version:** `1.2.0`, `versionCode` 6; Room schema unchanged (13).
- **Still recommended on hardware:** rendered preview/golden matrix, TalkBack, rotation/IME/
  predictive back, lock-over-open-window, foldable/tablet, cold-start, and widget/launcher/
  notification checks. No emulator/device is available on the build box; the prior 1.0.2
  physical-device smoke was clean.

## Release

- APK SHA-256: `c000c409b355e7b6816edc14f24ed013ce2fa2eb1c8690e0da0fa54d8ff3367d`
- AAB SHA-256: `6419d7a00ab452d73d6d820f562795f9e509f62e139e74545b5cb98b4f14b131`
