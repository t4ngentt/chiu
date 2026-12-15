package com.chiu.finance.ui.motion

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.tween
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The one semantic motion scale for Chiu. Standard, recurring interactions stay under the
 * 240ms ceiling and use one of two curves; nothing bounces or overshoots.
 */
object ChiuMotion {
  const val snapMs = 0
  const val microMs = 120
  const val inlineMs = 180
  const val screenInMs = 220
  const val screenOutMs = 160
  const val tabMs = 120
  const val maxMs = 240

  /** Decelerating curve for entrances, expansion and in-place updates. */
  val Enter = CubicBezierEasing(0.16f, 1f, 0.30f, 1f)

  /** Accelerating curve for exits and collapse. */
  val Exit = CubicBezierEasing(0.40f, 0f, 1f, 1f)

  val shiftInline: Dp = 8.dp
  val shiftScreen: Dp = 24.dp

  fun <T> snap(): TweenSpec<T> = tween(durationMillis = snapMs, easing = Enter)

  fun <T> micro(): TweenSpec<T> = tween(durationMillis = microMs, easing = Enter)

  fun <T> inlineIn(): TweenSpec<T> = tween(durationMillis = inlineMs, easing = Enter)

  fun <T> inlineOut(): TweenSpec<T> = tween(durationMillis = microMs, easing = Exit)

  fun <T> screenIn(): TweenSpec<T> = tween(durationMillis = screenInMs, easing = Enter)

  fun <T> screenOut(): TweenSpec<T> = tween(durationMillis = screenOutMs, easing = Exit)

  fun <T> tab(): TweenSpec<T> = tween(durationMillis = tabMs, easing = Enter)

  fun <T> chart(): TweenSpec<T> = tween(durationMillis = inlineMs, easing = Enter)
}
