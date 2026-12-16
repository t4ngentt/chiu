package com.chiu.finance.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.unit.dp
import com.chiu.finance.domain.tag.TagPalette
import com.chiu.finance.ui.theme.ChiuTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class PickerAccessibilityTest {

  @get:Rule val compose = createComposeRule()

  @Test
  fun color_and_icon_pickers_have_48dp_targets_and_selected_semantics() {
    compose.setContent {
      ChiuTheme {
        Column {
          ColorPicker(selected = TagPalette.colors.first(), onSelect = {})
          IconPicker(selected = "food", onSelect = {})
        }
      }
    }

    compose
      .onNodeWithContentDescription("Amber")
      .assert(SemanticsMatcher.expectValue(SemanticsProperties.Selected, true))
      .assertWidthIsAtLeast(48.dp)
      .assertHeightIsAtLeast(48.dp)
    compose
      .onNodeWithContentDescription("Food & drink")
      .assert(SemanticsMatcher.expectValue(SemanticsProperties.Selected, true))
      .assertWidthIsAtLeast(48.dp)
      .assertHeightIsAtLeast(48.dp)
  }
}
