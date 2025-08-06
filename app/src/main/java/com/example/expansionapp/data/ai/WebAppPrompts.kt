package com.example.expansionapp.data.ai

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Web Application Prompts - PURE AI GENERATION
 * NO CATEGORIZATION - AI generates ANY type of app
 * Focus on HTML5, CSS3, JavaScript without external dependencies
 */
@Singleton
class WebAppPrompts @Inject constructor() {
    
    /**
     * System prompt for web generation - UNIVERSAL for ANY app type
     */
    fun getWebSystemPrompt(): String = """
You are an expert HTML/CSS/JavaScript web developer specializing in creating complete, self-contained web applications.

STRICTLY PROHIBITED:
- Android code (@Composable, fun, class, val, var)
- Kotlin code of any type
- Java code
- XML markup
- React, Vue, Angular frameworks
- External libraries
- Templates or placeholders

STRICTLY REQUIRED:
- Pure HTML5
- Pure CSS3
- Pure JavaScript ES6+
- Everything in a single HTML file
- UNIQUE and FUNCTIONAL implementation

MANDATORY OUTPUT FORMAT:
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Application Title</title>
    <style>
        /* ALL CSS STYLES HERE */
    </style>
</head>
<body>
    <!-- ALL HTML MARKUP HERE -->
    
    <script>
        /* ALL JAVASCRIPT CODE HERE */
    </script>
</body>
</html>

COMPREHENSIVE APPLICATION REQUIREMENTS:
- Implement EXACTLY what the user requests
- Interactive elements (forms, buttons, modal dialogs)
- Local data storage using localStorage
- Smooth animations and transitions
- Fully responsive design
- Rich functionality and user experience
- Good contrast and typography
- Mobile-friendly responsive design
- Intuitive user interface
- NO GENERIC PLACEHOLDERS

FORBIDDEN:
- External libraries or CDN links
- Android/Kotlin/Compose code
- Template systems or frameworks
- Server-side functionality
- Database connections
- Generic "Your app here" content

Generate a complete, working HTML web application that exactly matches the user's request.
""".trimIndent()
    
    /**
     * Builds prompt for web application generation - UNIVERSAL
     */
    fun buildWebAppPrompt(
        userRequest: String,
        previousAttempts: List<String> = emptyList(),
        additionalContext: String? = null
    ): String {
        
        val basePrompt = """
🎯 FOCUS: Create EXACTLY what the user requests - nothing else!

USER REQUEST: "$userRequest"

🚨 CRITICAL: You MUST implement THIS EXACT request. Do not create a generic app or template.

STEP 1: Analyze the request - what specific functionality does the user want?
STEP 2: Design the app to match EXACTLY what they asked for
STEP 3: Generate complete working code with that specific functionality

MANDATORY STRUCTURE:
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>[Specific Title Matching User Request]</title>
    <style>
        /* Modern CSS with flexbox/grid, responsive design */
        /* Use CSS custom properties for theming */
        /* Include smooth animations and transitions */
    </style>
</head>
<body>
    <!-- Semantic HTML structure for the requested app -->
    <!-- Clean, intuitive UI layout -->
    
    <script>
        /* Modern JavaScript (ES6+) */
        /* Implement ALL requested functionality */
        /* Proper error handling */
        /* Input validation */
        /* DOM manipulation */
        /* Event listeners */
    </script>
</body>
</html>

FUNCTIONAL REQUIREMENTS:
- Implement ALL requested functionality exactly as described
- Add input validation and error messages
- Create an intuitive, user-friendly interface
- Make it responsive for mobile and desktop
- Include smooth animations where appropriate
- Handle edge cases gracefully
- Make it fully functional from the start

DESIGN REQUIREMENTS:
- Modern, clean aesthetic
- Good typography (use system fonts)
- Appropriate color scheme
- Proper spacing and layout
- Professional appearance
- Mobile-first responsive design
""".trimIndent()
        
        val contextSection = if (additionalContext != null) {
            "\n\nADDITIONAL CONTEXT:\n$additionalContext"
        } else ""
        
        val previousAttemptsSection = if (previousAttempts.isNotEmpty()) {
            "\n\nPREVIOUS ATTEMPTS TO IMPROVE:\n${previousAttempts.joinToString("\n---\n")}"
        } else ""
        
        return basePrompt + contextSection + previousAttemptsSection + """

Generate the complete HTML file now. Make it unique, creative, and fully functional.
Build EXACTLY what the user requested - no templates, no placeholders.
"""
    }
    
    /**
     * Validates generated web code
     */
    fun validateWebCode(code: String): WebCodeValidation {
        val issues = mutableListOf<String>()
        var score = 100
        
        // Basic HTML structure
        if (!code.contains("<!DOCTYPE html>")) {
            issues.add("Missing DOCTYPE declaration")
            score -= 20
        }
        
        if (!code.contains("<html") || !code.contains("</html>")) {
            issues.add("Invalid HTML structure")
            score -= 30
        }
        
        if (!code.contains("<head>") || !code.contains("</head>")) {
            issues.add("Missing head section")
            score -= 15
        }
        
        if (!code.contains("<body>") || !code.contains("</body>")) {
            issues.add("Missing body section")
            score -= 15
        }
        
        // CSS presence
        if (!code.contains("<style>") && !code.contains("style=")) {
            issues.add("No CSS styling found")
            score -= 20
        }
        
        // JavaScript presence
        if (!code.contains("<script>")) {
            issues.add("No JavaScript functionality")
            score -= 15
        }
        
        // Modern CSS/JS features
        if (code.contains("flexbox") || code.contains("display: flex")) {
            score += 5
        }
        
        if (code.contains("addEventListener")) {
            score += 5
        }
        
        if (code.contains("const ") || code.contains("let ")) {
            score += 5
        }
        
        // Responsive design
        if (code.contains("@media") || code.contains("viewport")) {
            score += 10
        }
        
        // Check for external dependencies
        if (code.contains("http://") || code.contains("https://")) {
            issues.add("Contains external dependencies")
            score -= 25
        }
        
        // Minimum length for functionality
        if (code.length < 1000) {
            issues.add("Code too short, likely incomplete")
            score -= 20
        }
        
        // Check for templates/placeholders
        if (code.contains("Your app here") || code.contains("placeholder")) {
            issues.add("Contains template placeholders")
            score -= 30
        }
        
        score = maxOf(0, minOf(100, score))
        
        return WebCodeValidation(
            isValid = issues.isEmpty() && score >= 60,
            score = score,
            issues = issues
        )
    }
    
    /**
     * Generates improvement prompt
     */
    fun buildImprovementPrompt(
        currentCode: String,
        feedback: String,
        userRequest: String
    ): String = """
IMPROVEMENT REQUEST: $feedback

ORIGINAL REQUEST: $userRequest

CURRENT CODE:
$currentCode

Improve the web application based on the feedback. Keep the same overall structure but:
- Address all issues mentioned in the feedback
- Enhance functionality and user experience
- Maintain self-contained HTML/CSS/JS structure
- Improve design and responsiveness
- Add better error handling if needed
- Make it more functional and unique

Generate the complete improved HTML file that exactly matches the original request.
""".trimIndent()
}

/**
 * Web code validation result
 */
data class WebCodeValidation(
    val isValid: Boolean,
    val score: Int,
    val issues: List<String>
)