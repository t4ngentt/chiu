package com.chiu.finance.ui.transactions

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.withStyle
import com.chiu.finance.R
import com.chiu.finance.domain.merchant.MerchantCandidate
import com.chiu.finance.domain.merchant.MerchantCompletion
import com.chiu.finance.domain.merchant.MerchantCompletionResolver

/** Appends the completion suffix in a muted span without changing the editable text state. */
class MerchantCompletionVisualTransformation(
  private val completion: MerchantCompletion?,
  private val mutedColor: Color,
) : VisualTransformation {

  override fun filter(text: AnnotatedString): TransformedText {
    if (completion == null || completion.suffix.isEmpty()) {
      return TransformedText(text, OffsetMapping.Identity)
    }
    val transformed =
      buildAnnotatedString {
        append(text)
        withStyle(SpanStyle(color = mutedColor)) { append(completion.suffix) }
      }
    val mapping =
      object : OffsetMapping {
        override fun originalToTransformed(offset: Int): Int =
          offset.coerceIn(0, text.text.length)

        override fun transformedToOriginal(offset: Int): Int =
          offset.coerceIn(0, text.text.length)
      }
    return TransformedText(transformed, mapping)
  }
}

/**
 * Merchant field with local inline completion. While a muted suffix is visible, a tap anywhere
 * on the field accepts it; otherwise the field behaves like a normal single-line text field.
 */
@Composable
fun MerchantCompletionField(
  value: String,
  onValueChange: (String) -> Unit,
  candidates: List<MerchantCandidate>,
  modifier: Modifier = Modifier,
) {
  val completion = remember(value, candidates) {
    MerchantCompletionResolver.resolve(value, candidates)
  }
  val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant
  val visualTransformation = remember(completion, mutedColor) {
    MerchantCompletionVisualTransformation(completion, mutedColor)
  }
  val completeLabel =
    stringResource(R.string.merchant_complete_action, completion?.completedName.orEmpty())
  val fieldValue =
    remember { mutableStateOf(TextFieldValue(value, selection = TextRange(value.length))) }
  LaunchedEffect(value) {
    if (fieldValue.value.text != value) {
      fieldValue.value = TextFieldValue(value, selection = TextRange(value.length))
    }
  }
  val accept = {
    completion?.let { completed ->
      fieldValue.value =
        TextFieldValue(completed.completedName, selection = TextRange(completed.completedName.length))
      onValueChange(completed.completedName)
    }
    Unit
  }

  Box(modifier = modifier.fillMaxWidth()) {
    OutlinedTextField(
      value = fieldValue.value,
      onValueChange = { updated ->
        fieldValue.value = updated
        if (updated.text != value) onValueChange(updated.text)
      },
      label = { Text(stringResource(R.string.merchant_optional)) },
      singleLine = true,
      visualTransformation = visualTransformation,
      modifier =
        Modifier.fillMaxWidth()
          .testTag("add-merchant")
          .then(
            if (completion != null) {
              Modifier.semantics {
                customActions =
                  listOf(
                    CustomAccessibilityAction(label = completeLabel) {
                      accept()
                      true
                    }
                  )
              }
            } else {
              Modifier
            }
          ),
    )
    if (completion != null) {
      Box(
        modifier =
          Modifier.matchParentSize().pointerInput(completion.completedName) {
            detectTapGestures(onTap = { accept() })
          }
      )
    }
  }
}
