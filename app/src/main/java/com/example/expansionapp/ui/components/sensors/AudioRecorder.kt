package com.example.expansionapp.ui.components.sensors

import android.Manifest
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.expansionapp.core.utils.AudioUtils
import com.example.expansionapp.ui.theme.Orange
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import kotlinx.coroutines.delay
import java.io.File

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun AudioRecorder(
    onRecordingComplete: (File) -> Unit,
    properties: Map<String, Any> = emptyMap(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val audioUtils = remember { AudioUtils(context) }
    val isRecording by audioUtils.isRecording.collectAsState()

    var recordingDuration by remember { mutableStateOf(0) }
    var currentFile by remember { mutableStateOf<File?>(null) }

    val micPermissionState = rememberPermissionState(
        permission = Manifest.permission.RECORD_AUDIO
    )

    // Recording duration timer
    LaunchedEffect(isRecording) {
        if (isRecording) {
            recordingDuration = 0
            while (isRecording) {
                delay(1000)
                recordingDuration++
            }
        }
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (micPermissionState.status.isGranted) {
            // Recording button with animation
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(120.dp)
            ) {
                // Pulsing background when recording
                if (isRecording) {
                    PulsingCircle()
                }

                // Main button
                FloatingActionButton(
                    onClick = {
                        if (isRecording) {
                            audioUtils.stopRecording()
                            currentFile?.let { onRecordingComplete(it) }
                        } else {
                            val file = File(context.cacheDir, "recording_${System.currentTimeMillis()}.m4a")
                            currentFile = file
                            audioUtils.startRecording(file)
                        }
                    },
                    modifier = Modifier.size(80.dp),
                    containerColor = if (isRecording) MaterialTheme.colorScheme.error else Orange,
                    contentColor = Color.White
                ) {
                    Icon(
                        imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                        contentDescription = if (isRecording) "Stop recording" else "Start recording",
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            // Recording duration
            if (isRecording) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = formatDuration(recordingDuration),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Visual indicator
            if (isRecording) {
                Spacer(modifier = Modifier.height(8.dp))
                AudioWaveform(modifier = Modifier.height(60.dp))
            }

        } else {
            // Permission request UI
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.MicOff,
                    contentDescription = "Microphone permission required",
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Microphone permission is required to record audio",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { micPermissionState.launchPermissionRequest() }
                ) {
                    Text("Grant Permission")
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            audioUtils.release()
        }
    }
}

@Composable
private fun PulsingCircle() {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .scale(scale)
            .clip(CircleShape)
            .background(Orange.copy(alpha = 0.3f))
    )
}

@Composable
private fun AudioWaveform(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "waveform")

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(5) { index ->
            val height by infiniteTransition.animateFloat(
                initialValue = 0.3f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(500, delayMillis = index * 100),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "wave_$index"
            )

            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight(height)
                    .clip(CircleShape)
                    .background(Orange)
            )

            if (index < 4) {
                Spacer(modifier = Modifier.width(4.dp))
            }
        }
    }
}

private fun formatDuration(seconds: Int): String {
    val minutes = seconds / 60
    val remainingSeconds = seconds % 60
    return String.format("%02d:%02d", minutes, remainingSeconds)
}