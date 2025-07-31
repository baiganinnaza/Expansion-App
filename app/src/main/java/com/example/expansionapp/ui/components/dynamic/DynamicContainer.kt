package com.example.expansionapp.ui.components.dynamic

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope

@Composable
fun DynamicContainer(
    properties: Map<String, Any> = emptyMap(),
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val type = properties["type"] as? String ?: "box"
    val padding = properties["padding"] as? Int ?: 0
    val backgroundColor = properties["backgroundColor"] as? String
    val borderColor = properties["borderColor"] as? String
    val borderWidth = properties["borderWidth"] as? Int ?: 0
    val cornerRadius = properties["cornerRadius"] as? Int ?: 0
    val elevation = properties["elevation"] as? Int ?: 0
    val columnHorizontalAlignment = when (properties["horizontalAlignment"] as? String) {
        "start" -> Alignment.Start
        "end" -> Alignment.End
        "center" -> Alignment.CenterHorizontally
        else -> Alignment.Start
    }
    val rowVerticalAlignment = when (properties["verticalAlignment"] as? String) {
        "top" -> Alignment.Top
        "bottom" -> Alignment.Bottom
        "center" -> Alignment.CenterVertically
        else -> Alignment.CenterVertically
    }
    val rowHorizontalArrangement = when (properties["horizontalArrangement"] as? String) {
        "start" -> Arrangement.Start
        "end" -> Arrangement.End
        "center" -> Arrangement.Center
        "spaceBetween" -> Arrangement.SpaceBetween
        "spaceAround" -> Arrangement.SpaceAround
        "spaceEvenly" -> Arrangement.SpaceEvenly
        else -> Arrangement.Start
    }
    val verticalArrangement = when (properties["verticalArrangement"] as? String) {
        "top" -> Arrangement.Top
        "bottom" -> Arrangement.Bottom
        "center" -> Arrangement.Center
        "spaceBetween" -> Arrangement.SpaceBetween
        "spaceAround" -> Arrangement.SpaceAround
        "spaceEvenly" -> Arrangement.SpaceEvenly
        else -> Arrangement.Top
    }

    val containerModifier = modifier
        .then(if (padding > 0) Modifier.padding(padding.dp) else Modifier)
        .then(
            if (cornerRadius > 0) {
                Modifier.clip(RoundedCornerShape(cornerRadius.dp))
            } else {
                Modifier
            }
        )
        .then(
            backgroundColor?.let {
                try {
                    Modifier.background(Color(android.graphics.Color.parseColor(it)))
                } catch (e: Exception) {
                    Modifier
                }
            } ?: Modifier
        )
        .then(
            if (borderWidth > 0 && borderColor != null) {
                try {
                    Modifier.border(
                        width = borderWidth.dp,
                        color = Color(android.graphics.Color.parseColor(borderColor)),
                        shape = RoundedCornerShape(cornerRadius.dp)
                    )
                } catch (e: Exception) {
                    Modifier
                }
            } else {
                Modifier
            }
        )

    when (type) {
        "card" -> {
            Card(
                modifier = containerModifier,
                shape = RoundedCornerShape(cornerRadius.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = elevation.dp),
                colors = CardDefaults.cardColors(
                    containerColor = backgroundColor?.let {
                        try {
                            Color(android.graphics.Color.parseColor(it))
                        } catch (e: Exception) {
                            MaterialTheme.colorScheme.surface
                        }
                    } ?: MaterialTheme.colorScheme.surface
                )
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    content()
                }
            }
        }
        "column" -> {
            Column(
                modifier = containerModifier,
                horizontalAlignment = columnHorizontalAlignment,
                verticalArrangement = verticalArrangement
            ) {
                content()
            }
        }
        "row" -> {
            Row(
                modifier = containerModifier,
                horizontalArrangement = rowHorizontalArrangement,
                verticalAlignment = rowVerticalAlignment
            ) {
                content()
            }
        }
        else -> {
            Box(
                modifier = containerModifier,
                contentAlignment = when {
                    columnHorizontalAlignment == Alignment.CenterHorizontally &&
                            verticalArrangement == Arrangement.Center -> Alignment.Center
                    columnHorizontalAlignment == Alignment.Start &&
                            verticalArrangement == Arrangement.Top -> Alignment.TopStart
                    columnHorizontalAlignment == Alignment.End &&
                            verticalArrangement == Arrangement.Top -> Alignment.TopEnd
                    columnHorizontalAlignment == Alignment.Start &&
                            verticalArrangement == Arrangement.Bottom -> Alignment.BottomStart
                    columnHorizontalAlignment == Alignment.End &&
                            verticalArrangement == Arrangement.Bottom -> Alignment.BottomEnd
                    else -> Alignment.TopStart
                }
            ) {
                content()
            }
        }
    }
}

