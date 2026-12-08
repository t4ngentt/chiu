package com.chiu.finance

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Test
import org.w3c.dom.Document
import org.w3c.dom.Element

/**
 * Security invariants live in the manifest, so they are easy to break by accident.
 * These tests fail loudly if cloud backup or an exported component creeps back in.
 */
class ManifestSecurityTest {

  private fun manifest(): Document {
    val candidates =
      listOf(
        File("src/main/AndroidManifest.xml"),
        File("app/src/main/AndroidManifest.xml"),
      )
    val file =
      candidates.firstOrNull { it.exists() }
        ?: error("AndroidManifest.xml not found from ${File(".").absolutePath}")
    return DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
  }

  @Test
  fun cloud_backup_is_disabled() {
    val application = manifest().getElementsByTagName("application").item(0) as Element

    assertEquals("false", application.getAttribute("android:allowBackup"))
    assertEquals("false", application.getAttribute("android:fullBackupContent"))
    assertEquals("@xml/data_extraction_rules", application.getAttribute("android:dataExtractionRules"))
  }

  @Test
  fun only_the_launcher_activity_is_exported() {
    val activities = manifest().getElementsByTagName("activity")

    val exported =
      (0 until activities.length).map { index ->
        (activities.item(index) as Element).getAttribute("android:exported")
      }

    assertEquals(listOf("true"), exported)
  }
}
