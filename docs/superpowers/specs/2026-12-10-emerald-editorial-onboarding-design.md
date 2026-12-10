# Emerald Editorial + optional onboarding — design

Date: 2026-12-10. Status: proposed. Supersedes the visual direction in
[`docs/DESIGN.md`](../../../DESIGN.md) only where this document says so.

## Intent

Chiu already behaves like a serious local-first money app. This pass gives it a **voice you
can see**: green becomes the material of the product, not a line item; first-run setup becomes
a short, optional, well-hosted moment instead of an empty dashboard.

Two workstreams, built in this order:

1. **Emerald Editorial** — a tonal extension of Quiet Ledger (light-first; dark unchanged in
   character).
2. **Optional onboarding** — four screens, skippable on every step, shown once, including an
   appearance choice. Added to the roadmap as **Phase 8.5**.

## Why now

- The current light theme reads premium but under-expressed: one emerald, mostly thin lines,
  white cards on warm paper. Dark is competent but neutral. The dock is the strongest branded
  element; that confidence should travel.
- First launch drops a new user on an empty Home with a nav dock and no narrative. Currency,
  grouping, theme, and the first account are discoverable in Settings, but not *hosted*.
- Research is consistent: progressive onboarding, one decision per screen, visible skip;
  fintech colour systems win through tonal range and precise accents, not extra hues.

## Goals

- More personality in light mode without losing calm, scannability, or contrast.
- Keep dark mode a peer, not a recolour of light. Do not force green into dark surfaces.
- A four-step first-run flow that is genuinely optional, one-time, and fast.
- Theme (Light / System / Dark) chosen in onboarding and editable later in Settings.
- Production-grade accessibility, tests, and error handling.

## Non-goals

- No gradients, glass, 3D, neon, or a second brand hue.
- No onboarding resume card, checklist, or nagging. Skip means done.
- No account import, bank linking, or permissions.
- No new chart types or navigation changes; the dock stays exactly as it is today.
- No dark-mode recolour beyond mapping the new roles sensibly.

## Anti-goals

- A green app. If a screen has more than two green surfaces in view, it is overdone.
- Decorative colour that competes with money values.
- A carousel of marketing slides with no setup value.
- Forced steps: every screen must be skippable except the final “Start tracking” moment.

## Approaches considered

### Visual language

1. **Quiet Ledger Plus** — sage washes and green hairlines only; white hero. Safe, low risk,
   but barely changes the personality.
2. **Emerald Editorial (chosen)** — three tonal roles: **forest** for one brand surface, **emerald**
   for action, **sage** for washes and selected states. Light gets a forest cash-flow hero and
   a forest active dock; dark keeps its current hero and emerald. Editorial type moment on
   onboarding only.
3. **Botanical Bright** — several greens plus warm citrus. Rejected: loud, off-brief, and it
   makes money values compete with chrome.

### Onboarding

1. **Single setup sheet** — currency and account in one scroll. Fast, but not a hosted first
   run and hard to make feel premium.
2. **Four-screen guided setup (chosen)** — Welcome + appearance, Currency & grouping, First
   account, Ready. One decision per screen, visible skip, no resume.
3. **Home checklist** — rejected because the user wants a one-time flow; a checklist nags.

## Design system: Emerald Editorial

### Palette

Light (proposed; all pairs ≥ 4.5:1 unless noted):

| Role | Hex | Use | Check |
|---|---|---|---|
| `paper` | `#F6F3EC` | app background | ink 16.0:1 |
| `surface` | `#FFFFFF` | cards, sheets | — |
| `ink` | `#121A17` | primary text, numerals | on paper 16.0:1 |
| `muted` | `#5D6862` | labels, secondary text | on paper 5.2:1 |
| `primary` | `#0F6B57` | actions, links, progress fill | on white 6.4:1 |
| `primaryContainer` | `#D9ECE4` | icon halos, mild emphasis | ink on it ≥ 10:1 |
| `sage` | `#E7F0EA` | selected chips/segments, grouped surfaces | emerald on sage 5.5:1 |
| `forest` | `#103B32` | the one hero/brand surface | cream 11.5:1 |
| `onForest` | `#F3F8F4` | text on forest | — |
| `forestMuted` | `#B9CFC4` | secondary text on forest | 7.6:1 |
| `sand` | `#EFE7D7` | warm highlight, legend swatches, onboarding wash | ink 12:1 |
| `outline` | `#7C877F` | interactive borders: fields, chips, controls | 3.4:1 on paper |
| `outlineVariant` | `#DDD8CC` | decorative hairlines and dividers only | decorative |
| `negative` | `#B3402F` | losses, destructive | on paper 5.1:1 |
| `warning` | `#8A5A00` | caution | on paper 5.9:1 |

Dark: **keep the existing tokens** (`#0E1116` paper, `#161A21` surface, `#ECEAE4` ink,
`#5FD3BC` primary, `#143D35` container). Add mappings only:

| Role | Dark value | Use |
|---|---|---|
| `sage` | `#1A2A25` | selected chips/segments |
| `forest` | `#102A24` | onboarding cover, only |
| `onForest` | `#E6F4EE` | text on forest |
| `forestMuted` | `#9DB8AC` | secondary on forest |
| `sand` | `#2A2418` | warm highlight |
| `outline` | `#5A686F` | interactive borders | 3.3:1 on paper |
| `outlineVariant` | `#2A313A` | decorative dividers | decorative |

The dark cash-flow hero stays `surfaceContainerLow`; dark dock keeps the emerald pill. Light
gets the forest hero and forest dock; dark is not forced to match.

### Presence rules (the discipline)

1. **One forest surface per screen.** On Home that is the cash-flow hero. The dock’s active
   pill is the second brand surface but is navigation chrome, not content.
2. **Sage is a wash, never a slab.** Selected segments, icon halos, empty-state rings, chart
   legends. If it covers more than ~20% of the viewport, it is too much.
3. **Emerald is for action and signal.** Primary buttons, links, progress fill, positive
   deltas. Never paragraph text.
4. **Numbers stay ink.** Hero numerals on forest are cream; everywhere else they are ink.
   Colour never changes a number’s meaning without a sign or label.
5. **No green-on-green.** Text on forest uses cream; text on sage uses ink or emerald with
   the measured ratios above.
6. **No gradients.** Depth comes from tone and spacing.

### Component changes

| Component | Change |
|---|---|
| Hero cash-flow card (light) | Forest background, cream label/amount, mint sparkline, no border. Dark unchanged. |
| Quick actions | White cards; 40dp sage icon halos; emerald icons; ink labels. |
| Floating dock | Light active pill becomes forest with cream icon/label; inactive icons ink. Dark unchanged. |
| Section headings | 2dp × 16dp emerald “ledger rule” + label; replaces plain labels where a section starts. |
| Segmented controls | Selected segment sage + emerald label; unselected transparent + muted label. |
| Progress tracks | Sage track in light (beige retired); emerald fill. Dark keeps `surfaceContainerHigh`. |
| Category rows | Sage icon halo; amounts ink; bar emerald. |
| Empty states | Sage halo, emerald icon, ink title; already the shape, new tones. |
| Cards | White on paper; radius 20dp; no shadow except dock, quick-add, hero. |
| Calendar | Heat stays emerald alpha (do not switch to forest); today ring forest. |
| Settings | New **Appearance** card: Light / System / Dark with mini preview strips; radio rows. |

### Typography

- App UI and every money value: **IBM Plex Sans** (unchanged), tabular numerals.
- One editorial moment: **IBM Plex Serif SemiBold** for the onboarding Welcome/Ready headlines
  and the wordmark only. No serif in screen titles, labels, buttons, or money.
- Hero display size increases one step (40sp on Home, 44sp on onboarding), tighter tracking,
  tabular.

### Motion

150–250ms ease-out. The onboarding pager uses a short shared-axis slide; reduced-motion turns
it into a fade/none. Dock selection still expands the pill.

## Onboarding: four screens, once

### Trigger and persistence

- New DataStore keys: `onboardingCompleted: Boolean? = null` and `themeMode: ThemeMode? = null`
  (null means “not yet decided”, not “false”).
- `ThemeMode` values: `LIGHT`, `SYSTEM`, `DARK`.
- **New installs** start with `themeMode = LIGHT` staged in the flow and
  `onboardingCompleted = false`; the Welcome screen exposes the choice immediately.
- **Existing installs** (an account already exists but `onboardingCompleted` is null) are
  backfilled to complete with `themeMode = SYSTEM`, preserving today’s follow-the-phone
  behaviour. They never see onboarding. If no account exists, the install is treated as new.
- All onboarding inputs are **staged in the ViewModel**: appearance, currency, grouping. The
  onboarding surface wraps itself in `ChiuTheme(themeMode = stagedTheme)` so the choice is
  previewed live; the app-wide theme does not change until completion.
- Finish or Skip writes `themeMode`, `defaultCurrency`, `groupingOverride`, and
  `onboardingCompleted = true` in **one DataStore edit** via
  `PreferencesRepository.completeOnboarding(...)`. No resume surface exists.
- Skip persists the staged choices, not hard defaults. Starting from a fresh install, that is
  Light / INR / Indian; choosing Dark on Welcome and skipping keeps Dark.
- If the preferences write fails, stay on Ready, show a plain retryable error, and do not
  complete. The account (if created) remains; the next launch backfills completion from it.

### Flow

1. **Welcome**
   - Forest cover only: brand mark, serif headline “Your money, in focus.”, subtitle “Private
     by design. Stays on this device.” All controls sit on paper **below** the cover, so no
     emerald button or card ever lands on forest.
   - Appearance selector on paper: three compact cards (Light / System / Dark), Light
     preselected. Selected card uses sage + emerald; unselected uses a control outline.
   - Primary: “Get started”. **Skip** top right over the forest, in cream.
2. **Currency & grouping**
   - INR / USD selection cards with symbols and names; default INR.
   - Grouping: Indian / Western, with a live sample amount that updates
     (`₹1,00,000` vs `₹100,000`) using the existing formatter.
   - Primary: “Continue”. Back + Skip.
3. **First account**
   - Name, type chips (Bank, Cash, Wallet, Credit card, Loan), opening balance.
   - Helper: “You can add more accounts later.” Inline validation, save errors surfaced.
   - Primary: “Add account”; secondary “Skip for now”. Back + Skip. The account is saved
     immediately on “Add account” through the repository; Ready shows the persisted account.
4. **Ready**
   - Sage check mark, “You’re set.” Summary chips: currency and account (or “No account yet”).
   - Primary: “Start tracking” → Home. No skip needed; this is the finish.
   - If an account exists: optional link “Add your first transaction” opens quick-add **after**
     landing Home; it does not block completion.
   - If no account exists: hide that link and show a quiet line, “Add an account from Home or
     Accounts whenever you’re ready.” Quick-add cannot save without an account.

- Progress: four dots, current one elongated. Back arrow on 2–3. All steps scroll at large
  font scales; primary actions stay reachable.
- Swipe between steps is allowed but never required; buttons are the source of truth.
- Skip persists whatever is currently staged and completes.
- Copy is plain and non-judgmental; no “boost”, “unlock”, or streak language.

### Theme wiring

- `ChiuTheme(themeMode: ThemeMode)` resolves `LIGHT → false`, `DARK → true`,
  `SYSTEM → isSystemInDarkTheme()`.
- Onboarding wraps its content in `ChiuTheme(themeMode = stagedTheme)`; the app root is not
  affected until completion.
- `MainActivity` resolves the bootstrap state before composing content: a backfill for
  existing data, otherwise onboarding, otherwise the normal app. Until resolution it uses
  Light (no dark flash).
- Settings’ Appearance card writes `themeMode`; the change is visible immediately.

## Roadmap

Insert **Phase 8.5 — Optional onboarding** into [`docs/Chiu.md`](../../../Chiu.md), between
Phase 8 (cards & loans) and Phase 9 (platform polish). The visual refresh is the design
foundation for Phase 9 and ships before onboarding.

Phase 8.5 deliverables:

- DataStore bootstrap: nullable `onboardingCompleted` / `themeMode`; new installs default to
  Light; installs that already have an account are backfilled complete with System theme.
- Four-screen flow with Skip, Back, progress, appearance preview, currency/grouping, first
  account saved on the step, and atomic preference completion.
- Settings Appearance card; immediate theme switching.
- Tests: preference defaults/backfill, staged-skip, atomic completion/failure, ViewModel
  validation and save behavior, Compose flow (skip, theme preview, currency sample, account
  success/error, Ready without account, 200% font), Settings persistence.
- Exit: a fresh install can skip in under 5 seconds and land on Home; choosing options writes
  them; the flow never reappears; existing installs never see it.

## Test plan

Domain/preferences:

- `new_install_defaults_to_light_and_onboarding_incomplete`
- `existing_install_with_an_account_is_backfilled_complete_with_system_theme`
- `existing_install_without_an_account_shows_onboarding_in_light`
- `skip_persists_staged_choices_and_completes`
- `completion_writes_theme_currency_grouping_in_one_edit`
- `failed_preferences_write_does_not_complete`

ViewModel:

- `theme_choice_previews_without_persisting`
- `skip_after_dark_choice_stays_dark`
- `currency_selection_updates_sample`
- `invalid_account_name_blocks_creation`
- `account_type_and_opening_balance_are_saved_immediately`
- `failed_account_save_does_not_advance_to_ready`

Compose:

- `welcome_skip_reaches_home`
- `appearance_selection_changes_onboarding_theme_without_restart`
- `currency_step_updates_the_sample`
- `account_step_creates_an_account_and_shows_it_in_ready`
- `ready_hides_transaction_link_without_account`
- `flow_survives_200_percent_font_scale`
- `settings_appearance_persists`

## Out of scope / deferred

- First transaction inside onboarding (opens quick-add after Home instead).
- Importing bank data, permissions, notifications, analytics.
- Multiple onboarding variants or A/B testing.
- Dark-mode redesign; only role mapping for new tokens.
- Serif anywhere outside the onboarding headline/wordmark.

## What is left to the builder

- Exact sage/forest alpha for chart fills and selected states within the measured tokens.
- Welcome illustration composition (mark, rule, type) and final onboarding copy.
- Pager animation curve and dot sizing.
- Account step layout details (chips vs dropdown) within Material 3 patterns.
- The precise point to render light/dark screenshots for review before merging.

## Visual verification

Before this work is closed:

- Render Home, Budgets, Flow, Calendar, and Settings in light and dark at 360dp.
- Render all four onboarding steps in light and dark, plus 200% font.
- Check the two-green rule on every screen: no more than one content forest surface and one
  dock pill; sage under ~20% of the viewport.
- Grayscale and 5-second tests on Home; contrast spot-check on every new pair.
