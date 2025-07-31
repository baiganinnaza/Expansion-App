package com.example.expansionapp.ui.components.dynamic

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DynamicButton(
    text: String,
    onClick: () -> Unit,
    properties: Map<String, Any> = emptyMap(),
    modifier: Modifier = Modifier
) {
    val width = properties["width"] as? Float
    val height = properties["height"] as? Float
    val backgroundColor = properties["backgroundColor"] as? String
    val textColor = properties["textColor"] as? String
    val fontSize = properties["fontSize"] as? Int ?: 16
    val cornerRadius = properties["cornerRadius"] as? Int ?: 12
    val enabled = properties["enabled"] as? Boolean ?: true
    val outlined = properties["outlined"] as? Boolean ?: false

    val buttonModifier = modifier.then(
        when {
            width != null && height != null -> Modifier.size(width.dp, height.dp)
            width != null -> Modifier.width(width.dp)
            height != null -> Modifier.height(height.dp)
            else -> Modifier
        }
    )

    val buttonColors = if (outlined) {
        ButtonDefaults.outlinedButtonColors(
            contentColor = textColor?.let { 
                try { 
                    Color(android.graphics.Color.parseColor(it)) 
                } catch (e: Exception) { 
                    MaterialTheme.colorScheme.primary 
                }
            } ?: MaterialTheme.colorScheme.primary
        )
    } else {
        ButtonDefaults.buttonColors(
            containerColor = backgroundColor?.let { 
                try { 
                    Color(android.graphics.Color.parseColor(it)) 
                } catch (e: Exception) { 
                    MaterialTheme.colorScheme.primary 
                }
            } ?: MaterialTheme.colorScheme.primary,
            contentColor = textColor?.let { 
                try { 
                    Color(android.graphics.Color.parseColor(it)) 
                } catch (e: Exception) { 
                    MaterialTheme.colorScheme.onPrimary 
                }
            } ?: MaterialTheme.colorScheme.onPrimary
        )
    }

    if (outlined) {
        OutlinedButton(
            onClick = onClick,
            modifier = buttonModifier,
            enabled = enabled,
            shape = RoundedCornerShape(cornerRadius.dp),
            colors = buttonColors
        ) {
            Text(
                text = text,
                fontSize = fontSize.sp,
                fontWeight = FontWeight.Medium
            )
        }
    } else {
        Button(
            onClick = onClick,
            modifier = buttonModifier,
            enabled = enabled,
            shape = RoundedCornerShape(cornerRadius.dp),
            colors = buttonColors
        ) {
            Text(
                text = text,
                fontSize = fontSize.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}