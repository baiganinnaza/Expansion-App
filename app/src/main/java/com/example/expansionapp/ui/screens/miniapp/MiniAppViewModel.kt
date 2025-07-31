package com.example.expansionapp.ui.screens.miniapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expansionapp.domain.models.MiniApp
// import com.example.expansionapp.domain.repositories.MiniAppRepository
// import com.example.expansionapp.domain.usecases.LoadMiniAppUseCase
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
    
    // Store loaded mini apps
    private val miniApps = mutableMapOf<String, MiniApp>()

    fun loadMiniApp(appId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // Create a placeholder MiniApp for the given appId
                val miniApp = MiniApp(
                    id = appId,
                    name = "Sample App: $appId",
                    description = "This is a generated mini-app",
                    type = "utility",
                    components = emptyList(),
                    createdAt = System.currentTimeMillis(),
                    lastModified = System.currentTimeMillis()
                )
                
                // Store the mini app
                miniApps[appId] = miniApp
                _miniAppName.value = miniApp.name
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun getMiniApp(appId: String): MiniApp? {
        return miniApps[appId]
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