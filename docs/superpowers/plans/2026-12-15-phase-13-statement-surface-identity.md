# Phase 13 — Statement Surface & Identity Implementation Plan

> **Status:** In progress, 2026-12-15. Dock/Plan identity, plain section headings, money-row
> hierarchy, calendar readability, onboarding brand/selection/bottom-anchored CTAs, settings
> and budget flat groups, and 200% label fixes are implemented. 525 tests green, lint 0 errors /
> 29 warnings. Remaining items: full two-tier surface pass, onboarding card/loan inline fields,
> tabular/colour verification, final preview matrix and Phase 16 device checks.

**Goal:** Make Chiu read like a typeset statement from a careful clerk rather than a stack of
cards: quiet chrome, one accent, strong money hierarchy, unmistakable Chiu identity, and
calm Android behavior.

**Architecture:** Presentation-only phase. Reuse the existing Compose theme, `AmountText`,
`FloatingDock`, onboarding, calendar, and list components. No schema, dependency, permission,
or storage change.

**Tech Stack:** Kotlin, Compose Material 3, Navigation 3, Glance, Robolectric Compose tests.

**Spec:** [`docs/Chiu.md`](../../Chiu.md) Phase 13 +
[`docs/DESIGN_RECOMMENDATIONS.md`](../../DESIGN_RECOMMENDATIONS.md) §5–§6/§9.

## Global Constraints

- TDD: write the failing test first; run it and confirm the expected failure; then implement.
- Money only through `AmountText`; amounts outrank labels and stay right-aligned/tabular.
- Paper/ink carry the screen; emerald is action/focus/selection/confirmation, not decoration.
- Preserve 48dp targets, 200% font behavior, and TalkBack selected/role semantics.
- Preview-first for visual changes; no new palette or font family.
- No schema, dependency, permission, or network change.
- Keep the app buildable after every task; commit each coherent slice.

## Review Focus

- Dock at 360dp and 1.3–1.4× with every destination active; no clipped “Transactions”.
- Active-state non-colour cue at 200%; selected tab semantics survive active/inactive changes.
- Section headings without the repeated emerald tick still have enough separation.
- Money hierarchy remains clear without making prose/labels too heavy.
- Calendar heatmap passes grayscale/contrast and keeps 48dp cells.
- Onboarding brand and selection semantics are announced correctly; no lone-chip wraps.
- Body copy stays at the 14sp floor at 200% without truncating key labels.

---

### Task 1: Dock identity and statement chrome — **done**

- [x] Rename the user-facing destination **Budgets → Plan** (`dock_budgets` string; tests and
  previews).
- [x] Make the FAB the only filled primary accent; active destination uses a quiet sage/
  emerald-container tonal pill with ink content.
- [x] Replace the ambiguous `DonutLarge` Plan glyph with `StackedBarChart`; keep one icon family.
- [x] Add tab role + selected semantics to every dock destination; active destination is
  clickable and exposes a content description.
- [x] Fit Transactions/Calendar active labels at 360dp; at large text switch to icon-only plus
  a persistent dot indicator and content description.
- [x] Add active-destination previews and a 1.3× Transactions preview.
- [x] Remove the repeated emerald rule from `SectionHeading`; headings now rely on type and
  spacing.

### Task 2: Money hierarchy and type floor — **done (core)**

- [x] Add `Typography.moneyRow` (SemiBold titleMedium) and `Typography.moneyInline`
  (SemiBold bodyMedium).
- [x] Apply `moneyRow` to transaction rows, calendar day rows, account cards, dashboard
  account amounts, and ledger rows; `moneyInline` to budget spent amounts.
- [x] Raise `bodySmall` from 13sp to the 14sp body floor.
- [x] Label the ledger running balance “Bal.” and use the shared precision default.
- [ ] Verify the bundled Plex cut’s tabular figures with a visual `111111`/`666666` check.
- [ ] Remaining bodySmall multi-line usages audit (previews).

### Task 3: Everyday row/chart polish — **done (partial)**

- [x] Replace background/foreground quick-action glyphs with ledger-native minus/plus circles.
- [x] Replace the luggage tag glyph with a travel-specific glyph.
- [x] Omit duplicated category text in transaction/day/ledger support lines when the title is
  the category.
- [x] Mute the account edit pencil and detach it visually from the balance.
- [x] Show explicit `>100%` text for over-budget rows instead of silent bar clamping.
- [x] Calendar: three heat levels with stronger separation, outlined legend, tap hint, removed
  unexplained zero-spend dot, rounded ripple matching the cell, and 48dp cell target.
- [x] Allow two-line range labels and Upcoming/Coming up names at large text.

### Task 4: Chiu identity and onboarding — **in progress**

- [x] Replace the Welcome wallet glyph with the sparrow-C launcher mark + “Chiu” wordmark.
- [x] Replace the Lock lock glyph with the mark.
- [x] Add radio role/selected semantics to theme cards.
- [x] Add tests for mark presence and theme radio semantics.
- [x] Use one selection grammar with visible radio/check across Currency/Account (not just
  theme cards).
- [x] Anchor primary CTAs near the bottom safe area; content scrolls above.
- [x] Remove lone-chip wraps in grouping/account-type choices.
- [x] Unify duplicate Skip behavior on the Account step.
- [ ] Reveal credit-card cycle/due/minimum-due and loan EMI/tenure fields inline when chosen.

### Task 5: Two-tier surfaces — **not started**

- [ ] Cards only for real objects/charts/hero; settings groups and secondary sections use
  paper + whitespace + a single hairline.
- [ ] Remove nested/card-for-every-section patterns on Settings/Budgets/secondary Home.
- [x] Decide persistent-dock rule (root-only vs detail routes) and record it in `DESIGN.md`;
  add shared dock-height/bottom-inset token so snackbars do not jump.
- [x] Keep one section rule only where it marks a real ledger boundary.

### Task 6: Final verification — **not started**

- [x] Full suite and lint.
- [ ] Render every active dock destination at 360dp/1.3×/200%; onboarding/calendar previews.
- [ ] 200% matrix and TalkBack selected/role checks.
- [ ] Update Phase 13 checkboxes/progress evidence/previews and commit.
