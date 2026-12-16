package com.chiu.finance.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/** How a sheet host should react to a dismiss gesture (scrim, swipe, system back). */
enum class SheetDismissDecision {
  Dismiss,
  ConfirmDiscard,
  Ignore,
}

fun sheetDismissDecision(
  isDirty: Boolean,
  isSaving: Boolean,
  closing: Boolean,
): SheetDismissDecision =
  when {
    isSaving || closing -> SheetDismissDecision.Ignore
    isDirty -> SheetDismissDecision.ConfirmDiscard
    else -> SheetDismissDecision.Dismiss
  }

/**
 * Keeps the last non-null sheet form composed while the sheet hides, so save/archive/delete
 * close with `sheetState.hide()` before the ViewModel state clears. Pass the current
 * ViewModel state in and call [RetainedSheetState.clear] from `onHidden`.
 */
class RetainedSheetState<T : Any> internal constructor(
  val state: T?,
  val closing: Boolean,
  private val clearRetained: () -> Unit,
) {
  fun clear() = clearRetained()
}

@Composable
fun <T : Any> rememberRetainedSheetState(current: T?): RetainedSheetState<T> {
  var retained by remember { mutableStateOf<T?>(current) }
  LaunchedEffect(current) {
    if (current != null) retained = current
  }
  val state = current ?: retained
  val closing = current == null && retained != null
  return RetainedSheetState(state = state, closing = closing, clearRetained = { retained = null })
}
