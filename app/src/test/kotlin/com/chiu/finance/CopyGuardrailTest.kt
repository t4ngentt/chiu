package com.chiu.finance

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Guardrails for careful-clerk, global-neutral, local-only copy. Phase 15 explicitly defers
 * localized vocabulary (including UPI wording) while Chiu is treated as a global app.
 */
class CopyGuardrailTest {

  private fun stringsXml(): String =
    listOf(
        File("app/src/main/res/values/strings.xml"),
        File("src/main/res/values/strings.xml"),
      )
      .first { it.exists() }
      .readText()

  private fun manifestXml(): String =
    listOf(
        File("app/src/main/AndroidManifest.xml"),
        File("src/main/AndroidManifest.xml"),
      )
      .first { it.exists() }
      .readText()

  @Test
  fun copy_stays_global_neutral_and_has_no_localized_vocabulary_yet() {
    val strings = stringsXml()
    assertFalse(
      "UPI wording is deferred while the app is global",
      Regex("\\bUPI\\b", RegexOption.IGNORE_CASE).containsMatchIn(strings),
    )
    assertFalse(strings.contains("!"))
    val banned = Regex("\\b(streak|mood|score|assistant|autopilot|gamif\\w*)\\b", RegexOption.IGNORE_CASE)
    assertFalse("Banned coaching/gamification copy found", banned.containsMatchIn(strings))
  }

  @Test
  fun local_only_contract_remains_true() {
    val manifest = manifestXml()
    assertFalse(manifest.contains("android.permission.INTERNET"))
    assertFalse(manifest.contains("android.permission.ACCESS_NETWORK_STATE"))
    val strings = stringsXml()
    assertTrue(strings.contains("On this device"))
    assertTrue(strings.contains("nothing is sent anywhere"))
    assertTrue(strings.contains("no cloud account, bank connection, or SMS reading"))
  }
}
