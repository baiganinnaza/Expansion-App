package com.example.expansionapp.core.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PermissionUtils @Inject constructor(
    private val context: Context
) {

    private val _permissionStates = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val permissionStates: StateFlow<Map<String, Boolean>> = _permissionStates

    fun hasPermission(permission: String): Boolean {
        return ContextCompat.checkSelfPermission(context, permission) ==
                PackageManager.PERMISSION_GRANTED
    }

    fun hasAllPermissions(permissions: List<String>): Boolean {
        return permissions.all { hasPermission(it) }
    }

    fun getRequiredPermissions(features: List<String>): List<String> {
        val permissions = mutableListOf<String>()

        features.forEach { feature ->
            when {
                feature.contains("camera", ignoreCase = true) -> {
                    permissions.add(Manifest.permission.CAMERA)
                }
                feature.contains("location", ignoreCase = true) -> {
                    permissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
                    permissions.add(Manifest.permission.ACCESS_COARSE_LOCATION)
                }
                feature.contains("audio", ignoreCase = true) ||
                        feature.contains("microphone", ignoreCase = true) -> {
                    permissions.add(Manifest.permission.RECORD_AUDIO)
                }
                feature.contains("storage", ignoreCase = true) -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permissions.add(Manifest.permission.READ_MEDIA_IMAGES)
                        permissions.add(Manifest.permission.READ_MEDIA_VIDEO)
                        permissions.add(Manifest.permission.READ_MEDIA_AUDIO)
                    } else {
                        permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE)
                        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
                            permissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        }
                    }
                }
                feature.contains("notification", ignoreCase = true) -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permissions.add(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            }
        }

        return permissions.distinct()
    }

    fun updatePermissionState(permission: String, granted: Boolean) {
        _permissionStates.value = _permissionStates.value.toMutableMap().apply {
            this[permission] = granted
        }
    }

    fun checkAndUpdatePermissions(permissions: List<String>) {
        permissions.forEach { permission ->
            updatePermissionState(permission, hasPermission(permission))
        }
    }

    companion object {
        // Common permission groups
        val CAMERA_PERMISSIONS = listOf(Manifest.permission.CAMERA)

        val LOCATION_PERMISSIONS = listOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        val AUDIO_PERMISSIONS = listOf(Manifest.permission.RECORD_AUDIO)

        val STORAGE_PERMISSIONS = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            listOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO,
                Manifest.permission.READ_MEDIA_AUDIO
            )
        } else {
            buildList {
                add(Manifest.permission.READ_EXTERNAL_STORAGE)
                if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
                    add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                }
            }
        }

        val NOTIFICATION_PERMISSIONS = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            listOf(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            emptyList()
        }

        // Permission rationale messages
        fun getRationale(permission: String): String {
            return when (permission) {
                Manifest.permission.CAMERA -> "Camera permission is needed to take photos and scan codes"
                Manifest.permission.RECORD_AUDIO -> "Microphone permission is needed to record audio and use voice input"
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION -> "Location permission is needed to provide location-based features"
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE -> "Storage permission is needed to save and load files"
                Manifest.permission.POST_NOTIFICATIONS -> "Notification permission is needed to send you timely updates"
                else -> "This permission is required for the app to function properly"
            }
        }
    }
}

// Extension function for easy permission handling in Activities
fun ComponentActivity.registerForPermissionResult(
    onResult: (Map<String, Boolean>) -> Unit
) = registerForActivityResult(
    ActivityResultContracts.RequestMultiplePermissions(),
    onResult
)