package com.chiu.finance.ui.navigation

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.chiu.finance.R
import com.chiu.finance.ui.icons.ChiuIcons
import com.chiu.finance.ui.theme.ChiuTheme
import com.chiu.finance.ui.theme.LocalChiuColors

enum class DockDestination(val icon: ImageVector, val labelRes: Int) {
  HOME(ChiuIcons.home, R.string.dock_home),
  TRANSACTIONS(ChiuIcons.transactions, R.string.dock_transactions),
  BUDGETS(ChiuIcons.budgets, R.string.dock_budgets),
  CALENDAR(ChiuIcons.calendar, R.string.dock_calendar),
}

/** Four destinations plus quick-add; the active destination expands into a labelled pill. */
@Composable
fun FloatingDock(
  selected: DockDestination,
  onSelect: (DockDestination) -> Unit,
  onQuickAdd: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val accents = LocalChiuColors.current
  val largeText = LocalDensity.current.fontScale >= 1.5f
  Surface(
    modifier = modifier.navigationBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
    shape = RoundedCornerShape(28.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 3.dp,
    shadowElevation = 10.dp,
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
            modifier =
              Modifier.weight(1f, fill = false)
                .animateContentSize(tween(durationMillis = 180)),
            shape = CircleShape,
            color = accents.dockActive,
            contentColor = accents.onDockActive,
          ) {
            Row(
              modifier =
                Modifier.padding(
                  horizontal = if (largeText) 12.dp else 14.dp,
                  vertical = 14.dp,
                ),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Start,
            ) {
              Icon(
                destination.icon,
                contentDescription =
                  if (largeText) stringResource(destination.labelRes) else null,
                modifier = Modifier.size(20.dp),
              )
              AnimatedVisibility(
                visible = !largeText,
                enter =
                  fadeIn(tween(durationMillis = 160)) +
                    expandHorizontally(tween(durationMillis = 180)),
                exit =
                  fadeOut(tween(durationMillis = 100)) +
                    shrinkHorizontally(tween(durationMillis = 140)),
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Spacer(Modifier.width(8.dp))
                  Text(
                    text = stringResource(destination.labelRes),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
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
              modifier = Modifier.padding(14.dp).size(20.dp),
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
          imageVector = Icons.Rounded.Add,
          contentDescription = stringResource(R.string.quick_add),
        )
      }
    }
  }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 120)
@Preview(
  name = "Dark",
  showBackground = true,
  widthDp = 360,
  heightDp = 120,
  uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Preview(
  name = "200% font",
  showBackground = true,
  widthDp = 360,
  heightDp = 160,
  fontScale = 2f,
)
@Composable
private fun FloatingDockPreview() {
  ChiuTheme {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
      FloatingDock(selected = DockDestination.HOME, onSelect = {}, onQuickAdd = {})
    }
  }
}
