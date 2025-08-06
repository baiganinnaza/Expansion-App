package com.example.expansionapp.ui.components.dynamic

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay

@Composable
fun DynamicDialog(
    isVisible: Boolean,
    properties: Map<String, Any> = emptyMap(),
    onDismiss: () -> Unit = { },
    onConfirm: () -> Unit = { },
    onCancel: () -> Unit = { },
    modifier: Modifier = Modifier,
    content: @Composable (() -> Unit)? = null
) {
    val dialogType = properties["type"] as? String ?: "alert" // alert, confirm, custom, bottomSheet, snackbar
    val title = properties["title"] as? String
    val message = properties["message"] as? String
    val confirmText = properties["confirmText"] as? String ?: "OK"
    val cancelText = properties["cancelText"] as? String ?: "Cancel"
    val icon = properties["icon"] as? String
    val backgroundColor = properties["backgroundColor"] as? String
    val cornerRadius = properties["cornerRadius"] as? Int ?: 16
    val dismissible = properties["dismissible"] as? Boolean ?: true
    val fullScreen = properties["fullScreen"] as? Boolean ?: false
    val animationEnabled = properties["animationEnabled"] as? Boolean ?: true
    val autoHide = properties["autoHide"] as? Boolean ?: false
    val autoHideDelay = properties["autoHideDelay"] as? Long ?: 3000L
    val severity = properties["severity"] as? String // success, warning, error, info
    
    // Auto-hide logic
    LaunchedEffect(isVisible, autoHide) {
        if (isVisible && autoHide) {
            delay(autoHideDelay)
            onDismiss()
        }
    }
    
    when (dialogType) {
        "snackbar" -> {
            SnackbarDialog(
                isVisible = isVisible,
                message = message ?: "",
                severity = severity,
                actionText = confirmText,
                onAction = onConfirm,
                onDismiss = onDismiss,
                autoHide = autoHide,
                autoHideDelay = autoHideDelay
            )
        }
        "bottomSheet" -> {
            val defaultContent: @Composable () -> Unit = {
                message?.let {
                    Text(
                        text = it,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            
            BottomSheetDialog(
                isVisible = isVisible,
                title = title,
                backgroundColor = backgroundColor,
                cornerRadius = cornerRadius,
                dismissible = dismissible,
                onDismiss = onDismiss,
                content = content ?: defaultContent
            )
        }
        "confirm" -> {
            ConfirmDialog(
                isVisible = isVisible,
                title = title,
                message = message,
                confirmText = confirmText,
                cancelText = cancelText,
                icon = icon,
                severity = severity,
                backgroundColor = backgroundColor,
                cornerRadius = cornerRadius,
                dismissible = dismissible,
                fullScreen = fullScreen,
                onConfirm = onConfirm,
                onCancel = onCancel,
                onDismiss = onDismiss
            )
        }
        "custom" -> {
            CustomDialog(
                isVisible = isVisible,
                backgroundColor = backgroundColor,
                cornerRadius = cornerRadius,
                dismissible = dismissible,
                fullScreen = fullScreen,
                animationEnabled = animationEnabled,
                onDismiss = onDismiss,
                content = content ?: {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        title?.let {
                            Text(
                                text = it,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                        }
                        message?.let {
                            Text(
                                text = it,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(bottom = 24.dp)
                            )
                        }
                        Button(onClick = onConfirm) {
                            Text(confirmText)
                        }
                    }
                }
            )
        }
        else -> { // alert
            AlertDialog(
                isVisible = isVisible,
                title = title,
                message = message,
                confirmText = confirmText,
                icon = icon,
                severity = severity,
                backgroundColor = backgroundColor,
                cornerRadius = cornerRadius,
                dismissible = dismissible,
                fullScreen = fullScreen,
                onConfirm = onConfirm,
                onDismiss = onDismiss
            )
        }
    }
}

@Composable
private fun AlertDialog(
    isVisible: Boolean,
    title: String?,
    message: String?,
    confirmText: String,
    icon: String?,
    severity: String?,
    backgroundColor: String?,
    cornerRadius: Int,
    dismissible: Boolean,
    fullScreen: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    if (isVisible) {
        AlertDialog(
            onDismissRequest = { if (dismissible) onDismiss() },
            icon = {
                icon?.let {
                    Icon(
                        imageVector = getDialogIcon(it, severity),
                        contentDescription = null,
                        tint = getSeverityColor(severity)
                    )
                }
            },
            title = {
                title?.let {
                    Text(
                        text = it,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                message?.let {
                    Text(text = it)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onConfirm()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = getSeverityColor(severity)
                    )
                ) {
                    Text(confirmText)
                }
            },
            shape = RoundedCornerShape(cornerRadius.dp),
            containerColor = backgroundColor?.let {
                try {
                    Color(android.graphics.Color.parseColor(it))
                } catch (e: Exception) {
                    MaterialTheme.colorScheme.surface
                }
            } ?: MaterialTheme.colorScheme.surface
        )
    }
}

@Composable
private fun ConfirmDialog(
    isVisible: Boolean,
    title: String?,
    message: String?,
    confirmText: String,
    cancelText: String,
    icon: String?,
    severity: String?,
    backgroundColor: String?,
    cornerRadius: Int,
    dismissible: Boolean,
    fullScreen: Boolean,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    onDismiss: () -> Unit
) {
    if (isVisible) {
        AlertDialog(
            onDismissRequest = { if (dismissible) onDismiss() },
            icon = {
                icon?.let {
                    Icon(
                        imageVector = getDialogIcon(it, severity),
                        contentDescription = null,
                        tint = getSeverityColor(severity)
                    )
                }
            },
            title = {
                title?.let {
                    Text(
                        text = it,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                message?.let {
                    Text(text = it)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onConfirm()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = getSeverityColor(severity)
                    )
                ) {
                    Text(confirmText)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onCancel()
                        onDismiss()
                    }
                ) {
                    Text(cancelText)
                }
            },
            shape = RoundedCornerShape(cornerRadius.dp),
            containerColor = backgroundColor?.let {
                try {
                    Color(android.graphics.Color.parseColor(it))
                } catch (e: Exception) {
                    MaterialTheme.colorScheme.surface
                }
            } ?: MaterialTheme.colorScheme.surface
        )
    }
}

@Composable
private fun CustomDialog(
    isVisible: Boolean,
    backgroundColor: String?,
    cornerRadius: Int,
    dismissible: Boolean,
    fullScreen: Boolean,
    animationEnabled: Boolean,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    if (isVisible) {
        Dialog(
            onDismissRequest = { if (dismissible) onDismiss() },
            properties = DialogProperties(
                dismissOnBackPress = dismissible,
                dismissOnClickOutside = dismissible,
                usePlatformDefaultWidth = !fullScreen
            )
        ) {
            val safeBackgroundColor = backgroundColor?.let {
                try {
                    Color(android.graphics.Color.parseColor(it))
                } catch (e: Exception) {
                    MaterialTheme.colorScheme.surface
                }
            } ?: MaterialTheme.colorScheme.surface
            
            Surface(
                modifier = Modifier
                    .then(
                        if (fullScreen) {
                            Modifier.fillMaxSize()
                        } else {
                            Modifier.fillMaxWidth()
                        }
                    )
                    .clip(RoundedCornerShape(cornerRadius.dp)),
                color = safeBackgroundColor,
                tonalElevation = 6.dp
            ) {
                if (animationEnabled) {
                    AnimatedVisibility(
                        visible = isVisible,
                        enter = scaleIn(animationSpec = tween(300)) + fadeIn(animationSpec = tween(300)),
                        exit = scaleOut(animationSpec = tween(300)) + fadeOut(animationSpec = tween(300))
                    ) {
                        content()
                    }
                } else {
                    content()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BottomSheetDialog(
    isVisible: Boolean,
    title: String?,
    backgroundColor: String?,
    cornerRadius: Int,
    dismissible: Boolean,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    val bottomSheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )
    
    if (isVisible) {
        ModalBottomSheet(
            onDismissRequest = { if (dismissible) onDismiss() },
            sheetState = bottomSheetState,
            shape = RoundedCornerShape(
                topStart = cornerRadius.dp,
                topEnd = cornerRadius.dp
            ),
            containerColor = backgroundColor?.let {
                try {
                    Color(android.graphics.Color.parseColor(it))
                } catch (e: Exception) {
                    MaterialTheme.colorScheme.surface
                }
            } ?: MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // Handle bar
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(4.dp)
                        .background(
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            RoundedCornerShape(2.dp)
                        )
                        .align(Alignment.CenterHorizontally)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Title
                title?.let {
                    Text(
                        text = it,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }
                
                // Content
                content()
                
                // Bottom padding for safe area
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun SnackbarDialog(
    isVisible: Boolean,
    message: String,
    severity: String?,
    actionText: String,
    onAction: () -> Unit,
    onDismiss: () -> Unit,
    autoHide: Boolean,
    autoHideDelay: Long
) {
    val snackbarHostState = remember { SnackbarHostState() }
    
    LaunchedEffect(isVisible, message) {
        if (isVisible) {
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = actionText,
                withDismissAction = true,
                duration = if (autoHide) {
                    when {
                        autoHideDelay <= 2000 -> SnackbarDuration.Short
                        autoHideDelay <= 10000 -> SnackbarDuration.Long
                        else -> SnackbarDuration.Indefinite
                    }
                } else {
                    SnackbarDuration.Indefinite
                }
            )
            
            when (result) {
                SnackbarResult.ActionPerformed -> {
                    onAction()
                    onDismiss()
                }
                SnackbarResult.Dismissed -> {
                    onDismiss()
                }
            }
        }
    }
    
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomCenter
    ) {
        SnackbarHost(
            hostState = snackbarHostState,
            snackbar = { snackbarData ->
                Snackbar(
                    snackbarData = snackbarData,
                    containerColor = getSeverityColor(severity),
                    contentColor = Color.White,
                    actionColor = Color.White,
                    dismissActionContentColor = Color.White
                )
            }
        )
    }
}

@Composable
private fun getSeverityColor(severity: String?): Color {
    return when (severity?.lowercase()) {
        "success" -> Color(0xFF4CAF50)
        "warning" -> Color(0xFFFF9800)
        "error" -> Color(0xFFF44336)
        "info" -> Color(0xFF2196F3)
        else -> MaterialTheme.colorScheme.primary
    }
}

private fun getDialogIcon(iconName: String?, severity: String?): ImageVector {
    // First check for specific icon name
    val icon = when (iconName?.lowercase()) {
        "warning" -> Icons.Default.Warning
        "error" -> Icons.Default.Error
        "success", "check" -> Icons.Default.CheckCircle
        "info" -> Icons.Default.Info
        "question" -> Icons.Default.Help
        "delete" -> Icons.Default.Delete
        "save" -> Icons.Default.Save
        "share" -> Icons.Default.Share
        "download" -> Icons.Default.Download
        "upload" -> Icons.Default.Upload
        "settings" -> Icons.Default.Settings
        "lock" -> Icons.Default.Lock
        "unlock" -> Icons.Default.LockOpen
        "notification" -> Icons.Default.Notifications
        "mail" -> Icons.Default.Email
        "phone" -> Icons.Default.Phone
        "location" -> Icons.Default.LocationOn
        "calendar" -> Icons.Default.DateRange
        "time" -> Icons.Default.AccessTime
        "star" -> Icons.Default.Star
        "favorite" -> Icons.Default.Favorite
        "bookmark" -> Icons.Default.Bookmark
        "tag" -> Icons.Default.Tag
        else -> null
    }
    
    // If no specific icon, use severity-based icon
    return icon ?: when (severity?.lowercase()) {
        "success" -> Icons.Default.CheckCircle
        "warning" -> Icons.Default.Warning
        "error" -> Icons.Default.Error
        "info" -> Icons.Default.Info
        else -> Icons.Default.Info
    }
}