package com.example.expansionapp.ui.screens.creation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.expansionapp.ui.navigation.navigateBack
import com.example.expansionapp.ui.navigation.navigateToMiniApp
import com.example.expansionapp.domain.models.AIResponse
import com.example.expansionapp.ui.screens.creation.NavigationEvent
import com.example.expansionapp.ui.screens.creation.components.TextInputField
import com.example.expansionapp.ui.screens.creation.components.VoiceInputButton
import com.example.expansionapp.ui.screens.creation.components.AIResponseDisplay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreationScreen(
    navController: NavHostController,
    initialAppType: String? = null,
    viewModel: CreationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navigationEvent by viewModel.navigationEvent.collectAsStateWithLifecycle()
    
    // Handle navigation events
    LaunchedEffect(navigationEvent) {
        navigationEvent?.let { event ->
            when (event) {
                is NavigationEvent.NavigateToApp -> {
                    navController.navigateToMiniApp(event.appId)
                    viewModel.clearNavigationEvent()
                }
            }
        }
    }
    
    var userInput by remember { mutableStateOf("") }
    var selectedAppType by remember { mutableStateOf(initialAppType ?: "general") }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create AI App") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateBack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // App Type Selection
            Text(
                text = "Select App Type",
                style = MaterialTheme.typography.titleMedium
            )
            
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(listOf("general", "tracker", "notes", "calculator", "timer", "game")) { type ->
                    FilterChip(
                        onClick = { selectedAppType = type },
                        label = { Text(type.replaceFirstChar { it.uppercase() }) },
                        selected = selectedAppType == type
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Input Section
            Text(
                text = "Describe Your App",
                style = MaterialTheme.typography.titleMedium
            )
            
            TextInputField(
                value = userInput,
                onValueChange = { userInput = it },
                placeholder = "Describe what kind of app you want to create...",
                modifier = Modifier.fillMaxWidth()
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                VoiceInputButton(
                    onResult = { voiceText ->
                        userInput = voiceText
                    }
                )
                
                Button(
                    onClick = {
                        if (userInput.isNotBlank()) {
                            viewModel.generateApp(
                                appType = selectedAppType,
                                description = userInput,
                                features = emptyList()
                            )
                        }
                    },
                    enabled = userInput.isNotBlank() && uiState !is AIResponse.Processing
                ) {
                    if (uiState is AIResponse.Processing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text("Generate App")
                }
            }
            
            // AI Response Display
            val currentState = uiState
            when (currentState) {
                is AIResponse.Success -> {
                    AIResponseDisplay(
                        message = "App generated successfully! ${currentState.data}"
                    )
                }
                is AIResponse.Error -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "Error: ${currentState.message}",
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    if (userInput.isNotBlank()) {
                                        viewModel.generateApp(
                                            appType = selectedAppType,
                                            description = userInput,
                                            features = emptyList()
                                        )
                                    }
                                }
                            ) {
                                Text("Retry")
                            }
                        }
                    }
                }
                is AIResponse.Processing -> {
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    progress = currentState.progress,
                                    modifier = Modifier.size(32.dp),
                                    strokeWidth = 3.dp
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = currentState.message,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    if (currentState.stage.isNotEmpty()) {
                                        Text(
                                            text = "Stage: ${currentState.stage}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Text(
                                    text = "${(currentState.progress * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            LinearProgressIndicator(
                                progress = currentState.progress,
                                modifier = Modifier.fillMaxWidth(),
                                strokeCap = StrokeCap.Round
                            )
                            
                            // Show generated code if available
                            if (currentState.generatedCode.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(16.dp))
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp)
                                    ) {
                                        Text(
                                            text = "Generated Code Preview:",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = currentState.generatedCode,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                is AIResponse.CodeStreaming -> {
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    progress = currentState.progress,
                                    modifier = Modifier.size(32.dp),
                                    strokeWidth = 3.dp
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = "Generating code...",
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Text(
                                        text = "Stage: ${currentState.stage}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "${(currentState.progress * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            LinearProgressIndicator(
                                progress = currentState.progress,
                                modifier = Modifier.fillMaxWidth(),
                                strokeCap = StrokeCap.Round
                            )
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            // Real-time code display
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Live Code Generation:",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(12.dp),
                                            strokeWidth = 1.dp
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = currentState.partialCode,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}