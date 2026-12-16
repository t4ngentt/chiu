package com.chiu.finance.ui.security

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier

/**
 * True while the app lock is showing. Modal dialogs, bottom sheets and popup menus live in
 * separate Android windows above the Activity's content window, so they must not be composed
 * at all while locked. Hosts keep their remember/ViewModel state and reappear on unlock.
 */
val LocalLocked = staticCompositionLocalOf { false }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChiuModalBottomSheet(
  onDismissRequest: () -> Unit,
  modifier: Modifier = Modifier,
  sheetState: SheetState? = null,
  isSaving: Boolean = false,
  closing: Boolean = false,
  onHidden: (() -> Unit)? = null,
  content: @Composable ColumnScope.() -> Unit,
) {
  if (LocalLocked.current) return
  val saving = rememberUpdatedState(isSaving)
  val isClosing = rememberUpdatedState(closing)
  val resolvedState =
    sheetState
      ?: rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { value ->
          !(value == SheetValue.Hidden && saving.value && !isClosing.value)
        },
      )
  if (onHidden != null) {
    LaunchedEffect(closing) {
      if (closing) {
        runCatching { resolvedState.hide() }
        onHidden()
      }
    }
  }
  ModalBottomSheet(
    onDismissRequest = {
      if (!saving.value && !isClosing.value) onDismissRequest()
    },
    modifier = modifier,
    sheetState = resolvedState,
    content = content,
  )
}

@Composable
fun ChiuAlertDialog(
  onDismissRequest: () -> Unit,
  confirmButton: @Composable () -> Unit,
  modifier: Modifier = Modifier,
  dismissButton: (@Composable () -> Unit)? = null,
  icon: (@Composable () -> Unit)? = null,
  title: (@Composable () -> Unit)? = null,
  text: (@Composable () -> Unit)? = null,
) {
  if (LocalLocked.current) return
  AlertDialog(
    onDismissRequest = onDismissRequest,
    confirmButton = confirmButton,
    modifier = modifier,
    dismissButton = dismissButton,
    icon = icon,
    title = title,
    text = text,
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChiuDatePickerDialog(
  onDismissRequest: () -> Unit,
  confirmButton: @Composable () -> Unit,
  dismissButton: (@Composable () -> Unit)? = null,
  content: @Composable ColumnScope.() -> Unit,
) {
  if (LocalLocked.current) return
  DatePickerDialog(
    onDismissRequest = onDismissRequest,
    confirmButton = confirmButton,
    dismissButton = dismissButton,
    content = content,
  )
}

@Composable
fun ChiuDropdownMenu(
  expanded: Boolean,
  onDismissRequest: () -> Unit,
  content: @Composable ColumnScope.() -> Unit,
) {
  if (LocalLocked.current) return
  DropdownMenu(
    expanded = expanded,
    onDismissRequest = onDismissRequest,
    content = content,
  )
}
