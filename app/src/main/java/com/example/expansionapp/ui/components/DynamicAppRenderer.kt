package com.example.expansionapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.expansionapp.domain.models.MiniApp
import com.example.expansionapp.domain.models.UIComponent
import com.example.expansionapp.domain.models.ComponentType
import com.example.expansionapp.ui.components.dynamic.*
import androidx.compose.runtime.mutableStateMapOf

@Composable
fun DynamicAppRenderer(miniApp: MiniApp) {
    // Enhanced state management for different types of state
    val componentStates = remember { mutableMapOf<String, MutableState<Int>>() }
    val listStates = remember { mutableMapOf<String, MutableState<List<String>>>() }
    val textInputStates = remember { mutableMapOf<String, MutableState<String>>() }
    val dynamicVariables = remember { mutableStateMapOf<String, Any>() }
    
    // Initialize states for components that need it
    miniApp.components.forEach { component ->
        val stateKey = component.properties["stateKey"] as? String ?: "defaultCounter"
        
        // Check if this component needs list state (notes, tasks, etc.)
        val text = component.properties["text"] as? String ?: ""
        when {
            text.contains("notes.size") || text.contains("Total Notes") -> {
                if (!listStates.containsKey("notes")) {
                    listStates["notes"] = mutableStateOf(emptyList())
                }
            }
            text.contains("tasks.size") || text.contains("Active:") -> {
                if (!listStates.containsKey("tasks")) {
                    listStates["tasks"] = mutableStateOf(emptyList())
                }
            }
            else -> {
                if (!componentStates.containsKey(stateKey)) {
                    componentStates[stateKey] = mutableStateOf(0)
                }
            }
        }
    }
    
    // Add text input state for note/task input
    if (!textInputStates.containsKey("noteInput")) {
        textInputStates["noteInput"] = mutableStateOf("")
    }
    if (!textInputStates.containsKey("taskInput")) {
        textInputStates["taskInput"] = mutableStateOf("")
    }
    
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        miniApp.components.forEach { component ->
            RenderComponent(
                component = component,
                componentStates = componentStates,
                listStates = listStates,
                textInputStates = textInputStates
            )
        }
        
        // Show notes list if exists
        val notesList = listStates["notes"]?.value
        if (!notesList.isNullOrEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "📝 Your Notes:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(
                        modifier = Modifier.height(200.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(notesList) { note ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Text(
                                    text = note,
                                    modifier = Modifier.padding(8.dp),
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }
        }
        
        // Show tasks list if exists
        val tasksList = listStates["tasks"]?.value
        if (!tasksList.isNullOrEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E8))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "✅ Your Tasks:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(
                        modifier = Modifier.height(200.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(tasksList) { task ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Text(
                                    text = task,
                                    modifier = Modifier.padding(8.dp),
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RenderComponent(
    component: UIComponent,
    componentStates: Map<String, MutableState<Int>>,
    listStates: Map<String, MutableState<List<String>>>,
    textInputStates: Map<String, MutableState<String>>
) {
    when (component.type) {
        ComponentType.TEXT -> RenderDynamicText(component, componentStates, listStates)
        ComponentType.BUTTON -> RenderDynamicButton(component, componentStates, listStates, textInputStates)
        ComponentType.CONTAINER -> RenderDynamicContainer(component, componentStates, listStates, textInputStates)
        else -> {
            // Check for advanced component types based on properties
            val componentName = component.properties["componentType"] as? String
            when (componentName) {
                "DynamicChart" -> RenderDynamicChart(component)
                "DynamicForm" -> RenderDynamicForm(component)
                "DynamicList" -> RenderDynamicList(component)
                "DynamicNavigation" -> RenderDynamicNavigation(component)
                "DynamicDialog" -> RenderDynamicDialog(component)
                else -> {
                    // Handle other component types or show placeholder
                    Text(
                        text = "Unsupported component: ${component.type}",
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
private fun RenderDynamicText(
    component: UIComponent,
    componentStates: Map<String, MutableState<Int>>,
    listStates: Map<String, MutableState<List<String>>>
) {
    val text = component.properties["text"] as? String ?: "Text"
    val fontSize = (component.properties["fontSize"] as? Int)?.sp ?: 16.sp
    val fontWeight = when (component.properties["fontWeight"] as? String) {
        "bold" -> FontWeight.Bold
        else -> FontWeight.Normal
    }
    val textAlign = when (component.properties["textAlign"] as? String) {
        "center" -> TextAlign.Center
        "right" -> TextAlign.End
        else -> TextAlign.Start
    }
    val color = parseColor(component.properties["color"] as? String ?: "#000000")
    
    // Replace state variables in text
    val stateKey = component.properties["stateKey"] as? String ?: "defaultCounter"
    val currentState = componentStates[stateKey]?.value ?: 0
    
    // Get list states
    val notesList = listStates["notes"]?.value ?: emptyList()
    val tasksList = listStates["tasks"]?.value ?: emptyList()
    
    // Process text with various state replacements
    var processedText = text
        .replace("\$count", currentState.toString())
        .replace("\${count}", currentState.toString())
        .replace("\${notes.size}", notesList.size.toString())
        .replace("\$notes.size", notesList.size.toString())
        .replace("\${tasks.size}", tasksList.size.toString())
        .replace("\$tasks.size", tasksList.size.toString())
    
    // Additional processing for notes/tasks text patterns
    if (processedText.contains("Total Notes:")) {
        processedText = processedText.replace(Regex("Total Notes:.*"), "Total Notes: ${notesList.size}")
    }
    if (processedText.contains("Active:")) {
        processedText = processedText.replace(Regex("Active:.*\\|"), "Active: ${tasksList.size} |")
    }
    
    Text(
        text = processedText,
        fontSize = fontSize,
        fontWeight = fontWeight,
        textAlign = textAlign,
        color = color,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun RenderDynamicButton(
    component: UIComponent,
    componentStates: Map<String, MutableState<Int>>,
    listStates: Map<String, MutableState<List<String>>>,
    textInputStates: Map<String, MutableState<String>>
) {
    val text = component.properties["text"] as? String ?: "Button"
    val backgroundColor = parseColor(component.properties["backgroundColor"] as? String ?: "#2196F3")
    val cornerRadius = (component.properties["cornerRadius"] as? Int)?.dp ?: 8.dp
    val fontSize = (component.properties["fontSize"] as? Int)?.sp ?: 16.sp
    val action = component.properties["action"] as? String ?: "default"
    val stateKey = component.properties["stateKey"] as? String ?: "defaultCounter"
    
    val currentState = componentStates[stateKey]
    
    // Add text input field for "Add Note" and "Add Task" buttons
    if (text.contains("Add Note", ignoreCase = true)) {
        val noteInput = textInputStates["noteInput"]
        noteInput?.let { input ->
            OutlinedTextField(
                value = input.value,
                onValueChange = { input.value = it },
                label = { Text("Enter your note...") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    } else if (text.contains("Add Task", ignoreCase = true)) {
        val taskInput = textInputStates["taskInput"]
        taskInput?.let { input ->
            OutlinedTextField(
                value = input.value,
                onValueChange = { input.value = it },
                label = { Text("Enter your task...") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
    
    Button(
        onClick = {
            // Handle different types of actions
            when (action) {
                "increment", "decrement", "reset", "toggle" -> {
                    currentState?.let { state ->
                        when (action) {
                            "increment" -> state.value++
                            "decrement" -> state.value--
                            "reset" -> state.value = 0
                            "toggle" -> state.value = if (state.value == 0) 1 else 0
                            else -> state.value++ // Default fallback
                        }
                    }
                }
                else -> {
                    // Handle notes/tasks actions based on button text
                    when {
                        text.contains("Add Note", ignoreCase = true) -> {
                            val noteInput = textInputStates["noteInput"]
                            val notesList = listStates["notes"]
                            
                            if (noteInput != null && notesList != null) {
                                val inputText = noteInput.value.trim()
                                if (inputText.isNotEmpty()) {
                                    notesList.value = notesList.value + inputText
                                    noteInput.value = "" // Clear input after adding
                                } else {
                                    // Fallback to default note
                                    notesList.value = notesList.value + "Note ${notesList.value.size + 1}"
                                }
                            }
                        }
                        text.contains("Remove Last", ignoreCase = true) -> {
                            val notesList = listStates["notes"]
                            notesList?.let { notes ->
                                if (notes.value.isNotEmpty()) {
                                    notes.value = notes.value.dropLast(1)
                                }
                            }
                        }
                        text.contains("Clear All", ignoreCase = true) -> {
                            listStates["notes"]?.let { it.value = emptyList() }
                            listStates["tasks"]?.let { it.value = emptyList() }
                            textInputStates["noteInput"]?.let { it.value = "" }
                            textInputStates["taskInput"]?.let { it.value = "" }
                            currentState?.let { it.value = 0 }
                        }
                        text.contains("Add Task", ignoreCase = true) -> {
                            val taskInput = textInputStates["taskInput"]
                            val tasksList = listStates["tasks"]
                            
                            if (taskInput != null && tasksList != null) {
                                val inputText = taskInput.value.trim()
                                if (inputText.isNotEmpty()) {
                                    tasksList.value = tasksList.value + inputText
                                    taskInput.value = "" // Clear input after adding
                                } else {
                                    // Fallback to default task
                                    tasksList.value = tasksList.value + "Task ${tasksList.value.size + 1}"
                                }
                            }
                        }
                        else -> {
                            // Default increment behavior
                            currentState?.let { it.value++ }
                        }
                    }
                }
            }
        },
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor
        ),
        shape = RoundedCornerShape(cornerRadius),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = text,
            fontSize = fontSize,
            color = Color.White
        )
    }
}

@Composable
private fun RenderDynamicContainer(
    component: UIComponent,
    componentStates: Map<String, MutableState<Int>>,
    listStates: Map<String, MutableState<List<String>>>,
    textInputStates: Map<String, MutableState<String>>
) {
    val type = component.properties["type"] as? String ?: "column"
    val padding = (component.properties["padding"] as? Int)?.dp ?: 16.dp
    val backgroundColor = parseColor(component.properties["backgroundColor"] as? String)
    
    val modifier = Modifier
        .fillMaxWidth()
        .padding(padding)
        .let { mod ->
            if (backgroundColor != Color.Transparent) {
                mod.background(backgroundColor, RoundedCornerShape(8.dp))
            } else {
                mod
            }
        }
    
    when (type) {
        "row" -> {
            Row(
                modifier = modifier,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                component.children.forEach { child ->
                    RenderComponent(child, componentStates, listStates, textInputStates)
                }
            }
        }
        else -> { // "column"
            Column(
                modifier = modifier,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                component.children.forEach { child ->
                    RenderComponent(child, componentStates, listStates, textInputStates)
                }
            }
        }
    }
}

// Render functions for advanced components

@Composable
private fun RenderDynamicChart(component: UIComponent) {
    val chartData = (component.properties["data"] as? List<*>)?.mapNotNull { item ->
        when (item) {
            is Map<*, *> -> {
                val label = item["label"] as? String ?: "Unknown"
                val value = (item["value"] as? Number)?.toFloat() ?: 0f
                ChartData(label, value)
            }
            else -> null
        }
    } ?: listOf(
        ChartData("Sample A", 30f),
        ChartData("Sample B", 50f),
        ChartData("Sample C", 40f)
    )
    
    DynamicChart(
        data = chartData,
        properties = component.properties,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun RenderDynamicForm(component: UIComponent) {
    val fields = (component.properties["fields"] as? List<*>)?.mapNotNull { field ->
        field as? Map<String, Any>
    } ?: listOf(
        mapOf("id" to "name", "type" to "text", "label" to "Name", "required" to true),
        mapOf("id" to "email", "type" to "email", "label" to "Email", "required" to true)
    )
    
    DynamicForm(
        fields = fields,
        properties = component.properties,
        onFieldChange = { fieldId, value ->
            // Handle field changes
        },
        onSubmit = { formData ->
            // Handle form submission
        },
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun RenderDynamicList(component: UIComponent) {
    val items = (component.properties["items"] as? List<*>)?.mapNotNull { item ->
        item as? Map<String, Any>
    } ?: listOf(
        mapOf("id" to "1", "title" to "Sample Item 1", "subtitle" to "Description 1"),
        mapOf("id" to "2", "title" to "Sample Item 2", "subtitle" to "Description 2"),
        mapOf("id" to "3", "title" to "Sample Item 3", "subtitle" to "Description 3")
    )
    
    DynamicList(
        items = items,
        properties = component.properties,
        onItemClick = { item ->
            // Handle item click
        },
        onItemDelete = { item ->
            // Handle item deletion
        },
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun RenderDynamicNavigation(component: UIComponent) {
    val screensData = (component.properties["screens"] as? List<*>)?.mapNotNull { screen ->
        screen as? Map<String, Any>
    } ?: listOf(
        mapOf("id" to "home", "title" to "Home", "icon" to "home"),
        mapOf("id" to "profile", "title" to "Profile", "icon" to "person"),
        mapOf("id" to "settings", "title" to "Settings", "icon" to "settings")
    )
    
    val screens = screensData.map { screenData ->
        NavigationScreen(
            id = screenData["id"] as? String ?: "screen",
            title = screenData["title"] as? String ?: "Screen",
            icon = screenData["icon"] as? String,
            content = screenData["content"] as? Map<String, Any> ?: emptyMap()
        )
    }
    
    DynamicNavigation(
        screens = screens,
        properties = component.properties,
        onScreenChange = { screenId ->
            // Handle screen change
        },
        modifier = Modifier.fillMaxSize()
    ) { screen ->
        // Render screen content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Content for ${screen.title}",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )
            
            if (screen.content.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                screen.content.forEach { (key, value) ->
                    Text(
                        text = "$key: $value",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}

@Composable
private fun RenderDynamicDialog(component: UIComponent) {
    var isVisible by remember { mutableStateOf(component.properties["isVisible"] as? Boolean ?: false) }
    
    DynamicDialog(
        isVisible = isVisible,
        properties = component.properties,
        onDismiss = { isVisible = false },
        onConfirm = { 
            // Handle confirm action
            isVisible = false
        },
        onCancel = {
            // Handle cancel action
            isVisible = false
        },
        modifier = Modifier.fillMaxWidth()
    )
    
    // Show button to trigger dialog for demo purposes
    if (!isVisible) {
        Button(
            onClick = { isVisible = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Show Dialog")
        }
    }
}

private fun parseColor(colorString: String?): Color {
    return try {
        if (colorString.isNullOrEmpty()) return Color.Transparent
        if (colorString.startsWith("#")) {
            Color(android.graphics.Color.parseColor(colorString))
        } else {
            Color.Transparent
        }
    } catch (e: Exception) {
        Color.Transparent
    }
}