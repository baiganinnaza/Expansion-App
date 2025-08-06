package com.example.expansionapp.ui.screens.library

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.expansionapp.domain.models.MiniApp
import com.example.expansionapp.ui.theme.Orange
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MiniAppCard(
    miniApp: MiniApp,
    onClick: () -> Unit,
    onOpenWebApp: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var showMenu by remember { mutableStateOf(false) }

    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(if (miniApp.type == "web_app") 220.dp else 180.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // App Icon
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(getAppColor(miniApp.type).copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = getAppIcon(miniApp.type),
                        contentDescription = null,
                        tint = getAppColor(miniApp.type),
                        modifier = Modifier.size(24.dp)
                    )
                }

                // More Options
                Box {
                    IconButton(
                        onClick = { showMenu = true },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "More options",
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Export") },
                            leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) },
                            onClick = {
                                showMenu = false
                                // Handle export
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete") },
                            leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) },
                            onClick = {
                                showMenu = false
                                // Handle delete
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // App Name
            Text(
                text = miniApp.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // App Description
            Text(
                text = miniApp.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            // Footer
            if (miniApp.type == "web_app") {
                // Web App Footer with URL button
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Type Badge
                        Surface(
                            shape = CircleShape,
                            color = getAppColor(miniApp.type).copy(alpha = 0.1f)
                        ) {
                            Text(
                                text = "Web App",
                                style = MaterialTheme.typography.labelSmall,
                                color = getAppColor(miniApp.type),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        // Last Modified
                        Text(
                            text = formatDate(miniApp.lastModified),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Open Web App Button
                    val webComponent = miniApp.components.firstOrNull { it.properties["type"] == "web_app" }
                    val serverUrl = webComponent?.properties?.get("serverUrl") as? String
                    
                    if (serverUrl != null && onOpenWebApp != null) {
                        OutlinedButton(
                            onClick = { onOpenWebApp(serverUrl) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.OpenInBrowser,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Open Web App")
                        }
                    }
                }
            } else {
                // Regular Footer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Type Badge
                    Surface(
                        shape = CircleShape,
                        color = getAppColor(miniApp.type).copy(alpha = 0.1f)
                    ) {
                        Text(
                            text = miniApp.type.capitalize(),
                            style = MaterialTheme.typography.labelSmall,
                            color = getAppColor(miniApp.type),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    // Last Modified
                    Text(
                        text = formatDate(miniApp.lastModified),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun getAppIcon(type: String): ImageVector {
    return when (type) {
        "tracker" -> Icons.Default.Timeline
        "notes" -> Icons.Default.Notes
        "game" -> Icons.Default.Games
        "calculator" -> Icons.Default.Calculate
        "todo" -> Icons.Default.Checklist
        "timer" -> Icons.Default.Timer
        "web_app" -> Icons.Default.Language
        else -> Icons.Default.Apps
    }
}

private fun getAppColor(type: String): androidx.compose.ui.graphics.Color {
    return when (type) {
        "tracker" -> Orange
        "notes" -> androidx.compose.ui.graphics.Color(0xFF4CAF50)
        "game" -> androidx.compose.ui.graphics.Color(0xFF2196F3)
        "calculator" -> androidx.compose.ui.graphics.Color(0xFF9C27B0)
        "todo" -> androidx.compose.ui.graphics.Color(0xFFFF9800)
        "timer" -> androidx.compose.ui.graphics.Color(0xFF00BCD4)
        "web_app" -> androidx.compose.ui.graphics.Color(0xFF673AB7)
        else -> Orange
    }
}

private fun formatDate(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp

    return when {
        diff < 60000 -> "Just now"
        diff < 3600000 -> "${diff / 60000} min ago"
        diff < 86400000 -> "${diff / 3600000} hours ago"
        diff < 604800000 -> "${diff / 86400000} days ago"
        else -> SimpleDateFormat("MMM dd", Locale.getDefault()).format(Date(timestamp))
    }
}