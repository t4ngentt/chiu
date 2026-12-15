package com.chiu.finance.ui.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chiu.finance.core.id.UuidV7
import com.chiu.finance.domain.category.Category
import com.chiu.finance.domain.category.CategoryKind
import com.chiu.finance.domain.category.CategoryRepository
import com.chiu.finance.domain.tag.TagPalette
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CategoryViewModel @Inject constructor(private val repository: CategoryRepository) :
  ViewModel() {

  private var active: List<Category> = emptyList()
  private val retryTrigger = MutableStateFlow(0)

  init {
    viewModelScope.launch {
      repository.observeActive().collect { categories -> active = categories }
    }
  }

  val uiState: StateFlow<CategoryUiState> =
    retryTrigger
      .flatMapLatest {
    repository
      .observeActive()
      .map<List<Category>, CategoryUiState> { categories ->
        active = categories
        CategoryUiState.Content(
          CategoryKind.entries.map { kind ->
            val ofKind = categories.filter { it.kind == kind }.sortedBy { it.sortOrder }
            CategoryGroupUi(
              kind = kind,
              categories =
                ofKind
                  .filter { it.parentId == null }
                  .map { parent ->
                    CategoryNodeUi(
                      category = parent,
                      children = ofKind.filter { it.parentId == parent.id },
                    )
                  },
            )
          }
        )
      }
          .catch { emit(CategoryUiState.Error) }
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CategoryUiState.Loading)

  fun retry() {
    retryTrigger.value = retryTrigger.value + 1
  }

  private val _formState = MutableStateFlow<CategoryFormState?>(null)
  val formState: StateFlow<CategoryFormState?> = _formState.asStateFlow()

  fun startAdd(kind: CategoryKind) {
    _formState.value =
      CategoryFormState(
        kind = kind,
        color = TagPalette.colorAt(active.count { it.kind == kind }),
        sortOrder = nextSortOrder(kind, parentId = null),
      )
  }

  fun startEdit(category: Category) {
    _formState.value =
      CategoryFormState(
        categoryId = category.id,
        name = category.name,
        kind = category.kind,
        parentId = category.parentId,
        icon = category.icon,
        color = category.color ?: "#5B616B",
        sortOrder = category.sortOrder,
        archived = category.archived,
      )
  }

  fun dismissForm() {
    _formState.value = null
  }

  fun onNameChange(value: String) = updateForm { it.copy(name = value, error = null) }

  fun onKindChange(kind: CategoryKind) = updateForm {
    val parentStillValid = active.firstOrNull { c -> c.id == it.parentId }?.kind == kind
    it.copy(
      kind = kind,
      parentId = it.parentId.takeIf { _ -> parentStillValid },
      sortOrder = if (it.categoryId == null) nextSortOrder(kind, it.parentId) else it.sortOrder,
      error = null,
    )
  }

  fun onParentChange(parentId: String?) = updateForm {
    val parent = parentId?.let { id -> active.firstOrNull { it.id == id } }
    it.copy(
      parentId = parentId,
      color = if (it.categoryId == null && parent != null) parent.color ?: it.color else it.color,
      sortOrder = if (it.categoryId == null) nextSortOrder(it.kind, parentId) else it.sortOrder,
      error = null,
    )
  }

  fun onColorChange(color: String) = updateForm { it.copy(color = color, error = null) }

  fun onIconChange(icon: String?) = updateForm { it.copy(icon = icon, error = null) }

  fun save() {
    val form = _formState.value ?: return
    val name = form.name.trim()
    if (name.isEmpty()) return setError(CategoryFormError.NameRequired)
    val parent = form.parentId?.let { id -> active.firstOrNull { it.id == id } }
    if (parent != null && parent.kind != form.kind) {
      return setError(CategoryFormError.ParentKindMismatch)
    }

    _formState.update { it?.copy(isSaving = true, error = null) }
    viewModelScope.launch {
      try {
        repository.save(
          Category(
            id = form.categoryId ?: UuidV7.generate(),
            name = name,
            kind = form.kind,
            parentId = parent?.id,
            icon = form.icon,
            color = form.color,
            sortOrder = form.sortOrder,
            archived = form.archived,
          )
        )
        if (form.categoryId != null && form.parentId == null) {
          active
            .filter { it.parentId == form.categoryId && it.color != form.color }
            .forEach { child -> repository.save(child.copy(color = form.color)) }
        }
        _formState.value = null
      } catch (_: Exception) {
        _formState.update { it?.copy(isSaving = false, error = CategoryFormError.SaveFailed) }
      }
    }
  }

  fun archive() {
    val form = _formState.value ?: return
    val id = form.categoryId ?: return
    val children = active.filter { it.parentId == id }
    viewModelScope.launch {
      try {
        repository.archive(id)
        children.forEach { repository.archive(it.id) }
        _formState.value = null
      } catch (_: Exception) {
        _formState.update { it?.copy(error = CategoryFormError.ArchiveFailed) }
      }
    }
  }

  /** Moves a category one place up or down among its siblings, persisting both orders. */
  fun move(category: Category, up: Boolean) {
    val siblings =
      active
        .filter { it.kind == category.kind && it.parentId == category.parentId }
        .sortedBy { it.sortOrder }
    val index = siblings.indexOfFirst { it.id == category.id }
    if (index < 0) return
    val otherIndex = if (up) index - 1 else index + 1
    if (otherIndex !in siblings.indices) return
    val other = siblings[otherIndex]
    viewModelScope.launch {
      try {
        repository.save(category.copy(sortOrder = other.sortOrder))
        repository.save(other.copy(sortOrder = category.sortOrder))
      } catch (_: Exception) {
        // Ordering is cosmetic; a failed move leaves both rows unchanged on the next read.
      }
    }
  }

  private fun nextSortOrder(kind: CategoryKind, parentId: String?): Int =
    (active.filter { it.kind == kind && it.parentId == parentId }.maxOfOrNull { it.sortOrder } ?: -1) +
      1

  private fun setError(error: CategoryFormError) {
    _formState.update { it?.copy(error = error) }
  }

  private inline fun updateForm(transform: (CategoryFormState) -> CategoryFormState) {
    _formState.update { state -> state?.let(transform) }
  }
}
