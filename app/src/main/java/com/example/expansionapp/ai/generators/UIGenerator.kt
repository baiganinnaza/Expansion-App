package com.example.expansionapp.ai.generators

import com.example.expansionapp.domain.models.UIComponent
import com.example.expansionapp.domain.models.ComponentType
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UIGenerator @Inject constructor() {

    fun generateAppUI(
        appType: String,
        features: List<String>,
        rawCode: String? = null
    ): List<UIComponent> {
        val components = mutableListOf<UIComponent>()

        // Generate main screen
        components.add(generateMainScreen(appType, features))

        // Generate feature-specific components
        features.forEach { feature ->
            generateFeatureComponents(feature, appType)?.let { component ->
                components.add(component)
            }
        }

        // Parse any provided raw code into components
        rawCode?.let {
            parseRawCode(it).forEach { component ->
                components.add(component)
            }
        }

        return components
    }

    private fun generateMainScreen(appType: String, features: List<String>): UIComponent {
        val screenCode = when (appType) {
            "tracker" -> generateTrackerMainScreen()
            "notes" -> generateNotesMainScreen()
            "game" -> generateGameMainScreen()
            "calculator" -> generateCalculatorMainScreen()
            "todo" -> generateTodoMainScreen()
            "timer" -> generateTimerMainScreen()
            else -> generateGenericMainScreen(appType)
        }

        return UIComponent(
            id = "main_screen_${System.currentTimeMillis()}",
            name = "${appType.capitalize()}Screen",
            type = ComponentType.SCREEN,
            code = screenCode,
            properties = mapOf(
                "isMainScreen" to true,
                "appType" to appType
            )
        )
    }

    private fun generateTrackerMainScreen(): String {
        return """
            @Composable
            fun TrackerMainScreen(
                navController: NavController,
                viewModel: TrackerViewModel = hiltViewModel()
            ) {
                val uiState by viewModel.uiState.collectAsState()
                
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Tracker") },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    },
                    floatingActionButton = {
                        FloatingActionButton(
                            onClick = { viewModel.increment() }
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add")
                        }
                    }
                ) { paddingValues ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        // Counter display
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            elevation = CardDefaults.cardElevation(8.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "${'$'}{uiState.currentValue}",
                                    style = MaterialTheme.typography.displayLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = uiState.label,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        
                        // Action buttons
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Button(
                                onClick = { viewModel.decrement() }
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrease")
                            }

                            Button(
                                onClick = { viewModel.reset() }
                            ) {
                                Text("Reset")
                            }
                        }
                    }
                }
            }
        """.trimIndent()
    }

    private fun generateNotesMainScreen(): String {
        return """
            @Composable
            fun NotesMainScreen(
                navController: NavController,
                viewModel: NotesViewModel = hiltViewModel()
            ) {
                val notes by viewModel.notes.collectAsState()
                val searchQuery by viewModel.searchQuery.collectAsState()
                
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("My Notes") }
                        )
                    },
                    floatingActionButton = {
                        FloatingActionButton(
                            onClick = { navController.navigate("create_note") }
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "New Note")
                        }
                    }
                ) { paddingValues ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                    ) {
                        // Search bar
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = viewModel::updateSearchQuery,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            placeholder = { Text("Search notes...") },
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = null)
                            },
                            singleLine = true
                        )
                        
                        // Notes list
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(16.dp)
                        ) {
                            items(notes) { note ->
                                NoteCard(
                                    note = note,
                                    onClick = { navController.navigate("note_detail/${'$'}{note.id}") }
                                )
                            }
                        }
                    }
                }
            }
        """.trimIndent()
    }

    private fun generateGameMainScreen(): String {
        return """
            @Composable
            fun GameMainScreen(
                navController: NavController,
                viewModel: GameViewModel = hiltViewModel()
            ) {
                val gameState by viewModel.gameState.collectAsState()
                
                Scaffold { paddingValues ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                    ) {
                        // Game content based on state
                        when (gameState) {
                            is GameState.Menu -> GameMenu(
                                onStartGame = viewModel::startGame,
                                onShowHighScores = { navController.navigate("high_scores") }
                            )
                            is GameState.Playing -> GameBoard(
                                gameData = gameState.data,
                                onMove = viewModel::makeMove,
                                onPause = viewModel::pauseGame
                            )
                            is GameState.Paused -> PauseMenu(
                                onResume = viewModel::resumeGame,
                                onRestart = viewModel::restartGame,
                                onQuit = viewModel::quitGame
                            )
                            is GameState.GameOver -> GameOverScreen(
                                score = gameState.score,
                                onRestart = viewModel::restartGame,
                                onMainMenu = viewModel::quitGame
                            )
                        }
                    }
                }
            }
        """.trimIndent()
    }

    private fun generateCalculatorMainScreen(): String {
        return """
            @Composable
            fun CalculatorMainScreen(
                viewModel: CalculatorViewModel = hiltViewModel()
            ) {
                val display by viewModel.display.collectAsState()
                val history by viewModel.history.collectAsState()
                
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    // Display
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.3f)
                            .padding(8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.Bottom,
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = history,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = display,
                                style = MaterialTheme.typography.displayMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    
                    // Calculator buttons
                    CalculatorButtonGrid(
                        modifier = Modifier.weight(0.7f),
                        onButtonClick = viewModel::onButtonClick
                    )
                }
            }
        """.trimIndent()
    }

    private fun generateTodoMainScreen(): String {
        return """
            @Composable
            fun TodoMainScreen(
                viewModel: TodoViewModel = hiltViewModel()
            ) {
                val tasks by viewModel.tasks.collectAsState()
                val filter by viewModel.currentFilter.collectAsState()
                var showAddDialog by remember { mutableStateOf(false) }
                
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("My Tasks") },
                            actions = {
                                IconButton(onClick = { /* Open filter menu */ }) {
                                    Icon(Icons.Default.FilterList, contentDescription = "Filter")
                                }
                            }
                        )
                    },
                    floatingActionButton = {
                        FloatingActionButton(
                            onClick = { showAddDialog = true }
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add Task")
                        }
                    }
                ) { paddingValues ->
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        items(
                            items = tasks,
                            key = { it.id }
                        ) { task ->
                            TodoItem(
                                task = task,
                                onToggle = { viewModel.toggleTask(task.id) },
                                onDelete = { viewModel.deleteTask(task.id) },
                                onEdit = { /* Open edit dialog */ }
                            )
                        }
                    }
                }
                
                if (showAddDialog) {
                    AddTaskDialog(
                        onDismiss = { showAddDialog = false },
                        onConfirm = { title, description ->
                            viewModel.addTask(title, description)
                            showAddDialog = false
                        }
                    )
                }
            }
        """.trimIndent()
    }

    private fun generateTimerMainScreen(): String {
        return """
            @Composable
            fun TimerMainScreen(
                viewModel: TimerViewModel = hiltViewModel()
            ) {
                val timerState by viewModel.timerState.collectAsState()
                val timeRemaining by viewModel.timeRemaining.collectAsState()
                
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Timer display
                    Box(
                        modifier = Modifier
                            .size(250.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = formatTime(timeRemaining),
                            style = MaterialTheme.typography.displayLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(48.dp))
                    
                    // Control buttons
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        when (timerState) {
                            TimerState.Idle -> {
                                Button(
                                    onClick = viewModel::startTimer,
                                    modifier = Modifier.size(80.dp),
                                    shape = CircleShape
                                ) {
                                    Icon(
                                        Icons.Default.PlayArrow,
                                        contentDescription = "Start",
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
                            TimerState.Running -> {
                                OutlinedButton(
                                    onClick = viewModel::pauseTimer,
                                    modifier = Modifier.size(80.dp),
                                    shape = CircleShape
                                ) {
                                    Icon(
                                        Icons.Default.Pause,
                                        contentDescription = "Pause",
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                                OutlinedButton(
                                    onClick = viewModel::resetTimer,
                                    modifier = Modifier.size(80.dp),
                                    shape = CircleShape
                                ) {
                                    Icon(
                                        Icons.Default.Stop,
                                        contentDescription = "Stop",
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
                            TimerState.Paused -> {
                                Button(
                                    onClick = viewModel::resumeTimer,
                                    modifier = Modifier.size(80.dp),
                                    shape = CircleShape
                                ) {
                                    Icon(
                                        Icons.Default.PlayArrow,
                                        contentDescription = "Resume",
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                                OutlinedButton(
                                    onClick = viewModel::resetTimer,
                                    modifier = Modifier.size(80.dp),
                                    shape = CircleShape
                                ) {
                                    Icon(
                                        Icons.Default.Stop,
                                        contentDescription = "Stop",
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        """.trimIndent()
    }

    private fun generateGenericMainScreen(appType: String): String {
        return """
            @Composable
            fun ${appType.capitalize()}MainScreen(
                navController: NavController,
                viewModel: ${appType.capitalize()}ViewModel = hiltViewModel()
            ) {
                val uiState by viewModel.uiState.collectAsState()
                
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("$appType") }
                        )
                    }
                ) { paddingValues ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Welcome to your $appType app!",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        
                        Spacer(modifier = Modifier.height(32.dp))
                        
                        // Add your custom content here
                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text("Start building your app features here")
                            }
                        }
                    }
                }
            }
        """.trimIndent()
    }

    private fun generateFeatureComponents(feature: String, appType: String): UIComponent? {
        val lowerFeature = feature.lowercase()

        val componentCode = when {
            lowerFeature.contains("chart") || lowerFeature.contains("graph") -> generateChartComponent()
            lowerFeature.contains("list") -> generateListComponent(appType)
            lowerFeature.contains("input") || lowerFeature.contains("form") -> generateInputComponent()
            lowerFeature.contains("camera") -> generateCameraComponent()
            lowerFeature.contains("map") || lowerFeature.contains("location") -> generateLocationComponent()
            lowerFeature.contains("settings") -> generateSettingsComponent()
            else -> null
        }

        return componentCode?.let {
            UIComponent(
                id = "component_${feature}_${System.currentTimeMillis()}",
                name = "${feature.capitalize()}Component",
                type = ComponentType.FEATURE,
                code = it,
                properties = mapOf("feature" to feature)
            )
        }
    }

    private fun generateChartComponent(): String {
        return """
            @Composable
            fun DataChart(
                data: List<ChartData>,
                modifier: Modifier = Modifier
            ) {
                Card(
                    modifier = modifier
                        .fillMaxWidth()
                        .height(200.dp)
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        // Simple bar chart implementation
                        val maxValue = data.maxOfOrNull { it.value } ?: 1f
                        val barWidth = size.width / data.size
                        
                        data.forEachIndexed { index, item ->
                            val barHeight = (item.value / maxValue) * size.height
                            drawRect(
                                color = Color.Blue,
                                topLeft = Offset(index * barWidth + barWidth * 0.1f, size.height - barHeight),
                                size = Size(barWidth * 0.8f, barHeight)
                            )
                        }
                    }
                }
            }
        """.trimIndent()
    }

    private fun generateListComponent(appType: String): String {
        return """
            @Composable
            fun ItemList(
                items: List<Item>,
                onItemClick: (Item) -> Unit,
                modifier: Modifier = Modifier
            ) {
                LazyColumn(
                    modifier = modifier,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    items(items) { item ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onItemClick(item) },
                            elevation = CardDefaults.cardElevation(4.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    item.subtitle?.let {
                                        Text(
                                            text = it,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Icon(
                                    Icons.Default.ChevronRight,
                                    contentDescription = null
                                )
                            }
                        }
                    }
                }
            }
        """.trimIndent()
    }

    private fun generateInputComponent(): String {
        return """
            @Composable
            fun InputForm(
                onSubmit: (FormData) -> Unit,
                modifier: Modifier = Modifier
            ) {
                var title by remember { mutableStateOf("") }
                var description by remember { mutableStateOf("") }
                var category by remember { mutableStateOf("") }
                
                Column(
                    modifier = modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Title") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 5
                    )
                    
                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text("Category") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onSubmit(FormData(title, description, category))
                                title = ""
                                description = ""
                                category = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = title.isNotBlank()
                    ) {
                        Text("Submit")
                    }
                }
            }
        """.trimIndent()
    }

    private fun generateCameraComponent(): String {
        return """
            @Composable
            fun CameraCapture(
                onImageCaptured: (Uri) -> Unit,
                modifier: Modifier = Modifier
            ) {
                val context = LocalContext.current
                val cameraPermissionState = rememberPermissionState(
                    android.Manifest.permission.CAMERA
                )
                
                if (cameraPermissionState.status.isGranted) {
                    AndroidView(
                        modifier = modifier.fillMaxSize(),
                        factory = { ctx ->
                            PreviewView(ctx).apply {
                                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                                scaleType = PreviewView.ScaleType.FILL_CENTER
                            }
                        },
                        update = { previewView ->
                            val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                            cameraProviderFuture.addListener({
                                val cameraProvider = cameraProviderFuture.get()
                                val preview = Preview.Builder().build()
                                
                                preview.setSurfaceProvider(previewView.surfaceProvider)
                                
                                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                                
                                try {
                                    cameraProvider.unbindAll()
                                    cameraProvider.bindToLifecycle(
                                        context as LifecycleOwner,
                                        cameraSelector,
                                        preview
                                    )
                                } catch (e: Exception) {
                                    Log.e("CameraCapture", "Camera binding failed", e)
                                }
                            }, ContextCompat.getMainExecutor(context))
                        }
                    )
                } else {
                    Column(
                        modifier = modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("Camera permission is required")
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { cameraPermissionState.launchPermissionRequest() }) {
                            Text("Grant Permission")
                        }
                    }
                }
            }
        """.trimIndent()
    }

    private fun generateLocationComponent(): String {
        return """
            @Composable
            fun LocationDisplay(
                viewModel: LocationViewModel = hiltViewModel(),
                modifier: Modifier = Modifier
            ) {
                val location by viewModel.currentLocation.collectAsState()
                val locationPermissionState = rememberPermissionState(
                    android.Manifest.permission.ACCESS_FINE_LOCATION
                )
                
                LaunchedEffect(locationPermissionState.status) {
                    if (locationPermissionState.status.isGranted) {
                        viewModel.startLocationUpdates()
                    }
                }
                
                Card(
                    modifier = modifier.fillMaxWidth()
                ) {
                    if (locationPermissionState.status.isGranted) {
                        location?.let { loc ->
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    "Current Location",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Latitude: ${'$'}{loc.latitude}")
                                Text("Longitude: ${'$'}{loc.longitude}")
                                loc.address?.let {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        it,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } ?: run {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Location permission required")
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { locationPermissionState.launchPermissionRequest() }
                            ) {
                                Text("Grant Permission")
                            }
                        }
                    }
                }
            }
        """.trimIndent()
    }

    private fun generateSettingsComponent(): String {
        return """
            @Composable
            fun SettingsScreen(
                viewModel: SettingsViewModel = hiltViewModel()
            ) {
                val settings by viewModel.settings.collectAsState()
                
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    item {
                        SettingsSection(title = "General") {
                            SwitchPreference(
                                title = "Dark Mode",
                                summary = "Enable dark theme",
                                checked = settings.isDarkMode,
                                onCheckedChange = viewModel::toggleDarkMode
                            )
                            
                            SwitchPreference(
                                title = "Notifications",
                                summary = "Enable push notifications",
                                checked = settings.notificationsEnabled,
                                onCheckedChange = viewModel::toggleNotifications
                            )
                        }
                    }
                    
                    item {
                        SettingsSection(title = "Data") {
                            ClickablePreference(
                                title = "Export Data",
                                summary = "Export your data to file",
                                onClick = viewModel::exportData
                            )
                            
                            ClickablePreference(
                                title = "Clear Cache",
                                summary = "Clear temporary files",
                                onClick = viewModel::clearCache
                            )
                        }
                    }
                    
                    item {
                        SettingsSection(title = "About") {
                            InfoPreference(
                                title = "Version",
                                summary = settings.appVersion
                            )
                            
                            ClickablePreference(
                                title = "Privacy Policy",
                                summary = "View privacy policy",
                                onClick = viewModel::openPrivacyPolicy
                            )
                        }
                    }
                }
            }
        """.trimIndent()
    }

    fun applyModifications(
        originalCode: String,
        modifications: Map<String, Any>
    ): String {
        var modifiedCode = originalCode

        modifications.forEach { (key, value) ->
            when (key.lowercase()) {
                "color", "background" -> {
                    modifiedCode = applyColorModification(modifiedCode, value.toString())
                }
                "size", "fontSize" -> {
                    modifiedCode = applySizeModification(modifiedCode, value.toString())
                }
                "padding", "margin" -> {
                    modifiedCode = applySpacingModification(modifiedCode, key, value.toString())
                }
                "shape" -> {
                    modifiedCode = applyShapeModification(modifiedCode, value.toString())
                }
                else -> {
                    // Generic property modification
                    modifiedCode = applyGenericModification(modifiedCode, key, value.toString())
                }
            }
        }

        return modifiedCode
    }

    private fun applyColorModification(code: String, color: String): String {
        val colorValue = when {
            color.startsWith("#") -> "Color(0xFF${color.substring(1)})"
            color.contains("primary", true) -> "MaterialTheme.colorScheme.primary"
            color.contains("secondary", true) -> "MaterialTheme.colorScheme.secondary"
            else -> "Color.${color.capitalize()}"
        }

        // Replace existing color values
        return code.replace(
            Regex("(?:background|color)\\s*=\\s*[^,\\)]+"),
            "color = $colorValue"
        )
    }

    private fun applySizeModification(code: String, size: String): String {
        val sizeValue = when {
            size.toIntOrNull() != null -> "${size}.dp"
            size.endsWith("dp") -> size
            else -> "16.dp" // Default
        }

        return code.replace(
            Regex("(?:size|fontSize)\\s*=\\s*[^,\\)]+"),
            "size = $sizeValue"
        )
    }

    private fun applySpacingModification(code: String, type: String, value: String): String {
        val spacingValue = when {
            value.toIntOrNull() != null -> "${value}.dp"
            value.endsWith("dp") -> value
            else -> "16.dp"
        }

        return code.replace(
            Regex("$type\\s*=\\s*[^,\\)]+"),
            "$type = $spacingValue"
        )
    }

    private fun applyShapeModification(code: String, shape: String): String {
        val shapeValue = when (shape.lowercase()) {
            "rounded" -> "RoundedCornerShape(8.dp)"
            "circle" -> "CircleShape"
            "cut" -> "CutCornerShape(8.dp)"
            else -> "RectangleShape"
        }

        return code.replace(
            Regex("shape\\s*=\\s*[^,\\)]+"),
            "shape = $shapeValue"
        )
    }

    private fun applyGenericModification(code: String, property: String, value: String): String {
        return if (code.contains(property)) {
            code.replace(
                Regex("$property\\s*=\\s*[^,\\)]+"),
                "$property = $value"
            )
        } else {
            // Add the property if it doesn't exist
            code.replace(
                Regex("Modifier(\\.[^\\)]+)?"),
                "Modifier$1.$property($value)"
            )
        }
    }

    private fun parseRawCode(rawCode: String): List<UIComponent> {
        val components = mutableListOf<UIComponent>()

        // Extract composable functions
        val composablePattern = "@Composable\\s+fun\\s+(\\w+)\\s*\\([^)]*\\)\\s*\\{[^}]+\\}".toRegex(
            RegexOption.DOT_MATCHES_ALL
        )

        composablePattern.findAll(rawCode).forEach { match ->
            val functionName = match.groupValues[1]
            val functionCode = match.value

            components.add(
                UIComponent(
                    id = "parsed_${functionName}_${System.currentTimeMillis()}",
                    name = functionName,
                    type = determineComponentType(functionName),
                    code = functionCode,
                    properties = extractProperties(functionCode)
                )
            )
        }

        return components
    }

    private fun determineComponentType(name: String): ComponentType {
        return when {
            name.contains("Screen", ignoreCase = true) -> ComponentType.SCREEN
            name.contains("Dialog", ignoreCase = true) -> ComponentType.DIALOG
            name.contains("Card", ignoreCase = true) -> ComponentType.CARD
            name.contains("Button", ignoreCase = true) -> ComponentType.BUTTON
            name.contains("List", ignoreCase = true) -> ComponentType.LIST
            else -> ComponentType.CUSTOM
        }
    }

    private fun extractProperties(code: String): Map<String, Any> {
        val properties = mutableMapOf<String, Any>()

        // Extract common properties
        if (code.contains("fillMaxWidth")) properties["fillMaxWidth"] = true
        if (code.contains("fillMaxHeight")) properties["fillMaxHeight"] = true
        if (code.contains("clickable")) properties["clickable"] = true

        // Extract numeric properties
        Regex("(\\w+)\\s*=\\s*(\\d+)(?:\\.dp)?").findAll(code).forEach { match ->
            properties[match.groupValues[1]] = match.groupValues[2].toIntOrNull() ?: 0
        }

        return properties
    }
}