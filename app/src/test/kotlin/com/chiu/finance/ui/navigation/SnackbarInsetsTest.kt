package com.chiu.finance.ui.navigation

import androidx.compose.ui.unit.dp
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SnackbarInsetsTest {

  @Test
  fun snackbar_respects_navigation_bar_and_dock_insets() {
    assertEquals(96.dp, DockMetrics.snackbarBottomPadding(hasDock = true))
    assertEquals(16.dp, DockMetrics.snackbarBottomPadding(hasDock = false))

    val source =
      listOf(
          File("app/src/main/kotlin/com/chiu/finance/Navigation.kt"),
          File("src/main/kotlin/com/chiu/finance/Navigation.kt"),
        )
        .first { it.exists() }
        .readText()
    val snackbarBlock = source.substringAfter("SnackbarHost(").substringBefore(")\n      }")
    assertTrue(snackbarBlock.contains("navigationBarsPadding()"))
    assertTrue(snackbarBlock.contains("imePadding()"))
    assertTrue(snackbarBlock.contains("DockMetrics.snackbarBottomPadding"))
  }
}
