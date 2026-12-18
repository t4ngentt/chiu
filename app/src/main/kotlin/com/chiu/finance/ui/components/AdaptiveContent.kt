package com.chiu.finance.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * Keeps the app shell readable on tablets, foldables and landscape windows: content is
 * constrained to [maxWidth] and centred on the paper canvas instead of stretching edge to edge.
 */
fun Modifier.chiuAdaptiveWidth(maxWidth: Dp = 640.dp): Modifier = composed {
  val maxPx = with(LocalDensity.current) { maxWidth.roundToPx() }
  layout { measurable, constraints ->
    val availableWidth = constraints.maxWidth
    val width = minOf(availableWidth, maxPx)
    val minWidth = minOf(constraints.minWidth, width)
    val placeable =
      measurable.measure(
        constraints.copy(
          minWidth = minWidth,
          maxWidth = width,
        )
      )
    val hostWidth = if (availableWidth == Constraints.Infinity) placeable.width else availableWidth
    layout(hostWidth, placeable.height) {
      placeable.place((hostWidth - placeable.width) / 2, 0)
    }
  }
}
