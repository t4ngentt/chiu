package com.chiu.finance.domain.preferences

/** The one boundary allowed to erase every local record and preference. */
interface LocalDataRepository {

  /** Clears the database and preferences; the app returns to a fresh install. */
  suspend fun deleteAll()
}
