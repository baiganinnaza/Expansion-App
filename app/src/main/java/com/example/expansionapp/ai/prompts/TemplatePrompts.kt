package com.example.expansionapp.ai.prompts

object TemplatePrompts {

    const val TRACKER_TEMPLATE = """
        Create a tracker app with the following structure:
        
        FEATURES:
        - Main screen showing current value/count
        - Add/increment functionality
        - History view with timestamps
        - Statistics (daily/weekly/monthly)
        - Optional: Charts and graphs
        - Data persistence using Room or DataStore
        
        UI COMPONENTS:
        - Large display for current value
        - Action buttons (add, subtract, reset)
        - Navigation to history/stats
        - Optional: Settings screen
    """

    const val NOTES_TEMPLATE = """
        Create a notes app with:
        
        FEATURES:
        - Create, read, update, delete notes
        - Search functionality
        - Categories or tags
        - Sort by date/title
        - Optional: Rich text formatting
        - Optional: Add images
        
        UI COMPONENTS:
        - List view of notes
        - Note editor screen
        - Search bar
        - FAB for new note
        - Category chips
    """

    const val GAME_TEMPLATE = """
        Create a simple game with:
        
        FEATURES:
        - Game logic and rules
        - Score tracking
        - Difficulty levels
        - Sound effects (optional)
        - High scores
        - Pause/resume functionality
        
        UI COMPONENTS:
        - Game board/play area
        - Score display
        - Control buttons
        - Game over dialog
        - Start/pause menu
    """

    const val CALCULATOR_TEMPLATE = """
        Create a calculator app:
        
        FEATURES:
        - Basic operations (+, -, *, /)
        - Clear and delete functions
        - Decimal support
        - Operation history
        - Optional: Scientific functions
        - Optional: Unit conversion
        
        UI COMPONENTS:
        - Display screen
        - Number pad
        - Operation buttons
        - Clear/delete buttons
        - History view
    """

    const val TODO_TEMPLATE = """
        Create a todo list app:
        
        FEATURES:
        - Add, edit, delete tasks
        - Mark as complete
        - Due dates
        - Priority levels
        - Categories
        - Filter and sort options
        
        UI COMPONENTS:
        - Task list with checkboxes
        - Add task dialog/screen
        - Filter chips
        - Sort dropdown
        - Progress indicator
    """

    const val TIMER_TEMPLATE = """
        Create a timer/stopwatch app:
        
        FEATURES:
        - Timer countdown
        - Stopwatch
        - Multiple timers
        - Notifications
        - Lap times
        - Presets
        
        UI COMPONENTS:
        - Time display
        - Start/stop/reset buttons
        - Preset buttons
        - Lap times list
        - Mode switch (timer/stopwatch)
    """

    fun getTemplateByType(appType: String): String {
        return when (appType.lowercase()) {
            "tracker" -> TRACKER_TEMPLATE
            "notes", "notebook" -> NOTES_TEMPLATE
            "game" -> GAME_TEMPLATE
            "calculator" -> CALCULATOR_TEMPLATE
            "todo", "tasks" -> TODO_TEMPLATE
            "timer", "stopwatch" -> TIMER_TEMPLATE
            else -> "Create a functional app based on user requirements. Include proper UI, data management, and user interactions."
        }
    }
}