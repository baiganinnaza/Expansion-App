package com.example.expansionapp.ui.components.dynamic

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Smart Text component with dynamic content and conditional rendering
 */
@Composable
fun DynamicSmartText(
    template: String,
    variables: Map<String, Any> = emptyMap(),
    conditions: Map<String, String> = emptyMap(),
    properties: Map<String, Any> = emptyMap(),
    modifier: Modifier = Modifier
) {
    // Process template with variables
    var processedText = template
    variables.forEach { (key, value) ->
        processedText = processedText.replace("\${$key}", value.toString())
        processedText = processedText.replace("{$key}", value.toString())
    }
    
    // Process mathematical expressions in text
    val mathPattern = Regex("\\{\\{([^}]+)\\}\\}")
    processedText = mathPattern.replace(processedText) { matchResult ->
        val expression = matchResult.groupValues[1]
        try {
            DynamicLogicEngine.evaluateExpression(expression, variables).toString()
        } catch (e: Exception) {
            "ERROR"
        }
    }
    
    // Check visibility conditions
    val shouldShow = conditions.all { (_, condition) ->
        DynamicLogicEngine.evaluateCondition(condition, variables)
    }
    
    if (shouldShow) {
        DynamicText(
            text = processedText,
            properties = properties,
            modifier = modifier
        )
    }
}

/**
 * Calculator component with advanced mathematical operations
 */
@Composable
fun DynamicCalculator(
    properties: Map<String, Any> = emptyMap(),
    onResult: (Double) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var display by remember { mutableStateOf("0") }
    var operand1 by remember { mutableStateOf<Double?>(null) }
    var operation by remember { mutableStateOf<String?>(null) }
    var waitingForOperand by remember { mutableStateOf(false) }
    
    val backgroundColor = properties["backgroundColor"] as? String
    val buttonColor = properties["buttonColor"] as? String ?: "#2196F3"
    val operatorColor = properties["operatorColor"] as? String ?: "#FF9800"
    val clearColor = properties["clearColor"] as? String ?: "#F44336"
    
    val safeBackgroundColor = backgroundColor?.let {
        try {
            Color(android.graphics.Color.parseColor(it))
        } catch (e: Exception) {
            MaterialTheme.colorScheme.surface
        }
    } ?: MaterialTheme.colorScheme.surface
    
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = safeBackgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Display
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.Black),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Text(
                    text = display,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                )
            }
            
            // Button grid
            val buttonData = listOf(
                listOf("C" to clearColor, "±" to operatorColor, "%" to operatorColor, "÷" to operatorColor),
                listOf("7" to buttonColor, "8" to buttonColor, "9" to buttonColor, "×" to operatorColor),
                listOf("4" to buttonColor, "5" to buttonColor, "6" to buttonColor, "-" to operatorColor),
                listOf("1" to buttonColor, "2" to buttonColor, "3" to buttonColor, "+" to operatorColor),
                listOf("0" to buttonColor, "." to buttonColor, "=" to operatorColor, "√" to operatorColor)
            )
            
            buttonData.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { (text, colorHex) ->
                        val buttonColorParsed = try {
                            Color(android.graphics.Color.parseColor(colorHex))
                        } catch (e: Exception) {
                            MaterialTheme.colorScheme.primary
                        }
                        
                        Button(
                            onClick = {
                                handleCalculatorInput(
                                    text,
                                    display,
                                    operand1,
                                    operation,
                                    waitingForOperand
                                ) { newDisplay, newOperand1, newOperation, newWaiting ->
                                    display = newDisplay
                                    operand1 = newOperand1
                                    operation = newOperation
                                    waitingForOperand = newWaiting
                                    
                                    if (text == "=" && newDisplay.toDoubleOrNull() != null) {
                                        onResult(newDisplay.toDouble())
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = buttonColorParsed)
                        ) {
                            Text(
                                text = text,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Counter with advanced features and conditions
 */
@Composable
fun DynamicSmartCounter(
    initialValue: Int = 0,
    minValue: Int? = null,
    maxValue: Int? = null,
    step: Int = 1,
    conditions: Map<String, String> = emptyMap(),
    properties: Map<String, Any> = emptyMap(),
    onValueChange: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var count by remember { mutableIntStateOf(initialValue) }
    
    val variables = mapOf(
        "count" to count,
        "min" to (minValue ?: Int.MIN_VALUE),
        "max" to (maxValue ?: Int.MAX_VALUE),
        "step" to step
    )
    
    // Check if increment/decrement should be enabled
    val canIncrement = maxValue?.let { count < it } ?: true &&
            conditions["canIncrement"]?.let { 
                DynamicLogicEngine.evaluateCondition(it, variables) 
            } ?: true
    
    val canDecrement = minValue?.let { count > it } ?: true &&
            conditions["canDecrement"]?.let { 
                DynamicLogicEngine.evaluateCondition(it, variables) 
            } ?: true
    
    DynamicContainer(
        properties = properties,
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Display with dynamic styling
            val displayColor = when {
                count < 0 -> Color.Red
                count > 100 -> Color.Green
                else -> MaterialTheme.colorScheme.onSurface
            }
            
            Text(
                text = count.toString(),
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = displayColor
            )
            
            // Controls
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Button(
                    onClick = {
                        if (canDecrement) {
                            count -= step
                            onValueChange(count)
                        }
                    },
                    enabled = canDecrement
                ) {
                    Text("-$step")
                }
                
                Button(
                    onClick = {
                        count = initialValue
                        onValueChange(count)
                    }
                ) {
                    Text("Reset")
                }
                
                Button(
                    onClick = {
                        if (canIncrement) {
                            count += step
                            onValueChange(count)
                        }
                    },
                    enabled = canIncrement
                ) {
                    Text("+$step")
                }
            }
            
            // Show warnings/info based on conditions
            when {
                count >= (maxValue ?: Int.MAX_VALUE) -> {
                    Text(
                        text = "Maximum value reached!",
                        color = Color.Red,
                        fontSize = 12.sp
                    )
                }
                count <= (minValue ?: Int.MIN_VALUE) -> {
                    Text(
                        text = "Minimum value reached!",
                        color = Color.Red,
                        fontSize = 12.sp
                    )
                }
                count % 10 == 0 && count != 0 -> {
                    Text(
                        text = "Milestone reached!",
                        color = Color.Green,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

/**
 * Data processor component with array operations
 */
@Composable
fun DynamicDataProcessor(
    data: List<Any>,
    operations: List<String> = listOf("sum", "average", "min", "max", "count"),
    properties: Map<String, Any> = emptyMap(),
    modifier: Modifier = Modifier
) {
    DynamicContainer(
        properties = properties,
        modifier = modifier
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Data Analysis",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            
            Text(
                text = "Dataset: ${data.joinToString(", ")}",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            operations.forEach { operation ->
                val result = DynamicLogicEngine.processArray(data, operation)
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = operation.replaceFirstChar { it.titlecase() },
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = when (result) {
                                is Double -> if (result % 1.0 == 0.0) {
                                    result.toInt().toString()
                                } else {
                                    "%.2f".format(result)
                                }
                                else -> result.toString()
                            },
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

/**
 * Timer component with countdown and callbacks
 */
@Composable
fun DynamicTimer(
    duration: Long = 60000, // 1 minute in milliseconds
    properties: Map<String, Any> = emptyMap(),
    onTick: (Long) -> Unit = {},
    onComplete: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val timerState = DynamicLogicEngine.useTimer(
        duration = duration,
        onTick = onTick,
        onComplete = onComplete
    )
    
    DynamicContainer(
        properties = properties,
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Time display
            val minutes = (timerState.timeLeft / 1000) / 60
            val seconds = (timerState.timeLeft / 1000) % 60
            
            Text(
                text = "%02d:%02d".format(minutes, seconds),
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = when {
                    timerState.timeLeft <= 10000 -> Color.Red
                    timerState.timeLeft <= 30000 -> Color.Yellow
                    else -> MaterialTheme.colorScheme.onSurface
                }
            )
            
            // Progress indicator
            LinearProgressIndicator(
                progress = { (timerState.timeLeft.toFloat() / duration) },
                modifier = Modifier.fillMaxWidth(),
                color = when {
                    timerState.timeLeft <= 10000 -> Color.Red
                    timerState.timeLeft <= 30000 -> Color.Yellow
                    else -> MaterialTheme.colorScheme.primary
                }
            )
            
            // Controls
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!timerState.isRunning) {
                    Button(onClick = timerState.start) {
                        Text("Start")
                    }
                } else if (timerState.isPaused) {
                    Button(onClick = timerState.resume) {
                        Text("Resume")
                    }
                } else {
                    Button(onClick = timerState.pause) {
                        Text("Pause")
                    }
                }
                
                Button(onClick = timerState.stop) {
                    Text("Stop")
                }
                
                Button(onClick = timerState.reset) {
                    Text("Reset")
                }
            }
            
            // Status
            Text(
                text = when {
                    timerState.timeLeft <= 0 -> "Time's up!"
                    timerState.isPaused -> "Paused"
                    timerState.isRunning -> "Running"
                    else -> "Ready"
                },
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// Helper function for calculator logic
private fun handleCalculatorInput(
    input: String,
    display: String,
    operand1: Double?,
    operation: String?,
    waitingForOperand: Boolean,
    onUpdate: (String, Double?, String?, Boolean) -> Unit
) {
    when (input) {
        "C" -> onUpdate("0", null, null, false)
        "±" -> {
            val current = display.toDoubleOrNull() ?: 0.0
            onUpdate((-current).toString(), operand1, operation, waitingForOperand)
        }
        "%" -> {
            val current = display.toDoubleOrNull() ?: 0.0
            onUpdate((current / 100).toString(), operand1, operation, waitingForOperand)
        }
        "√" -> {
            val current = display.toDoubleOrNull() ?: 0.0
            if (current >= 0) {
                onUpdate(kotlin.math.sqrt(current).toString(), operand1, operation, waitingForOperand)
            }
        }
        in listOf("+", "-", "×", "÷") -> {
            val current = display.toDoubleOrNull() ?: 0.0
            if (operand1 != null && operation != null && !waitingForOperand) {
                val result = performCalculation(operand1, current, operation)
                onUpdate(result.toString(), result, input, true)
            } else {
                onUpdate(display, current, input, true)
            }
        }
        "=" -> {
            val current = display.toDoubleOrNull() ?: 0.0
            if (operand1 != null && operation != null) {
                val result = performCalculation(operand1, current, operation)
                onUpdate(result.toString(), null, null, false)
            }
        }
        "." -> {
            if (waitingForOperand) {
                onUpdate("0.", operand1, operation, false)
            } else if (!display.contains(".")) {
                onUpdate("$display.", operand1, operation, false)
            }
        }
        else -> {
            // Number input
            if (waitingForOperand) {
                onUpdate(input, operand1, operation, false)
            } else {
                val newDisplay = if (display == "0") input else display + input
                onUpdate(newDisplay, operand1, operation, false)
            }
        }
    }
}

private fun performCalculation(operand1: Double, operand2: Double, operation: String): Double {
    return when (operation) {
        "+" -> operand1 + operand2
        "-" -> operand1 - operand2
        "×" -> operand1 * operand2
        "÷" -> if (operand2 != 0.0) operand1 / operand2 else 0.0
        else -> operand2
    }
}