package com.chiu.finance.core.id

import java.security.SecureRandom
import java.time.Clock

/**
 * Generates UUID v7 identifiers: a 48-bit Unix-millisecond prefix followed by random bits.
 *
 * Time-ordered IDs keep database inserts local and make future sync/merge easier. The
 * clock is injectable so tests are deterministic.
 */
object UuidV7 {

  private val random = SecureRandom()

  fun generate(clock: Clock = Clock.systemUTC()): String {
    val millis = clock.millis() and 0xFFFF_FFFF_FFFFL
    val bytes = ByteArray(16)
    random.nextBytes(bytes)

    bytes[0] = (millis ushr 40).toByte()
    bytes[1] = (millis ushr 32).toByte()
    bytes[2] = (millis ushr 24).toByte()
    bytes[3] = (millis ushr 16).toByte()
    bytes[4] = (millis ushr 8).toByte()
    bytes[5] = millis.toByte()

    bytes[6] = ((bytes[6].toInt() and 0x0F) or 0x70).toByte()
    bytes[8] = ((bytes[8].toInt() and 0x3F) or 0x80).toByte()

    val hex =
      buildString(32) {
        bytes.forEach { byte -> append((byte.toInt() and 0xFF).toString(16).padStart(2, '0')) }
      }

    return "${hex.substring(0, 8)}-${hex.substring(8, 12)}-${hex.substring(12, 16)}-" +
      "${hex.substring(16, 20)}-${hex.substring(20)}"
  }
}
