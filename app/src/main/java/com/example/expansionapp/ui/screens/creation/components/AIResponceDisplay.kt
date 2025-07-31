package com.example.expansionapp.ui.screens.creation.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.expansionapp.ui.components.common.PulsingDots
import com.example.expansionapp.ui.theme.Orange
import kotlinx.coroutines.delay

@Composable
fun AIResponseDisplay(
    message: String,
    modifier: Modifier = Modifier
) {
    var visibleText by remember { mutableStateOf("") }

    LaunchedEffect(message) {
        visibleText = ""
        message.forEachIndexed { index, _ ->
            delay(30) // Typing effect
            visibleText = message.substring(0, index + 1)
        }
    }

    AnimatedVisibility(
        visible = message.isNotEmpty(),
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically()
    ) {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Orange.copy(alpha = 0.1f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = Orange,
                    modifier = Modifier
                        .size(24.dp)
                        .padding(top = 2.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = visibleText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (visibleText.length < message.length) {
                        Spacer(modifier = Modifier.height(8.dp))
                        PulsingDots(
                            modifier = Modifier.height(16.dp),
                            color = Orange
                        )
                    }
                }
            }
        }
    }
}