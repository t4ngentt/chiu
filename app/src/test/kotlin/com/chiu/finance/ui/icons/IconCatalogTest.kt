package com.chiu.finance.ui.icons

import androidx.compose.ui.graphics.vector.ImageVector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IconCatalogTest {

  @Test
  fun the_catalog_has_forty_unique_keys() {
    assertEquals(40, CategoryIconChoices.size)
    assertEquals(40, CategoryIconChoices.map { it.key }.distinct().size)
  }

  @Test
  fun every_key_maps_to_a_material_icon() {
    for (choice in CategoryIconChoices) {
      val vector: ImageVector = ChiuIcons.category(choice.key)
      assertTrue("${choice.key} should have a name", vector.name.isNotBlank())
    }
  }

  @Test
  fun the_five_starter_category_icons_are_present() {
    val keys = CategoryIconChoices.map { it.key }.toSet()
    assertTrue(keys.containsAll(listOf("food", "transport", "bills", "shopping", "salary")))
  }
}
