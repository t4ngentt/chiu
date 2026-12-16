package com.chiu.finance.ui.security

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.chiu.finance.ui.motion.ChiuMotion

/**
 * Keeps the main shell composed while the lock overlay is shown, preserving navigation and
 * local UI state across lock/unlock. Locked content is removed from semantics and touches
 * outside the lock surface are consumed.
 */
@Composable
fun LockShell(
  locked: Boolean,
  modifier: Modifier = Modifier,
  lockContent: @Composable () -> Unit,
  content: @Composable () -> Unit,
) {
  val contentAlpha = remember { Animatable(1f) }
  val focusManager = LocalFocusManager.current
  val keyboard = LocalSoftwareKeyboardController.current
  var wasLocked by remember { mutableStateOf(locked) }
  LaunchedEffect(locked) {
    if (locked) {
      // Locking must not leave a text caret or keyboard waiting behind the overlay.
      focusManager.clearFocus(force = true)
      keyboard?.hide()
    } else if (wasLocked) {
      contentAlpha.snapTo(0f)
      contentAlpha.animateTo(1f, animationSpec = ChiuMotion.micro<Float>())
    }
    wasLocked = locked
  }

  Box(modifier.fillMaxSize()) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .alpha(contentAlpha.value)
          .focusProperties { canFocus = !locked }
          .then(
            if (locked) Modifier.clearAndSetSemantics {} else Modifier
          )
    ) {
      CompositionLocalProvider(LocalLocked provides locked) { content() }
    }
    if (locked) {
      Box(
        modifier =
          Modifier.fillMaxSize().pointerInput(Unit) {
            awaitPointerEventScope {
              while (true) {
                awaitPointerEvent().changes.forEach { it.consume() }
              }
            }
          }
      )
      lockContent()
    }
  }
}
