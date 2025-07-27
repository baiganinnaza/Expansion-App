package com.expansion.ui.screens.miniapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
// import com.example.expansionapp.domain.models.MiniApp
// import com.expansion.domain.repositories.MiniAppRepository
// import com.expansion.domain.usecases.LoadMiniAppUseCase
// import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
// import javax.inject.Inject

// Temporary minimal ViewModel without DI
class MiniAppViewModel : ViewModel() {

    private val _miniAppName = MutableStateFlow<String?>(null)
    val miniAppName: StateFlow<String?> = _miniAppName.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun loadMiniApp(appId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // Placeholder implementation
                _miniAppName.value = "Sample App: $appId"
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun exportApp() {
        viewModelScope.launch {
            // Placeholder export functionality
        }
    }
}

/*
@HiltViewModel
class MiniAppViewModel @Inject constructor(
    private val loadMiniAppUseCase: LoadMiniAppUseCase,
    private val miniAppRepository: MiniAppRepository
) : ViewModel() {

    private val _miniApp = MutableStateFlow<MiniApp?>(null)
    val miniApp: StateFlow<MiniApp?> = _miniApp.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun loadMiniApp(appId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val app = loadMiniAppUseCase.getMiniAppById(appId)
                _miniApp.value = app
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun exportApp() {
        viewModelScope.launch {
            _miniApp.value?.let { app ->
                val exportPath = android.os.Environment.getExternalStoragePublicDirectory(
                    android.os.Environment.DIRECTORY_DOWNLOADS
                ).absolutePath

                miniAppRepository.exportMiniApp(app.id, exportPath)
            }
        }
    }
}
*/