package com.chiu.finance.widget

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.chiu.finance.MainActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class QuickAddTest {

  @Test
  fun the_widget_intent_targets_the_app_and_is_consumed_once() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val intent = QuickAdd.intent(context)

    assertEquals(MainActivity::class.java.name, intent.component?.className)
    assertTrue(QuickAdd.consume(intent))
    assertFalse(QuickAdd.consume(intent))
  }

  @Test
  fun a_normal_launch_is_not_a_quick_add() {
    assertFalse(QuickAdd.consume(null))
    assertFalse(QuickAdd.consume(android.content.Intent()))
  }
}
