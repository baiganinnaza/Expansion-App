package com.example.expansionapp.ai.generators

import com.example.expansionapp.domain.models.AppTemplate
import com.example.expansionapp.domain.models.GeneratedTemplateCode
import com.example.expansionapp.ai.generators.CodeGenerator
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TemplateGenerator @Inject constructor(
    private val codeGenerator: CodeGenerator,
    private val uiGenerator: UIGenerator
) {

    fun generateFromTemplate(
        templateType: String,
        customizations: Map<String, Any> = emptyMap()
    ): AppTemplate {
        val baseTemplate = getBaseTemplate(templateType)

        // Apply customizations
        val customizedTemplate = applyCustomizations(baseTemplate, customizations)

        // Generate complete code
        val generatedCode = generateCompleteCode(customizedTemplate)

        return AppTemplate(
            id = "template_${templateType}_${System.currentTimeMillis()}",
            name = customizedTemplate.name,
            type = templateType,
            description = customizedTemplate.description,
            features = customizedTemplate.features,
            code = generatedCode,
            thumbnail = generateThumbnail(templateType),
            category = categorizeTemplate(templateType)
        )
    }

    private fun getBaseTemplate(type: String): BaseTemplate {
        return when (type.lowercase()) {
            "tracker" -> BaseTemplate(
                name = "Simple Tracker",
                description = "Track anything with ease",
                features = listOf(
                    "Increment/decrement counter",
                    "History tracking",
                    "Daily statistics",
                    "Export data"
                ),
                components = listOf("MainScreen", "HistoryScreen", "StatsView")
            )

            "notes" -> BaseTemplate(
                name = "Quick Notes",
                description = "Capture your thoughts instantly",
                features = listOf(
                    "Create and edit notes",
                    "Search functionality",
                    "Categories",
                    "Pin important notes"
                ),
                components = listOf("NotesList", "NoteEditor", "SearchBar", "CategoryFilter")
            )

            "game" -> BaseTemplate(
                name = "Puzzle Game",
                description = "Simple and fun puzzle game",
                features = listOf(
                    "Game board",
                    "Score tracking",
                    "Difficulty levels",
                    "High scores"
                ),
                components = listOf("GameBoard", "ScoreDisplay", "MenuScreen", "GameOverDialog")
            )

            "todo" -> BaseTemplate(
                name = "Task Manager",
                description = "Organize your tasks efficiently",
                features = listOf(
                    "Add/edit/delete tasks",
                    "Mark as complete",
                    "Due dates",
                    "Priority levels",
                    "Filter and sort"
                ),
                components = listOf("TaskList", "AddTaskDialog", "FilterChips", "TaskItem")
            )

            "timer" -> BaseTemplate(
                name = "Smart Timer",
                description = "Timer with multiple presets",
                features = listOf(
                    "Countdown timer",
                    "Stopwatch mode",
                    "Custom presets",
                    "Notifications"
                ),
                components = listOf("TimerDisplay", "ControlButtons", "PresetsList", "ModeToggle")
            )

            else -> BaseTemplate(
                name = "Custom App",
                description = "Build your own app",
                features = listOf("Custom functionality"),
                components = listOf("MainScreen")
            )
        }
    }

    private fun applyCustomizations(
        template: BaseTemplate,
        customizations: Map<String, Any>
    ): BaseTemplate {
        return template.copy(
            name = customizations["name"] as? String ?: template.name,
            description = customizations["description"] as? String ?: template.description,
            features = (customizations["features"] as? List<String>) ?: template.features,
            theme = customizations["theme"] as? String,
            primaryColor = customizations["primaryColor"] as? String
        )
    }

    private fun generateCompleteCode(template: BaseTemplate): GeneratedTemplateCode {
        val uiComponents = uiGenerator.generateAppUI(
            appType = template.type,
            features = template.features
        )

        val businessLogic = codeGenerator.generateBusinessLogic(
            appType = template.type,
            features = template.features,
            uiComponents = uiComponents
        )

        return GeneratedTemplateCode(
            screens = generateScreensCode(template),
            viewModels = businessLogic,
            repositories = generateRepositoryCode(template),
            navigation = generateNavigationCode(template),
            theme = generateThemeCode(template),
            manifest = generateManifestAdditions(template)
        )
    }

    private fun generateScreensCode(template: BaseTemplate): Map<String, String> {
        val screens = mutableMapOf<String, String>()

        template.components.forEach { component ->
            screens[component] = when (component) {
                "MainScreen" -> generateMainScreenCode(template)
                "HistoryScreen" -> generateHistoryScreenCode()
                "StatsView" -> generateStatsViewCode()
                "NotesList" -> generateNotesListCode()
                "NoteEditor" -> generateNoteEditorCode()
                else -> generateGenericComponentCode(component)
            }
        }

        return screens
    }

    private fun generateMainScreenCode(template: BaseTemplate): String {
        // Delegate to UIGenerator for consistency
        return uiGenerator.generateAppUI(
            template.type,
            template.features
        ).first().code
    }

    private fun generateHistoryScreenCode(): String {
        return """
            @Composable
            fun HistoryScreen(
                navController: NavController,
                viewModel: HistoryViewModel = hiltViewModel()
            ) {
                val historyItems by viewModel.historyItems.collectAsState()
                
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("History") },
                            navigationIcon = {
                                IconButton(onClick = { navController.navigateUp() }) {
                                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                                }
                            }
                        )
                    }
                ) { paddingValues ->
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(historyItems) { item ->
                            HistoryItemCard(item = item)
                        }
                    }
                }
            }
        """.trimIndent()
    }

    private fun generateStatsViewCode(): String {
        return """
            @Composable
            fun StatsView(
                stats: Stats,
                modifier: Modifier = Modifier
            ) {
                Card(
                    modifier = modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "Statistics",
                            style = MaterialTheme.typography.titleLarge
                        )
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatItem("Today", stats.todayCount.toString())
                            StatItem("This Week", stats.weekCount.toString())
                            StatItem("Total", stats.totalCount.toString())
                        }
                        
                        if (stats.hasChart) {
                            SimpleChart(data = stats.chartData)
                        }
                    }
                }
            }
        """.trimIndent()
    }

    private fun generateNotesListCode(): String {
        return """
            @Composable
            fun NotesList(
                notes: List<Note>,
                onNoteClick: (Note) -> Unit,
                modifier: Modifier = Modifier
            ) {
                LazyColumn(
                    modifier = modifier,
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = notes,
                        key = { it.id }
                    ) { note ->
                        NoteCard(
                            note = note,
                            onClick = { onNoteClick(note) }
                        )
                    }
                }
            }
        """.trimIndent()
    }

    private fun generateNoteEditorCode(): String {
        return """
            @Composable
            fun NoteEditor(
                note: Note? = null,
                onSave: (String, String) -> Unit,
                onCancel: () -> Unit
            ) {
                var title by remember { mutableStateOf(note?.title ?: "") }
                var content by remember { mutableStateOf(note?.content ?: "") }
                
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Title") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    OutlinedTextField(
                        value = content,
                        onValueChange = { content = it },
                        label = { Text("Content") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        textStyle = MaterialTheme.typography.bodyLarge
                    )
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onCancel) {
                            Text("Cancel")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { onSave(title, content) },
                            enabled = title.isNotBlank()
                        ) {
                            Text("Save")
                        }
                    }
                }
            }
        """.trimIndent()
    }

    private fun generateGenericComponentCode(component: String): String {
        return """
            @Composable
            fun $component(
                modifier: Modifier = Modifier
            ) {
                // TODO: Implement $component
                Box(
                    modifier = modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("$component Component")
                }
            }
        """.trimIndent()
    }

    private fun generateRepositoryCode(template: BaseTemplate): String {
        // Reuse code generator
        return codeGenerator.generateBusinessLogic(
            template.type,
            template.features,
            emptyList()
        )
    }

    private fun generateNavigationCode(template: BaseTemplate): String {
        return """
            @Composable
            fun ${template.name.replace(" ", "")}Navigation() {
                val navController = rememberNavController()
                
                NavHost(
                    navController = navController,
                    startDestination = "main"
                ) {
                    composable("main") {
                        MainScreen(navController = navController)
                    }
                    
                    ${generateNavigationRoutes(template)}
                }
            }
        """.trimIndent()
    }

    private fun generateNavigationRoutes(template: BaseTemplate): String {
        val routes = mutableListOf<String>()

        if ("history" in template.features.joinToString().lowercase()) {
            routes.add("""
                composable("history") {
                    HistoryScreen(navController = navController)
                }
            """.trimIndent())
        }

        if (template.type == "notes") {
            routes.add("""
                composable("note_detail/{noteId}") { backStackEntry ->
                    val noteId = backStackEntry.arguments?.getString("noteId")
                    NoteDetailScreen(
                        noteId = noteId,
                        navController = navController
                    )
                }
            """.trimIndent())
        }

        return routes.joinToString("\n\n")
    }

    private fun generateThemeCode(template: BaseTemplate): String {
        val primaryColor = template.primaryColor ?: "Blue"

        return """
            private val LightColorScheme = lightColorScheme(
                primary = ${primaryColor}500,
                onPrimary = Color.White,
                primaryContainer = ${primaryColor}100,
                onPrimaryContainer = ${primaryColor}900,
                secondary = Purple500,
                onSecondary = Color.White,
                background = Color.White,
                onBackground = Color.Black,
                surface = Color.White,
                onSurface = Color.Black,
            )
            
            private val DarkColorScheme = darkColorScheme(
                primary = ${primaryColor}300,
                onPrimary = ${primaryColor}900,
                primaryContainer = ${primaryColor}700,
                onPrimaryContainer = ${primaryColor}100,
                secondary = Purple300,
                onSecondary = Purple900,
                background = Color.Black,
                onBackground = Color.White,
                surface = Gray900,
                onSurface = Color.White,
            )
        """.trimIndent()
    }

    private fun generateManifestAdditions(template: BaseTemplate): List<String> {
        val permissions = mutableListOf<String>()

        template.features.forEach { feature ->
            when {
                feature.contains("camera") -> permissions.add("android.permission.CAMERA")
                feature.contains("location") -> {
                    permissions.add("android.permission.ACCESS_FINE_LOCATION")
                    permissions.add("android.permission.ACCESS_COARSE_LOCATION")
                }
                feature.contains("notification") -> permissions.add("android.permission.POST_NOTIFICATIONS")
                feature.contains("export") -> permissions.add("android.permission.WRITE_EXTERNAL_STORAGE")
            }
        }

        return permissions
    }

    private fun generateThumbnail(templateType: String): String {
        // Return a drawable resource name
        return when (templateType) {
            "tracker" -> "ic_template_tracker"
            "notes" -> "ic_template_notes"
            "game" -> "ic_template_game"
            "todo" -> "ic_template_todo"
            "timer" -> "ic_template_timer"
            else -> "ic_template_generic"
        }
    }

    private fun categorizeTemplate(templateType: String): String {
        return when (templateType) {
            "tracker", "timer" -> "Productivity"
            "notes", "todo" -> "Organization"
            "game" -> "Entertainment"
            else -> "Utility"
        }
    }
}

// Data classes
private data class BaseTemplate(
    val name: String,
    val description: String,
    val features: List<String>,
    val components: List<String>,
    val type: String = name.split(" ").first().lowercase(),
    val theme: String? = null,
    val primaryColor: String? = null
)

// Data classes moved to domain models