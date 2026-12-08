package com.chiu.finance.core.id

import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import java.util.UUID
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UuidV7Test {

  @Test
  fun generates_version_7_uuids() {
    assertEquals(7, UUID.fromString(UuidV7.generate(clockAt(1_000))).version())
  }

  @Test
  fun uses_the_ietf_variant() {
    assertEquals(2, UUID.fromString(UuidV7.generate(clockAt(1_000))).variant())
  }

  @Test
  fun sorts_by_timestamp() {
    val earlier = UuidV7.generate(clockAt(1_000))
    val later = UuidV7.generate(clockAt(2_000))

    assertTrue("$earlier should sort before $later", earlier < later)
  }

  @Test
  fun ids_generated_in_the_same_millisecond_are_unique() {
    assertNotEquals(UuidV7.generate(clockAt(1_000)), UuidV7.generate(clockAt(1_000)))
  }

  private fun clockAt(millis: Long): Clock =
    Clock.fixed(Instant.ofEpochMilli(millis), ZoneOffset.UTC)
}
