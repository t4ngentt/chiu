package com.chiu.finance.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.chiu.finance.R

enum class DockDestination(val icon: ImageVector, val labelRes: Int) {
  HOME(Icons.Default.Home, R.string.dock_home),
  TRANSACTIONS(Icons.Default.List, R.string.dock_transactions),
  BUDGETS(Icons.Default.AccountBox, R.string.dock_budgets),
  CALENDAR(Icons.Default.DateRange, R.string.dock_calendar),
}

/** Four destinations plus quick-add; the active destination expands into a labelled pill. */
@Composable
fun FloatingDock(
  selected: DockDestination,
  onSelect: (DockDestination) -> Unit,
  onQuickAdd: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.padding(horizontal = 16.dp, vertical = 12.dp),
    shape = RoundedCornerShape(28.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 3.dp,
    shadowElevation = 8.dp,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      DockDestination.entries.forEach { destination ->
        val active = destination == selected
        if (active) {
          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(destination.icon, contentDescription = null, modifier = Modifier.size(20.dp))
              Text(
                text = stringResource(destination.labelRes),
                style = MaterialTheme.typography.labelLarge,
              )
            }
          }
        } else {
          Surface(
            onClick = { onSelect(destination) },
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
          ) {
            Icon(
              imageVector = destination.icon,
              contentDescription = stringResource(destination.labelRes),
              modifier = Modifier.padding(12.dp).size(20.dp),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
      Spacer(Modifier.width(4.dp))
      FloatingActionButton(
        onClick = onQuickAdd,
        shape = CircleShape,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier.size(48.dp),
      ) {
        Icon(
          imageVector = Icons.Default.Add,
          contentDescription = stringResource(R.string.quick_add),
        )
      }
    }
  }
}
