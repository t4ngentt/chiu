package com.chiu.finance.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.chiu.finance.ui.theme.ChiuTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w1000dp-h800dp")
class AdaptiveContentTest {

  @get:Rule val compose = createComposeRule()

  @Test
  fun wide_windows_center_content_at_the_readable_max_width() {
    compose.setContent {
      ChiuTheme {
        Box(Modifier.fillMaxSize().chiuAdaptiveWidth()) {
          Box(Modifier.fillMaxSize().testTag("content"))
        }
      }
    }

    val node = compose.onNodeWithTag("content")
    node.assertWidthIsEqualTo(640.dp)
    val bounds = node.fetchSemanticsNode().boundsInRoot
    val density = compose.density.density
    assertEquals(180f, bounds.left / density, 1f)
  }
}
