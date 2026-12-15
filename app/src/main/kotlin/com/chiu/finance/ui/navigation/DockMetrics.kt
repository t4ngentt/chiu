package com.chiu.finance.ui.navigation

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Shared bottom clearance/metrics for the floating dock and snackbars. */
object DockMetrics {
  val clearance: Dp = 96.dp
  val detailSnackbarBottom: Dp = 16.dp

  fun snackbarBottomPadding(hasDock: Boolean): Dp =
    if (hasDock) clearance else detailSnackbarBottom
}
