package com.chiu.finance.ui.tags

import com.chiu.finance.domain.tag.Tag
import com.chiu.finance.domain.tag.TagPalette
import com.chiu.finance.testing.FakeTagRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TagViewModelTest {

  private val dispatcher = StandardTestDispatcher()
  private val repository = FakeTagRepository()
  private lateinit var viewModel: TagViewModel

  @Before
  fun setUp() {
    Dispatchers.setMain(dispatcher)
    viewModel = TagViewModel(repository)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun a_tag_is_created_with_name_icon_and_colour() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.startAdd()
    viewModel.onNameChange(" Work ")
    viewModel.onIconChange("work")
    viewModel.onColorChange(TagPalette.colors[2])

    viewModel.save()
    advanceUntilIdle()

    val saved = repository.saved.single()
    assertEquals("Work", saved.name)
    assertEquals("work", saved.icon)
    assertEquals(TagPalette.colors[2], saved.color)
    assertTrue(saved.id.isNotBlank())
  }

  @Test
  fun a_blank_name_is_rejected() = runTest(dispatcher) {
    viewModel.startAdd()
    viewModel.onNameChange("  ")

    viewModel.save()

    assertEquals(TagFormError.NameRequired, viewModel.formState.value?.error)
    assertTrue(repository.saved.isEmpty())
  }

  @Test
  fun a_duplicate_name_is_rejected_case_insensitively() = runTest(dispatcher) {
    repository.tags.value = listOf(Tag("tag-work", "Work"))
    advanceUntilIdle()
    viewModel.startAdd()
    viewModel.onNameChange("work")

    viewModel.save()

    assertEquals(TagFormError.DuplicateName, viewModel.formState.value?.error)
    assertTrue(repository.saved.isEmpty())
  }

  @Test
  fun a_rename_collision_is_rejected() = runTest(dispatcher) {
    repository.tags.value = listOf(Tag("tag-work", "Work"), Tag("tag-personal", "Personal"))
    advanceUntilIdle()
    viewModel.startEdit(repository.tags.value.first { it.id == "tag-work" })
    viewModel.onNameChange("personal")

    viewModel.save()

    assertEquals(TagFormError.DuplicateName, viewModel.formState.value?.error)
    assertTrue(repository.saved.isEmpty())
  }

  @Test
  fun archive_and_restore_delegate_to_the_repository() = runTest(dispatcher) {
    repository.tags.value = listOf(Tag("tag-work", "Work"))
    advanceUntilIdle()

    viewModel.archive("tag-work")
    viewModel.restore("tag-work")
    advanceUntilIdle()

    assertEquals(listOf("tag-work"), repository.archived)
    assertEquals(listOf("tag-work"), repository.restored)
  }

  @Test
  fun editing_an_archived_tag_keeps_it_archived() = runTest(dispatcher) {
    repository.tags.value = listOf(Tag("tag-old", "Old", archived = true))
    advanceUntilIdle()
    viewModel.startEdit(repository.tags.value.single())
    viewModel.onNameChange("Older")

    viewModel.save()
    advanceUntilIdle()

    assertTrue(repository.saved.single().archived)
  }

  @Test
  fun usage_counts_reach_the_rows() = runTest(dispatcher) {
    repository.tags.value = listOf(Tag("tag-work", "Work"), Tag("tag-old", "Old", archived = true))
    repository.counts.value = mapOf("tag-work" to 4, "tag-old" to 2)

    val state = viewModel.uiState.first { it is TagUiState.Content } as TagUiState.Content

    assertEquals(4, state.active.single().usageCount)
    assertEquals(2, state.archived.single().usageCount)
  }
}
