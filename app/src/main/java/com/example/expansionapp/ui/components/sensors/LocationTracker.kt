package com.example.expansionapp.ui.components.sensors

import android.Manifest
import android.annotation.SuppressLint
import android.location.Geocoder
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

data class LocationData(
    val latitude: Double,
    val longitude: Double,
    val address: String? = null,
    val accuracy: Float? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Composable
fun LocationTracker(
    onLocationUpdate: (LocationData) -> Unit,
    properties: Map<String, Any> = emptyMap(),
    modifier: Modifier = Modifier
) {
    var currentLocation by remember { mutableStateOf<LocationData?>(null) }
    var isTracking by remember { mutableStateOf(false) }
    var hasPermission by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun startLocationUpdates() {
        if (hasPermission) {
            isTracking = true
            // Mock location for demo
            scope.launch {
                currentLocation = LocationData(
                    latitude = 40.7128,
                    longitude = -74.0060,
                    address = "New York, NY, USA",
                    accuracy = 10.0f
                )
                currentLocation?.let { onLocationUpdate(it) }
            }
        }
    }

    fun stopLocationUpdates() {
        isTracking = false
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            if (hasPermission) {
                // Location display
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Location Tracking",
                            style = MaterialTheme.typography.titleMedium
                        )

                        if (currentLocation != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Lat: ${String.format("%.6f", currentLocation!!.latitude)}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "Lon: ${String.format("%.6f", currentLocation!!.longitude)}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            currentLocation?.address?.let { addr ->
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = addr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            currentLocation?.accuracy?.let { acc ->
                                Text(
                                    text = "Accuracy: ${String.format("%.1f", acc)}m",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (isTracking) "Getting location..." else "No location data",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Tracking toggle
                    Switch(
                        checked = isTracking,
                        onCheckedChange = { checked ->
                            if (checked) {
                                startLocationUpdates()
                            } else {
                                stopLocationUpdates()
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFFFF9800),
                            checkedTrackColor = Color(0xFFFF9800).copy(alpha = 0.5f)
                        )
                    )
                }

                // Get current location button
                if (!isTracking) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            scope.launch {
                                startLocationUpdates()
                                delay(3000) // Wait for location
                                stopLocationUpdates()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800))
                    ) {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Get Current Location")
                    }
                }

            } else {
                // Permission request UI
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOff,
                        contentDescription = "Location permission required",
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Location permission is required to track your position",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { hasPermission = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800))
                    ) {
                        Text("Grant Permission")
                    }
                }
            }
        }
    }

    // Show tracking indicator
    if (isTracking) {
        LaunchedEffect(Unit) {
            while (isTracking) {
                delay(1000)
            }
        }
    }
}