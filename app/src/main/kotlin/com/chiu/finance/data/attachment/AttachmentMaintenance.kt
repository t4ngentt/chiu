package com.chiu.finance.data.attachment

import com.chiu.finance.domain.attachment.AttachmentRepository
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Runs startup attachment cleanup once per process. Activity recreation (rotation, theme or
 * font changes) reuses the same singleton in the retained Hilt component, so cleanup cannot
 * delete attachments staged in the surviving Add Transaction ViewModel.
 */
@Singleton
class AttachmentMaintenance
@Inject
constructor(private val repository: AttachmentRepository) {

  private val started = AtomicBoolean(false)

  suspend fun cleanupOnce() {
    if (!started.compareAndSet(false, true)) return
    try {
      repository.cleanupOnStart()
    } catch (failure: Exception) {
      started.set(false)
      throw failure
    }
  }
}
