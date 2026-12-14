# Chiu — UI Audit

Date: 2026-12-10. Scope: Dashboard, Budgets, Flow, Settings, Accounts, Transactions,
quick-add, dock. Reviewed by rendering the real screens as Compose previews at phone width
and comparing against Play-Store-grade finance apps.

## Verdict

The baseline was **functionally strong and visually prototype-grade**: hierarchy was right,
but type, surfaces, iconography, and control density read like a wireframe. The target is a
quiet, premium, scannable 4.5-star product — not decoration.

## Findings and fixes

| # | Severity | Finding | Fix |
|---|---|---|---|
| 1 | High | System Roboto gave no brand voice; labels were 11sp | Bundled **IBM Plex Sans** (3 weights, OFL), tabular numerals, 12sp label floor |
| 2 | High | Beige cards on beige background; almost no surface separation | White cards on warm paper; `surfaceVariant` reserved for tracks; 20dp card shape |
| 3 | High | Dark-mode progress tracks used `surfaceVariant == surface` → invisible | Split surface roles; tracks use `surfaceContainerHigh` |
| 4 | High | Letter badges (`BK`, `CC`, `F`) and wrong icon semantics | Single `ChiuIcons` family: real account/category/dock icons |
| 5 | High | Quick actions overflowed horizontally; fourth button clipped | Four equal icon tiles in one row |
| 6 | High | Sankey was a raw monochrome canvas with floating labels | Card framing, per-category colour, larger type, totals, data table card |
| 7 | Medium | Budget progress used Material's stop-dot indicator | Custom rounded progress bar |
| 8 | Medium | Dense inline budget metadata | Split spent/committed and goal-days into readable lines |
| 9 | Medium | Settings choices were chips — not scannable as settings | Radio cards with title + description |
| 10 | Medium | Transactions had five stacked chrome layers | Circular search, segmented type filter, compact summary |
| 11 | Medium | Dock targets were 44dp and lacked gesture-nav inset | 48dp targets + `navigationBarsPadding` |
| 12 | Medium | Home led with a generic “Home” app bar | “Your money” header + settings; month pill + segmented range |
| 13 | Low | Deprecated directional icons (RTL) | AutoMirrored back/chevron icons |
| 14 | Low | Empty states were plain text | Shared `ChiuEmptyState` with tonal icon + one action |
| 15 | Low | Generic Android robot launcher icon | Chiu ledger-stroke icon, emerald adaptive background, splash |
| 16 | Medium | Sankey was monochrome with floating labels and no frame | Card, per-category colour, 12sp labels with amounts, in/out totals, data-table card |
| 17 | Low | Empty states were plain text blocks | Shared `ChiuEmptyState` with tonal icon and one action |
| 18 | Low | Settings preview card collapsed to its content width | Full-width preview card |
| 19 | Low | Launcher/splash still template | Emerald adaptive icon and splash background |

## Verification

- `testDebugUnitTest` — **245 tests**, green (2026-12-10).
- `assembleDebug` — green; debug APK produced.
- `lintDebug` — **0 errors, 24 warnings** (dependency-update suggestions and unused legacy
  strings; no correctness findings).
- Compose previews rendered at phone width for Home, Budgets, Flow, Settings, the account
  empty state, the transaction row, and the dock. Dark variants for Home and Flow were
  reviewed after fixing the preview harness to paint the theme background; surfaces, text,
  segmented controls, progress bars, and chart links all remain legible.
- Toolchain: Gradle 9.1.0, AGP 9.0.1, JDK 21, compile/target SDK 36.

## Still recommended (Phase 9)

- Roborazzi screenshot matrix: Home/Flow/Budgets/Transactions in light, dark, empty, privacy.
- Formal contrast + grayscale audit of every chart.
- Motion pass: dock selection, sheet transitions, number changes; reduced-motion support.
- Privacy mode blurring on charts and axis labels.
- Long-content stress tests at 320dp and 200% font scale.
- Tablet/foldable layout (two-pane reports).

## Accessibility and effort audit (2026-12-14, 1.0.1 pass)

Scope: every shipped journey on a 360dp phone, counted as the minimum taps a sighted,
touch-first user needs. Typing, the biometric sensor action, and system file pickers are
listed separately. "Dock tab" means the floating dock is visible; the four dock screens
are Home, Transactions, Budgets, and Calendar.

### Tap budget

| Journey | App taps | Required input | Notes |
|---|---|---|---|
| Unlock with biometric on | 0 | biometric/device credential | Prompt fires automatically on the lock screen |
| Widget quick expense | 1 + Save | amount (category optional) | No auth prompt; closes back to the launcher after save |
| Home quick expense | 1 + Save | amount (+1 category) | Amount field auto-focuses |
| Dock FAB quick expense | 1 + Save | amount (+1 category) | Available from all four dock screens |
| Favourite/saved entry | 1 + Save | none | Amount, account, merchant, category prefilled |
| Edit from Transactions | 1 + Save | edited field | Row tap opens the sheet |
| Edit from Ledger | 1 + Save | edited field | Account is preselected |
| Edit from Calendar | 1 day + 1 row + Save | edited field | Day sheet rows are now editable |
| Delete | edit + 1 | none | Global undo snackbar |
| Filter transactions | 1 + choices + Apply | filter values | Active-filter badge shows the count |
| Set first budget | 1 tab + 1 + Save | amount/category | Existing budget: 1 row + Save |
| Add recurring bill | 4 | bill details | Home gear → Bills → add → Save; faster from a populated Home summary card |
| Add category | 4 | name/icon/colour | Home gear → Categories → add → Save; tag flow is the same |
| Export CSV | 2 + system picker | none | Re-auth required; zip is plaintext |
| Hide/reveal amounts | 1 | none | Top-bar eye on money screens |
| Change theme/widget appearance | 2 | none | Home gear → control; widget refresh is immediate |

### Findings and fixes in this pass

| # | Severity | Finding | Fix |
|---|---|---|---|
| 1 | High | Widget launch unlocked the whole app, exposing balances and navigation without authentication | Widget now opens a **quick-add-only surface** above the lock; no navigation is mounted, no biometric prompt, and the activity closes after save/dismiss |
| 2 | High | Save sat below the fold under the keyboard, so a quick expense needed a scroll or keyboard dismissal | Save/Delete moved to a sticky footer with `imePadding`; the sheet opens fully expanded; covered by a 200% font-scale test |
| 3 | High | Recurring bills were unreachable when no bills existed (the Home card only renders with rows) | Added a Bills entry in Settings → Organising |
| 4 | High | Category bars on Home opened a dialog disconnected from the transaction list; the “Uncategorized” row passed a null filter | Bars open Transactions filtered by category and the report period; uncategorized rows are no longer clickable |
| 5 | Medium | Calendar day rows were read-only | Rows now open the edit sheet |
| 6 | Medium | Delete had undo only on the Transactions screen; deleting from Calendar/Ledger was silent and unrecoverable | One global snackbar handles save confirmation and delete/undo everywhere |
| 7 | Medium | Saving a transaction gave no visible confirmation | “Transaction saved” snackbar (announced by TalkBack) |
| 8 | Medium | Lock button lost its label while authenticating | Spinner now sits beside “Unlock” instead of replacing it |
| 9 | Medium | Auto-focus opened the keyboard under TalkBack | Focus request is skipped when touch exploration is on |
| 10 | Low | Transaction row long-press had no accessibility action labels | Added “Edit transaction” / “Select transaction” click labels |

### Still recommended (not changed without design review)

- **Visible selection entry.** Bulk select/categorize is only reachable by long-press.
  Add a “Select” action in the Transactions toolbar so it has a single-pointer path
  (WCAG 2.5.1). It costs one icon of chrome.
- **Progressive disclosure in the entry sheet.** Merchant, note, tags, date, and favourite
  are optional but still take vertical space. Collapse them behind “More details” for new
  entries (expand automatically when editing or when a template fills them).
- **Category placement.** Category sits below type, classification, and account. Moving it
  directly under the amount would keep the most common classification choice above the
  keyboard.
- **Category creation inside the sheet.** A new category still requires leaving the entry
  flow. Add a “Manage categories” chip next to the category row.
- **Apply a favourite without the keyboard.** Tapping a saved chip does not dismiss the
  amount keyboard; clear focus when a template fills the form.
- **Filter-state clarity.** Filters survive dock tab switches. Add a dismissible “filtered”
  chip with a clear action so the list never looks inexplicably short.
- **Settings length.** Widget appearance, Bills, and appearance controls are below the first
  viewport. Consider a “Shortcuts” group at the top or a search field once settings grows.
- **First-bill setup.** Five taps for the first recurring bill is still the longest setup
  journey; a Home empty-state “Add recurring bill” card would cut it to two.
- **Widget at large text and narrow cells.** The 2×1 Glance card uses fixed sizes; check
  clipped labels at 200% font scale and in narrow launcher cells, and add `maxLines` if
  needed.
- **Haptics.** A success haptic on save would confirm the action without looking. Keep it
  optional and respect the system haptic setting.

### Accessibility baseline

- **Touch targets:** dock items are 48dp; quick actions are at least 78dp tall; calendar
  cells are ~48dp at 360dp width; interactive category bars are at least 48dp tall.
  Decorative heat squares are not interactive.
- **Text scaling:** onboarding and the add-transaction sheet are tested at 200%; quick
  actions reflow to two columns at 1.5× font scale and the dock hides labels but keeps
  content descriptions.
- **Screen readers:** calendar days merge date, spend, and event count into one description;
  onboarding progress dots announce “Step X of Y”; toggle rows are one large switch target
  instead of a label plus a tiny switch; chart cards pair visuals with takeaways and data
  tables; row click actions are labelled; decorative icons use `null` descriptions.
- **Colour:** category glyphs are contrast-adjusted against their tinted disc (3:1 target);
  the calendar heatmap is never the only carrier of information; privacy mode masks amounts
  app-wide.
- **Motion:** onboarding slides/fades and animates the step dots; calendar month changes
  slide/fade; chart bars animate; the dock expands the active label. Animations use Compose
  timing and therefore respect the system animator-duration scale; there are no looping or
  parallax effects.

### Device verification still required

- SQLCipher first-launch migration from a real 1.0.0 database; cold start with data.
- Keystore passphrase unwrap across reboot and WorkManager reminder runs.
- Widget quick add with biometric on/off, cold start and existing-task launch.
- TalkBack pass on Home, add sheet, Transactions, Calendar, Settings.
- 320dp width and 200% font matrix for forms other than onboarding/add sheet.

## Design rules reinforced

- One accent, one icon family, one money component.
- Cards are white blocks, not beige panels.
- A control must earn its vertical space; chrome above a list should collapse.
- Premium is type, spacing, and restraint — not gradients or shadows.
