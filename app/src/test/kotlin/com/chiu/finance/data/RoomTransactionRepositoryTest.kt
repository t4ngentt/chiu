package com.chiu.finance.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.chiu.finance.data.saved.RoomSavedTransactionRepository
import com.chiu.finance.data.tag.RoomTagRepository
import com.chiu.finance.data.transaction.RoomTransactionRepository
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.merchant.MerchantCandidate
import com.chiu.finance.domain.saved.SavedTransaction
import com.chiu.finance.domain.tag.Tag
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class RoomTransactionRepositoryTest {

  private lateinit var db: ChiuDatabase
  private lateinit var transactions: RoomTransactionRepository
  private lateinit var saved: RoomSavedTransactionRepository
  private lateinit var tags: RoomTagRepository

  @Before
  fun setUp() {
    db =
      Room.inMemoryDatabaseBuilder(
          ApplicationProvider.getApplicationContext<Context>(),
          ChiuDatabase::class.java,
        )
        .allowMainThreadQueries()
        .build()
    transactions = RoomTransactionRepository(db.transactionDao(), db.transactionTagDao(), db)
    saved = RoomSavedTransactionRepository(db.savedTransactionDao(), db.savedTransactionTagDao(), db)
    tags = RoomTagRepository(db.tagDao())
  }

  @After
  fun tearDown() {
    db.close()
  }

  @Test
  fun observing_attaches_tag_ids_and_saving_replaces_them() = runBlocking {
    transactions.save(transaction(tagIds = listOf("tag-work", "tag-reimbursable")))
    assertEquals(
      listOf("tag-work", "tag-reimbursable"),
      transactions.observeAll().first().single().tagIds,
    )

    transactions.save(transaction(tagIds = listOf("tag-work")))
    assertEquals(listOf("tag-work"), transactions.observeAll().first().single().tagIds)
    assertEquals(1, db.transactionTagDao().tagIdsFor("tx").size)
  }

  @Test
  fun deleting_a_transaction_removes_its_links() = runBlocking {
    transactions.save(transaction(tagIds = listOf("tag-work")))

    transactions.delete("tx")

    assertTrue(db.transactionTagDao().tagIdsFor("tx").isEmpty())
    assertTrue(transactions.observeAll().first().isEmpty())
  }

  @Test
  fun observing_an_account_attaches_tag_ids() = runBlocking {
    transactions.save(transaction(tagIds = listOf("tag-work")))
    transactions.save(transaction(id = "other", accountId = "other-account"))

    val rows = transactions.observeForAccount("bank").first()
    assertEquals(listOf("tag-work"), rows.single().tagIds)
  }

  @Test
  fun a_null_category_round_trips() = runBlocking {
    transactions.save(transaction(categoryId = null))

    assertEquals(null, transactions.observeAll().first().single().categoryId)
  }

  @Test
  fun renaming_and_recolouring_a_tag_keeps_history_linked() = runBlocking {
    tags.save(Tag(id = "tag-work", name = "Work", color = "#6471EB"))
    transactions.save(transaction(tagIds = listOf("tag-work")))

    tags.save(Tag(id = "tag-work", name = "Job", color = "#4DA568"))

    val linked = transactions.observeAll().first().single().tagIds
    val resolved = tags.observeAll().first().single()
    assertEquals(listOf("tag-work"), linked)
    assertEquals("Job", resolved.name)
    assertEquals("#4DA568", resolved.color)
  }

  @Test
  fun observing_merchant_directory_folds_case_counts_uses_and_keeps_latest_spelling() =
    runBlocking {
      transactions.save(transaction(id = "a", merchant = "Cafe", day = 1))
      transactions.save(transaction(id = "b", merchant = "Cafe", day = 2))
      transactions.save(transaction(id = "c", merchant = "Uber", day = 3))
      transactions.save(transaction(id = "d", merchant = " CAFE ", day = 4))
      transactions.save(transaction(id = "e", merchant = "   ", day = 5))

      val directory = transactions.observeMerchantDirectory().first()

      assertEquals(
        listOf(
          MerchantCandidate(name = "CAFE", useCount = 3, lastUsedEpochDay = 20_004L),
          MerchantCandidate(name = "Uber", useCount = 1, lastUsedEpochDay = 20_003L),
        ),
        directory,
      )
    }

  @Test
  fun saved_templates_attach_and_replace_tags() = runBlocking {
    saved.save(savedTemplate(tagIds = listOf("tag-work", "tag-reimbursable")))
    assertEquals(
      listOf("tag-work", "tag-reimbursable"),
      saved.observeAll().first().single().tagIds,
    )

    saved.save(savedTemplate(tagIds = listOf("tag-work")))
    assertEquals(listOf("tag-work"), saved.observeAll().first().single().tagIds)

    saved.delete("saved")
    assertTrue(db.savedTransactionTagDao().tagIdsFor("saved").isEmpty())
  }

  private fun transaction(
    id: String = "tx",
    accountId: String = "bank",
    categoryId: String? = "food",
    tagIds: List<String> = emptyList(),
    merchant: String? = null,
    day: Long = 8,
  ) =
    Transaction(
      id = id,
      accountId = accountId,
      categoryId = categoryId,
      amountMinorUnits = 25_000,
      type = TransactionType.EXPENSE,
      date = LocalDate.ofEpochDay(20_000L + day),
      merchant = merchant,
      tagIds = tagIds,
    )

  private fun savedTemplate(tagIds: List<String>) =
    SavedTransaction(
      id = "saved",
      label = "Coffee",
      accountId = "bank",
      categoryId = null,
      amountMinorUnits = 4_000,
      type = TransactionType.EXPENSE,
      tagIds = tagIds,
    )
}
