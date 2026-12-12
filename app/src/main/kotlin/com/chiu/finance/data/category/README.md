# data/category

Persistence for the editable category catalog.

- `CategoryEntity` keeps the stable id, kind, optional `parentId`, icon key, colour,
  `sortOrder`, and `archived`.
- A fresh database seeds `StarterCategories` (five categories); the v4→v5 migration seeds the
  legacy `Categories.all` so old transaction category ids keep resolving.
- Archiving is a flag; categories are never hard-deleted.
- `RoomCategoryRepository` maps entities to domain `Category` values.

Schema: `app/schemas/com.chiu.finance.data.ChiuDatabase/12.json`.
Tests: `app/src/test/kotlin/com/chiu/finance/data/category/`.
