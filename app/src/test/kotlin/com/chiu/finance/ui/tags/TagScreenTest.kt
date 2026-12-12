package com.chiu.finance.ui.tags

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.chiu.finance.domain.tag.Tag
import com.chiu.finance.testing.FakeTagRepository
import com.chiu.finance.ui.theme.ChiuTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w360dp-h640dp")
class TagScreenTest {

  @get:Rule val compose = createComposeRule()

  private val repository = FakeTagRepository()

  @Test
  fun the_tags_screen_creates_a_tag() {
    val viewModel = TagViewModel(repository)
    compose.setContent { ChiuTheme { TagScreen(viewModel = viewModel, onBack = {}) } }

    compose.onNodeWithTag("add-tag").performClick()
    compose.onNodeWithTag("tag-name").performTextInput("Work")
    compose.onNodeWithTag("tag-save").performScrollTo().performClick()

    compose.waitUntil(5_000) { repository.saved.isNotEmpty() }
    assertEquals("Work", repository.saved.single().name)
  }

  @Test
  fun a_tag_can_be_archived_from_the_editor() {
    repository.tags.value = listOf(Tag("tag-work", "Work"))
    val viewModel = TagViewModel(repository)
    compose.setContent { ChiuTheme { TagScreen(viewModel = viewModel, onBack = {}) } }

    compose.onNodeWithText("Work").performClick()
    compose.onNodeWithText("Archive tag").performScrollTo().performClick()

    compose.waitUntil(5_000) { repository.archived.isNotEmpty() }
    assertTrue(repository.archived.contains("tag-work"))
  }

  @Test
  fun an_archived_tag_can_be_restored() {
    repository.tags.value = listOf(Tag("tag-old", "Old", archived = true))
    val viewModel = TagViewModel(repository)
    compose.setContent { ChiuTheme { TagScreen(viewModel = viewModel, onBack = {}) } }

    compose.onNodeWithText("Show archived").performClick()
    compose.onNodeWithText("Restore").assertIsDisplayed().performClick()

    compose.waitUntil(5_000) { repository.restored.isNotEmpty() }
    assertTrue(repository.restored.contains("tag-old"))
  }
}
