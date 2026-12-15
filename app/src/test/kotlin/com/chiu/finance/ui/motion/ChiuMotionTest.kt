package com.chiu.finance.ui.motion

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class ChiuMotionTest {

  @Test
  fun tokens_stay_inside_the_quiet_ledger_ceiling() {
    assertEquals(0, ChiuMotion.snapMs)
    assertTrue(ChiuMotion.microMs in 100..120)
    assertEquals(180, ChiuMotion.inlineMs)
    assertEquals(220, ChiuMotion.screenInMs)
    assertEquals(160, ChiuMotion.screenOutMs)
    assertEquals(120, ChiuMotion.tabMs)
    assertEquals(240, ChiuMotion.maxMs)
    listOf(
        ChiuMotion.snapMs,
        ChiuMotion.microMs,
        ChiuMotion.inlineMs,
        ChiuMotion.screenInMs,
        ChiuMotion.screenOutMs,
        ChiuMotion.tabMs,
      )
      .forEach { assertTrue("$it must be <= max", it <= ChiuMotion.maxMs) }
    assertEquals(8.dp, ChiuMotion.shiftInline)
    assertEquals(24.dp, ChiuMotion.shiftScreen)
  }

  @Test
  fun every_spec_uses_one_of_the_two_shared_curves_without_delay() {
    val enterSpecs =
      listOf(
        ChiuMotion.micro<Float>(),
        ChiuMotion.inlineIn<Float>(),
        ChiuMotion.screenIn<Float>(),
        ChiuMotion.tab<Float>(),
        ChiuMotion.chart<Float>(),
      )
    enterSpecs.forEach { spec ->
      assertEquals(0, spec.delay)
      assertSame(ChiuMotion.Enter, spec.easing)
      assertTrue(spec.durationMillis <= ChiuMotion.maxMs)
    }
    listOf(ChiuMotion.inlineOut<Float>(), ChiuMotion.screenOut<Float>()).forEach { spec ->
      assertEquals(0, spec.delay)
      assertSame(ChiuMotion.Exit, spec.easing)
      assertTrue(spec.durationMillis <= ChiuMotion.maxMs)
    }
    assertEquals(0, ChiuMotion.snap<Float>().durationMillis)
  }
}
