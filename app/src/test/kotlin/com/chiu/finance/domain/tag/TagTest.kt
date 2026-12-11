package com.chiu.finance.domain.tag

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class TagTest {

  @Test
  fun a_tag_needs_a_non_blank_id_and_name() {
    assertThrows(IllegalArgumentException::class.java) { Tag(id = "", name = "Work") }
    assertThrows(IllegalArgumentException::class.java) { Tag(id = "tag-1", name = " ") }
  }

  @Test
  fun defaults_are_a_null_icon_neutral_colour_and_not_archived() {
    val tag = Tag(id = "tag-1", name = "Work")

    assertNull(tag.icon)
    assertEquals("#5B616B", tag.color)
    assertFalse(tag.archived)
  }

  @Test
  fun the_palette_is_the_ten_sure_colours_in_order() {
    assertEquals(
      listOf(
        "#E99537",
        "#4DA568",
        "#6471EB",
        "#DB5A54",
        "#DF4E92",
        "#C44FE9",
        "#EB5429",
        "#61C9EA",
        "#805DEE",
        "#6AD28A",
      ),
      TagPalette.colors,
    )
  }

  @Test
  fun colour_selection_cycles_through_the_palette() {
    assertEquals(TagPalette.colors[0], TagPalette.colorAt(0))
    assertEquals(TagPalette.colors[0], TagPalette.colorAt(10))
    assertEquals(TagPalette.colors[1], TagPalette.colorAt(11))
  }
}
