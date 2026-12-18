package com.chiu.finance.ui.navigation

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.chiu.finance.R
import com.chiu.finance.ui.icons.ChiuIcons
import com.chiu.finance.ui.motion.ChiuMotion
import com.chiu.finance.ui.theme.ChiuTheme
import com.chiu.finance.ui.theme.LocalChiuColors
import kotlin.math.roundToInt
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

enum class DockDestination(val icon: ImageVector, val labelRes: Int) {
  HOME(ChiuIcons.home, R.string.dock_home),
  TRANSACTIONS(ChiuIcons.transactions, R.string.dock_transactions),
  BUDGETS(ChiuIcons.plan, R.string.dock_budgets),
  CALENDAR(ChiuIcons.calendar, R.string.dock_calendar),
}

/**
 * Four destinations plus quick-add. One measured pill glides behind the active destination;
 * the quiet tonal surface and the dock tap are the only movement on a tab switch.
 */
@Composable
fun FloatingDock(
  selected: DockDestination,
  onSelect: (DockDestination) -> Unit,
  onQuickAdd: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val accents = LocalChiuColors.current
  // At larger text the four destinations become icon-only plus a persistent active dot;
  // full labels remain in the content descriptions instead of clipping at 360dp.
  val largeText = LocalDensity.current.fontScale >= 1.3f
  val bounds = remember { mutableStateMapOf<DockDestination, Rect>() }
  val target = bounds[selected]
  val indicatorLeft = remember { Animatable(0f) }
  val indicatorTop = remember { Animatable(0f) }
  val indicatorWidth = remember { Animatable(0f) }
  val indicatorHeight = remember { Animatable(0f) }
  var indicatorReady by remember { mutableStateOf(false) }

  LaunchedEffect(target) {
    val rect = target ?: return@LaunchedEffect
    if (!indicatorReady) {
      indicatorLeft.snapTo(rect.left)
      indicatorTop.snapTo(rect.top)
      indicatorWidth.snapTo(rect.width)
      indicatorHeight.snapTo(rect.height)
      indicatorReady = true
    } else {
      coroutineScope {
        launch { indicatorLeft.animateTo(rect.left, ChiuMotion.tab()) }
        launch { indicatorTop.animateTo(rect.top, ChiuMotion.tab()) }
        launch { indicatorWidth.animateTo(rect.width, ChiuMotion.tab()) }
        launch { indicatorHeight.animateTo(rect.height, ChiuMotion.tab()) }
      }
    }
  }

  Surface(
    modifier =
      modifier
        .navigationBarsPadding()
        .padding(horizontal = 12.dp, vertical = 10.dp),
    shape = RoundedCornerShape(28.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 3.dp,
    shadowElevation = 10.dp,
  ) {
    // Animate inside Surface: applying animateContentSize to the Surface itself clips its
    // rounded elevation shadow into a rectangular backplate.
    Box(modifier = Modifier.animateContentSize(animationSpec = ChiuMotion.tab())) {
      if (target != null) {
        Box(
          modifier =
            Modifier.offset {
                IntOffset(
                  indicatorLeft.value.roundToInt(),
                  indicatorTop.value.roundToInt(),
                )
              }
              .size(
                width = with(LocalDensity.current) { indicatorWidth.value.toDp() },
                height = with(LocalDensity.current) { indicatorHeight.value.toDp() },
              )
              .background(accents.dockActive, RoundedCornerShape(50))
              .testTag("dock-indicator"),
        )
      }
      Row(
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        DockDestination.entries.forEach { destination ->
          val active = destination == selected
          val label = stringResource(destination.labelRes)
          val itemModifier =
            Modifier.semantics(mergeDescendants = true) {
                role = Role.Tab
                this.selected = active
                contentDescription = label
              }
              .onGloballyPositioned { coordinates -> bounds[destination] = coordinates.boundsInParent() }
              .clip(RoundedCornerShape(50))
              .clickable(role = Role.Tab) { onSelect(destination) }
          if (active) {
            Row(
              modifier =
                itemModifier
                  .heightIn(min = 48.dp)
                  .padding(horizontal = if (largeText) 14.dp else 10.dp)
                  .testTag("dock-${destination.name}"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
            ) {
              Icon(
                destination.icon,
                contentDescription = null,
                tint = accents.onDockActive,
                modifier = Modifier.size(20.dp),
              )
              if (!largeText) {
                val visibleState = remember { MutableTransitionState(false) }
                visibleState.targetState = true
                AnimatedVisibility(
                  visibleState = visibleState,
                  enter = fadeIn(ChiuMotion.tab()),
                  exit = fadeOut(ChiuMotion.micro()),
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.width(6.dp))
                    Text(
                      text = label,
                      style = MaterialTheme.typography.labelMedium,
                      color = accents.onDockActive,
                      maxLines = 1,
                      softWrap = false,
                    )
                  }
                }
              } else {
                Box(
                  modifier =
                    Modifier.padding(start = 4.dp).size(4.dp).background(
                      MaterialTheme.colorScheme.primary,
                      CircleShape,
                    )
                )
              }
            }
          } else {
            Box(
              modifier =
                itemModifier.size(48.dp).testTag("dock-${destination.name}"),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = destination.icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
        Spacer(Modifier.width(2.dp))
        FloatingActionButton(
          onClick = onQuickAdd,
          shape = CircleShape,
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary,
          modifier = Modifier.size(48.dp),
        ) {
          Icon(
            imageVector = ChiuIcons.add,
            contentDescription = stringResource(R.string.quick_add),
          )
        }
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

@Preview(name = "Transactions active", showBackground = true, widthDp = 360, heightDp = 120)
@Preview(
  name = "Transactions active 1.3x",
  showBackground = true,
  widthDp = 360,
  heightDp = 120,
  fontScale = 1.3f,
)
@Composable
private fun FloatingDockTransactionsPreview() {
  ChiuTheme {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
      FloatingDock(selected = DockDestination.TRANSACTIONS, onSelect = {}, onQuickAdd = {})
    }
  }
}

@Preview(name = "Plan active", showBackground = true, widthDp = 360, heightDp = 120)
@Composable
private fun FloatingDockPlanPreview() {
  ChiuTheme {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
      FloatingDock(selected = DockDestination.BUDGETS, onSelect = {}, onQuickAdd = {})
    }
  }
}

@Preview(name = "Calendar active", showBackground = true, widthDp = 360, heightDp = 120)
@Composable
private fun FloatingDockCalendarPreview() {
  ChiuTheme {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
      FloatingDock(selected = DockDestination.CALENDAR, onSelect = {}, onQuickAdd = {})
    }
  }
}
