package com.example.expansionapp.ui.components.dynamic

import androidx.compose.runtime.*
import kotlinx.coroutines.delay
import kotlin.math.*

/**
 * Advanced logic engine for dynamic components
 * Supports conditional logic, loops, calculations, validation, and async operations
 */
object DynamicLogicEngine {
    
    /**
     * Conditional Logic System
     */
    fun evaluateCondition(
        condition: String,
        variables: Map<String, Any>
    ): Boolean {
        return try {
            when {
                condition.contains(">=") -> {
                    val parts = condition.split(">=").map { it.trim() }
                    val left = evaluateExpression(parts[0], variables)
                    val right = evaluateExpression(parts[1], variables)
                    compareValues(left, right) >= 0
                }
                condition.contains("<=") -> {
                    val parts = condition.split("<=").map { it.trim() }
                    val left = evaluateExpression(parts[0], variables)
                    val right = evaluateExpression(parts[1], variables)
                    compareValues(left, right) <= 0
                }
                condition.contains(">") -> {
                    val parts = condition.split(">").map { it.trim() }
                    val left = evaluateExpression(parts[0], variables)
                    val right = evaluateExpression(parts[1], variables)
                    compareValues(left, right) > 0
                }
                condition.contains("<") -> {
                    val parts = condition.split("<").map { it.trim() }
                    val left = evaluateExpression(parts[0], variables)
                    val right = evaluateExpression(parts[1], variables)
                    compareValues(left, right) < 0
                }
                condition.contains("==") -> {
                    val parts = condition.split("==").map { it.trim() }
                    val left = evaluateExpression(parts[0], variables)
                    val right = evaluateExpression(parts[1], variables)
                    left == right
                }
                condition.contains("!=") -> {
                    val parts = condition.split("!=").map { it.trim() }
                    val left = evaluateExpression(parts[0], variables)
                    val right = evaluateExpression(parts[1], variables)
                    left != right
                }
                condition.contains("&&") -> {
                    val parts = condition.split("&&").map { it.trim() }
                    parts.all { evaluateCondition(it, variables) }
                }
                condition.contains("||") -> {
                    val parts = condition.split("||").map { it.trim() }
                    parts.any { evaluateCondition(it, variables) }
                }
                condition.startsWith("!") -> {
                    !evaluateCondition(condition.substring(1).trim(), variables)
                }
                condition.equals("true", ignoreCase = true) -> true
                condition.equals("false", ignoreCase = true) -> false
                else -> {
                    // Try to evaluate as variable or expression
                    val result = evaluateExpression(condition, variables)
                    when (result) {
                        is Boolean -> result
                        is Number -> result.toDouble() != 0.0
                        is String -> result.isNotEmpty()
                        else -> false
                    }
                }
            }
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Mathematical Calculation Engine
     */
    fun evaluateExpression(
        expression: String,
        variables: Map<String, Any>
    ): Any {
        return try {
            val trimmed = expression.trim()
            
            // Handle string literals
            if (trimmed.startsWith("\"") && trimmed.endsWith("\"")) {
                return trimmed.substring(1, trimmed.length - 1)
            }
            
            // Handle variables
            if (variables.containsKey(trimmed)) {
                return variables[trimmed] ?: 0
            }
            
            // Handle numbers
            trimmed.toDoubleOrNull()?.let { return it }
            trimmed.toIntOrNull()?.let { return it }
            
            // Handle boolean
            if (trimmed.equals("true", ignoreCase = true)) return true
            if (trimmed.equals("false", ignoreCase = true)) return false
            
            // Handle mathematical expressions
            when {
                trimmed.contains("+") -> {
                    val parts = trimmed.split("+").map { it.trim() }
                    val left = evaluateExpression(parts[0], variables)
                    val right = evaluateExpression(parts[1], variables)
                    when {
                        left is String || right is String -> "${left}${right}"
                        left is Number && right is Number -> left.toDouble() + right.toDouble()
                        else -> 0
                    }
                }
                trimmed.contains("-") && !trimmed.startsWith("-") -> {
                    val parts = trimmed.split("-").map { it.trim() }
                    val left = evaluateExpression(parts[0], variables) as? Number ?: 0
                    val right = evaluateExpression(parts[1], variables) as? Number ?: 0
                    left.toDouble() - right.toDouble()
                }
                trimmed.contains("*") -> {
                    val parts = trimmed.split("*").map { it.trim() }
                    val left = evaluateExpression(parts[0], variables) as? Number ?: 0
                    val right = evaluateExpression(parts[1], variables) as? Number ?: 0
                    left.toDouble() * right.toDouble()
                }
                trimmed.contains("/") -> {
                    val parts = trimmed.split("/").map { it.trim() }
                    val left = evaluateExpression(parts[0], variables) as? Number ?: 0
                    val right = evaluateExpression(parts[1], variables) as? Number ?: 1
                    if (right.toDouble() != 0.0) {
                        left.toDouble() / right.toDouble()
                    } else {
                        0.0
                    }
                }
                trimmed.contains("%") -> {
                    val parts = trimmed.split("%").map { it.trim() }
                    val left = evaluateExpression(parts[0], variables) as? Number ?: 0
                    val right = evaluateExpression(parts[1], variables) as? Number ?: 1
                    if (right.toDouble() != 0.0) {
                        left.toDouble() % right.toDouble()
                    } else {
                        0.0
                    }
                }
                trimmed.contains("^") -> {
                    val parts = trimmed.split("^").map { it.trim() }
                    val left = evaluateExpression(parts[0], variables) as? Number ?: 0
                    val right = evaluateExpression(parts[1], variables) as? Number ?: 0
                    left.toDouble().pow(right.toDouble())
                }
                // Math functions
                trimmed.startsWith("sqrt(") && trimmed.endsWith(")") -> {
                    val inner = trimmed.substring(5, trimmed.length - 1)
                    val value = evaluateExpression(inner, variables) as? Number ?: 0
                    sqrt(value.toDouble())
                }
                trimmed.startsWith("abs(") && trimmed.endsWith(")") -> {
                    val inner = trimmed.substring(4, trimmed.length - 1)
                    val value = evaluateExpression(inner, variables) as? Number ?: 0
                    abs(value.toDouble())
                }
                trimmed.startsWith("round(") && trimmed.endsWith(")") -> {
                    val inner = trimmed.substring(6, trimmed.length - 1)
                    val value = evaluateExpression(inner, variables) as? Number ?: 0
                    round(value.toDouble())
                }
                trimmed.startsWith("floor(") && trimmed.endsWith(")") -> {
                    val inner = trimmed.substring(6, trimmed.length - 1)
                    val value = evaluateExpression(inner, variables) as? Number ?: 0
                    floor(value.toDouble())
                }
                trimmed.startsWith("ceil(") && trimmed.endsWith(")") -> {
                    val inner = trimmed.substring(5, trimmed.length - 1)
                    val value = evaluateExpression(inner, variables) as? Number ?: 0
                    ceil(value.toDouble())
                }
                trimmed.startsWith("min(") && trimmed.endsWith(")") -> {
                    val inner = trimmed.substring(4, trimmed.length - 1)
                    val parts = inner.split(",").map { it.trim() }
                    val values = parts.map { evaluateExpression(it, variables) as? Number ?: 0 }
                    values.minOfOrNull { it.toDouble() } ?: 0.0
                }
                trimmed.startsWith("max(") && trimmed.endsWith(")") -> {
                    val inner = trimmed.substring(4, trimmed.length - 1)
                    val parts = inner.split(",").map { it.trim() }
                    val values = parts.map { evaluateExpression(it, variables) as? Number ?: 0 }
                    values.maxOfOrNull { it.toDouble() } ?: 0.0
                }
                else -> trimmed
            }
        } catch (e: Exception) {
            0
        }
    }
    
    /**
     * Data Processing with Loops and Iterations
     */
    fun processArray(
        array: List<Any>,
        operation: String,
        variables: Map<String, Any> = emptyMap()
    ): Any {
        return when (operation.lowercase()) {
            "sum" -> {
                array.mapNotNull { it as? Number }.sumOf { it.toDouble() }
            }
            "average", "avg" -> {
                val numbers = array.mapNotNull { it as? Number }
                if (numbers.isNotEmpty()) {
                    numbers.sumOf { it.toDouble() } / numbers.size
                } else {
                    0.0
                }
            }
            "min" -> {
                array.mapNotNull { it as? Number }.minOfOrNull { it.toDouble() } ?: 0.0
            }
            "max" -> {
                array.mapNotNull { it as? Number }.maxOfOrNull { it.toDouble() } ?: 0.0
            }
            "count" -> {
                array.size
            }
            "length" -> {
                array.size
            }
            "first" -> {
                array.firstOrNull() ?: ""
            }
            "last" -> {
                array.lastOrNull() ?: ""
            }
            "unique" -> {
                array.distinct()
            }
            "sort" -> {
                array.sortedWith { a, b ->
                    when {
                        a is Number && b is Number -> a.toDouble().compareTo(b.toDouble())
                        else -> a.toString().compareTo(b.toString())
                    }
                }
            }
            "reverse" -> {
                array.reversed()
            }
            else -> array
        }
    }
    
    /**
     * Advanced Data Validation
     */
    fun validateData(
        value: Any?,
        rules: Map<String, Any>
    ): ValidationResult {
        val errors = mutableListOf<String>()
        val warnings = mutableListOf<String>()
        
        // Required validation
        val required = rules["required"] as? Boolean ?: false
        if (required && (value == null || value.toString().isBlank())) {
            errors.add("Field is required")
            return ValidationResult(false, errors, warnings)
        }
        
        if (value == null || value.toString().isBlank()) {
            return ValidationResult(true, errors, warnings)
        }
        
        val stringValue = value.toString()
        
        // Type validation
        val type = rules["type"] as? String
        when (type) {
            "number" -> {
                if (stringValue.toDoubleOrNull() == null) {
                    errors.add("Must be a valid number")
                }
            }
            "integer" -> {
                if (stringValue.toIntOrNull() == null) {
                    errors.add("Must be a valid integer")
                }
            }
            "email" -> {
                if (!isValidEmail(stringValue)) {
                    errors.add("Must be a valid email address")
                }
            }
            "phone" -> {
                if (!isValidPhone(stringValue)) {
                    errors.add("Must be a valid phone number")
                }
            }
            "url" -> {
                if (!isValidUrl(stringValue)) {
                    errors.add("Must be a valid URL")
                }
            }
        }
        
        // Length validation
        val minLength = rules["minLength"] as? Int
        val maxLength = rules["maxLength"] as? Int
        
        minLength?.let { min ->
            if (stringValue.length < min) {
                errors.add("Must be at least $min characters")
            }
        }
        
        maxLength?.let { max ->
            if (stringValue.length > max) {
                errors.add("Must be no more than $max characters")
            }
        }
        
        // Numeric range validation
        if (type == "number" || type == "integer") {
            val numValue = stringValue.toDoubleOrNull()
            if (numValue != null) {
                val min = (rules["min"] as? Number)?.toDouble()
                val max = (rules["max"] as? Number)?.toDouble()
                
                min?.let { minVal ->
                    if (numValue < minVal) {
                        errors.add("Must be at least $minVal")
                    }
                }
                
                max?.let { maxVal ->
                    if (numValue > maxVal) {
                        errors.add("Must be no more than $maxVal")
                    }
                }
            }
        }
        
        // Pattern validation
        val pattern = rules["pattern"] as? String
        pattern?.let { regex ->
            try {
                if (!Regex(regex).matches(stringValue)) {
                    errors.add("Format is invalid")
                } else {
                    // Pattern matches, validation passes
                }
            } catch (e: Exception) {
                warnings.add("Invalid regex pattern")
            }
        }
        
        // Custom validation
        val customRule = rules["custom"] as? String
        customRule?.let { rule ->
            val variables = mapOf("value" to value, "length" to stringValue.length)
            if (!evaluateCondition(rule, variables)) {
                errors.add("Custom validation failed")
            } else {
                // Custom validation passes
            }
        }
        
        return ValidationResult(errors.isEmpty(), errors, warnings)
    }
    
    /**
     * Async Operations Support
     */
    @Composable
    fun useTimer(
        duration: Long,
        onTick: (Long) -> Unit = {},
        onComplete: () -> Unit = {}
    ): TimerState {
        var timeLeft by remember { mutableLongStateOf(duration) }
        var isRunning by remember { mutableStateOf(false) }
        var isPaused by remember { mutableStateOf(false) }
        
        LaunchedEffect(isRunning, isPaused) {
            while (isRunning && !isPaused && timeLeft > 0) {
                delay(1000)
                timeLeft -= 1000
                onTick(timeLeft)
                
                if (timeLeft <= 0) {
                    isRunning = false
                    onComplete()
                }
            }
        }
        
        return TimerState(
            timeLeft = timeLeft,
            isRunning = isRunning,
            isPaused = isPaused,
            start = { 
                isRunning = true
                isPaused = false
            },
            pause = { isPaused = true },
            resume = { isPaused = false },
            stop = { 
                isRunning = false
                isPaused = false
                timeLeft = duration
            },
            reset = {
                timeLeft = duration
                isRunning = false
                isPaused = false
            }
        )
    }
    
    @Composable
    fun useInterval(
        delay: Long,
        callback: () -> Unit
    ): IntervalState {
        var isActive by remember { mutableStateOf(false) }
        
        LaunchedEffect(isActive, delay) {
            if (isActive) {
                while (isActive) {
                    delay(delay)
                    if (isActive) {
                        callback()
                    }
                }
            }
        }
        
        return IntervalState(
            isActive = isActive,
            start = { isActive = true },
            stop = { isActive = false }
        )
    }
    
    // Helper functions
    private fun compareValues(a: Any?, b: Any?): Int {
        return when {
            a is Number && b is Number -> a.toDouble().compareTo(b.toDouble())
            else -> (a?.toString() ?: "").compareTo(b?.toString() ?: "")
        }
    }
    
    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
    
    private fun isValidPhone(phone: String): Boolean {
        return android.util.Patterns.PHONE.matcher(phone).matches()
    }
    
    private fun isValidUrl(url: String): Boolean {
        return android.util.Patterns.WEB_URL.matcher(url).matches()
    }
}

/**
 * Data classes for logic engine
 */
data class ValidationResult(
    val isValid: Boolean,
    val errors: List<String>,
    val warnings: List<String>
)

data class TimerState(
    val timeLeft: Long,
    val isRunning: Boolean,
    val isPaused: Boolean,
    val start: () -> Unit,
    val pause: () -> Unit,
    val resume: () -> Unit,
    val stop: () -> Unit,
    val reset: () -> Unit
)

data class IntervalState(
    val isActive: Boolean,
    val start: () -> Unit,
    val stop: () -> Unit
)

/**
 * Conditional Rendering Composable
 */
@Composable
fun DynamicConditional(
    condition: String,
    variables: Map<String, Any>,
    onTrue: @Composable () -> Unit,
    onFalse: @Composable () -> Unit = {}
) {
    if (DynamicLogicEngine.evaluateCondition(condition, variables)) {
        onTrue()
    } else {
        onFalse()
    }
}

/**
 * Loop Rendering Composable
 */
@Composable
fun DynamicLoop(
    items: List<Any>,
    itemName: String = "item",
    indexName: String = "index",
    content: @Composable (Map<String, Any>) -> Unit
) {
    items.forEachIndexed { index, item ->
        val variables = mapOf(
            itemName to item,
            indexName to index
        )
        content(variables)
    }
}