package com.example.expansionapp.ai.prompts

/**
 * Web Template Prompts - NO ANDROID CODE
 * All prompts focused on HTML/CSS/JavaScript web applications
 */
object TemplatePrompts {

    const val TRACKER_WEB_TEMPLATE = """
        Create a web tracker application with the following structure:
        
        FEATURES:
        - Main screen showing current value/count
        - Add/increment functionality with buttons
        - History view with timestamps stored in localStorage
        - Statistics (daily/weekly/monthly charts)
        - Responsive design for mobile and desktop
        - Data persistence using browser localStorage
        
        WEB COMPONENTS:
        - Large display div for current value
        - Action buttons (add, subtract, reset) with JavaScript events
        - Navigation sections for history/stats
        - CSS animations for smooth interactions
        - Chart.js or Canvas for data visualization
    """

    const val NOTES_WEB_TEMPLATE = """
        Create a web notes application with:
        
        FEATURES:
        - Create, read, update, delete notes
        - Search functionality with JavaScript
        - Categories or tags with CSS styling
        - Sort by date/title with dynamic DOM manipulation
        - Rich text formatting with contentEditable
        - Image support with file input
        
        WEB COMPONENTS:
        - Grid/list view of notes using CSS Grid
        - Note editor with textarea or contentEditable
        - Search input with live filtering
        - Floating action button (FAB) for new note
        - Category chips with CSS pills
        - Modal dialogs for editing
    """

    const val GAME_WEB_TEMPLATE = """
        Create a web game application with:
        
        FEATURES:
        - Game logic and rules in JavaScript
        - Score tracking with localStorage
        - Difficulty levels with settings menu
        - Sound effects using Web Audio API
        - High scores leaderboard
        - Pause/resume functionality
        
        WEB COMPONENTS:
        - Canvas element for game board/play area
        - Score display with dynamic updates
        - Control buttons with keyboard support
        - Game over modal dialog
        - Start/pause menu with CSS animations
        - Responsive layout for mobile gaming
    """

    const val CALCULATOR_WEB_TEMPLATE = """
        Create a web calculator application:
        
        FEATURES:
        - Basic operations (+, -, *, /)
        - Clear and delete functions
        - Decimal support with proper validation
        - Operation history stored in memory
        - Keyboard input support
        - Responsive button layout
        
        WEB COMPONENTS:
        - Display screen with large text
        - Number pad using CSS Grid
        - Operation buttons with hover effects
        - Clear/delete buttons with distinct styling
        - History dropdown or sidebar
        - Mobile-optimized touch targets
    """

    const val TODO_WEB_TEMPLATE = """
        Create a web todo list application:
        
        FEATURES:
        - Add, edit, delete tasks with form handling
        - Mark as complete with checkboxes
        - Due dates with date input
        - Priority levels with color coding
        - Categories with filtering
        - Filter and sort options with JavaScript
        
        WEB COMPONENTS:
        - Task list with interactive checkboxes
        - Add task form with validation
        - Filter buttons with active states
        - Sort dropdown with options
        - Progress bar showing completion
        - Drag and drop for reordering
    """

    const val TIMER_WEB_TEMPLATE = """
        Create a web timer/stopwatch application:
        
        FEATURES:
        - Timer countdown with setInterval
        - Stopwatch functionality
        - Multiple timers with tabs
        - Browser notifications
        - Lap times tracking
        - Custom presets
        
        WEB COMPONENTS:
        - Large time display with monospace font
        - Start/stop/reset buttons with states
        - Preset buttons grid
        - Lap times list with scrolling
        - Mode toggle switch (timer/stopwatch)
        - Circular progress indicator with CSS
    """

    fun getWebTemplateByType(appType: String): String {
        return when (appType.lowercase()) {
            "tracker" -> TRACKER_WEB_TEMPLATE
            "notes", "notebook" -> NOTES_WEB_TEMPLATE
            "game" -> GAME_WEB_TEMPLATE
            "calculator" -> CALCULATOR_WEB_TEMPLATE
            "todo", "tasks" -> TODO_WEB_TEMPLATE
            "timer", "stopwatch" -> TIMER_WEB_TEMPLATE
            else -> "Create a functional web application based on user requirements. Use HTML for structure, CSS for styling, and JavaScript for interactivity. Make it responsive and accessible."
        }
    }
}