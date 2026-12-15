package com.chiu.finance.ui.security

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.clearAndSetSemantics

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
  var wasLocked by remember { mutableStateOf(locked) }
  LaunchedEffect(locked) {
    if (wasLocked && !locked) {
      contentAlpha.snapTo(0f)
      contentAlpha.animateTo(1f, animationSpec = tween(durationMillis = 120))
    }
    wasLocked = locked
  }

  Box(modifier.fillMaxSize()) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .alpha(contentAlpha.value)
          .then(
            if (locked) Modifier.clearAndSetSemantics {} else Modifier
          )
    ) {
      content()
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
