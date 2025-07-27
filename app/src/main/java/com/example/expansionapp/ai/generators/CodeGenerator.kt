package com.example.expansionapp.ai.generators

import com.example.expansionapp.ai.agent.FeatureCode
import com.example.expansionapp.domain.models.UIComponent
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CodeGenerator @Inject constructor() {

    fun generateBusinessLogic(
        appType: String,
        features: List<String>,
        uiComponents: List<UIComponent>
    ): String {
        return buildString {
            appendLine("// Generated ViewModel for $appType")
            appendLine(generateImports(features))
            appendLine()
            appendLine(generateViewModel(appType, features))
            appendLine()
            appendLine(generateDataClasses(appType, features))
            appendLine()
            appendLine(generateRepository(appType))
        }
    }

    private fun generateImports(features: List<String>): String {
        val imports = mutableListOf(
            "import androidx.lifecycle.ViewModel",
            "import androidx.lifecycle.viewModelScope",
            "import dagger.hilt.android.lifecycle.HiltViewModel",
            "import kotlinx.coroutines.flow.MutableStateFlow",
            "import kotlinx.coroutines.flow.StateFlow",
            "import kotlinx.coroutines.flow.asStateFlow",
            "import kotlinx.coroutines.launch",
            "import javax.inject.Inject"
        )

        // Add feature-specific imports
        if (features.any { it.contains("database") || it.contains("storage") }) {
            imports.add("import androidx.room.*")
        }

        if (features.any { it.contains("network") || it.contains("api") }) {
            imports.add("import retrofit2.http.*")
            imports.add("import okhttp3.*")
        }

        return imports.joinToString("\n")
    }

    private fun generateRepository(appType: String): String {
    return """
            interface ${appType.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }}Repository {
                ${generateRepositoryMethods(appType)}
            }
     
            class ${appType.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }}RepositoryImpl @Inject constructor(
                private val database: ExpansionDatabase,
                private val preferences: SharedPreferences
            ) : ${appType.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }}Repository {
                ${generateRepositoryImplementation(appType)}
            }
        """.trimIndent()
}

    private fun generateRepositoryMethods(appType: String): String {
    return when (appType) {
        "tracker" -> """
                suspend fun saveValue(value: Int)
                fun getHistory(): Flow<List<TrackerEntry>>
                suspend fun clearHistory()
            """.trimIndent()

        "notes" -> """
                fun getAllNotes(): Flow<List<Note>>
                suspend fun insertNote(note: Note)
                suspend fun updateNote(note: Note)
                suspend fun deleteNote(noteId: String)
                fun searchNotes(query: String): Flow<List<Note>>
            """.trimIndent()

        "game" -> """
                suspend fun processMove(move: GameMove, currentData: GameData): GameResult
                suspend fun saveHighScore(score: Int)
                suspend fun getHighScores(): List<Int>
                suspend fun getSavedGame(): GameData
                suspend fun saveGame(data: GameData)
            """.trimIndent()

        "todo" -> """
                fun getTasks(filter: TaskFilter): Flow<List<TodoTask>>
                suspend fun insertTask(task: TodoTask)
                suspend fun updateTask(task: TodoTask)
                suspend fun deleteTask(taskId: String)
                suspend fun deleteCompletedTasks()
            """.trimIndent()

        "timer" -> """
                suspend fun saveTimerCompletion(duration: Long)
                fun getTimerHistory(): Flow<List<TimerRecord>>
                suspend fun savePreset(name: String, duration: Long)
                suspend fun getPresets(): List<TimerPreset>
            """.trimIndent()

        else -> """
                suspend fun executeAction(action: String): Any
                suspend fun saveData(key: String, value: Any)
                suspend fun getData(key: String): Any?
            """.trimIndent()
    }
}

    private fun generateRepositoryImplementation(appType: String): String {
    // Basic implementation - would be expanded in real app
    return """
            // Implementation details would go here
            // This is a simplified version for code generation
        """.trimIndent()
}

    fun generateFeatureIntegration(
        features: List<String>,
        existingCode: String,
        newFeatureCode: FeatureCode
    ): String {
    return buildString {
        appendLine("// Feature Integration")
        appendLine("// Adding features: ${features.joinToString()}")
        appendLine()

        // Analyze what needs to be integrated
        features.forEach { feature ->
            when {
                feature.contains("export") -> appendLine(generateExportFeature())
                feature.contains("share") -> appendLine(generateShareFeature())
                feature.contains("backup") -> appendLine(generateBackupFeature())
                feature.contains("sync") -> appendLine(generateSyncFeature())
                feature.contains("notification") -> appendLine(generateNotificationFeature())
            }
        }

        appendLine()
        appendLine("// Original code with integrated features")
        appendLine(mergeCode(existingCode, newFeatureCode))
    }
}

    private fun generateExportFeature(): String {
    return """
            suspend fun exportData(format: ExportFormat): File {
                return withContext(Dispatchers.IO) {
                    val data = repository.getAllData()
                    val timestamp = System.currentTimeMillis()
                    val extension = when (format) {
                        ExportFormat.JSON -> "json"
                        ExportFormat.CSV -> "csv"
                    }
                    val file = File(context.filesDir, "export_" + timestamp + "." + extension)
                    
                    when (format) {
                        ExportFormat.JSON -> {
                            file.writeText(gson.toJson(data))
                        }
                        ExportFormat.CSV -> {
                            file.writeText(convertToCSV(data))
                        }
                    }
                    
                    file
                }
            }
            
            enum class ExportFormat(val extension: String) {
                JSON("json"),
                CSV("csv")
            }
        """.trimIndent()
}

    private fun generateShareFeature(): String {
    return """
            fun shareContent(content: String, title: String) {
                val shareIntent = Intent().apply {
                    action = Intent.ACTION_SEND
                    putExtra(Intent.EXTRA_TEXT, content)
                    putExtra(Intent.EXTRA_TITLE, title)
                    type = "text/plain"
                }
                
                context.startActivity(
                    Intent.createChooser(shareIntent, "Share via")
                )
            }
        """.trimIndent()
}

    private fun generateBackupFeature(): String {
    return """
            suspend fun createBackup(): BackupResult {
                return try {
                    val timestamp = System.currentTimeMillis()
                    val backupData = BackupData(
                        version = BuildConfig.VERSION_CODE,
                        timestamp = timestamp,
                        data = repository.getAllData()
                    )
                    
                    val backupFile = File(context.filesDir, "backup_" + timestamp + ".bak")
                    backupFile.writeText(gson.toJson(backupData))
                    
                    BackupResult.Success(backupFile)
                } catch (e: Exception) {
                    BackupResult.Error(e.message ?: "Backup failed")
                }
            }
            
            sealed class BackupResult {
                data class Success(val file: File) : BackupResult()
                data class Error(val message: String) : BackupResult()
            }
        """.trimIndent()
}

    private fun generateSyncFeature(): String {
    return """
            suspend fun syncData() {
                // Local-only sync for now (between app instances)
                val syncManager = LocalSyncManager(context)
                
                syncManager.sync(
                    onProgress = { progress ->
                        _syncProgress.value = progress
                    },
                    onComplete = { result ->
                        when (result) {
                            is SyncResult.Success -> {
                                _uiState.value = _uiState.value.copy(
                                    lastSyncTime = System.currentTimeMillis()
                                )
                            }
                            is SyncResult.Error -> {
                                _uiState.value = _uiState.value.copy(
                                    error = result.message
                                )
                            }
                        }
                    }
                )
            }
        """.trimIndent()
}

    private fun generateNotificationFeature(): String {
    return """
            fun scheduleNotification(
                title: String,
                message: String,
                triggerTime: Long
            ) {
                val notificationManager = NotificationManagerCompat.from(context)
                
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val channel = NotificationChannel(
                        CHANNEL_ID,
                        "App Notifications",
                        NotificationManager.IMPORTANCE_DEFAULT
                    )
                    notificationManager.createNotificationChannel(channel)
                }
                
                val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                    .setContentTitle(title)
                    .setContentText(message)
                    .setSmallIcon(R.drawable.ic_notification)
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .build()
                
                // Schedule with WorkManager or AlarmManager
                scheduleNotificationWork(notification, triggerTime)
            }
            
            companion object {
                private const val CHANNEL_ID = "expansion_notifications"
            }
        """.trimIndent()
}

    private fun mergeCode(existingCode: String, newCode: FeatureCode): String {
    // Simple merge strategy - in real implementation would be more sophisticated
    return """
            $existingCode
            
            // === New Feature Code ===
            $newCode
        """.trimIndent()
}
}

    private fun generateViewModel(appType: String, features: List<String>): String {
    val viewModelName = "${appType.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }}ViewModel"

    return """
            @HiltViewModel
            class $viewModelName @Inject constructor(
                private val repository: ${appType.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }}Repository
            ) : ViewModel() {
                
                private val _uiState = MutableStateFlow(${appType.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }}UiState())
                val uiState: StateFlow<${appType.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }}UiState> = _uiState.asStateFlow()
                
                ${generateViewModelMethods(appType, features)}
            }
        """.trimIndent()
}

    private fun generateViewModelMethods(appType: String, features: List<String>): String {
    return when (appType) {
        "tracker" -> generateTrackerMethods()
        "notes" -> generateNotesMethods()
        "game" -> generateGameMethods()
        "calculator" -> generateCalculatorMethods()
        "todo" -> generateTodoMethods()
        "timer" -> generateTimerMethods()
        else -> generateGenericMethods()
    }
}

    private fun generateTrackerMethods(): String {
    return """
            fun increment() {
                viewModelScope.launch {
                    _uiState.value = _uiState.value.copy(
                        currentValue = _uiState.value.currentValue + 1
                    )
                    repository.saveValue(_uiState.value.currentValue)
                }
            }
            
            fun decrement() {
                viewModelScope.launch {
                    val newValue = (_uiState.value.currentValue - 1).coerceAtLeast(0)
                    _uiState.value = _uiState.value.copy(currentValue = newValue)
                    repository.saveValue(newValue)
                }
            }
            
            fun reset() {
                viewModelScope.launch {
                    _uiState.value = _uiState.value.copy(currentValue = 0)
                    repository.saveValue(0)
                }
            }
            
            fun loadHistory() {
                viewModelScope.launch {
                    repository.getHistory().collect { history ->
                        _uiState.value = _uiState.value.copy(history = history)
                    }
                }
            }
        """.trimIndent()
}

    private fun generateNotesMethods(): String {
    return """
            private val _notes = MutableStateFlow<List<Note>>(emptyList())
            val notes: StateFlow<List<Note>> = _notes.asStateFlow()
            
            private val _searchQuery = MutableStateFlow("")
            val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
            
            init {
                loadNotes()
            }
            
            private fun loadNotes() {
                viewModelScope.launch {
                    repository.getAllNotes().collect { notesList ->
                        _notes.value = notesList
                    }
                }
            }
            
            fun createNote(title: String, content: String, category: String? = null) {
                viewModelScope.launch {
                    val note = Note(
                        title = title,
                        content = content,
                        category = category,
                        timestamp = System.currentTimeMillis()
                    )
                    repository.insertNote(note)
                }
            }
            
            fun updateNote(note: Note) {
                viewModelScope.launch {
                    repository.updateNote(note)
                }
            }
            
            fun deleteNote(noteId: String) {
                viewModelScope.launch {
                    repository.deleteNote(noteId)
                }
            }
            
            fun updateSearchQuery(query: String) {
                _searchQuery.value = query
                searchNotes(query)
            }
            
            private fun searchNotes(query: String) {
                viewModelScope.launch {
                    if (query.isEmpty()) {
                        loadNotes()
                    } else {
                        repository.searchNotes(query).collect { results ->
                            _notes.value = results
                        }
                    }
                }
            }
        """.trimIndent()
}

    private fun generateGameMethods(): String {
    return """
            sealed class GameState {
                object Menu : GameState()
                data class Playing(val data: GameData) : GameState()
                object Paused : GameState()
                data class GameOver(val score: Int) : GameState()
            }
            
            private val _gameState = MutableStateFlow<GameState>(GameState.Menu)
            val gameState: StateFlow<GameState> = _gameState.asStateFlow()
            
            fun startGame() {
                _gameState.value = GameState.Playing(
                    GameData(
                        score = 0,
                        level = 1,
                        lives = 3
                    )
                )
            }
            
            fun makeMove(move: GameMove) {
                val currentState = _gameState.value
                if (currentState is GameState.Playing) {
                    viewModelScope.launch {
                        val result = repository.processMove(move, currentState.data)
                        _gameState.value = when {
                            result.gameOver -> GameState.GameOver(result.score)
                            else -> GameState.Playing(result.updatedData)
                        }
                    }
                }
            }
            
            fun pauseGame() {
                if (_gameState.value is GameState.Playing) {
                    _gameState.value = GameState.Paused
                }
            }
            
            fun resumeGame() {
                if (_gameState.value is GameState.Paused) {
                    // Resume with previous game data
                    viewModelScope.launch {
                        val savedData = repository.getSavedGame()
                        _gameState.value = GameState.Playing(savedData)
                    }
                }
            }
            
            fun restartGame() {
                startGame()
            }
            
            fun quitGame() {
                _gameState.value = GameState.Menu
            }
        """.trimIndent()
}

    private fun generateCalculatorMethods(): String {
    return """
            private val _display = MutableStateFlow("0")
            val display: StateFlow<String> = _display.asStateFlow()
            
            private val _history = MutableStateFlow("")
            val history: StateFlow<String> = _history.asStateFlow()
            
            private var currentOperation: String? = null
            private var firstOperand: Double = 0.0
            private var waitingForOperand = false
            
            fun onButtonClick(button: String) {
                when {
                    button.toDoubleOrNull() != null -> handleNumber(button)
                    button == "." -> handleDecimal()
                    button in listOf("+", "-", "*", "/") -> handleOperation(button)
                    button == "=" -> handleEquals()
                    button == "C" -> handleClear()
                    button == "⌫" -> handleBackspace()
                }
            }
            
            private fun handleNumber(number: String) {
                if (waitingForOperand) {
                    _display.value = number
                    waitingForOperand = false
                } else {
                    _display.value = if (_display.value == "0") number else _display.value + number
                }
            }
            
            private fun handleDecimal() {
                if (!_display.value.contains(".")) {
                    _display.value += "."
                }
            }
            
            private fun handleOperation(operation: String) {
                val currentValue = _display.value.toDoubleOrNull() ?: return
                
                if (currentOperation != null && !waitingForOperand) {
                    calculate()
                } else {
                    firstOperand = currentValue
                }
                
                currentOperation = operation
                _history.value = firstOperand.toString() + " " + operation
                waitingForOperand = true
            }
            
            private fun handleEquals() {
                calculate()
                currentOperation = null
                _history.value = ""
            }
            
            private fun calculate() {
                val secondOperand = _display.value.toDoubleOrNull() ?: return
                val result = when (currentOperation) {
                    "+" -> firstOperand + secondOperand
                    "-" -> firstOperand - secondOperand
                    "*" -> firstOperand * secondOperand
                    "/" -> if (secondOperand != 0.0) firstOperand / secondOperand else Double.NaN
                    else -> return
                }
                
                _display.value = if (result.isNaN()) "Error" else formatNumber(result)
                firstOperand = result
            }
            
            private fun handleClear() {
                _display.value = "0"
                _history.value = ""
                currentOperation = null
                firstOperand = 0.0
                waitingForOperand = false
            }
            
            private fun handleBackspace() {
                _display.value = when {
                    _display.value.length <= 1 -> "0"
                    else -> _display.value.dropLast(1)
                }
            }
            
            private fun formatNumber(number: Double): String {
                return if (number % 1 == 0.0) {
                    number.toInt().toString()
                } else {
                    number.toString()
                }
            }
        """.trimIndent()
}

    private fun generateTodoMethods(): String {
    return """
            private val _tasks = MutableStateFlow<List<TodoTask>>(emptyList())
            val tasks: StateFlow<List<TodoTask>> = _tasks.asStateFlow()
            
            private val _currentFilter = MutableStateFlow(TaskFilter.ALL)
            val currentFilter: StateFlow<TaskFilter> = _currentFilter.asStateFlow()
            
            init {
                loadTasks()
            }
            
            private fun loadTasks() {
                viewModelScope.launch {
                    repository.getTasks(_currentFilter.value).collect { taskList ->
                        _tasks.value = taskList
                    }
                }
            }
            
            fun addTask(title: String, description: String) {
                viewModelScope.launch {
                    val task = TodoTask(
                        id = System.currentTimeMillis().toString(),
                        title = title,
                        description = description,
                        isCompleted = false,
                        createdAt = System.currentTimeMillis()
                    )
                    repository.insertTask(task)
                }
            }
            
            fun toggleTask(taskId: String) {
                viewModelScope.launch {
                    val task = _tasks.value.find { it.id == taskId } ?: return@launch
                    repository.updateTask(task.copy(isCompleted = !task.isCompleted))
                }
            }
            
            fun deleteTask(taskId: String) {
                viewModelScope.launch {
                    repository.deleteTask(taskId)
                }
            }
            
            fun setFilter(filter: TaskFilter) {
                _currentFilter.value = filter
                loadTasks()
            }
            
            enum class TaskFilter {
                ALL, ACTIVE, COMPLETED
            }
        """.trimIndent()
}

    private fun generateTimerMethods(): String {
    return """
            sealed class TimerState {
                object Idle : TimerState()
                object Running : TimerState()
                object Paused : TimerState()
            }
            
            private val _timerState = MutableStateFlow<TimerState>(TimerState.Idle)
            val timerState: StateFlow<TimerState> = _timerState.asStateFlow()
            
            private val _timeRemaining = MutableStateFlow(0L)
            val timeRemaining: StateFlow<Long> = _timeRemaining.asStateFlow()
            
            private var timerJob: Job? = null
            private var startTime = 60000L // 1 minute default
            
            fun startTimer(duration: Long = startTime) {
                startTime = duration
                _timeRemaining.value = duration
                _timerState.value = TimerState.Running
                
                timerJob?.cancel()
                timerJob = viewModelScope.launch {
                    while (_timeRemaining.value > 0 && _timerState.value == TimerState.Running) {
                        delay(1000)
                        _timeRemaining.value -= 1000
                    }
                    
                    if (_timeRemaining.value <= 0) {
                        onTimerComplete()
                    }
                }
            }
            
            fun pauseTimer() {
                _timerState.value = TimerState.Paused
                timerJob?.cancel()
            }
            
            fun resumeTimer() {
                if (_timerState.value == TimerState.Paused) {
                    startTimer(_timeRemaining.value)
                }
            }
            
            fun resetTimer() {
                timerJob?.cancel()
                _timerState.value = TimerState.Idle
                _timeRemaining.value = startTime
            }
            
            private fun onTimerComplete() {
                _timerState.value = TimerState.Idle
                // Play notification sound or vibrate
                viewModelScope.launch {
                    repository.saveTimerCompletion(startTime)
                }
            }
        """.trimIndent()
}

    private fun generateGenericMethods(): String {
    return """
            fun performAction(action: String) {
                viewModelScope.launch {
                    _uiState.value = _uiState.value.copy(isLoading = true)
                    
                    try {
                        val result = repository.executeAction(action)
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            data = result
                        )
                    } catch (e: Exception) {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = e.message
                        )
                    }
                }
            }
            
            fun updateData(key: String, value: Any) {
                _uiState.value = _uiState.value.copy(
                    data = (_uiState.value.data as? MutableMap<String, Any>)?.apply {
                        this[key] = value
                    } ?: mapOf(key to value)
                )
            }
        """.trimIndent()
}

    private fun generateDataClasses(appType: String, features: List<String>): String {
        val baseClass = """
            data class ${appType.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }}UiState(
                val isLoading: Boolean = false,
                val error: String? = null,
                val data: Any? = null
            )
        """.trimIndent()

        val specificClasses = when (appType) {
            "tracker" -> """
                data class TrackerUiState(
                    val currentValue: Int = 0,
                    val label: String = "Count",
                    val history: List<TrackerEntry> = emptyList()
                )
                
                data class TrackerEntry(
                    val value: Int,
                    val timestamp: Long
                )
            """.trimIndent()

            "notes" -> """
                data class Note(
                    val id: String = UUID.randomUUID().toString(),
                    val title: String,
                    val content: String,
                    val category: String? = null,
                    val timestamp: Long,
                    val tags: List<String> = emptyList()
                )
            """.trimIndent()

            "game" -> """
                data class GameData(
                    val score: Int,
                    val level: Int,
                    val lives: Int,
                    val gameBoard: Any? = null
                )
                
                data class GameMove(
                    val type: String,
                    val position: Position? = null,
                    val value: Any? = null
                )
                
                data class Position(val x: Int, val y: Int)
                
                data class GameResult(
                    val gameOver: Boolean,
                    val score: Int,
                    val updatedData: GameData
                )
            """.trimIndent()

            "todo" -> """
                data class TodoTask(
                    val id: String,
                    val title: String,
                    val description: String,
                    val isCompleted: Boolean,
                    val createdAt: Long,
                    val dueDate: Long? = null,
                    val priority: Priority = Priority.NORMAL
                )

                enum class Priority {
                    LOW, NORMAL, HIGH, URGENT
                }
            """.trimIndent()

            else -> baseClass
        }

        return "$baseClass\n\n$specificClasses"
    }