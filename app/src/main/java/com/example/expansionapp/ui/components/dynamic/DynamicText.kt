package com.expansion.ui.components.dynamic

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp

@Composable
fun DynamicText(
    text: String,
    properties: Map<String, Any> = emptyMap(),
    modifier: Modifier = Modifier
) {
    try {
        val fontSize = (properties["fontSize"] as? Int)?.coerceIn(8, 72) ?: 16
        val textColor = properties["color"] as? String
        val fontWeight = when (properties["fontWeight"] as? String) {
            "bold" -> FontWeight.Bold
            "medium" -> FontWeight.Medium
            "light" -> FontWeight.Light
            "thin" -> FontWeight.Thin
            else -> FontWeight.Normal
        }
        val textAlign = when (properties["textAlign"] as? String) {
            "center" -> TextAlign.Center
            "end", "right" -> TextAlign.End
            "justify" -> TextAlign.Justify
            else -> TextAlign.Start
        }
        val maxLines = (properties["maxLines"] as? Int)?.coerceAtLeast(1) ?: Int.MAX_VALUE
        val overflow = when (properties["overflow"] as? String) {
            "clip" -> TextOverflow.Clip
            "visible" -> TextOverflow.Visible
            else -> TextOverflow.Ellipsis
        }

        Text(
            text = text.take(1000), // Limit text length to prevent UI issues
            modifier = modifier,
            fontSize = fontSize.sp,
            fontWeight = fontWeight,
            color = textColor?.let {
                try {
                    Color(android.graphics.Color.parseColor(it))
                } catch (e: Exception) {
                    android.util.Log.w("DynamicText", "Invalid color: $it", e)
                    MaterialTheme.colorScheme.onSurface
                }
            } ?: MaterialTheme.colorScheme.onSurface,
            textAlign = textAlign,
            maxLines = maxLines,
            overflow = overflow
        )
    } catch (e: Exception) {
        android.util.Log.e("DynamicText", "Error rendering text component", e)
        // Fallback to simple text
        Text(
            text = text.take(100),
            modifier = modifier,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}