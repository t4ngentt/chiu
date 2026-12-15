package com.chiu.finance.ui.tags

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chiu.finance.core.id.UuidV7
import com.chiu.finance.domain.tag.Tag
import com.chiu.finance.domain.tag.TagPalette
import com.chiu.finance.domain.tag.TagRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TagViewModel @Inject constructor(private val repository: TagRepository) : ViewModel() {

  private var allTags: List<Tag> = emptyList()
  private val retryTrigger = MutableStateFlow(0)

  init {
    viewModelScope.launch {
      repository.observeAll().collect { tags -> allTags = tags }
    }
  }

  val uiState: StateFlow<TagUiState> =
    retryTrigger
      .flatMapLatest {
    combine(repository.observeAll(), repository.observeUsageCounts()) { tags, counts ->
      val rows =
        tags
          .sortedBy { it.name.lowercase() }
          .map { tag -> TagRowUi(tag, counts[tag.id] ?: 0) }
      TagUiState.Content(
        active = rows.filterNot { it.tag.archived },
        archived = rows.filter { it.tag.archived },
      ) as TagUiState
    }
          .catch { emit(TagUiState.Error) }
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TagUiState.Loading)

  fun retry() {
    retryTrigger.value = retryTrigger.value + 1
  }

  private val _formState = MutableStateFlow<TagFormState?>(null)
  val formState: StateFlow<TagFormState?> = _formState.asStateFlow()

  fun startAdd() {
    _formState.value = TagFormState(color = TagPalette.colorAt(allTags.size))
  }

  fun startEdit(tag: Tag) {
    _formState.value =
      TagFormState(
        tagId = tag.id,
        name = tag.name,
        icon = tag.icon,
        color = tag.color,
        archived = tag.archived,
      )
  }

  fun dismissForm() {
    _formState.value = null
  }

  fun onNameChange(value: String) = updateForm { it.copy(name = value, error = null) }

  fun onIconChange(icon: String?) = updateForm { it.copy(icon = icon, error = null) }

  fun onColorChange(color: String) = updateForm { it.copy(color = color, error = null) }

  fun save() {
    val form = _formState.value ?: return
    if (form.isSaving) return
    val name = form.name.trim()
    if (name.isEmpty()) return setError(TagFormError.NameRequired)
    val duplicate =
      allTags.any { tag ->
        tag.id != form.tagId && tag.name.equals(name, ignoreCase = true)
      }
    if (duplicate) return setError(TagFormError.DuplicateName)

    _formState.update { it?.copy(isSaving = true, error = null) }
    viewModelScope.launch {
      try {
        repository.save(
          Tag(
            id = form.tagId ?: UuidV7.generate(),
            name = name,
            icon = form.icon,
            color = form.color,
            archived = form.archived,
          )
        )
        _formState.value = null
      } catch (_: Exception) {
        _formState.update { it?.copy(isSaving = false, error = TagFormError.SaveFailed) }
      }
    }
  }

  fun archive(id: String) {
    viewModelScope.launch {
      try {
        repository.archive(id)
      } catch (_: Exception) {
        // The row stays visible; a retry is safe.
      }
    }
  }

  fun restore(id: String) {
    viewModelScope.launch {
      try {
        repository.restore(id)
      } catch (_: Exception) {
        // The row stays archived; a retry is safe.
      }
    }
  }

  private fun setError(error: TagFormError) {
    _formState.update { it?.copy(error = error) }
  }

  private inline fun updateForm(transform: (TagFormState) -> TagFormState) {
    _formState.update { state -> state?.let(transform) }
  }
}
