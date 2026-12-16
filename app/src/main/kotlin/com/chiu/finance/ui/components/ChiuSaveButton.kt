package com.chiu.finance.ui.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

/** Primary save action with an inline spinner and disabled saving state. */
@Composable
fun ChiuSaveButton(
  isSaving: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  content: @Composable RowScope.() -> Unit,
) {
  Button(
    onClick = onClick,
    enabled = enabled && !isSaving,
    modifier = modifier,
  ) {
    if (isSaving) {
      CircularProgressIndicator(
        modifier = Modifier.size(18.dp).testTag("chiu-save-spinner"),
        strokeWidth = 2.dp,
        color = LocalContentColor.current,
      )
      Spacer(Modifier.width(8.dp))
    }
    content()
  }
}
