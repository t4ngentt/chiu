package com.chiu.finance.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.chiu.finance.R
import com.chiu.finance.domain.category.Category
import com.chiu.finance.domain.tag.Tag
import com.chiu.finance.ui.icons.ChiuIcons
import com.chiu.finance.ui.theme.isDarkMarkBackground
import com.chiu.finance.ui.theme.markDiscColor
import com.chiu.finance.ui.theme.markGlyphColor
import androidx.compose.ui.res.stringResource

/**
 * Category identity at the leading edge of a row. Decorative when the category name is
 * already next to it; the monogram is the fallback when no icon is chosen.
 */
@Composable
fun CategoryMark(
  category: Category?,
  modifier: Modifier = Modifier,
  size: Dp = 36.dp,
) {
  val dark = isDarkMarkBackground(MaterialTheme.colorScheme.background)
  val hex = category?.color ?: "#737373"
  val glyph = markGlyphColor(hex, dark)
  Box(
    modifier = modifier.size(size).clip(CircleShape).background(markDiscColor(hex)),
    contentAlignment = Alignment.Center,
  ) {
    when {
      category?.icon != null ->
        Icon(
          imageVector = ChiuIcons.category(category.icon),
          contentDescription = null,
          modifier = Modifier.size(size * 0.53f),
          tint = glyph,
        )
      category != null ->
        MarkText(
          text = monogram(category.name),
          style = MaterialTheme.typography.labelLarge,
          color = glyph,
        )
      else ->
        MarkText(
          text = "–",
          style = MaterialTheme.typography.labelLarge,
          color = glyph,
        )
    }
  }
}

/** A tag mark: icon disc, or a tinted text pill when the tag has no icon. */
@Composable
fun TagMark(
  tag: Tag,
  modifier: Modifier = Modifier,
  size: Dp = 18.dp,
  announce: Boolean = true,
) {
  val dark = isDarkMarkBackground(MaterialTheme.colorScheme.background)
  val glyph = markGlyphColor(tag.color, dark)
  val description = stringResource(R.string.tag_mark_description, tag.name)
  val semantics =
    if (announce) Modifier.semantics { contentDescription = description } else Modifier
  if (tag.icon != null) {
    Box(
      modifier =
        modifier
          .size(size)
          .clip(CircleShape)
          .background(markDiscColor(tag.color))
          .then(semantics),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = ChiuIcons.category(tag.icon),
        contentDescription = null,
        modifier = Modifier.size(size * 0.62f),
        tint = glyph,
      )
    }
  } else {
    Box(
      modifier =
        modifier
          .heightIn(min = size)
          .clip(RoundedCornerShape(4.dp))
          .background(markDiscColor(tag.color))
          .border(1.dp, glyph.copy(alpha = 0.35f), RoundedCornerShape(4.dp))
          .then(semantics)
          .widthIn(max = 96.dp)
          .padding(horizontal = 5.dp, vertical = 1.dp),
      contentAlignment = Alignment.Center,
    ) {
      MarkText(
        text = tag.name,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

/** Up to [maxVisible] tag marks followed by a `+N` overflow. */
@Composable
fun TagMarksRow(
  tags: List<Tag>,
  modifier: Modifier = Modifier,
  maxVisible: Int = 2,
) {
  if (tags.isEmpty()) return
  val description =
    stringResource(R.string.tags_accessibility, tags.joinToString(", ") { it.name })
  Row(
    modifier = modifier.clearAndSetSemantics { contentDescription = description },
    horizontalArrangement = Arrangement.spacedBy(4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    tags.take(maxVisible).forEach { tag -> TagMark(tag, announce = false) }
    val overflow = tags.size - maxVisible
    if (overflow > 0) {
      Text(
        text = "+$overflow",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun MarkText(text: String, style: TextStyle, color: Color) {
  val density = LocalDensity.current
  CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 1f)) {
    Text(
      text = text,
      style = style,
      color = color,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

private fun monogram(name: String): String {
  val initials =
    name
      .trim()
      .split(Regex("\\s+"))
      .filter { it.isNotEmpty() }
      .mapNotNull { word -> word.firstOrNull()?.takeIf { it.isLetterOrDigit() } }
      .take(2)
      .joinToString("")
      .uppercase()
  return initials.ifEmpty { "?" }
}
