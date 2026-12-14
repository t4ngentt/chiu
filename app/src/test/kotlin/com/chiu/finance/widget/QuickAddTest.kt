package com.chiu.finance.widget

import android.content.Context
import android.content.Intent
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
    assertTrue(intent.getStringExtra(QuickAdd.EXTRA_QUICK_ADD)?.isNotBlank() == true)
    assertTrue(QuickAdd.consume(context, intent))
    assertFalse(QuickAdd.consume(context, intent))
  }

  @Test
  fun a_guessed_or_missing_token_is_not_a_quick_add() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val forged =
      Intent(context, MainActivity::class.java).apply {
        putExtra(QuickAdd.EXTRA_QUICK_ADD, "not-the-widget-token")
      }

    assertFalse(QuickAdd.consume(context, forged))
    assertFalse(QuickAdd.consume(context, null))
    assertFalse(QuickAdd.consume(context, Intent()))
  }
}
