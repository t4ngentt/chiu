package com.chiu.finance.ui.categories

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.chiu.finance.ui.security.ChiuModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chiu.finance.R
import com.chiu.finance.domain.category.Category
import com.chiu.finance.domain.category.CategoryKind
import com.chiu.finance.domain.tag.TagPalette
import com.chiu.finance.ui.components.CategoryMark
import com.chiu.finance.ui.components.ChiuErrorState
import com.chiu.finance.ui.components.ChiuSaveButton
import com.chiu.finance.ui.components.rememberRetainedSheetState
import com.chiu.finance.ui.icons.CategoryIconChoices
import com.chiu.finance.ui.icons.ChiuIcons

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryScreen(
  viewModel: CategoryViewModel,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val form by viewModel.formState.collectAsStateWithLifecycle()
  val retainedForm = rememberRetainedSheetState(form)

  Scaffold(
    modifier = modifier,
    topBar = {
      TopAppBar(
        title = { Text(stringResource(R.string.categories_title)) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = stringResource(R.string.back),
            )
          }
        },
      )
    },
    floatingActionButton = {
      if (retainedForm.state == null) {
        ExtendedFloatingActionButton(
          onClick = { viewModel.startAdd(CategoryKind.EXPENSE) },
          icon = { Icon(Icons.Default.Add, contentDescription = null) },
          text = { Text(stringResource(R.string.add_category)) },
        )
      }
    },
  ) { padding ->
    when (val state = uiState) {
      CategoryUiState.Loading ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
          CircularProgressIndicator()
        }
      CategoryUiState.Error ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
          ChiuErrorState(onRetry = viewModel::retry)
        }
      is CategoryUiState.Content ->
        CategoryList(
          groups = state.groups,
          modifier = Modifier.padding(padding),
          onEdit = viewModel::startEdit,
          onMove = viewModel::move,
        )
    }
  }

  retainedForm.state?.let { state ->
    CategoryFormSheet(
      state = if (retainedForm.closing) state.copy(isSaving = false) else state,
      active = (uiState as? CategoryUiState.Content)?.groups?.flatMap { group ->
        group.categories.flatMap { listOf(it.category) + it.children }
      }.orEmpty(),
      onDismiss = viewModel::dismissForm,
      closing = retainedForm.closing,
      onHidden = retainedForm::clear,
      onNameChange = viewModel::onNameChange,
      onKindChange = viewModel::onKindChange,
      onParentChange = viewModel::onParentChange,
      onIconChange = viewModel::onIconChange,
      onColorChange = viewModel::onColorChange,
      onSave = viewModel::save,
      onArchive = viewModel::archive,
    )
  }
}

@Composable
private fun CategoryList(
  groups: List<CategoryGroupUi>,
  modifier: Modifier,
  onEdit: (Category) -> Unit,
  onMove: (Category, Boolean) -> Unit,
) {
  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    groups.forEach { group ->
      item(key = "header-${group.kind}") {
        Text(
          text =
            stringResource(
              if (group.kind == CategoryKind.EXPENSE) R.string.expense_categories
              else R.string.income_categories
            ),
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
        )
      }
      group.categories.forEach { node ->
        item(key = node.category.id) {
          CategoryRow(node.category, indented = false, onEdit = onEdit, onMove = onMove)
        }
        items(node.children, key = { it.id }) { child ->
          CategoryRow(child, indented = true, onEdit = onEdit, onMove = onMove)
        }
      }
    }
  }
}

@Composable
private fun CategoryRow(
  category: Category,
  indented: Boolean,
  onEdit: (Category) -> Unit,
  onMove: (Category, Boolean) -> Unit,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clickable { onEdit(category) }
        .padding(start = if (indented) 24.dp else 0.dp, top = 8.dp, bottom = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier =
        Modifier.size(32.dp)
          .clip(CircleShape)
          .background(parseColor(category.color)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = categoryIcon(category.icon),
        contentDescription = null,
        tint = Color.White,
        modifier = Modifier.size(18.dp),
      )
    }
    Spacer(Modifier.width(12.dp))
    Text(
      text = category.name,
      style = MaterialTheme.typography.titleMedium,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f),
    )
    IconButton(onClick = { onMove(category, true) }) {
      Icon(
        imageVector = Icons.Default.KeyboardArrowUp,
        contentDescription = stringResource(R.string.move_up),
      )
    }
    IconButton(onClick = { onMove(category, false) }) {
      Icon(
        imageVector = Icons.Default.KeyboardArrowDown,
        contentDescription = stringResource(R.string.move_down),
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun CategoryFormSheet(
  state: CategoryFormState,
  active: List<Category>,
  onDismiss: () -> Unit,
  onNameChange: (String) -> Unit,
  onKindChange: (CategoryKind) -> Unit,
  onParentChange: (String?) -> Unit,
  onIconChange: (String?) -> Unit,
  onColorChange: (String) -> Unit,
  onSave: () -> Unit,
  onArchive: () -> Unit,
  closing: Boolean = false,
  onHidden: () -> Unit = {},
) {
  ChiuModalBottomSheet(
    onDismissRequest = onDismiss,
    isSaving = state.isSaving,
    closing = closing,
    onHidden = onHidden,
  ) {
    Column(modifier = Modifier.fillMaxWidth().imePadding()) {
      Column(
        modifier =
          Modifier.weight(1f, fill = false)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(top = 4.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
      Text(
        text =
          stringResource(
            if (state.isEditing) R.string.edit_category else R.string.add_category
          ),
        style = MaterialTheme.typography.headlineSmall,
      )

      OutlinedTextField(
        value = state.name,
        onValueChange = onNameChange,
        label = { Text(stringResource(R.string.category_name)) },
        isError = state.error == CategoryFormError.NameRequired,
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        val previewCategory =
          Category(
            id = "preview",
            name = state.name.ifBlank { "Category" },
            kind = state.kind,
            icon = state.icon,
            color = state.color,
          )
        CategoryMark(
          category = previewCategory,
          modifier = Modifier.testTag("category-mark-preview"),
        )
        Text(
          text = state.name.ifBlank { stringResource(R.string.preview) },
          style = MaterialTheme.typography.titleMedium,
        )
      }

      Text(stringResource(R.string.icon), style = MaterialTheme.typography.labelLarge)
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        maxItemsInEachRow = 6,
      ) {
        IconChoiceCell(
          selected = state.icon == null,
          description = stringResource(R.string.icon_none),
          icon = ChiuIcons.category(null),
          onClick = { onIconChange(null) },
        )
        CategoryIconChoices.forEach { choice ->
          IconChoiceCell(
            selected = state.icon == choice.key,
            description = stringResource(choice.labelRes),
            icon = ChiuIcons.category(choice.key),
            onClick = { onIconChange(choice.key) },
          )
        }
      }

      Text(stringResource(R.string.category_kind), style = MaterialTheme.typography.labelLarge)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CategoryKind.entries.forEach { kind ->
          FilterChip(
            selected = state.kind == kind,
            onClick = { onKindChange(kind) },
            label = {
              Text(
                stringResource(
                  if (kind == CategoryKind.EXPENSE) R.string.expense else R.string.income
                )
              )
            },
          )
        }
      }

      Text(stringResource(R.string.parent_category), style = MaterialTheme.typography.labelLarge)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
          selected = state.parentId == null,
          onClick = { onParentChange(null) },
          label = { Text(stringResource(R.string.no_parent)) },
        )
        active
          .filter { it.kind == state.kind && it.parentId == null && it.id != state.categoryId }
          .forEach { parent ->
            FilterChip(
              selected = state.parentId == parent.id,
              onClick = { onParentChange(parent.id) },
              label = { Text(parent.name) },
            )
          }
      }

      Text(stringResource(R.string.color), style = MaterialTheme.typography.labelLarge)
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        maxItemsInEachRow = 8,
      ) {
        TagPalette.colors.forEachIndexed { index, hex ->
          val selected = state.color.equals(hex, ignoreCase = true)
          val label = paletteLabel(index)
          Box(
            modifier =
              Modifier.size(36.dp)
                .clip(CircleShape)
                .background(parseColor(hex))
                .border(
                  width = if (selected) 3.dp else 0.dp,
                  color = MaterialTheme.colorScheme.onSurface,
                  shape = CircleShape,
                )
                .clickable { onColorChange(hex) }
                .semantics { contentDescription = label },
            contentAlignment = Alignment.Center,
          ) {
            if (selected) {
              val checkColor =
                if (parseColor(hex).luminance() > 0.5f) Color.Black else Color.White
              Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = checkColor,
              )
            }
          }
        }
      }

      }
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      Column(
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        state.error?.let { error ->
          Text(
            text = stringResource(categoryErrorRes(error)),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
          )
        }
        ChiuSaveButton(
          isSaving = state.isSaving,
          onClick = onSave,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(stringResource(if (state.isSaving) R.string.saving else R.string.save))
        }

        if (state.isEditing) {
          TextButton(onClick = onArchive, enabled = !state.isSaving) {
            Text(
              text = stringResource(R.string.archive_category),
              color = MaterialTheme.colorScheme.error,
            )
          }
        }
      }
    }
  }
}

private fun parseColor(hex: String?): Color =
  runCatching {
    Color(android.graphics.Color.parseColor(hex ?: "#5B616B"))
  }
    .getOrDefault(Color(0xFF5B616B))

@Composable
private fun IconChoiceCell(
  selected: Boolean,
  description: String,
  icon: ImageVector,
  onClick: () -> Unit,
) {
  Box(
    modifier =
      Modifier.size(44.dp)
        .clip(CircleShape)
        .background(
          if (selected) MaterialTheme.colorScheme.primaryContainer
          else MaterialTheme.colorScheme.surfaceVariant
        )
        .border(
          width = if (selected) 2.dp else 1.dp,
          color =
            if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outlineVariant,
          shape = CircleShape,
        )
        .clickable(onClick = onClick)
        .semantics { contentDescription = description },
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      modifier = Modifier.size(22.dp),
      tint =
        if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun paletteLabel(index: Int): String =
  stringResource(
    when (index) {
      0 -> R.string.palette_amber
      1 -> R.string.palette_fern
      2 -> R.string.palette_indigo
      3 -> R.string.palette_coral
      4 -> R.string.palette_rose
      5 -> R.string.palette_orchid
      6 -> R.string.palette_ember
      7 -> R.string.palette_sky
      8 -> R.string.palette_violet
      else -> R.string.palette_mint
    }
  )

private fun categoryIcon(icon: String?): ImageVector = ChiuIcons.category(icon)

private fun categoryErrorRes(error: CategoryFormError): Int =
  when (error) {
    CategoryFormError.NameRequired -> R.string.error_name_required
    CategoryFormError.ParentKindMismatch -> R.string.error_parent_kind
    CategoryFormError.SaveFailed -> R.string.error_category_save_failed
    CategoryFormError.ArchiveFailed -> R.string.error_category_archive_failed
  }
