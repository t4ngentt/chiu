# Category & Tag Catalog Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development
> (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use
> checkbox (`- [ ]`) syntax for tracking.

**Goal:** Make categories optional and user-owned, promote tags to a first-class catalog with
icons and colours, migrate the existing ledger without losing tags, and show category/tag marks
in transaction history.

**Architecture:** Room v12 adds `tags`, `transaction_tags`, and `saved_transaction_tags`, makes
`transactions.categoryId` nullable, and drops the CSV columns. Domain models move to
`categoryId: String?` + `tagIds: List<String>`. Repositories attach tag ids by combining flows;
view models resolve them to `Tag` objects. One shared icon grid, palette, and mark component
serves management, entry, and history.

**Tech Stack:** Kotlin, Jetpack Compose, Hilt, Room 2.8.5, DataStore, Robolectric, Roborazzi,
Gradle 9.1.0, AGP 9.0.1, JDK 21, compileSdk 36.

**Spec:** [`docs/superpowers/specs/2026-12-11-category-tag-catalog-design.md`](../specs/2026-12-11-category-tag-catalog-design.md)

## Global Constraints

- Local-only app: no network, sync, telemetry, or cloud calls.
- `minSdk 26`, `compileSdk`/`targetSdk` 36, AGP 9.0.1, Gradle 9.1.0, JDK 21.
- Room schema goes from **11 to 12**; export the schema and add `MIGRATION_11_12`.
- IDs are stable strings; new entity ids use `UuidV7.generate()`.
- One optional category per transaction; zero or more tags. Never force a category.
- Tag definitions come only from the catalog; no free-text tags.
- Icons are Material Rounded; colours come from the fixed 10-colour palette.
- Privacy mode masks money only; category/tag marks stay visible.
- Money still renders only through `AmountText`.
- Conventional Commits; one commit per task; run `source scripts/dev-env.sh` before Gradle.
- Every new directory gets a README; every behavior change gets a failing test first.

## Review Focus

These are the five failure modes most likely to hurt a real user; each has a test in the task
that owns the code.

1. **v11 migration with real data.** A real database has transactions, saved templates, and
   pipe-delimited tags; after upgrade every row and tag link must survive, category ids must be
   preserved, and the new nullable column must accept a null category. Owned by Task 2.
2. **Uncategorized money disappearing from reports.** Null-category spending must appear in one
   “Uncategorized” bucket in the dashboard and Flow, not crash or vanish. Owned by Task 7.
3. **Tag rename/archive lifecycle.** Renaming or recolouring must update every historical row;
   archiving must hide a tag from pickers while keeping it on history and in filters. Owned by
   Tasks 2, 4, and 6.
4. **Entry without a category or tags, and repeating a template.** Saving must work with both
   empty, and a repeated saved template must carry its category and tags. Owned by Tasks 2 and 5.
5. **Marks when the icon is missing, TalkBack is on, or privacy is on.** Text fallback must be
   legible, tag marks must be announced, and privacy must not hide the marks. Owned by Task 1
   and Task 6.

---

### Task 1: Tag model, icon catalog, palette, and mark primitives

**Files:**
- Create: `app/src/main/kotlin/com/chiu/finance/domain/tag/Tag.kt`
- Create: `app/src/main/kotlin/com/chiu/finance/domain/tag/TagRepository.kt`
- Create: `app/src/main/kotlin/com/chiu/finance/domain/tag/TagPalette.kt`
- Create: `app/src/main/kotlin/com/chiu/finance/domain/tag/README.md`
- Create: `app/src/main/kotlin/com/chiu/finance/ui/icons/IconCatalog.kt`
- Create: `app/src/main/kotlin/com/chiu/finance/ui/theme/MarkColors.kt`
- Create: `app/src/main/kotlin/com/chiu/finance/ui/components/Marks.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/icons/ChiuIcons.kt`
- Modify: `app/src/main/res/values/strings.xml`
- Test: `app/src/test/kotlin/com/chiu/finance/domain/tag/TagTest.kt`
- Test: `app/src/test/kotlin/com/chiu/finance/ui/icons/IconCatalogTest.kt`
- Test: `app/src/test/kotlin/com/chiu/finance/ui/theme/MarkColorsTest.kt`
- Test: `app/src/test/kotlin/com/chiu/finance/ui/components/MarksTest.kt`

**Interfaces:**
- Produces:
  ```kotlin
  data class Tag(
    val id: String,
    val name: String,
    val icon: String? = null,
    val color: String = "#5B616B",
    val archived: Boolean = false,
  )

  interface TagRepository {
    fun observeAll(): Flow<List<Tag>>
    fun observeActive(): Flow<List<Tag>>
    fun observeUsageCounts(): Flow<Map<String, Int>>
    suspend fun getById(id: String): Tag?
    suspend fun save(tag: Tag)
    suspend fun archive(id: String)
    suspend fun restore(id: String)
  }

  object TagPalette {
    val colors: List<String>
    fun colorAt(index: Int): String
  }

  data class IconChoice(val key: String, val labelRes: Int)
  val CategoryIconChoices: List<IconChoice>

  fun markGlyphColor(hex: String, darkTheme: Boolean): Color
  fun markDiscColor(hex: String): Color

  @Composable fun CategoryMark(category: Category?, modifier: Modifier = Modifier, size: Dp = 36.dp)
  @Composable fun TagMark(tag: Tag, modifier: Modifier = Modifier, size: Dp = 18.dp)
  @Composable fun TagMarksRow(tags: List<Tag>, modifier: Modifier = Modifier, maxVisible: Int = 2)
  ```
- `ChiuIcons.category(key)` maps every `IconChoice.key`; unknown keys fall back to
  `Icons.Rounded.Category`.

- [ ] **Step 1: Write the failing domain tests**

`TagTest`: a blank id/name throws; defaults are `icon = null`, `color = "#5B616B"`,
`archived = false`; `TagPalette.colors` has exactly the 10 spec hex values in order; `colorAt`
cycles (`colorAt(10) == colors[0]`, `colorAt(11) == colors[1]`).

- [ ] **Step 2: Run the domain tests and verify they fail**

Run: `./gradlew testDebugUnitTest --tests "com.chiu.finance.domain.tag.TagTest"`
Expected: FAIL — `Tag` and `TagPalette` unresolved.

- [ ] **Step 3: Implement `Tag`, `TagRepository`, `TagPalette`, and the README**

`TagPalette` owns the 10 hex strings (`#E99537`, `#4DA568`, `#6471EB`, `#DB5A54`, `#DF4E92`,
`#C44FE9`, `#EB5429`, `#61C9EA`, `#805DEE`, `#6AD28A`). No Android imports in `domain/tag`.

- [ ] **Step 4: Write the failing icon/palette/mark tests**

`IconCatalogTest`: 40 unique keys; every key maps to an `ImageVector`; the five starter keys
(`food`, `transport`, `bills`, `shopping`, `salary`) are present.

`MarkColorsTest`: for all 10 colours, `contrast(markGlyphColor(hex, dark), markDiscColor(hex)
.compositeOver(background(dark))) >= 3.0` for both themes. `background(false)` is `#FAF9F6`,
`background(true)` is `#101512`.

`MarksTest` (Robolectric, Compose):
- an icon-less `TagMark(Tag("t", "trip", icon = null, color = "#61C9EA"))` shows the text “trip”
  and has content description “trip tag”;
- an icon-less `CategoryMark(Category("c", "Food", EXPENSE, icon = null))` shows the monogram
  “F” and no content description;
- `TagMarksRow` with four tags renders two marks plus “+2”;
- wrapping in `LocalPrivacy` true still renders the marks.

- [ ] **Step 5: Run the new tests and verify they fail**

Run:
`./gradlew testDebugUnitTest --tests "com.chiu.finance.ui.icons.IconCatalogTest" --tests "com.chiu.finance.ui.theme.MarkColorsTest" --tests "com.chiu.finance.ui.components.MarksTest"`
Expected: FAIL — unresolved references.

- [ ] **Step 6: Implement the icon catalog, palette colours, and marks**

Extend `ChiuIcons.category` with the 40 spec keys. `IconChoice.labelRes` points at new string
resources (icon labels, palette names, “No icon”, “+%1$d”). `MarkColors` adjusts the glyph tone
by lerping toward black in light theme and white in dark theme; discs are the raw colour at 16%
alpha. `CategoryMark` uses a monogram (first letter of the first two words) when `icon == null`
and a neutral disc + dash for `category == null`. `TagMark` uses a tinted text pill when the icon
is null. All marks are fixed-size and never opt into text scaling.

- [ ] **Step 7: Run the tests and the module compile**

Run:
`./gradlew testDebugUnitTest --tests "com.chiu.finance.domain.tag.TagTest" --tests "com.chiu.finance.ui.icons.IconCatalogTest" --tests "com.chiu.finance.ui.theme.MarkColorsTest" --tests "com.chiu.finance.ui.components.MarksTest"`
Expected: PASS.

- [ ] **Step 8: Commit**

```bash
git add app/src/main/kotlin/com/chiu/finance/domain/tag \
  app/src/main/kotlin/com/chiu/finance/ui/icons \
  app/src/main/kotlin/com/chiu/finance/ui/theme/MarkColors.kt \
  app/src/main/kotlin/com/chiu/finance/ui/components/Marks.kt \
  app/src/main/res/values/strings.xml \
  app/src/test/kotlin/com/chiu/finance/domain/tag \
  app/src/test/kotlin/com/chiu/finance/ui/icons \
  app/src/test/kotlin/com/chiu/finance/ui/theme \
  app/src/test/kotlin/com/chiu/finance/ui/components/MarksTest.kt
git commit -m "feat(tags): add tag model, icon catalog, and marks"
```

---

### Task 2: Schema v12, tag persistence, optional category, and consumers

This is the migration task. It ends with the app compiling and the existing unit tests updated to
the new model, before any new picker or history UI is added.

**Files:**
- Create: `app/src/main/kotlin/com/chiu/finance/data/tag/TagEntity.kt`
- Create: `app/src/main/kotlin/com/chiu/finance/data/tag/TagDao.kt`
- Create: `app/src/main/kotlin/com/chiu/finance/data/tag/RoomTagRepository.kt`
- Create: `app/src/main/kotlin/com/chiu/finance/data/tag/TransactionTagEntity.kt`
- Create: `app/src/main/kotlin/com/chiu/finance/data/tag/TransactionTagDao.kt`
- Create: `app/src/main/kotlin/com/chiu/finance/data/tag/SavedTransactionTagEntity.kt`
- Create: `app/src/main/kotlin/com/chiu/finance/data/tag/SavedTransactionTagDao.kt`
- Create: `app/src/main/kotlin/com/chiu/finance/data/tag/README.md`
- Create: `app/src/main/kotlin/com/chiu/finance/domain/category/StarterCategories.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/domain/account/Transaction.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/domain/saved/SavedTransaction.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/data/transaction/TransactionEntity.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/data/transaction/TransactionEntityMapper.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/data/transaction/TransactionDao.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/data/transaction/RoomTransactionRepository.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/data/saved/SavedTransactionEntity.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/data/saved/SavedTransactionEntityMapper.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/data/saved/SavedTransactionDao.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/data/saved/RoomSavedTransactionRepository.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/data/ChiuDatabase.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/di/DatabaseModule.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/di/RepositoryModule.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/transactions/AddTransactionUiState.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/transactions/AddTransactionViewModel.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/transactions/AddTransactionSheet.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/transactions/AddTransactionHost.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/transactions/TransactionsUiState.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/transactions/TransactionsViewModel.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/transactions/TransactionsScreen.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/ledger/LedgerUiState.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/ledger/LedgerViewModel.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/ledger/LedgerScreen.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/calendar/CalendarViewModel.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/calendar/CalendarScreen.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/domain/report/ReportModels.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/domain/report/ReportCalculator.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/domain/report/FlowCalculator.kt`
- Modify: `app/src/test/kotlin/com/chiu/finance/testing/FakeTransactionRepository.kt`
- Modify: `app/src/test/kotlin/com/chiu/finance/testing/FakeSavedTransactionRepository.kt`
- Create: `app/src/test/kotlin/com/chiu/finance/testing/FakeTagRepository.kt`
- Create: `app/src/test/kotlin/com/chiu/finance/data/ChiuDatabaseMigrationTest.kt`
- Test: `app/src/test/kotlin/com/chiu/finance/domain/account/TransactionTest.kt`
- Test: `app/src/test/kotlin/com/chiu/finance/domain/saved/SavedTransactionTest.kt`
- Test: `app/src/test/kotlin/com/chiu/finance/data/transaction/TransactionEntityMapperTest.kt`
- Test: `app/src/test/kotlin/com/chiu/finance/data/saved/SavedTransactionEntityMapperTest.kt`
- Test: `app/src/test/kotlin/com/chiu/finance/data/tag/RoomTagRepositoryTest.kt`
- Test: `app/src/test/kotlin/com/chiu/finance/ui/transactions/TransactionsViewModelTest.kt`

**Interfaces:**
- Consumes: `Tag`, `TagRepository`, `TagPalette` from Task 1.
- Produces:
  ```kotlin
  data class Transaction(
    val id: String,
    val accountId: String,
    val categoryId: String? = null,
    val amountMinorUnits: Long,
    val type: TransactionType,
    val date: LocalDate,
    val note: String? = null,
    val merchant: String? = null,
    val transferGroupId: String? = null,
    val tagIds: List<String> = emptyList(),
    val spendClass: SpendClass = SpendClass.SPEND,
  )

  data class SavedTransaction(
    val id: String,
    val label: String,
    val accountId: String,
    val categoryId: String? = null,
    val amountMinorUnits: Long,
    val type: TransactionType,
    val merchant: String? = null,
    val note: String? = null,
    val sortOrder: Int = 0,
    val tagIds: List<String> = emptyList(),
  )
  ```
- Entities: `tags(id, name, icon, color, archived)`,
  `transaction_tags(transactionId, tagId)`, `saved_transaction_tags(savedTransactionId, tagId)`.
- `TransactionRepository` signatures stay as today; the models carry `tagIds`.
- `TagRepository` is bound to `RoomTagRepository`.
- `TransactionRowUi`, `LedgerRowUi`, and `CalendarRow` gain `tags: List<Tag>`; the UI keeps
  printing tag names for now, the mark pass comes in Task 6.

- [ ] **Step 1: Write the failing domain tests**

- `TransactionTest.category_is_optional` constructs `Transaction(categoryId = null, ...)` and
  asserts it succeeds; `blank_category_id_is_rejected` expects `IllegalArgumentException`.
- `tag_ids_must_not_repeat_or_be_blank`.
- `SavedTransactionTest` mirrors both rules.
- `TransactionEntityMapperTest` round-trips `tagIds` (the entity no longer owns tags; the mapper
  takes `tagIds: List<String>`).
- `TransactionsViewModelTest` changes tag fixtures from names to ids and asserts the filter uses
  the id.

- [ ] **Step 2: Run the domain tests and verify they fail**

Run:
`./gradlew testDebugUnitTest --tests "com.chiu.finance.domain.account.TransactionTest" --tests "com.chiu.finance.domain.saved.SavedTransactionTest" --tests "com.chiu.finance.data.transaction.TransactionEntityMapperTest" --tests "com.chiu.finance.data.saved.SavedTransactionEntityMapperTest"`
Expected: FAIL — `tagIds`, nullable `categoryId`, and new mapper signatures unresolved.

- [ ] **Step 3: Implement the domain change and mappers**

`Transaction` requires `categoryId` to be non-blank when present; `tagIds` must be non-blank and
distinct. `toDomain(tagIds: List<String>)` / `toEntity()` no longer read or write tags. Do the
same for saved templates. Remove the `CategoryRequired` error from `AddTransactionError`.

- [ ] **Step 4: Write the failing migration and repository tests**

`ChiuDatabaseMigrationTest` (Robolectric, `MigrationTestHelper`):
- create a v11 database; insert two categories, three transactions (one with `tagsCsv =
  "work|reimbursable"`, one with empty tags, one with a null merchant), and a saved template
  with `tagsCsv = "work"`;
- run `MIGRATION_11_12` and validate the schema;
- assert transactions survive with `categoryId` intact, the tagged row has two `transaction_tags`
  rows, the saved template has one, and no `tagsCsv` column remains;
- after migration, insert and read a transaction with `categoryId = null` to prove the rebuilt
  table accepts it (`v12_allows_a_null_category_round_trip`);
- `fresh_database_seeds_five_starter_categories`: open an in-memory `ChiuDatabase` with
  `SEED_CALLBACK`, assert exactly the five names from the spec.
- `RoomTagRepositoryTest`: save, archive, restore, and observe counts after inserting links.
- `saving_a_transaction_replaces_its_tag_links`; `deleting_a_transaction_removes_its_tag_links`;
  `saving_a_saved_template_replaces_its_tag_links`;
  `renaming_a_tag_updates_every_history_row`; `recolouring_a_tag_updates_every_history_row`;
  `migration_v11_to_v12_leaves_existing_categories_untouched`.

- [ ] **Step 5: Run the tests and verify they fail**

Run:
`./gradlew testDebugUnitTest --tests "com.chiu.finance.data.ChiuDatabaseMigrationTest" --tests "com.chiu.finance.data.tag.RoomTagRepositoryTest"`
Expected: FAIL — tables, DAOs, migration, and repository missing.

- [ ] **Step 6: Implement the tag tables, DAOs, DB v12, and starter seed**

- Add the three entities to `@Database(entities = [...], version = 12)` and expose
  `tagDao()`, `transactionTagDao()`, `savedTransactionTagDao()`.
- `TagDao`: observe all/active ordered by `archived ASC, name COLLATE NOCASE`, usage counts from
  `transaction_tags`, `setArchived(id, Boolean)`, `upsert`.
- `TransactionTagDao`: observe all, `tagIdsFor(transactionId)`, `insertAll`,
  `deleteForTransaction`, `deleteForTag`.
- `MIGRATION_11_12`:
  1. create `tags` + indices, `transaction_tags` + indices, `saved_transaction_tags` + indices;
  2. read `tagsCsv` from the old transactions and saved templates into memory and build a
     case-insensitive name → tag id map, creating tags with `UuidV7.generate()` and
     `TagPalette.colorAt(index)`;
  3. rebuild `transactions` with `categoryId TEXT` nullable and no `tagsCsv`, copying all other
     columns, then recreate the three indices;
  4. rebuild `saved_transactions` the same way;
  5. insert the link rows.
- `StarterCategories` holds the five spec categories. Add `seedLegacyCategories` (used by
  `MIGRATION_4_5`) and `seedStarterCategories` (used by `SEED_CALLBACK`). Do not reseed in
  `MIGRATION_11_12`.
- Add `MIGRATION_11_12` to `DatabaseModule` and the tag DAO providers; bind `TagRepository`.

- [ ] **Step 7: Write the failing repository/flow tests**

`RoomTransactionRepository`:
- observing all attaches `tagIds` from the link table;
- `save` replaces old links atomically;
- `delete` removes links;
- `observeForAccount` does the same for the filtered query.
- Saved repository mirrors it.
- `RoomTagRepository` usage counts reflect links and archived tags are still observed by
  `observeAll`.

- [ ] **Step 8: Implement the repositories and fakes**

`RoomTransactionRepository` injects `TransactionDao`, `TransactionTagDao`, and `ChiuDatabase`;
use `db.withTransaction` for save/delete. Combine transaction rows with link rows and attach
`tagIds`. `RoomSavedTransactionRepository` mirrors it. `FakeTransactionRepository` and
`FakeSavedTransactionRepository` store `tagIds`; `FakeTagRepository` keeps a `MutableStateFlow`
catalog and counts.

- [ ] **Step 9: Do the mechanical consumer updates so the app compiles**

- `AddTransactionForm`: replace `tagsInput: String` with `tagIds: List<String>`; remove
  `parseTags`; `openEdit` copies `transaction.tagIds`; `save` passes `tagIds`; favourite templates
  copy `tagIds`; remove the `CategoryRequired` guard and set `categoryId = null` on a new entry.
- `AddTransactionSheet`/`Host`: remove the free-text tag field and tag suggestion chips for now;
  the picker arrives in Task 5. Keep the form saveable with no tags.
- `TransactionsViewModel`: inject `TagRepository`, combine the catalog, map `transaction.tagIds`
  to `List<Tag>` on `TransactionRowUi`, store the filter as a tag id, and derive
  `availableTags` from tags used by transactions (including archived).
- `TransactionsScreen`: filter chips use `tag.id` and `tag.name`; the row subtitle may keep
  `#name` text until Task 6.
- `LedgerViewModel`/`CalendarViewModel`: combine the catalog and attach `tags` to rows; rows may
  keep text for now.
- `ReportModels.CategoryTotal.categoryId` becomes `String?`; `FlowCalculator.node` accepts a
  nullable category id and uses the sentinel `"__uncategorized__"` for node ids. Update the
  dashboard preview fixtures.
- Update every test constructor and fake to `categoryId = null` / `tagIds = listOf(...)`.

- [ ] **Step 10: Run the full unit suite**

Run: `./gradlew testDebugUnitTest`
Expected: PASS, including the migration tests.

- [ ] **Step 11: Commit**

```bash
git add app/src/main/kotlin app/src/test/kotlin app/schemas
git commit -m "feat(data): promote tags and make categories optional"
```

---

### Task 3: Category editor — icon grid and palette

**Files:**
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/categories/CategoryUiState.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/categories/CategoryViewModel.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/categories/CategoryScreen.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/categories/README.md`
- Modify: `app/src/main/res/values/strings.xml`
- Test: `app/src/test/kotlin/com/chiu/finance/ui/categories/CategoryViewModelTest.kt`
- Test: `app/src/test/kotlin/com/chiu/finance/ui/categories/CategoryScreenTest.kt`

**Interfaces:**
- Consumes: `CategoryIconChoices`, `TagPalette`, `CategoryMark` from Task 1.
- Produces: `CategoryFormState.icon: String?` (default null), `CategoryViewModel.onIconChange(icon: String?)`.

- [ ] **Step 1: Write the failing ViewModel test**

`editing_a_category_saves_its_icon`: start an edit, call `onIconChange("coffee")`, save, assert
the saved `Category.icon == "coffee"`. `a_new_category_defaults_to_no_icon`.
`choosing_a_palette_colour_saves_the_hex`.

- [ ] **Step 2: Run it and verify it fails**

Run: `./gradlew testDebugUnitTest --tests "com.chiu.finance.ui.categories.CategoryViewModelTest"`
Expected: FAIL — `onIconChange` missing.

- [ ] **Step 3: Implement the ViewModel/form changes**

Change `icon` to `String?`, default null. `startEdit` uses `category.icon` (no “other” default).
Add `onIconChange`. Keep `onColorChange`.

- [ ] **Step 4: Replace the colour row and add the icon grid**

Use the shared 10-colour palette (selected state: ring + check) and the 40-icon grid with a
“None” cell. Render a live `CategoryMark` preview above the grids using the current form values.
Keep the existing parent/kind/name fields, archive, and move controls.

- [ ] **Step 5: Add the screen test**

`category_editor_shows_a_live_mark_preview` opens the add sheet and asserts the preview mark and
the “None” icon cell exist; choosing “Coffee” and saving produces `icon = "coffee"`.

- [ ] **Step 6: Run the tests and the full suite**

Run:
`./gradlew testDebugUnitTest --tests "com.chiu.finance.ui.categories.CategoryViewModelTest" --tests "com.chiu.finance.ui.categories.CategoryScreenTest"`
then `./gradlew testDebugUnitTest`. Expected: PASS.

- [ ] **Step 7: Commit**

```bash
git add app/src/main/kotlin/com/chiu/finance/ui/categories app/src/test/kotlin/com/chiu/finance/ui/categories app/src/main/res/values/strings.xml
git commit -m "feat(categories): pick icons and palette colours"
```

---

### Task 4: Tag manager and Settings entry

**Files:**
- Create: `app/src/main/kotlin/com/chiu/finance/ui/tags/TagUiState.kt`
- Create: `app/src/main/kotlin/com/chiu/finance/ui/tags/TagViewModel.kt`
- Create: `app/src/main/kotlin/com/chiu/finance/ui/tags/TagScreen.kt`
- Create: `app/src/main/kotlin/com/chiu/finance/ui/tags/README.md`
- Create: `app/src/main/kotlin/com/chiu/finance/ui/tags/TagEditorSheet.kt` (reused by Task 5)
- Modify: `app/src/main/kotlin/com/chiu/finance/NavigationKeys.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/Navigation.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/settings/SettingsScreen.kt`
- Modify: `app/src/main/res/values/strings.xml`
- Test: `app/src/test/kotlin/com/chiu/finance/ui/tags/TagViewModelTest.kt`
- Test: `app/src/test/kotlin/com/chiu/finance/ui/tags/TagScreenTest.kt`
- Test: `app/src/test/kotlin/com/chiu/finance/ui/settings/SettingsScreenTest.kt`

**Interfaces:**
- Consumes: `Tag`, `TagRepository`, `TagPalette`, `CategoryIconChoices`, `TagMark`.
- Produces:
  ```kotlin
  data class TagRowUi(val tag: Tag, val usageCount: Int)
  data class TagFormState(
    val tagId: String? = null,
    val name: String = "",
    val icon: String? = null,
    val color: String = TagPalette.colors.first(),
    val isSaving: Boolean = false,
    val error: TagFormError? = null,
  )
  enum class TagFormError { NameRequired, DuplicateName, SaveFailed }
  ```
- `TagEditorSheet(state, onNameChange, onIconChange, onColorChange, onSave, onDismiss)` is the
  shared editor; Task 5 reuses it.

- [ ] **Step 1: Write the failing ViewModel tests**

`tag_is_created_with_name_icon_and_colour`; `blank_name_is_rejected`;
`duplicate_name_is_rejected_case_insensitively`; `rename_collision_is_rejected`;
`archive_and_restore_delegate_to_the_repository`; `usage_counts_reach_the_rows`.

- [ ] **Step 2: Run them and verify they fail**

Run: `./gradlew testDebugUnitTest --tests "com.chiu.finance.ui.tags.TagViewModelTest"`
Expected: FAIL — classes missing.

- [ ] **Step 3: Implement the ViewModel and editor sheet**

The ViewModel observes `observeAll()` and `observeUsageCounts()`, builds
`TagUiState.Content(active, archived)`, validates names against the whole catalog
(case-insensitive), and saves UUID v7 ids for new tags. The editor sheet contains name, the
shared icon grid with “None”, the shared palette, and a live `TagMark` preview.

- [ ] **Step 4: Build the Tags screen and navigation**

Settings gets a second organizing card, **Tags**, below Categories. `TagScreen` lists active tags
alphabetically with mark, name, and “Used on N transactions”, plus a collapsible Archived section
with Restore. Add `NavigationKeys.TagsSettings`, the NavDisplay entry, and the `onOpenTags`
callback through `SettingsScreen`/`SettingsContent`.

- [ ] **Step 5: Write the screen and navigation tests**

`tags_screen_creates_a_tag`; `archived_tag_can_be_restored`; `settings_opens_tags`.
Use `SettingsViewModel` + `TagViewModel` with fakes.

- [ ] **Step 6: Run the tests and full suite**

Run:
`./gradlew testDebugUnitTest --tests "com.chiu.finance.ui.tags.TagViewModelTest" --tests "com.chiu.finance.ui.tags.TagScreenTest" --tests "com.chiu.finance.ui.settings.SettingsScreenTest"`
then `./gradlew testDebugUnitTest`. Expected: PASS.

- [ ] **Step 7: Commit**

```bash
git add app/src/main/kotlin/com/chiu/finance/ui/tags app/src/test/kotlin/com/chiu/finance/ui/tags \
  app/src/main/kotlin/com/chiu/finance/Navigation.kt app/src/main/kotlin/com/chiu/finance/NavigationKeys.kt \
  app/src/main/kotlin/com/chiu/finance/ui/settings app/src/test/kotlin/com/chiu/finance/ui/settings \
  app/src/main/res/values/strings.xml
git commit -m "feat(tags): add tag management"
```

---

### Task 5: Optional category entry, tag picker, and saved templates

**Files:**
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/transactions/AddTransactionUiState.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/transactions/AddTransactionViewModel.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/transactions/AddTransactionSheet.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/transactions/AddTransactionHost.kt`
- Create: `app/src/main/kotlin/com/chiu/finance/ui/tags/TagPickerSheet.kt`
- Modify: `app/src/main/res/values/strings.xml`
- Test: `app/src/test/kotlin/com/chiu/finance/ui/transactions/AddTransactionViewModelTest.kt`
- Test: `app/src/test/kotlin/com/chiu/finance/ui/transactions/AddTransactionSheetTest.kt`
- Test: `app/src/test/kotlin/com/chiu/finance/ui/transactions/AddTransactionHostTest.kt`

**Interfaces:**
- Consumes: `Tag`, `TagRepository`, `TagEditorSheet`, `TagMark`.
- Produces:
  ```kotlin
  // AddTransactionViewModel
  val tags: StateFlow<List<Tag>>
  fun onCategoryChange(categoryId: String?)
  fun onTagToggle(tagId: String)
  fun createTag(name: String, icon: String?, color: String)
  ```
- `createTag` saves a new `Tag` and adds its id to the form. The picker selects an existing tag
  when the typed name matches case-insensitively; it never auto-creates from the text field.

- [ ] **Step 1: Write the failing ViewModel tests**

- `a_transaction_saves_without_a_category` (repository receives `categoryId = null`).
- `editing_a_transaction_keeps_its_category_and_tags`.
- `toggling_a_tag_adds_and_removes_its_id`.
- `creating_a_tag_selects_it`.
- `repeating_a_saved_template_copies_category_and_tags`.
- `a_favourite_saves_with_the_selected_tags`.

- [ ] **Step 2: Run them and verify they fail**

Run: `./gradlew testDebugUnitTest --tests "com.chiu.finance.ui.transactions.AddTransactionViewModelTest"`
Expected: FAIL — methods missing.

- [ ] **Step 3: Implement the ViewModel**

Remove the `CategoryRequired` guard. New entries start with `categoryId = null`; switching type
keeps a category only when its kind still matches, otherwise null. Add the `tags` flow from
`TagRepository.observeActive()`, `onTagToggle`, and `createTag` (UUID v7, repository save,
select). `save` and the favourite path pass `tagIds`.

- [ ] **Step 4: Build the category and tag controls**

Category chips: a leading **No category** chip (selected when null), then the visible categories.
Tag row: selected `TagMark` chips, an **Add tag** action that opens `TagPickerSheet`, and a
label “Tags (optional)”. The picker lists active tags with marks and selected state, offers
search when there are more than 8, and a **New tag** action that opens `TagEditorSheet`; on save
it calls `createTag`. The sheet must remain usable with zero tags.

- [ ] **Step 5: Write the sheet/host tests**

`transaction_can_be_saved_without_a_category` (clear selection, save, repository sees null);
`tag_picker_offers_active_tags_and_hides_archived`;
`tag_picker_creates_and_selects_a_new_tag`;
`selected_tags_render_as_marks`.

- [ ] **Step 6: Run the tests and full suite**

Run:
`./gradlew testDebugUnitTest --tests "com.chiu.finance.ui.transactions.AddTransactionViewModelTest" --tests "com.chiu.finance.ui.transactions.AddTransactionSheetTest" --tests "com.chiu.finance.ui.transactions.AddTransactionHostTest"`
then `./gradlew testDebugUnitTest`. Expected: PASS.

- [ ] **Step 7: Commit**

```bash
git add app/src/main/kotlin/com/chiu/finance/ui/transactions app/src/main/kotlin/com/chiu/finance/ui/tags \
  app/src/test/kotlin/com/chiu/finance/ui/transactions app/src/main/res/values/strings.xml
git commit -m "feat(transactions): add optional categories and tag picker"
```

---

### Task 6: Marks in history and tag filters

**Files:**
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/transactions/TransactionsUiState.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/transactions/TransactionsScreen.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/ledger/LedgerUiState.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/ledger/LedgerScreen.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/calendar/CalendarScreen.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/transactions/TransactionsViewModel.kt`
- Test: `app/src/test/kotlin/com/chiu/finance/ui/transactions/TransactionsScreenTest.kt`
- Test: `app/src/test/kotlin/com/chiu/finance/ui/ledger/LedgerScreenTest.kt`
- Test: `app/src/test/kotlin/com/chiu/finance/ui/calendar/CalendarScreenTest.kt`

**Interfaces:**
- Consumes: `CategoryMark`, `TagMarksRow`, `TagMark`.
- Produces: no new public API; row composables change layout only.
- Row placement: leading `CategoryMark`; supporting line = account · category `Text` (weight
  `1f, fill = false`) then `TagMarksRow(row.tags)`; the money column is untouched. Ledger uses
  the category name as its supporting text; calendar uses account · category.

- [ ] **Step 1: Write the failing UI tests**

- `transaction_row_shows_a_category_mark_and_tag_marks`: render a row with Food and two tags;
  assert the category content description/name, two tag marks, and no `#work` text.
- `transaction_row_overflow_shows_plus_two`: four tags render two marks and “+2”.
- `transaction_row_without_tags_keeps_two_lines` (assert no `+0` or empty mark row).
- `ledger_row_shows_marks_next_to_classification`.
- `calendar_row_shows_marks_next_to_classification`.
- `privacy_mode_leaves_row_marks_visible`.
- `tag_filter_uses_catalog_marks_and_ids`: the chips show marks and filter by id; an archived
  tag used by history is present.

- [ ] **Step 2: Run them and verify they fail**

Run:
`./gradlew testDebugUnitTest --tests "com.chiu.finance.ui.transactions.TransactionsScreenTest" --tests "com.chiu.finance.ui.ledger.LedgerScreenTest" --tests "com.chiu.finance.ui.calendar.CalendarScreenTest"`
Expected: FAIL — marks and `+N` missing.

- [ ] **Step 3: Implement the row layouts**

Replace the sage/primary leading box in transaction rows and calendar rows with
`CategoryMark`; add `CategoryMark` to the ledger row. Build the supporting line as a `Row`:
category text, then `TagMarksRow`; remove the `#tag` string from the transaction subtitle. Keep
the supporting line at one line with ellipsis; marks never wrap. Amount/running balance stay
right-aligned and must not gain a mark row.

- [ ] **Step 4: Update filter chips**

Use `tag.id` for selection and `tag.name` for the label, with a 16dp `TagMark` leading. Derive
the chip list from tags used by at least one transaction, including archived tags. “All tags”
stays first.

- [ ] **Step 5: Run the UI tests and render the previews**

Run:
`./gradlew testDebugUnitTest --tests "com.chiu.finance.ui.transactions.TransactionsScreenTest" --tests "com.chiu.finance.ui.ledger.LedgerScreenTest" --tests "com.chiu.finance.ui.calendar.CalendarScreenTest"`

Add `TransactionRowMarksPreview` variants for light, dark, and privacy-on using synthetic data,
then render them from `app/`:

```bash
android preview render --fqn=com.chiu.finance.ui.transactions.TransactionRowMarksPreviewKt.TransactionRowMarksPreview -o /tmp/chiu-marks
```

Inspect the PNGs; the marks must stay legible and privacy must not hide them. Automated
Roborazzi screenshots remain a Phase 9 deliverable.

Expected: tests PASS and the rendered previews look correct.

- [ ] **Step 6: Commit**

```bash
git add app/src/main/kotlin/com/chiu/finance/ui/transactions \
  app/src/main/kotlin/com/chiu/finance/ui/ledger \
  app/src/main/kotlin/com/chiu/finance/ui/calendar \
  app/src/test/kotlin/com/chiu/finance/ui/transactions \
  app/src/test/kotlin/com/chiu/finance/ui/ledger \
  app/src/test/kotlin/com/chiu/finance/ui/calendar
git commit -m "feat(history): show category and tag marks"
```

---

### Task 7: Uncategorized reports and budgets

**Files:**
- Modify: `app/src/main/kotlin/com/chiu/finance/domain/report/ReportModels.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/domain/report/ReportCalculator.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/domain/report/FlowCalculator.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/dashboard/DashboardScreen.kt`
- Modify: `app/src/main/kotlin/com/chiu/finance/ui/flow/FlowScreen.kt`
- Test: `app/src/test/kotlin/com/chiu/finance/domain/report/ReportCalculatorTest.kt`
- Test: `app/src/test/kotlin/com/chiu/finance/domain/report/FlowCalculatorTest.kt`
- Test: `app/src/test/kotlin/com/chiu/finance/domain/budget/BudgetCalculatorTest.kt`
- Test: `app/src/test/kotlin/com/chiu/finance/ui/budgets/BudgetsViewModelTest.kt`

**Interfaces:**
- `CategoryTotal.categoryId: String?`; name falls back to “Uncategorized”; sorts last on ties.
- `FlowNode.id` stays a non-null String; null category maps to `"__uncategorized__"` with label
  “Uncategorized”.
- Budgets continue to require a real category id.

- [ ] **Step 1: Write the failing report tests**

`uncategorized_spending_is_its_own_bucket`: two null-category expenses sum into one
`CategoryTotal(null, "Uncategorized", ...)`. `uncategorized_is_last_on_a_tie`.
`flow_puts_uncategorized_spending_in_one_node` and `flow_uses_a_stable_uncategorized_id`.
`category_budget_cannot_target_uncategorized` at the ViewModel boundary.

- [ ] **Step 2: Run them and verify they fail**

Run:
`./gradlew testDebugUnitTest --tests "com.chiu.finance.domain.report.ReportCalculatorTest" --tests "com.chiu.finance.domain.report.FlowCalculatorTest" --tests "com.chiu.finance.domain.budget.BudgetCalculatorTest"`
Expected: FAIL — nullable ids and uncategorized flow missing.

- [ ] **Step 3: Implement the nullable report ids**

Change `CategoryTotal.categoryId` to `String?`, adjust sorting so the null-name bucket sorts
last on equal amounts, and update the Flow node builder to accept a nullable category id with
the sentinel id. Dashboard/Flow previews and clicks pass the nullable id through.

- [ ] **Step 4: Add the budget guard test and implementation**

`BudgetsViewModel` rejects a null category with `CategoryRequired`; the existing save path
already does. Add the test only if the behavior is not already covered; do not add a null option
to the budget category picker.

- [ ] **Step 5: Run the tests and full suite**

Run:
`./gradlew testDebugUnitTest --tests "com.chiu.finance.domain.report.ReportCalculatorTest" --tests "com.chiu.finance.domain.report.FlowCalculatorTest" --tests "com.chiu.finance.domain.budget.BudgetCalculatorTest" --tests "com.chiu.finance.ui.budgets.BudgetsViewModelTest"`
then `./gradlew testDebugUnitTest`. Expected: PASS.

- [ ] **Step 6: Commit**

```bash
git add app/src/main/kotlin/com/chiu/finance/domain/report \
  app/src/main/kotlin/com/chiu/finance/ui/dashboard \
  app/src/main/kotlin/com/chiu/finance/ui/flow \
  app/src/test/kotlin/com/chiu/finance/domain/report \
  app/src/test/kotlin/com/chiu/finance/domain/budget \
  app/src/test/kotlin/com/chiu/finance/ui/budgets
git commit -m "feat(reports): bucket uncategorized spending"
```

---

### Task 8: Documentation, full verification, and APK

**Files:**
- Create: `docs/adr/0010-tag-catalog.md`
- Modify: `docs/adr/README.md`
- Modify: `docs/DESIGN.md`
- Modify: `docs/Chiu.md`
- Modify: `progress.md`
- Modify: `CHANGELOG.md`
- Modify: `HANDOFF.md`
- Modify: category/tag/data READMEs as needed
- Verify: `app/src/test/kotlin` and the debug APK

- [ ] **Step 1: Write ADR-0010**

Record why tags move from the CSV to tables, why the category id is nullable, the v12 migration,
and that this supersedes ADR-0006’s tag decision. Mark it Accepted.

- [ ] **Step 2: Update DESIGN.md**

Add the mark rules: 36dp category disc, 18dp tag discs, max two + `+N`, classification left /
money right, monogram/text fallback, adjusted glyph tone, decorative category mark, tag content
descriptions, privacy keeps marks visible.

- [ ] **Step 3: Update the plan and status files**

Mark Phase 8.6 complete with evidence; update Phase 9 wording (delete-all clears tags, polish
audit covers marks); Phase 10 migration verification; Phase 11 tag merge/bulk. Add the changelog
entry and handoff snapshot.

- [ ] **Step 4: Run the full verification**

```bash
source scripts/dev-env.sh
./gradlew testDebugUnitTest
./gradlew lintDebug
./gradlew assembleDebug
```

Expected: tests green; lint 0 errors; APK at
`app/build/outputs/apk/debug/app-debug.apk`. Run the test/APK tasks and lint separately if the
box OOMs.

- [ ] **Step 5: Copy and verify the APK**

```bash
cp app/build/outputs/apk/debug/app-debug.apk chiu-debug.apk
ls -lh chiu-debug.apk
```

- [ ] **Step 6: Commit**

```bash
git add docs progress.md CHANGELOG.md HANDOFF.md chiu-debug.apk
git commit -m "docs: record the category and tag catalog"
```

---

## Self-Review

- **Spec coverage:** every spec section has a task. Tag model/icons/palette (1), v12 persistence
  and optional category (2), category editor (3), tag manager (4), entry/picker (5), history
  marks/filters (6), reports/budgets (7), docs/verification (8).
- **Step scan:** each step names one test or one implementation action; verification steps give
  the exact command and expected result.
- **Type consistency:** `categoryId: String?`, `tagIds: List<String>`, `TagRepository` methods,
  `TagFormState`, `TagPickerSheet`, `CategoryMark`/`TagMark`/`TagMarksRow` are used consistently
  across tasks.
- **Review Focus:** five failure modes each have a test in Tasks 1, 2, 4, 5, 6, and 7.
- **Proportion:** the plan describes interfaces, decisions, and tests; it does not transcribe the
  implementations.
