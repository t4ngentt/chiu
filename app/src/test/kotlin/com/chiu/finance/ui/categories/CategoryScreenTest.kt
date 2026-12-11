package com.chiu.finance.ui.categories

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.chiu.finance.domain.category.CategoryKind
import com.chiu.finance.testing.FakeCategoryRepository
import com.chiu.finance.ui.theme.ChiuTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w360dp-h640dp")
class CategoryScreenTest {

  @get:Rule val compose = createComposeRule()

  private val repository = FakeCategoryRepository()

  @Test
  fun the_editor_shows_a_live_preview_and_an_icon_can_be_chosen() {
    val viewModel = CategoryViewModel(repository)
    viewModel.startAdd(CategoryKind.EXPENSE)
    viewModel.onNameChange("Coffee")
    compose.setContent {
      ChiuTheme {
        CategoryScreen(viewModel = viewModel, onBack = {})
      }
    }

    compose.onNodeWithTag("category-mark-preview").assertIsDisplayed()
    compose.onNodeWithContentDescription("No icon").assertIsDisplayed()
    compose.onNodeWithContentDescription("Coffee").performClick()
    compose.runOnIdle { assertEquals("coffee", viewModel.formState.value?.icon) }
    compose.onNodeWithText("Save").performScrollTo().performClick()

    compose.waitUntil(5_000) { repository.saved.isNotEmpty() }
    assertEquals("coffee", repository.saved.single().icon)
  }
}
