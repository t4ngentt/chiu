package com.chiu.finance.data.category

import com.chiu.finance.domain.category.Category
import com.chiu.finance.domain.category.CategoryKind
import org.junit.Assert.assertEquals
import org.junit.Test

class CategoryEntityMapperTest {

  @Test
  fun a_category_round_trips_through_its_entity() {
    val category =
      Category(
        id = "dining",
        name = "Dining out",
        kind = CategoryKind.EXPENSE,
        parentId = "food",
        icon = "food",
        color = "#B34700",
        sortOrder = 4,
      )

    assertEquals(category, category.toEntity().toDomain())
  }

  @Test
  fun kind_is_persisted_by_name_not_ordinal() {
    assertEquals("EXPENSE", Category("x", "X", CategoryKind.EXPENSE).toEntity().kind)
  }
}
