package com.example.expansionapp.ui.components.dynamic

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

@Composable
fun DynamicImage(
    source: String,
    contentDescription: String? = null,
    properties: Map<String, Any> = emptyMap(),
    modifier: Modifier = Modifier
) {
    val width = properties["width"] as? Int
    val height = properties["height"] as? Int
    val cornerRadius = properties["cornerRadius"] as? Int ?: 0
    val isCircle = properties["isCircle"] as? Boolean ?: false
    val contentScale = when (properties["contentScale"] as? String) {
        "crop" -> ContentScale.Crop
        "fit" -> ContentScale.Fit
        "inside" -> ContentScale.Inside
        "fillBounds" -> ContentScale.FillBounds
        "fillHeight" -> ContentScale.FillHeight
        "fillWidth" -> ContentScale.FillWidth
        else -> ContentScale.Fit
    }
    val backgroundColor = properties["backgroundColor"] as? String

    val imageModifier = modifier
        .then(
            when {
                width != null && height != null -> Modifier.size(width.dp, height.dp)
                width != null -> Modifier.width(width.dp)
                height != null -> Modifier.height(height.dp)
                else -> Modifier
            }
        )
        .then(
            if (isCircle) {
                Modifier.clip(CircleShape)
            } else if (cornerRadius > 0) {
                Modifier.clip(RoundedCornerShape(cornerRadius.dp))
            } else {
                Modifier
            }
        )
        .then(
            backgroundColor?.let { colorString ->
                if (colorString.startsWith("#") && (colorString.length == 7 || colorString.length == 9)) {
                    val color = Color(android.graphics.Color.parseColor(colorString))
                    Modifier.background(color)
                } else {
                    Modifier
                }
            } ?: Modifier
        )

    when {
        source.startsWith("http") || source.startsWith("https") -> {
            Image(
                painter = painterResource(id = android.R.drawable.ic_menu_gallery),
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = imageModifier
            )
        }
        source.startsWith("res:") -> {
            val context = LocalContext.current
            val resourceId = try {
                val resName = source.removePrefix("res:")
                context.resources.getIdentifier(
                    resName,
                    "drawable",
                    context.packageName
                )
            } catch (e: Exception) {
                0
            }

            if (resourceId != 0) {
                Image(
                    painter = painterResource(id = resourceId),
                    contentDescription = contentDescription,
                    contentScale = contentScale,
                    modifier = imageModifier
                )
            } else {
                ImagePlaceholder(modifier = imageModifier)
            }
        }
        else -> {
            ImagePlaceholder(modifier = imageModifier)
        }
    }
}

@Composable
private fun ImagePlaceholder(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.BrokenImage,
            contentDescription = "Image placeholder",
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}