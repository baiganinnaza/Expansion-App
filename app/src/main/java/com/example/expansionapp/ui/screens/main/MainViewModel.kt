package com.example.expansionapp.ui.screens.main

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expansionapp.domain.models.MiniApp
import com.example.expansionapp.domain.usecases.LoadMAUC
import com.example.expansionapp.data.ai.ModelDownloader
import com.example.expansionapp.data.ai.GemmaModelManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val loadMiniAppUseCase: LoadMAUC,
    private val modelDownloader: ModelDownloader,
    private val gemmaModelManager: GemmaModelManager
) : ViewModel() {

    private val _recentApps = mutableStateListOf<MiniApp>()
    val recentApps: List<MiniApp> = _recentApps

    private val _modelStatus = MutableStateFlow(ModelStatus.NotDownloaded)
    val modelStatus: StateFlow<ModelStatus> = _modelStatus.asStateFlow()

    private val _downloadProgress = MutableStateFlow(0f)
    val downloadProgress: StateFlow<Float> = _downloadProgress.asStateFlow()

    init {
        loadRecentApps()
        checkModelStatus()
    }

    private fun loadRecentApps() {
        viewModelScope.launch {
            try {
                loadMiniAppUseCase.getAllMiniApps().collect { apps ->
                    _recentApps.clear()
                    _recentApps.addAll(
                        apps.sortedByDescending { it.lastModified }.take(5)
                    )
                }
            } catch (e: Exception) {
                // Log error but don't crash
                e.printStackTrace()
            }
        }
    }

    private fun checkModelStatus() {
        viewModelScope.launch {
            if (modelDownloader.isModelDownloaded()) {
                _modelStatus.value = ModelStatus.Ready
            } else {
                _modelStatus.value = ModelStatus.NotDownloaded
            }
        }
    }

    fun downloadModel() {
        viewModelScope.launch {
            try {
                _modelStatus.value = ModelStatus.Downloading
                _downloadProgress.value = 0f

                // Start progress tracking
                val progressJob = launch {
                    while (_modelStatus.value == ModelStatus.Downloading) {
                        _downloadProgress.value = modelDownloader.getDownloadProgress()
                        delay(500) // Update every 500ms
                    }
                }

                val success = modelDownloader.downloadModelIfNeeded()
                progressJob.cancel()

                if (success) {
                    _modelStatus.value = ModelStatus.Ready
                    _downloadProgress.value = 1f
                } else {
                    _modelStatus.value = ModelStatus.Error
                    _downloadProgress.value = 0f
                }

            } catch (e: Exception) {
                _modelStatus.value = ModelStatus.Error
                _downloadProgress.value = 0f
                e.printStackTrace()
            }
        }
    }
}

enum class ModelStatus {
    NotDownloaded,
    Downloading,
    Ready,
    Error
}