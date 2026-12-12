package com.chiu.finance.ui.categories

import com.chiu.finance.domain.category.Categories
import com.chiu.finance.domain.category.Category
import com.chiu.finance.domain.category.CategoryKind
import com.chiu.finance.domain.tag.TagPalette
import com.chiu.finance.testing.FakeCategoryRepository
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CategoryViewModelTest {

  private val dispatcher = StandardTestDispatcher()
  private val repository = FakeCategoryRepository()
  private lateinit var viewModel: CategoryViewModel

  @Before
  fun setUp() {
    Dispatchers.setMain(dispatcher)
    viewModel = CategoryViewModel(repository)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun categories_are_grouped_with_children_under_their_parent() = runTest(dispatcher) {
    repository.categories.value =
      listOf(
        Categories.Food,
        Category("dining", "Dining out", CategoryKind.EXPENSE, parentId = Categories.Food.id),
        Categories.Salary,
      )

    val state =
      viewModel.uiState.first { it is CategoryUiState.Content } as CategoryUiState.Content
    val expense = state.groups.first { it.kind == CategoryKind.EXPENSE }

    assertEquals(listOf("food"), expense.categories.map { it.category.id })
    assertEquals(listOf("dining"), expense.categories.single().children.map { it.id })
  }

  @Test
  fun adding_a_category_assigns_an_id_and_the_next_order() = runTest(dispatcher) {
    repository.categories.value = listOf(Categories.Food.copy(sortOrder = 5))
    advanceUntilIdle()
    viewModel.startAdd(CategoryKind.EXPENSE)
    viewModel.onNameChange("  Coffee  ")

    viewModel.save()
    advanceUntilIdle()

    val saved = repository.saved.single()
    assertEquals("Coffee", saved.name)
    assertEquals(CategoryKind.EXPENSE, saved.kind)
    assertEquals(6, saved.sortOrder)
    assertTrue(saved.id.isNotBlank())
    assertNull(viewModel.formState.value)
  }

  @Test
  fun a_blank_name_is_rejected() = runTest(dispatcher) {
    viewModel.startAdd(CategoryKind.EXPENSE)
    viewModel.onNameChange("   ")

    viewModel.save()

    assertEquals(CategoryFormError.NameRequired, viewModel.formState.value?.error)
    assertTrue(repository.saved.isEmpty())
  }

  @Test
  fun a_parent_of_another_kind_is_rejected() = runTest(dispatcher) {
    repository.categories.value = listOf(Categories.Salary)
    advanceUntilIdle()
    viewModel.startAdd(CategoryKind.EXPENSE)
    viewModel.onNameChange("Child")
    viewModel.onParentChange(Categories.Salary.id)

    viewModel.save()

    assertEquals(CategoryFormError.ParentKindMismatch, viewModel.formState.value?.error)
    assertTrue(repository.saved.isEmpty())
  }

  @Test
  fun archiving_keeps_the_category_in_storage() = runTest(dispatcher) {
    repository.categories.value = listOf(Categories.Food)
    advanceUntilIdle()
    viewModel.startEdit(Categories.Food)

    viewModel.archive()
    advanceUntilIdle()

    assertEquals(listOf(Categories.Food.id), repository.archived)
    assertNull(viewModel.formState.value)
  }

  @Test
  fun archiving_a_parent_also_archives_its_children() = runTest(dispatcher) {
    val child = Category("dining", "Dining out", CategoryKind.EXPENSE, parentId = Categories.Food.id)
    repository.categories.value = listOf(Categories.Food, child)
    advanceUntilIdle()
    viewModel.startEdit(Categories.Food)

    viewModel.archive()
    advanceUntilIdle()

    assertEquals(setOf(Categories.Food.id, child.id), repository.archived.toSet())
  }

  @Test
  fun a_new_category_uses_a_palette_colour() {
    viewModel.startAdd(CategoryKind.EXPENSE)

    assertTrue(TagPalette.colors.contains(viewModel.formState.value?.color))
  }

  @Test
  fun a_subcategory_inherits_its_parent_colour() = runTest(dispatcher) {
    repository.categories.value = listOf(Categories.Food)
    advanceUntilIdle()
    viewModel.startAdd(CategoryKind.EXPENSE)

    viewModel.onParentChange(Categories.Food.id)

    assertEquals(Categories.Food.color, viewModel.formState.value?.color)
  }

  @Test
  fun changing_a_parent_colour_updates_its_children() = runTest(dispatcher) {
    val parent = Categories.Food.copy(color = TagPalette.colors[0])
    val child = Category("dining", "Dining", CategoryKind.EXPENSE, parentId = parent.id)
    repository.categories.value = listOf(parent, child)
    advanceUntilIdle()
    viewModel.startEdit(parent)

    viewModel.onColorChange(TagPalette.colors[1])
    viewModel.save()
    advanceUntilIdle()

    assertEquals(TagPalette.colors[1], repository.saved.first { it.id == parent.id }.color)
    assertEquals(TagPalette.colors[1], repository.saved.first { it.id == child.id }.color)
  }

  @Test
  fun editing_a_category_saves_its_icon() = runTest(dispatcher) {
    repository.categories.value = listOf(Categories.Food)
    advanceUntilIdle()
    viewModel.startEdit(Categories.Food)

    viewModel.onIconChange("coffee")
    viewModel.save()
    advanceUntilIdle()

    assertEquals("coffee", repository.saved.single().icon)
  }

  @Test
  fun a_new_category_defaults_to_no_icon() {
    viewModel.startAdd(CategoryKind.EXPENSE)

    assertNull(viewModel.formState.value?.icon)
  }

  @Test
  fun choosing_a_palette_colour_saves_the_hex() = runTest(dispatcher) {
    advanceUntilIdle()
    viewModel.startAdd(CategoryKind.EXPENSE)
    viewModel.onNameChange("Coffee")
    viewModel.onColorChange(TagPalette.colors.last())

    viewModel.save()
    advanceUntilIdle()

    assertEquals(TagPalette.colors.last(), repository.saved.single().color)
  }

  @Test
  fun moving_a_category_swaps_its_order_with_the_neighbour() = runTest(dispatcher) {
    repository.categories.value =
      listOf(Categories.Food.copy(sortOrder = 0), Categories.Rent.copy(sortOrder = 1))
    advanceUntilIdle()

    viewModel.move(Categories.Rent, up = true)
    advanceUntilIdle()

    assertEquals(0, repository.saved.first { it.id == Categories.Rent.id }.sortOrder)
    assertEquals(1, repository.saved.first { it.id == Categories.Food.id }.sortOrder)
  }
}
