package com.chiu.finance.data.attachment

import com.chiu.finance.testing.FakeAttachmentRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class AttachmentMaintenanceTest {

  @Test
  fun cleanup_runs_only_once_across_repeated_activity_starts() = runTest {
    val repository = FakeAttachmentRepository()
    val maintenance = AttachmentMaintenance(repository)

    maintenance.cleanupOnce()
    maintenance.cleanupOnce()
    maintenance.cleanupOnce()

    assertEquals(1, repository.cleanupCalls)
  }

  @Test
  fun a_failed_cleanup_can_be_retried() = runTest {
    val repository =
      object : com.chiu.finance.domain.attachment.AttachmentRepository {
        var attempts = 0

        override fun observeForTransaction(
          transactionId: String
        ) = kotlinx.coroutines.flow.flowOf(emptyList<com.chiu.finance.domain.attachment.TransactionAttachment>())

        override suspend fun stage(
          transactionId: String,
          uri: String
        ) = com.chiu.finance.domain.attachment.AttachmentStageResult.Failure(
          com.chiu.finance.domain.attachment.AttachmentError.ReadFailed
        )

        override suspend fun commit(
          transactionId: String,
          staged: List<com.chiu.finance.domain.attachment.StagedAttachment>,
          removedIds: List<String>,
        ) = Unit

        override suspend fun discardStaged(
          staged: List<com.chiu.finance.domain.attachment.StagedAttachment>
        ) = Unit

        override suspend fun discardStaging(transactionId: String) = Unit

        override suspend fun deleteForTransaction(transactionId: String) = Unit

        override suspend fun cleanupOnStart() {
          attempts++
          if (attempts == 1) throw IllegalStateException("Transient failure")
        }
      }
    val maintenance = AttachmentMaintenance(repository)

    runCatching { maintenance.cleanupOnce() }
    maintenance.cleanupOnce()

    assertEquals(2, repository.attempts)
  }
}
