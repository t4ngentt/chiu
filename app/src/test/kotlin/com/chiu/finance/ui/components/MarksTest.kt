package com.chiu.finance.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import com.chiu.finance.core.ui.LocalPrivacy
import com.chiu.finance.domain.category.Category
import com.chiu.finance.domain.category.CategoryKind
import com.chiu.finance.domain.tag.Tag
import com.chiu.finance.ui.theme.ChiuTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class MarksTest {

  @get:Rule val compose = createComposeRule()

  @Test
  fun tag_mark_falls_back_to_text_and_announces_itself() {
    compose.setContent {
      ChiuTheme {
        Column { TagMark(Tag(id = "t", name = "trip", icon = null, color = "#61C9EA")) }
      }
    }

    compose.onNodeWithText("trip").assertIsDisplayed()
    compose.onNodeWithContentDescription("trip tag").assertIsDisplayed()
  }

  @Test
  fun icon_less_category_shows_a_monogram_and_stays_decorative() {
    compose.setContent {
      ChiuTheme {
        CategoryMark(
          Category(id = "c", name = "Food", kind = CategoryKind.EXPENSE, icon = null)
        )
      }
    }

    compose.onNodeWithText("F").assertIsDisplayed()
    compose.onNodeWithContentDescription("Food category").assertDoesNotExist()
  }

  @Test
  fun tag_marks_show_two_items_and_an_overflow() {
    val tags =
      listOf(
        Tag("1", "one", icon = null, color = "#E99537"),
        Tag("2", "two", icon = null, color = "#4DA568"),
        Tag("3", "three", icon = null, color = "#6471EB"),
        Tag("4", "four", icon = null, color = "#DB5A54"),
      )
    compose.setContent { ChiuTheme { TagMarksRow(tags) } }

    compose.onNodeWithText("one").assertIsDisplayed()
    compose.onNodeWithText("two").assertIsDisplayed()
    compose.onNodeWithText("three").assertDoesNotExist()
    compose.onNodeWithText("+2").assertIsDisplayed()
  }

  @Test
  fun privacy_mode_does_not_hide_marks() {
    compose.setContent {
      ChiuTheme {
        CompositionLocalProvider(LocalPrivacy provides true) {
          Column {
            TagMark(Tag(id = "t", name = "Work", icon = "work", color = "#6471EB"))
            CategoryMark(
              Category(id = "c", name = "Food", kind = CategoryKind.EXPENSE, icon = "food")
            )
          }
        }
      }
    }

    compose.onNodeWithContentDescription("Work tag").assertIsDisplayed()
    compose.onNodeWithText("F").assertDoesNotExist()
  }
}
