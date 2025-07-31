package com.example.expansionapp.ui.screens.creation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expansionapp.domain.models.AIResponse
import com.example.expansionapp.domain.models.GeneratedApp
import com.example.expansionapp.domain.usecases.GenerateMAUC
import com.example.expansionapp.domain.usecases.SaveMAUC
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreationViewModel @Inject constructor(
    private val generateMiniAppUseCase: GenerateMAUC,
    private val saveMiniAppUseCase: SaveMAUC
) : ViewModel() {

    private val _uiState = MutableStateFlow<AIResponse>(AIResponse.Success("Ready"))
    val uiState: StateFlow<AIResponse> = _uiState.asStateFlow()
    
    private val _navigationEvent = MutableStateFlow<NavigationEvent?>(null)
    val navigationEvent: StateFlow<NavigationEvent?> = _navigationEvent.asStateFlow()

    fun generateApp(
        appType: String,
        description: String,
        features: List<String>
    ) {
        // Prevent multiple concurrent generations
        if (_uiState.value is AIResponse.Processing) {
            return
        }
        
        viewModelScope.launch {
            try {
                generateMiniAppUseCase(appType, description, features).collect { response ->
                    _uiState.value = response

                    // If generation successful, save the app and prepare for navigation
                    if (response is AIResponse.Success) {
                        // Launch a separate coroutine for saving to avoid blocking the flow collection
                        launch {
                            try {
                                // Save the generated app
                                response.generatedAppId?.let { appId ->
                                    // Extract MiniApp from GeneratedApp
                                    val generatedApp = response.data as? GeneratedApp
                                    if (generatedApp != null) {
                                        val saveResult = saveMiniAppUseCase(generatedApp.miniApp)
                                        if (saveResult.isSuccess) {
                                            // Trigger navigation after short delay
                                            kotlinx.coroutines.delay(1000)
                                            _navigationEvent.value = NavigationEvent.NavigateToApp(appId)
                                        } else {
                                            _uiState.value = AIResponse.Error("Failed to save app: ${saveResult.exceptionOrNull()?.message}")
                                        }
                                    } else {
                                        _uiState.value = AIResponse.Error("Invalid generated app data")
                                    }
                                } ?: run {
                                    android.util.Log.w("CreationViewModel", "No app ID provided in success response") 
                                }
                            } catch (e: Exception) {
                                android.util.Log.e("CreationViewModel", "Failed to save app", e)
                                _uiState.value = AIResponse.Error("Failed to save app: ${e.message}")
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("CreationViewModel", "Generation failed", e)
                _uiState.value = AIResponse.Error("Generation failed: ${e.message}")
            }
        }
    }

    fun clearError() {
        _uiState.value = AIResponse.Success("Ready")
    }
    
    fun clearNavigationEvent() {
        _navigationEvent.value = null
    }
}

sealed class NavigationEvent {
    data class NavigateToApp(val appId: String) : NavigationEvent()
}