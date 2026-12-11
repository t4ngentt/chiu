# Category & tag catalog — design

Date: 2026-12-11. Status: approved. New Phase 8.6 in
[`docs/Chiu.md`](../../../Chiu.md), executed before the rest of Phase 9.

## Intent

Make organizing feel owned by the user, not baked into the app. Categories are the primary
subdivision — expected, but optional. Tags are cross-cutting labels — optional, and rarely
used. Both are created and edited by the user, both carry an icon and a colour, and both show
up as quiet marks in the ledger so history is scannable without reading every word.

This is the Sure model (`we-promise/sure`): editable categories with a two-level hierarchy,
a curated colour palette and icon set, optional many-to-many tags, and transaction rows that
carry visual identity. Chiu keeps Sure’s structure but adds icons to tags as well.

## Goals

- A transaction may have **no category** and **zero or more tags**.
- Categories stay the expected default: entry suggests recent categories, never forces one.
- Tags become a first-class catalog with a join table, so rename and recolour update history.
- Category and tag editors share one curated icon grid and one 10-colour palette.
- Fresh installs seed **five** editable starter categories and **no** tags.
- Existing installs keep every category they have; old pipe-delimited tag text is converted to
  catalog tags with no history loss.
- Transaction list, account ledger, and calendar day sheet show category and tag marks.
- Management lives in Settings: Categories (existing) and Tags (new).

## Non-goals

- No sync, sharing, import, or cloud backup.
- No split transactions; still exactly one optional category per transaction.
- No tag hierarchy, nesting, or tag budgets.
- No arbitrary colour picker, icon upload, or emoji.
- No automatic categorisation or AI tag suggestions.
- No bulk tag edit or merge in this phase.
- No custom sort order for tags; alphabetical.

## Anti-goals

- Colour alone carrying meaning. Every mark also has a shape or a text label.
- Free text remaining the source of truth for tags.
- Deleting history when a category or tag is archived.
- Forcing a category before a transaction can be saved.
- Marks that upstage the amount. Money stays the strongest element in the row.
- Random colour assignment that changes between launches.

## Approaches considered

### Tag storage

1. **Full catalog: `tags` + `transaction_tags` + `saved_transaction_tags` (chosen).** Rename
   and recolour are one-row updates; history stays consistent; the model matches Sure.
2. **Keep `tagsCsv`, add a presentation-only tag table.** Less migration work now, but a
   rename would have to rewrite every transaction and saved template, and a delete would
   leave ghost names. ADR-0006 explicitly calls this out as the reason to promote tags.
3. **Keep CSV and only add icon/colour lookup by name.** Cheapest, but the catalog cannot be
   authoritative and two tags with the same label cannot be told apart.

### Optional category

1. **Nullable `transactions.categoryId` (chosen).** Honest: no category means no category.
   Reports get a single “Uncategorized” bucket; budgets simply cannot target it.
2. **Reserved hidden “Uncategorized” row.** Avoids a nullable column but leaks a fake row into
   management, budgets, and future features.
3. **Default to the existing “Other” category.** Older transactions stay valid, but the app
   still claims a category the user did not choose.

### Where marks go

1. **Tags under the amount (tested).** Category leading, tags stacked right below the amount.
   Clean in the global list, but in the ledger the money column already holds amount plus
   running balance; a third mark row makes it top-heavy.
2. **Marks under the subtitle (tested).** Reads as an extra line of metadata; loses the
   account/category supporting text or makes rows three lines tall.
3. **Classification left, money right (chosen).** Leading category mark; tag marks inline
   after the account/category line. The money column stays one clean anchor on every surface.
   Rendered in Compose previews in light mode and checked against the ledger row.

## Model

### Category

Unchanged shape, now fully exposed in the editor:

| Field | Rule |
|---|---|
| `id` | Stable string id; never reused. |
| `name` | Required and trimmed. Existing duplicate names are tolerated; no new uniqueness constraint. |
| `kind` | Expense or income. |
| `parentId` | Null or one level of parent; two levels total. |
| `icon` | One key from the shared catalog, or null for a text monogram. |
| `color` | One of the 10 palette hex values; required. |
| `sortOrder` | Manual ordering among siblings. |
| `archived` | Hides from pickers; history keeps it. |

Subcategories inherit the parent’s colour when created, as Sure does. Changing a parent’s
colour updates its children. A subcategory may have its own icon.

### Tag

| Field | Rule |
|---|---|
| `id` | Stable string id (UUID v7). |
| `name` | Required, trimmed, unique case-insensitive. |
| `icon` | One key from the shared catalog, or null. |
| `color` | One of the 10 palette hex values; required. |
| `archived` | Hides from pickers; history keeps it. |

Tags have no kind, no parent, and no manual order. The manager lists them alphabetically and
shows how many transactions use each one (builder call: a cheap `GROUP BY`).

### Transaction

- `categoryId: String?` — null is legal.
- `tagIds: List<String>` — resolved to `Tag` objects by the view model and row UI.
- The old `tagsCsv` column is removed in the v12 table rebuild; the CSV is only read inside
  the migration.

### Saved transactions

- `categoryId: String?` and `tagIds: List<String>`; repeating a template copies both.
- The old `tagsCsv` column is removed in the same migration.

### Join tables

- `transaction_tags(transactionId TEXT, tagId TEXT, PRIMARY KEY(transactionId, tagId))`,
  indexed by `tagId`.
- `saved_transaction_tags` mirrors it.
- No SQL foreign keys, matching the existing schema style. The repository deletes joins when
  a transaction or template is deleted and replaces them in a Room `withTransaction`.
- Data access stays simple: the repository combines the transaction flow, the link flow, and
  the active tag catalog in memory, then attaches `tagIds` / `Tag` objects to rows. Tag
  filtering remains an in-memory check, as it is today. No per-row queries.

## Icons & colours

### Icon catalog

One registry in `ui/icons`, shared by categories and tags. Keys are stable strings; icons are
Material Rounded so the app keeps one family. The picker is a 6-column grid with a “None”
choice. Suggested set (40):

| Key | Meaning | Key | Meaning |
|---|---|---|---|
| `food` | Food & drink | `groceries` | Groceries |
| `coffee` | Coffee | `dining` | Dining out |
| `home` | Home | `rent` | Rent |
| `transport` | Transport | `fuel` | Fuel |
| `flight` | Travel | `shopping` | Shopping |
| `clothing` | Clothing | `bills` | Bills |
| `utilities` | Utilities | `phone` | Phone |
| `internet` | Internet | `health` | Health |
| `fitness` | Fitness | `pharmacy` | Pharmacy |
| `entertainment` | Entertainment | `music` | Music |
| `games` | Games | `education` | Education |
| `books` | Books | `work` | Work |
| `salary` | Salary | `freelance` | Freelance |
| `interest` | Interest | `gift` | Gifts |
| `savings` | Savings | `pets` | Pets |
| `kids` | Kids | `travel` | Holidays |
| `insurance` | Insurance | `tax` | Tax |
| `fees` | Fees | `subscriptions` | Subscriptions |
| `charity` | Charity | `repairs` | Repairs |
| `personal_care` | Personal care | `other` | Other |

- `null` icon is allowed; see fallbacks below.
- The mapping from key to `ImageVector` lives in one `when`, next to the existing
  `ChiuIcons.category`.
- Builder call: the exact Material icon for each key, keeping the family consistent.

### Palette

Sure’s 10 colours, named for the picker and for accessibility copy:

| Name | Hex | Name | Hex |
|---|---|---|---|
| Amber | `#E99537` | Fern | `#4DA568` |
| Indigo | `#6471EB` | Coral | `#DB5A54` |
| Rose | `#DF4E92` | Orchid | `#C44FE9` |
| Ember | `#EB5429` | Sky | `#61C9EA` |
| Violet | `#805DEE` | Mint | `#6AD28A` |

- Colour is required; the editor preselects the next palette colour for a new entity.
- Glyphs use a contrast-adjusted tone of the swatch: darkened in light theme, lightened in
  dark theme, so the glyph clears 3:1 against its 16–22% tinted disc.
- Text fallbacks use `onSurface` text on a tinted pill with a colour dot/border, not coloured
  small text, so they clear body-text contrast.
- Because colour is always paired with an icon shape or the entity name, colour-blind users
  lose no information.

## Marks in history

One shared `CategoryMark` / `TagMark` pair, used by the transaction list, ledger, calendar
day sheet, category/tag managers, filters, and pickers.

### Row placement

- **Leading category mark:** 36dp disc, colour at 16% alpha, glyph 19dp. No icon → a one- or
  two-letter monogram in the adjusted colour. A null category uses a neutral `#737373` disc
  with a small dash glyph and reads “Uncategorized” in the supporting text.
- **Tag marks inline with the supporting line:** account · category text first, then up to
  **two** 18dp tag discs; overflow shows `+N` in `onSurfaceVariant`. No icon → a text pill
  showing the tag name (trimmed/ellipsized if very long).
- **Money column untouched:** amount (and running balance in the ledger) stay right-aligned
  with no marks below them.
- Rows without tags do not reserve blank space; rows with tags keep the same two-line height
  because the marks sit on the supporting line.
- Tags are no longer printed as `#name` text in the subtitle; the marks replace that. The full
  tag list is visible in the edit sheet and in the row’s accessibility description.

### Semantics

- The leading category mark is decorative when its name is already on the row (it always is,
  in list, ledger, calendar, and managers); no duplicate announcement.
- Tag marks carry “`<name>` tag” because tag names are not otherwise printed. Text pills
  expose their text; the description is not doubled.
- Overflow: “`N` more tags”.
- Marks are decorative for click purposes; tapping the row still opens the editor.
- Privacy mode masks money only. Category and tag marks stay visible, per the existing rule.

## Entry

- Category chips gain a leading **No category** option. Saving without a category is legal;
  the existing “choose a category” error is removed for transactions.
- Tags sit in a compact optional row below the category chips: selected tag marks, plus an
  **Add tag** action. It opens a picker sheet listing active tags with marks, and a
  **New tag** action. Creating a tag there captures name, optional icon, and colour, then
  selects it. Entering a name that already exists (case-insensitive) selects the existing
  tag instead of creating a duplicate.
- Editing a transaction that already carries an archived tag keeps that tag visible and
  selected; the picker simply stops offering it for new selections.
- Saved templates use the same category/tag controls.
- Bulk categorize still requires a real category; it cannot assign “no category”.
- The transaction sheet never auto-creates a tag from free text. The picker is the only way in.

## Management

- **Categories:** existing screen keeps the hierarchy, move up/down, archive, and parent
  picker. The add/edit sheet gains the icon grid and the new palette, with a live preview of
  the mark. Archive keeps its current “hide from entry, keep history” rule.
- **Tags:** new Settings entry under Categories. Alphabetical list with mark, name, usage
  count, and archived state. Add/edit sheet: name, optional icon, colour, live preview.
  Archive only; no hard delete. A tag used by history disappears from pickers but remains on
  old rows. Archived tags sit in a collapsed section with a **Restore** action; renaming to an
  existing name is rejected inline (no merge in this phase).
- **Filter chips:** show every tag that appears on history, including archived ones, so old
  entries stay findable. Archived tags are marked as archived in the picker only.
- **Settings order:** Categories, Tags, then the existing sections, so organizing lives
  together.

## Reports and budgets

- Category breakdowns and the Flow screen show a neutral **Uncategorized** bucket for null
  category ids; it sorts last.
- Category budgets cannot target the null bucket. Existing budgets keep working.
- Tag filters move from names to tag ids and use the tag marks in the filter chips.
- Account/ledger balances, safe-to-spend, and totals do not change because of organizing.

## Starter data

Fresh databases seed exactly five categories and no tags:

| Name | Kind | Icon | Colour |
|---|---|---|---|
| Food & Drink | Expense | `food` | Amber `#E99537` |
| Transport | Expense | `transport` | Sky `#61C9EA` |
| Bills & Utilities | Expense | `bills` | Indigo `#6471EB` |
| Shopping | Expense | `shopping` | Rose `#DF4E92` |
| Salary | Income | `salary` | Fern `#4DA568` |

- Seed only when the database is first created. Existing installs keep their current 13
  categories untouched.
- The legacy `Categories` object stays as the seed/fallback record for old ids and tests; the
  UI reads the table.
- No starter tags. Tags are opt-in; the first tag is created from the Tags screen or the
  transaction picker.

## Persistence & migration (v11 → v12)

1. Create `tags`, `transaction_tags`, and `saved_transaction_tags`.
2. **Before touching the old tables**, read every non-empty `tagsCsv` value from
   `transactions` and `saved_transactions`, split on `|`, trim, drop blanks, and dedupe
   case-insensitively. Create one tag per distinct name with a UUID v7 id, a palette colour
   cycled deterministically, and a null icon.
3. Rebuild `transactions` with `categoryId TEXT` nullable and without `tagsCsv`; copy every
   row, recreate the existing indices.
4. Rebuild `saved_transactions` the same way.
5. Insert the join rows for transactions and saved templates using the name → id map from
   step 2.
6. Export the v12 schema.
7. Existing category rows and their ids are untouched, so older transactions keep resolving.

The migration is pure Room/Kotlin; no background job and no second pass. A failed migration
must fail loudly rather than silently drop tags.

## Tests first (TDD)

Domain and data:

- `category_is_optional_on_a_transaction`
- `tagless_transaction_has_no_tag_marks`
- `starter_categories_seed_five_on_a_fresh_database`
- `existing_install_keeps_its_categories`
- `migration_v11_to_v12_converts_csv_tags_to_rows`
- `migration_v11_to_v12_preserves_saved_template_tags`
- `migration_v11_to_v12_preserves_category_ids`
- `v12_allows_a_null_category_round_trip`
- `renaming_a_tag_updates_every_transaction_row`
- `recolouring_a_tag_updates_every_transaction_row`
- `archiving_a_tag_hides_it_from_pickers_but_keeps_history`
- `archived_tags_remain_available_in_history_filters`
- `a_tag_can_be_restored`
- `renaming_a_tag_to_an_existing_name_is_rejected`
- `deleting_a_transaction_removes_its_tag_links`
- `tag_filter_uses_tag_ids`
- `uncategorized_spending_is_its_own_report_bucket`
- `category_budget_cannot_target_uncategorized`

UI:

- `category_editor_saves_icon_and_colour`
- `tag_editor_saves_icon_and_colour`
- `tag_can_be_created_from_the_transaction_picker`
- `transaction_can_be_saved_without_a_category`
- `row_shows_at_most_two_tag_marks_and_an_overflow`
- `marks_fall_back_to_text_without_an_icon`
- `tag_marks_have_content_descriptions`
- `category_mark_stays_decorative_next_to_its_name`
- `privacy_mode_leaves_category_and_tag_marks_visible`
- `transaction_rows_with_marks_render_in_light_dark_and_privacy` (Compose previews; automated
  Roborazzi matrix in Phase 9)

## Exit criteria

- Add a transaction with no category and two new tags, then find it by tag and see the marks
  in the list, ledger, and calendar.
- Rename and recolour a tag; every historical row updates without touching transactions.
- Archive a tag; it leaves the pickers and stays on history.
- A v11 database migrates with all transactions, saved templates, and tags intact.
- A fresh install starts with five categories and zero tags.
- Marks remain legible in light, dark, 200% font scale, and privacy mode.
- No screen forces a category; no screen prints `#tag` strings as the only tag display.
- ADR-0007 records the promotion of tags to tables and supersedes ADR-0006’s tag decision.
- `docs/DESIGN.md` gains the mark placement, size, colour, and fallback rules.

## Phase integration

- **Phase 8.6 — Category & tag catalog (new, before the rest of 9):** model, v12 migration,
  optional category, tags tables, icon/colour pickers, management screens, transaction
  picker, starter seed, marks in list/ledger/calendar, tests above.
- **Phase 9 — Platform polish:** the design-polish audit covers marks on dashboard category
  rows, Flow, budgets, filters, and empty states; the accessibility pass covers mark
  semantics, 48dp picker targets, and contrast; screenshots include marks in light/dark/
  privacy. Delete-all must clear the new tag tables and joins.
- **Phase 10 — Hardening & release:** verify the v11→v12 migration on a copy of a real
  database; release notes mention the new organizing model.
- **Phase 11 — Deferred backlog:** tag merge/reassign, bulk tag edit, name-based icon
  suggestions, and any future sync work on top of the join tables.

## What is left to the builder

- Exact Material icon per catalog key and the picker grid styling.
- Usage-count query and whether to show it as “Used on N”.
- Whether the inline “New tag” flow is a dialog or a bottom sheet (sheet preferred for
  keyboard space).
- Monogram rule for icon-less categories (first letter, or two initials when the name has
  two words).
- The precise contrast adjustment function for glyph tones, validated by a unit test.
