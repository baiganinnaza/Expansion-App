package com.expansion.ui.screens.creation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expansion.domain.models.AIResponse
import com.expansion.domain.usecases.GenerateMAUC
import com.expansion.domain.usecases.SaveMAUC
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

    fun generateApp(
        appType: String,
        description: String,
        features: List<String>
    ) {
        viewModelScope.launch {
            generateMiniAppUseCase(appType, description, features).collect { response ->
                _uiState.value = response

                // If generation successful, save the app
                if (response is AIResponse.Success) {
                    try {
                        // TODO: Parse response data and save the app
                        // For now, just keep the success state
                    } catch (e: Exception) {
                        _uiState.value = AIResponse.Error("Failed to save app: ${e.message}")
                    }
                }
            }
        }
    }

    fun clearError() {
        _uiState.value = AIResponse.Success("Ready")
    }
}