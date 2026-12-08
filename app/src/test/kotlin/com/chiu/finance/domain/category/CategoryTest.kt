package com.chiu.finance.domain.category

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoryTest {

  @Test
  fun by_id_returns_a_catalog_entry() {
    assertEquals(Categories.Food, Categories.byId("food"))
    assertEquals(Categories.Salary, Categories.byId("salary"))
  }

  @Test
  fun unknown_ids_return_null() {
    assertNull(Categories.byId("does-not-exist"))
  }

  @Test
  fun expense_and_income_catalogs_are_disjoint() {
    assertTrue(Categories.Expense.none { it.kind == CategoryKind.INCOME })
    assertTrue(Categories.Income.none { it.kind == CategoryKind.EXPENSE })
  }
}
