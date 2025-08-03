package com.example.expansionapp.ui.screens.miniapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expansionapp.domain.repositories.MiniAppRepository
import com.example.expansionapp.domain.models.MiniApp
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MiniAppViewModel @Inject constructor(
    private val miniAppRepository: MiniAppRepository
) : ViewModel() {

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
                android.util.Log.d("MiniAppViewModel", "Loading MiniApp with ID: $appId")
                
                // Load the mini app from repository
                val miniApp = miniAppRepository.getMiniAppById(appId)
                
                if (miniApp != null) {
                    android.util.Log.i("MiniAppViewModel", "✅ Loaded MiniApp '${miniApp.name}' with ${miniApp.components.size} components")
                    miniApps[appId] = miniApp
                    _miniAppName.value = miniApp.name
                } else {
                    android.util.Log.w("MiniAppViewModel", "⚠️ MiniApp not found, creating fallback")
                    
                    // Create a fallback MiniApp
                    val fallbackApp = MiniApp(
                        id = appId,
                        name = "Generated App",
                        description = "Fallback app - original not found",
                        type = "utility",
                        components = createFallbackComponents(),
                        createdAt = System.currentTimeMillis(),
                        lastModified = System.currentTimeMillis()
                    )
                    
                    miniApps[appId] = fallbackApp
                    _miniAppName.value = fallbackApp.name
                }
            } catch (e: Exception) {
                android.util.Log.e("MiniAppViewModel", "Error loading MiniApp", e)
                
                // Create error fallback
                val errorApp = MiniApp(
                    id = appId,
                    name = "Error Loading App",
                    description = "Failed to load: ${e.message}",
                    type = "error",
                    components = createFallbackComponents(),
                    createdAt = System.currentTimeMillis(),
                    lastModified = System.currentTimeMillis()
                )
                
                miniApps[appId] = errorApp
                _miniAppName.value = errorApp.name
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
    
    private fun createFallbackComponents(): List<com.example.expansionapp.domain.models.UIComponent> {
        return listOf(
            com.example.expansionapp.domain.models.UIComponent(
                id = "fallback_title",
                name = "App Title",
                type = com.example.expansionapp.domain.models.ComponentType.TEXT,
                code = "DynamicText(text = \"My App\")",
                properties = mapOf(
                    "text" to "My App",
                    "fontSize" to 24,
                    "fontWeight" to "bold",
                    "textAlign" to "center"
                ),
                children = emptyList()
            ),
            com.example.expansionapp.domain.models.UIComponent(
                id = "fallback_counter",
                name = "Counter Display",
                type = com.example.expansionapp.domain.models.ComponentType.TEXT,
                code = "DynamicText(text = \"Count: \$count\")",
                properties = mapOf(
                    "text" to "Count: \$count",
                    "stateKey" to "defaultCounter",
                    "fontSize" to 20,
                    "textAlign" to "center"
                ),
                children = emptyList()
            ),
            com.example.expansionapp.domain.models.UIComponent(
                id = "fallback_increment",
                name = "Increment Button",
                type = com.example.expansionapp.domain.models.ComponentType.BUTTON,
                code = "DynamicButton(text = \"Add +1\", onClick = { count++ })",
                properties = mapOf(
                    "text" to "Add +1",
                    "action" to "increment",
                    "stateKey" to "defaultCounter",
                    "backgroundColor" to "#4CAF50"
                ),
                children = emptyList()
            ),
            com.example.expansionapp.domain.models.UIComponent(
                id = "fallback_container",
                name = "Main Container",
                type = com.example.expansionapp.domain.models.ComponentType.CONTAINER,
                code = "DynamicContainer(properties = mapOf(\"type\" to \"column\"))",
                properties = mapOf("type" to "column", "padding" to 16),
                children = emptyList()
            )
        )
    }
}

