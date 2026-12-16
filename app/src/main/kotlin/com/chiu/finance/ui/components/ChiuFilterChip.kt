package com.chiu.finance.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.chiu.finance.ui.icons.ChiuIcons

/** Filter chip whose selection is never colour-only: a check icon marks the chosen state. */
@Composable
fun ChiuFilterChip(
  selected: Boolean,
  onClick: () -> Unit,
  label: @Composable () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
) {
  FilterChip(
    selected = selected,
    onClick = onClick,
    label = label,
    modifier = modifier,
    enabled = enabled,
    leadingIcon =
      if (selected) {
        {
          Icon(
            imageVector = ChiuIcons.check,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
        }
      } else {
        null
      },
  )
}
