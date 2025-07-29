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

        // Install splash screen
        installSplashScreen().apply {
            setKeepOnScreenCondition {
                appViewModel.isLoading.value
            }
        }

        setContent {
            ExpansionTheme {
                ExpansionApp()
            }
        }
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
                // Check model availability and validation
                val isValidModel = modelManager.validateModel()
                
                if (!isValidModel) {
                    _modelStatus.value = ModelStatus.NotFound
                    delay(1000)
                    _isLoading.value = false
                    return@launch
                }

                // Try to load the model
                val isLoaded = modelManager.loadModel()
                
                _modelStatus.value = when {
                    !isLoaded -> ModelStatus.Error("Failed to load AI model")
                    else -> {
                        val info = modelManager.getModelInfo()
                        ModelStatus.Ready(info)
                    }
                }

                // Minimum splash screen time for smooth UX
                delay(1000)

            } catch (e: Exception) {
                _modelStatus.value = ModelStatus.Error(e.message ?: "Unknown error")
            } finally {
                _isLoading.value = false
            }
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


