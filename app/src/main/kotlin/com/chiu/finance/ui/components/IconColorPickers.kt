package com.chiu.finance.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.chiu.finance.R
import com.chiu.finance.domain.tag.TagPalette
import com.chiu.finance.ui.icons.CategoryIconChoices
import com.chiu.finance.ui.icons.ChiuIcons
import com.chiu.finance.ui.theme.swatchColor

/** The shared 40-icon picker used by category and tag editors. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IconPicker(
  selected: String?,
  onSelect: (String?) -> Unit,
  modifier: Modifier = Modifier,
) {
  FlowRow(
    modifier = modifier,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp),
    maxItemsInEachRow = 6,
  ) {
    IconChoiceCell(
      selected = selected == null,
      description = stringResource(R.string.icon_none),
      icon = ChiuIcons.category(null),
      onClick = { onSelect(null) },
    )
    CategoryIconChoices.forEach { choice ->
      IconChoiceCell(
        selected = selected == choice.key,
        description = stringResource(choice.labelRes),
        icon = ChiuIcons.category(choice.key),
        onClick = { onSelect(choice.key) },
      )
    }
  }
}

/** The shared 10-colour palette used by category and tag editors. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColorPicker(
  selected: String,
  onSelect: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  FlowRow(
    modifier = modifier,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp),
    maxItemsInEachRow = 6,
  ) {
    TagPalette.colors.forEachIndexed { index, hex ->
      val isSelected = selected.equals(hex, ignoreCase = true)
      val label = paletteLabel(index)
      Box(
        modifier =
          Modifier.size(48.dp)
            .clip(CircleShape)
            .selectable(
              selected = isSelected,
              role = Role.RadioButton,
              onClick = { onSelect(hex) },
            )
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
      ) {
        Box(
          modifier =
            Modifier.size(36.dp)
              .clip(CircleShape)
              .background(swatchColor(hex))
              .border(
                width = if (isSelected) 3.dp else 0.dp,
                color = MaterialTheme.colorScheme.onSurface,
                shape = CircleShape,
              ),
          contentAlignment = Alignment.Center,
        ) {
          if (isSelected) {
            val checkColor =
              if (swatchColor(hex).luminance() > 0.5f) Color.Black else Color.White
            Icon(
              imageVector = ChiuIcons.check,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
              tint = checkColor,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun IconChoiceCell(
  selected: Boolean,
  description: String,
  icon: ImageVector,
  onClick: () -> Unit,
) {
  Box(
    modifier =
      Modifier.size(48.dp)
        .clip(CircleShape)
        .selectable(
          selected = selected,
          role = Role.RadioButton,
          onClick = onClick,
        )
        .semantics { contentDescription = description },
    contentAlignment = Alignment.Center,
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
          ),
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
