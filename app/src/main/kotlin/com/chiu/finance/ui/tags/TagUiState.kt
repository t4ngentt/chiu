package com.chiu.finance.ui.tags

import com.chiu.finance.domain.tag.Tag
import com.chiu.finance.domain.tag.TagPalette

data class TagRowUi(val tag: Tag, val usageCount: Int)

sealed interface TagUiState {
  data object Loading : TagUiState

  data class Content(val active: List<TagRowUi>, val archived: List<TagRowUi>) : TagUiState

  data object Error : TagUiState
}

enum class TagFormError {
  NameRequired,
  DuplicateName,
  SaveFailed,
}

data class TagFormState(
  val tagId: String? = null,
  val name: String = "",
  val icon: String? = null,
  val color: String = TagPalette.colors.first(),
  val archived: Boolean = false,
  val isSaving: Boolean = false,
  val error: TagFormError? = null,
) {
  val isEditing: Boolean
    get() = tagId != null
}
