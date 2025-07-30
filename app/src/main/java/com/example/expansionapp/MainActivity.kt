package com.expansion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.expansion.ui.navigation.ExpansionNavigation
import com.expansion.ui.theme.ExpansionTheme
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.expansion.data.ai.GemmaModelManager
import com.expansion.data.ai.ModelInfo

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val appViewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Install splash screen with timeout - ensure it never stays forever
        installSplashScreen().apply {
            setKeepOnScreenCondition {
                // Never show splash screen for more than 2 seconds regardless of loading state
                val showSplash = appViewModel.isLoading.value
                if (showSplash) {
                    // Additional safety - force finish after very short time
                    lifecycleScope.launch {
                        delay(1500)
                        appViewModel.forceFinishLoading()
                    }
                }
                showSplash
            }
        }
        
        // Force hide splash after 2 seconds to prevent infinite white screen
        lifecycleScope.launch {
            delay(2000)
            if (appViewModel.isLoading.value) {
                appViewModel.forceFinishLoading()
            }
        }

        setContent {
            ExpansionTheme {
                ExpansionApp()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Don't unload model on Activity destroy to prevent white screen
        // Model will be reused on next launch
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpansionApp() {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            ExpansionNavigation(
                navController = navController,
                snackbarHostState = snackbarHostState
            )
        }
    }
}

@HiltViewModel
class AppViewModel @Inject constructor(
    private val modelManager: GemmaModelManager
) : ViewModel() {

    private val _isLoading = mutableStateOf(true)
    val isLoading: State<Boolean> = _isLoading

    private val _modelStatus = mutableStateOf<ModelStatus>(ModelStatus.Checking)
    val modelStatus: State<ModelStatus> = _modelStatus

    init {
        checkAppReadiness()
    }

    private fun checkAppReadiness() {
        viewModelScope.launch {
            try {
                // Quick check - if model file doesn't exist, skip loading entirely
                val isValidModel = modelManager.validateModel()
                
                if (!isValidModel) {
                    // Model not found, but app can still work with templates
                    _modelStatus.value = ModelStatus.NotFound
                    _isLoading.value = false
                    return@launch
                }

                // Check if model is already loaded from previous session
                if (modelManager.isModelLoaded()) {
                    _modelStatus.value = ModelStatus.Ready(modelManager.getModelInfo())
                    _isLoading.value = false
                    return@launch
                }

                // Try to load the model with quick timeout for subsequent launches
                val isLoaded = kotlinx.coroutines.withTimeoutOrNull(5000L) {
                    modelManager.loadModel()
                } ?: false
                
                _modelStatus.value = when {
                    !isLoaded -> {
                        // Model loading failed or timed out - app can still work with templates
                        ModelStatus.Error("AI model not available - using templates")
                    }
                    else -> {
                        val info = modelManager.getModelInfo()
                        ModelStatus.Ready(info)
                    }
                }

            } catch (e: Exception) {
                // Any error should not prevent app from starting
                _modelStatus.value = ModelStatus.Error("AI unavailable - using templates: ${e.message}")
            } finally {
                // Always finish loading regardless of model status
                _isLoading.value = false
            }
        }
    }

    fun forceFinishLoading() {
        _isLoading.value = false
        if (_modelStatus.value is ModelStatus.Checking) {
            _modelStatus.value = ModelStatus.Error("Initialization timeout")
        }
    }

    sealed class ModelStatus {
        object Checking : ModelStatus()
        data class Ready(val info: ModelInfo?) : ModelStatus()
        object NotFound : ModelStatus()
        object Invalid : ModelStatus()
        data class Error(val message: String) : ModelStatus()
    }
}


