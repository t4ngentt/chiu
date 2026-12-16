package com.chiu.finance.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.chiu.finance.ui.theme.LocalChiuColors

/**
 * One selection-row grammar: a 48dp minimum target, a 16dp text edge, and a trailing
 * radio anchored to the title line even when the subtitle wraps at large text sizes.
 */
@Composable
fun ChiuChoiceRow(
  title: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  subtitle: String? = null,
  boxed: Boolean = false,
  role: Role = Role.RadioButton,
) {
  val shape = RoundedCornerShape(12.dp)
  val container =
    if (boxed) {
      Modifier
        .clip(shape)
        .background(
          if (selected) LocalChiuColors.current.sage else MaterialTheme.colorScheme.surface
        )
        .border(
          BorderStroke(
            if (selected) 1.5.dp else 1.dp,
            if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outlineVariant,
          ),
          shape,
        )
    } else {
      Modifier
    }
  val base =
    modifier
      .fillMaxWidth()
      .heightIn(min = 48.dp)
      .then(container)
      .selectable(selected = selected, role = role, onClick = onClick)
      .padding(horizontal = 16.dp, vertical = 8.dp)
  val content: @Composable () -> Unit = {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        modifier = Modifier.weight(1f),
      )
      RadioButton(selected = selected, onClick = null)
    }
    if (subtitle != null) {
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(end = 48.dp),
      )
    }
  }
  if (boxed) {
    Box(modifier = base) {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        content()
      }
    }
  } else {
    Column(
      modifier = base,
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      content()
    }
  }
}
