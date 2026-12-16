package com.chiu.finance.core.ui

import androidx.compose.ui.semantics.SemanticsPropertyKey

/**
 * Privacy mode governs inferred geometry as well as text. Charts and progress indicators must
 * not reveal relative amounts through bar lengths, heat levels, sparklines or Sankey widths.
 */
object PrivacyGeometry {
  fun maskFraction(fraction: Float, hidden: Boolean): Float =
    if (hidden) 0f else fraction.coerceIn(0f, 1f)

  fun maskHeatLevel(level: Int, hidden: Boolean): Int =
    if (hidden) 0 else level.coerceIn(0, 3)
}

/** Test-visible marker that a chart/bar/heatmap rendered its neutral privacy treatment. */
val GeometryPrivacyMasked = SemanticsPropertyKey<Boolean>("GeometryPrivacyMasked")
