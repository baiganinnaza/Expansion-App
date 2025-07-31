package com.example.expansionapp.data.repositories

import com.example.expansionapp.data.local.filemanager.LocalFileManager
import com.example.expansionapp.domain.models.AppTemplate
import com.example.expansionapp.domain.models.GeneratedTemplateCode
import com.example.expansionapp.domain.repositories.TemplateRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
// import com.example.expansionapp.core.di.IoDispatcher
import kotlinx.coroutines.Dispatchers

class TemplateRepositoryImpl @Inject constructor(
    private val fileManager: LocalFileManager
    // @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : TemplateRepository {

    private val templatesDir = "templates"

    override fun getAvailableTemplates(): Flow<List<AppTemplate>> = flow {
        val templates = loadBuiltInTemplates()
        val customTemplates = loadCustomTemplates()

        emit(templates + customTemplates)
    }

    override suspend fun getTemplateById(id: String): AppTemplate? = withContext(Dispatchers.IO) {
        // First check built-in templates
        getBuiltInTemplateById(id) ?: loadCustomTemplateById(id)
    }

    override suspend fun saveCustomTemplate(template: AppTemplate): Boolean = withContext(Dispatchers.IO) {
        try {
            val templateDir = File(fileManager.getTemplatesDirectory(), template.id)
            templateDir.mkdirs()

            // Save template metadata
            val metadata = mapOf(
                "id" to template.id,
                "name" to template.name,
                "description" to template.description,
                "type" to template.type,
                "category" to template.category,
                "features" to template.features,
                "thumbnail" to template.thumbnail
            )

            fileManager.saveJson(File(templateDir, "metadata.json"), metadata)

            // Save code files
            val codeMap = mapOf(
                "screens" to template.code.screens,
                "viewModels" to template.code.viewModels,
                "repositories" to template.code.repositories,
                "navigation" to template.code.navigation,
                "theme" to template.code.theme,
                "manifest" to template.code.manifest
            )
            fileManager.saveJson(File(templateDir, "code.json"), codeMap)

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override suspend fun deleteCustomTemplate(id: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val templateDir = File(fileManager.getTemplatesDirectory(), id)
            templateDir.deleteRecursively()
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override fun getTemplatesByCategory(category: String): Flow<List<AppTemplate>> = flow {
        val allTemplates = loadBuiltInTemplates() + loadCustomTemplates()
        emit(allTemplates.filter { it.category == category })
    }

    override suspend fun createFromTemplate(
        templateId: String,
        customName: String,
        customizations: Map<String, Any>
    ): AppTemplate? = withContext(Dispatchers.IO) {

        val template = getTemplateById(templateId) ?: return@withContext null

        // Apply customizations
        template.copy(
            id = "custom_${System.currentTimeMillis()}",
            name = customName,
            description = customizations["description"] as? String ?: template.description,
            features = (customizations["features"] as? List<String>) ?: template.features
        )
    }

    private fun loadBuiltInTemplates(): List<AppTemplate> {
        return listOf(
            createTrackerTemplate(),
            createNotesTemplate(),
            createGameTemplate(),
            createCalculatorTemplate(),
            createTodoTemplate(),
            createTimerTemplate()
        )
    }

    private fun createTrackerTemplate(): AppTemplate {
        return AppTemplate(
            id = "template_tracker",
            name = "Simple Tracker",
            type = "tracker",
            description = "Track anything with counters and statistics",
            features = listOf(
                "Counter with increment/decrement",
                "History tracking",
                "Daily/weekly statistics",
                "Export data to CSV"
            ),
            code = generateTrackerCode(),
            thumbnail = "ic_template_tracker",
            category = "Productivity"
        )
    }

    private fun createNotesTemplate(): AppTemplate {
        return AppTemplate(
            id = "template_notes",
            name = "Quick Notes",
            type = "notes",
            description = "Simple note-taking app with categories",
            features = listOf(
                "Create and edit notes",
                "Search functionality",
                "Categories/tags",
                "Pin important notes"
            ),
            code = generateNotesCode(),
            thumbnail = "ic_template_notes",
            category = "Organization"
        )
    }

    private fun createGameTemplate(): AppTemplate {
        return AppTemplate(
            id = "template_game",
            name = "Number Puzzle",
            type = "game",
            description = "Simple puzzle game with score tracking",
            features = listOf(
                "Interactive game board",
                "Score and level system",
                "High score tracking",
                "Sound effects"
            ),
            code = generateGameCode(),
            thumbnail = "ic_template_game",
            category = "Entertainment"
        )
    }

    private fun createCalculatorTemplate(): AppTemplate {
        return AppTemplate(
            id = "template_calculator",
            name = "Basic Calculator",
            type = "calculator",
            description = "Simple calculator with history",
            features = listOf(
                "Basic arithmetic operations",
                "Operation history",
                "Clear and delete functions",
                "Decimal support"
            ),
            code = generateCalculatorCode(),
            thumbnail = "ic_template_calculator",
            category = "Utility"
        )
    }

    private fun createTodoTemplate(): AppTemplate {
        return AppTemplate(
            id = "template_todo",
            name = "Task Manager",
            type = "todo",
            description = "Organize tasks with priorities",
            features = listOf(
                "Add/edit/delete tasks",
                "Mark as complete",
                "Priority levels",
                "Due dates",
                "Filter and sort"
            ),
            code = generateTodoCode(),
            thumbnail = "ic_template_todo",
            category = "Productivity"
        )
    }

    private fun createTimerTemplate(): AppTemplate {
        return AppTemplate(
            id = "template_timer",
            name = "Smart Timer",
            type = "timer",
            description = "Timer and stopwatch with presets",
            features = listOf(
                "Countdown timer",
                "Stopwatch mode",
                "Custom presets",
                "Notifications",
                "Lap times"
            ),
            code = generateTimerCode(),
            thumbnail = "ic_template_timer",
            category = "Productivity"
        )
    }

    private suspend fun loadCustomTemplates(): List<AppTemplate> = withContext(Dispatchers.IO) {
        try {
            val templatesDir = fileManager.getTemplatesDirectory()
            val templateDirs = templatesDir.listFiles { file -> file.isDirectory } ?: emptyArray()

            templateDirs.mapNotNull { dir ->
                loadCustomTemplateFromDirectory(dir)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private suspend fun loadCustomTemplateById(id: String): AppTemplate? = withContext(Dispatchers.IO) {
        val templateDir = File(fileManager.getTemplatesDirectory(), id)
        if (!templateDir.exists()) return@withContext null

        loadCustomTemplateFromDirectory(templateDir)
    }

    private suspend fun loadCustomTemplateFromDirectory(dir: File): AppTemplate? {
        return try {
            val metadataFile = File(dir, "metadata.json")
            val codeFile = File(dir, "code.json")

            if (!metadataFile.exists() || !codeFile.exists()) return null

            val metadata = fileManager.loadJson(metadataFile) as? Map<String, Any> ?: return null
            val codeData = fileManager.loadJson(codeFile) as? Map<String, Any> ?: return null

            val code = GeneratedTemplateCode(
                screens = (codeData["screens"] as? Map<String, String>) ?: emptyMap(),
                viewModels = codeData["viewModels"] as? String ?: "",
                repositories = codeData["repositories"] as? String ?: "",
                navigation = codeData["navigation"] as? String ?: "",
                theme = codeData["theme"] as? String ?: "",
                manifest = (codeData["manifest"] as? List<String>) ?: emptyList()
            )

            AppTemplate(
                id = metadata["id"] as String,
                name = metadata["name"] as String,
                type = metadata["type"] as String,
                description = metadata["description"] as String,
                features = (metadata["features"] as? List<String>) ?: emptyList(),
                code = code,
                thumbnail = metadata["thumbnail"] as String,
                category = metadata["category"] as String
            )
        } catch (e: Exception) {
            null
        }
    }

    private fun getBuiltInTemplateById(id: String): AppTemplate? {
        return loadBuiltInTemplates().find { it.id == id }
    }

    // Code generation functions (simplified versions)
    private fun generateTrackerCode(): GeneratedTemplateCode {
        return GeneratedTemplateCode(
            screens = mapOf(
                "MainScreen" to "// Tracker main screen code"
            ),
            viewModels = "// Tracker ViewModel code",
            repositories = "// Tracker Repository code",
            navigation = "// Navigation code",
            theme = "// Theme code",
            manifest = emptyList()
        )
    }

    private fun generateNotesCode(): GeneratedTemplateCode {
        return GeneratedTemplateCode(
            screens = mapOf(
                "NotesListScreen" to "// Notes list screen code",
                "NoteEditorScreen" to "// Note editor screen code"
            ),
            viewModels = "// Notes ViewModel code",
            repositories = "// Notes Repository code",
            navigation = "// Navigation code",
            theme = "// Theme code",
            manifest = emptyList()
        )
    }

    private fun generateGameCode(): GeneratedTemplateCode {
        return GeneratedTemplateCode(
            screens = mapOf(
                "GameScreen" to "// Game screen code",
                "MenuScreen" to "// Menu screen code"
            ),
            viewModels = "// Game ViewModel code",
            repositories = "// Game Repository code",
            navigation = "// Navigation code",
            theme = "// Theme code",
            manifest = emptyList()
        )
    }

    private fun generateCalculatorCode(): GeneratedTemplateCode {
        return GeneratedTemplateCode(
            screens = mapOf(
                "CalculatorScreen" to "// Calculator screen code"
            ),
            viewModels = "// Calculator ViewModel code",
            repositories = "// Calculator Repository code",
            navigation = "// Navigation code",
            theme = "// Theme code",
            manifest = emptyList()
        )
    }

    private fun generateTodoCode(): GeneratedTemplateCode {
        return GeneratedTemplateCode(
            screens = mapOf(
                "TodoListScreen" to "// Todo list screen code",
                "TaskDetailScreen" to "// Task detail screen code"
            ),
            viewModels = "// Todo ViewModel code",
            repositories = "// Todo Repository code",
            navigation = "// Navigation code",
            theme = "// Theme code",
            manifest = emptyList()
        )
    }

    private fun generateTimerCode(): GeneratedTemplateCode {
        return GeneratedTemplateCode(
            screens = mapOf(
                "TimerScreen" to "// Timer screen code"
            ),
            viewModels = "// Timer ViewModel code",
            repositories = "// Timer Repository code",
            navigation = "// Navigation code",
            theme = "// Theme code",
            manifest = emptyList()
        )
    }
}