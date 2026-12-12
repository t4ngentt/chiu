package com.chiu.finance.ui.categories

import com.chiu.finance.domain.category.Category
import com.chiu.finance.domain.category.CategoryKind
import com.chiu.finance.domain.tag.TagPalette

data class CategoryGroupUi(val kind: CategoryKind, val categories: List<CategoryNodeUi>)

/** A top-level category with its children, ready for display. */
data class CategoryNodeUi(val category: Category, val children: List<Category>) {
  val isParent: Boolean
    get() = children.isNotEmpty()
}

sealed interface CategoryUiState {
  data object Loading : CategoryUiState

  data class Content(val groups: List<CategoryGroupUi>) : CategoryUiState

  data object Error : CategoryUiState
}

enum class CategoryFormError {
  NameRequired,
  ParentKindMismatch,
  SaveFailed,
  ArchiveFailed,
}

data class CategoryFormState(
  val categoryId: String? = null,
  val name: String = "",
  val kind: CategoryKind = CategoryKind.EXPENSE,
  val parentId: String? = null,
  val icon: String? = null,
  val color: String = TagPalette.colors.first(),
  val sortOrder: Int = 0,
  val archived: Boolean = false,
  val isSaving: Boolean = false,
  val error: CategoryFormError? = null,
) {
  val isEditing: Boolean
    get() = categoryId != null
}
