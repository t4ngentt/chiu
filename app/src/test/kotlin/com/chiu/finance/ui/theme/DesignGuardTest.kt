package com.chiu.finance.ui.theme

import com.chiu.finance.ui.motion.ChiuMotion
import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Cheap source guards for the design-system rules that are easiest to regress. */
class DesignGuardTest {

  private val sourceRoot: File by lazy {
    generateSequence(File("").absoluteFile) { it.parentFile }
      .map { File(it, "src/main/kotlin") }
      .firstOrNull { it.isDirectory }
      ?: File("app/src/main/kotlin")
  }

  private fun kotlinFiles(): List<File> =
    sourceRoot.walkTopDown().filter { it.isFile && it.extension == "kt" }.toList()

  @Test
  fun icon_family_is_centralized_in_chiu_icons() {
    val violations =
      kotlinFiles()
        .filterNot { it.name == "ChiuIcons.kt" }
        .filter { file -> Regex("""\bIcons\.""").containsMatchIn(file.readText()) }
        .map { it.relativeTo(sourceRoot).path }
    assertTrue("Icons used outside ChiuIcons: $violations", violations.isEmpty())
    val icons = File(sourceRoot, "com/chiu/finance/ui/icons/ChiuIcons.kt").readText()
    assertTrue(icons.contains("DonutLarge"))
    assertFalse(icons.contains("StackedBarChart"))
  }

  @Test
  fun raw_material_modal_windows_are_only_created_by_the_shared_wrapper() {
    val windows = listOf("ModalBottomSheet(", "AlertDialog(", "DatePickerDialog(", "DropdownMenu(")
    val violations =
      kotlinFiles()
        .filterNot { it.name == "LocalLocked.kt" }
        .filter { file ->
          val text = file.readText()
          windows.any { raw ->
            val wrapped = "Chiu$raw"
            Regex("""(?<!Chiu)${Regex.escape(raw)}""")
              .findAll(text)
              .any { match -> !text.regionMatches(match.range.first - 4, wrapped, 0, wrapped.length) }
          }
        }
        .map { it.relativeTo(sourceRoot).path }
    assertTrue("Raw modal window outside LocalLocked: $violations", violations.isEmpty())
  }

  @Test
  fun ui_does_not_use_forbidden_motion_or_raw_font_sizes() {
    val motionViolations =
      kotlinFiles().filter { file ->
        val text = file.readText()
        text.contains("rememberInfiniteTransition") ||
          text.contains("spring(") ||
          text.contains("delay(")
      }
    assertTrue(
      "Forbidden motion/sequencing in ${motionViolations.map { it.name }}",
      motionViolations.isEmpty(),
    )
    val rawFontViolations =
      kotlinFiles()
        .filter { it.path.contains("/ui/") && !it.path.endsWith("/theme/Type.kt") }
        .filter { it.readText().contains("fontSize =") }
        .map { it.relativeTo(sourceRoot).path }
    assertTrue("Raw fontSize outside Type.kt: $rawFontViolations", rawFontViolations.isEmpty())
    assertTrue(ChiuMotion.microMs <= 240)
    assertTrue(ChiuMotion.inlineMs <= 240)
    assertTrue(ChiuMotion.screenInMs <= 240)
    assertTrue(ChiuMotion.screenOutMs <= 240)
    assertTrue(ChiuMotion.tabMs <= 240)
  }
}
