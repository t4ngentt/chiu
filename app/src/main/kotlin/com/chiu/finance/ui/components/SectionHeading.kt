package com.chiu.finance.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.chiu.finance.ui.theme.sectionTitle

/**
 * A plain section label. The repeated emerald tick was decorative chrome; the heading now
 * relies on type and spacing instead of a rule above every section.
 */
@Composable
fun SectionHeading(title: String, modifier: Modifier = Modifier) {
  Text(
    text = title,
    style = MaterialTheme.typography.sectionTitle,
    modifier = modifier.semantics { heading() },
  )
}
