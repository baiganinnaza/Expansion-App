package com.example.expansionapp.ui.screens.miniapp

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.expansionapp.ui.components.DynamicAppRenderer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MiniAppScreen(
    navController: NavHostController,
    appId: String,
    viewModel: MiniAppViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val miniAppName by viewModel.miniAppName.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var showEditMenu by remember { mutableStateOf(false) }
    
    // Function to open web app in browser
    fun openWebAppInBrowser(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (e: Exception) {
            android.util.Log.e("MiniAppScreen", "Failed to open web app: $url", e)
        }
    }

    LaunchedEffect(appId) {
        // Load the generated app
        viewModel.loadMiniApp(appId)
    }
    
    // Get the miniApp from ViewModel
    val miniApp = viewModel.getMiniApp(appId)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(miniAppName ?: miniApp?.name ?: "Loading...") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showEditMenu = !showEditMenu }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More")
                    }

                    DropdownMenu(
                        expanded = showEditMenu,
                        onDismissRequest = { showEditMenu = false }
                    ) {
                        // Show "Open in Browser" only for web apps
                        if (miniApp?.type == "web_app") {
                            val webComponent = miniApp.components.firstOrNull { it.properties["type"] == "web_app" }
                            val serverUrl = webComponent?.properties?.get("serverUrl") as? String
                            
                            if (serverUrl != null) {
                                DropdownMenuItem(
                                    text = { Text("Open in Browser") },
                                    leadingIcon = { Icon(Icons.Default.OpenInBrowser, contentDescription = null) },
                                    onClick = {
                                        showEditMenu = false
                                        openWebAppInBrowser(serverUrl)
                                    }
                                )
                            }
                        }
                        
                        DropdownMenuItem(
                            text = { Text("Edit") },
                            leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                            onClick = {
                                showEditMenu = false
                                // Handle edit
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Export") },
                            leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) },
                            onClick = {
                                showEditMenu = false
                                viewModel.exportApp()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete") },
                            leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) },
                            onClick = {
                                showEditMenu = false
                                // Handle delete with confirmation
                            }
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(androidx.compose.ui.Alignment.Center)
                    )
                }
                miniApp != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "App: ${miniApp!!.name}",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Description: ${miniApp!!.description}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Components: ${miniApp!!.components.size}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Show "Open in Browser" button for web apps
                        if (miniApp!!.type == "web_app") {
                            val webComponent = miniApp.components.firstOrNull { it.properties["type"] == "web_app" }
                            val serverUrl = webComponent?.properties?.get("serverUrl") as? String
                            
                            if (serverUrl != null) {
                                Button(
                                    onClick = { openWebAppInBrowser(serverUrl) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.OpenInBrowser,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Open Web App in Browser")
                                }
                                
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                        }
                        
                        // Render the actual mini-app components
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = if (miniApp!!.type == "web_app") "Web App Preview" else "Mini App Preview",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                // Render components using DynamicRenderer
                                DynamicAppRenderer(miniApp = miniApp!!)
                            }
                        }
                    }
                }
                else -> {
                    Text(
                        "App not found",
                        modifier = Modifier.align(androidx.compose.ui.Alignment.Center)
                    )
                }
            }
        }
    }
}