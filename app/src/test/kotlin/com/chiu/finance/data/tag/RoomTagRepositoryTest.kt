package com.chiu.finance.data.tag

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.chiu.finance.data.ChiuDatabase
import com.chiu.finance.domain.tag.Tag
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
class RoomTagRepositoryTest {

  private lateinit var db: ChiuDatabase
  private lateinit var repository: RoomTagRepository

  @Before
  fun setUp() {
    db =
      Room.inMemoryDatabaseBuilder(
          ApplicationProvider.getApplicationContext<Context>(),
          ChiuDatabase::class.java,
        )
        .allowMainThreadQueries()
        .build()
    repository = RoomTagRepository(db.tagDao())
  }

  @After
  fun tearDown() {
    db.close()
  }

  @Test
  fun saves_archives_and_restores() = runBlocking {
    val tag = Tag(id = "tag-work", name = "Work", icon = "work", color = "#6471EB")
    repository.save(tag)

    assertEquals(tag, repository.observeAll().first().single())

    repository.archive(tag.id)
    assertTrue(repository.observeActive().first().isEmpty())
    assertEquals(tag.copy(archived = true), repository.observeAll().first().single())

    repository.restore(tag.id)
    assertEquals(tag, repository.observeActive().first().single())
  }

  @Test
  fun usage_counts_follow_the_join_table() = runBlocking {
    repository.save(Tag(id = "tag-work", name = "Work"))
    db.transactionTagDao()
      .insertAll(
        listOf(
          TransactionTagEntity("t1", "tag-work"),
          TransactionTagEntity("t2", "tag-work"),
          TransactionTagEntity("t3", "tag-other"),
        )
      )

    assertEquals(mapOf("tag-work" to 2, "tag-other" to 1), repository.observeUsageCounts().first())
  }
}
