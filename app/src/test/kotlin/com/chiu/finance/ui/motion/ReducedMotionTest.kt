package com.chiu.finance.ui.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.test.junit4.createComposeRule
import com.chiu.finance.ui.theme.ChiuTheme
import kotlinx.coroutines.withContext
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private class FixedMotionDurationScale(override val scaleFactor: Float) : MotionDurationScale {
  override val key: kotlin.coroutines.CoroutineContext.Key<*> = MotionDurationScale.Key
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ReducedMotionTest {

  @get:Rule val compose = createComposeRule()

  @Test
  fun reduced_motion_snaps_all_transitions() {
    var finished = false
    compose.mainClock.autoAdvance = false
    compose.setContent {
      ChiuTheme {
        LaunchedEffect(Unit) {
          withContext(FixedMotionDurationScale(0f)) {
            val animation = Animatable(0f)
            animation.animateTo(1f, ChiuMotion.inlineIn())
            finished = true
          }
        }
      }
    }
    compose.mainClock.advanceTimeBy(32)
    assertTrue("duration scale 0 should snap within one frame", finished)
  }

  @Test
  fun half_motion_scale_still_completes_transitions() {
    var finished = false
    compose.mainClock.autoAdvance = false
    compose.setContent {
      ChiuTheme {
        LaunchedEffect(Unit) {
          withContext(FixedMotionDurationScale(0.5f)) {
            val animation = Animatable(0f)
            animation.animateTo(1f, ChiuMotion.inlineIn())
            finished = true
          }
        }
      }
    }
    compose.mainClock.advanceTimeBy(32)
    assertFalse("half scale should still be animating after 32ms", finished)
    compose.mainClock.advanceTimeBy(120)
    assertTrue("half scale should complete within 90ms of motion", finished)
  }
}
