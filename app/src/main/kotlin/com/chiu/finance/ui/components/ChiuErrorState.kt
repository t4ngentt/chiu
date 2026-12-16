package com.chiu.finance.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.chiu.finance.R
import com.chiu.finance.ui.theme.LocalChiuColors

/** The shared recoverable load-error state: title, explanation, and one retry action. */
@Composable
fun ChiuErrorState(
  modifier: Modifier = Modifier,
  title: String = stringResource(R.string.error_load_title),
  body: String = stringResource(R.string.error_load_body),
  actionLabel: String = stringResource(R.string.retry),
  onRetry: (() -> Unit)? = null,
) {
  Column(
    modifier = modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(32.dp),
    verticalArrangement = Arrangement.Center,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Box(
      modifier =
        Modifier.size(72.dp).clip(CircleShape).background(MaterialTheme.colorScheme.errorContainer),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Rounded.ErrorOutline,
        contentDescription = null,
        modifier = Modifier.size(32.dp),
        tint = MaterialTheme.colorScheme.onErrorContainer,
      )
    }
    Spacer(Modifier.height(20.dp))
    Text(
      text = title,
      style = MaterialTheme.typography.headlineSmall,
      textAlign = TextAlign.Center,
    )
    Spacer(Modifier.height(8.dp))
    Text(
      text = body,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )
    if (onRetry != null) {
      Spacer(Modifier.height(24.dp))
      Button(onClick = onRetry) { Text(actionLabel) }
    }
  }
}
