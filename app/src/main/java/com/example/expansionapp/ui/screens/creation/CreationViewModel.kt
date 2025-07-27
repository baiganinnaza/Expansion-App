package com.expansion.ui.screens.creation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
// import com.expansion.domain.models.AIResponse
// import com.expansion.domain.models.GeneratedApp
// import com.expansion.domain.usecases.GenerateMiniAppUseCase
// import com.expansion.domain.usecases.SaveMiniAppUseCase
// import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
// import javax.inject.Inject

// Temporary minimal ViewModel without DI
class CreationViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<String>("Ready")
    val uiState: StateFlow<String> = _uiState.asStateFlow()

    fun generateApp(
        appType: String,
        description: String,
        features: List<String>
    ) {
        viewModelScope.launch {
            // Placeholder implementation
            _uiState.value = "Generating app: $description"
        }
    }

    fun clearError() {
        _uiState.value = "Ready"
    }
}

/*
@HiltViewModel
class CreationViewModel @Inject constructor(
    private val generateMiniAppUseCase: GenerateMiniAppUseCase,
    private val saveMiniAppUseCase: SaveMiniAppUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<AIResponse>(AIResponse.Success(""))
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
                    val generatedApp = response.data as? GeneratedApp
                    generatedApp?.let {
                        saveMiniAppUseCase(it.miniApp)
                    }
                }
            }
        }
    }

    fun clearError() {
        _uiState.value = AIResponse.Success("")
    }
}
*/