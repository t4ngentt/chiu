package com.chiu.finance.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** A section label with the small emerald ledger rule. */
@Composable
fun SectionHeading(title: String, modifier: Modifier = Modifier) {
  Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Box(
      modifier =
        Modifier.width(16.dp)
          .height(2.dp)
          .background(MaterialTheme.colorScheme.primary)
    )
    Text(text = title, style = MaterialTheme.typography.titleMedium)
  }
}
