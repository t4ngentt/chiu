package com.chiu.finance.core.logging

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class CrashLoggerTest {

  private val context = ApplicationProvider.getApplicationContext<Context>()

  @Test
  fun a_crash_is_written_to_app_private_storage_and_can_be_cleared() {
    CrashLogger.clear(context)

    CrashLogger.record(
      context,
      IllegalStateException("boom"),
      threadName = "main",
    )

    val text = CrashLogger.read(context)
    assertTrue(text != null)
    assertTrue(text!!.contains("IllegalStateException"))
    assertTrue(text.contains("boom"))
    assertTrue(text.contains("thread=main"))

    CrashLogger.clear(context)
    assertNull(CrashLogger.read(context))
  }
}
