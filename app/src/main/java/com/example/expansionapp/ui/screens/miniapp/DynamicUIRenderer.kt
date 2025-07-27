package com.expansion.ui.screens.miniapp

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.expansionapp.domain.models.ComponentType
import com.example.expansionapp.domain.models.MiniApp
import com.example.expansionapp.domain.models.UIComponent
import com.expansion.ui.components.dynamic.*

@Composable
fun DynamicUIRenderer(
    miniApp: MiniApp,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val componentStates = remember { mutableStateMapOf<String, MutableState<String>>() }

    // Find the main screen component
    val mainScreen = miniApp.components.find {
        it.type == ComponentType.SCREEN &&
                (it.properties["isMainScreen"] as? Boolean == true)
    } ?: miniApp.components.firstOrNull { it.type == ComponentType.SCREEN }

    if (mainScreen != null) {
        // Render the main screen
        RenderComponent(
            component = mainScreen,
            componentStates = componentStates,
            modifier = modifier
        )
    } else {
        // Fallback: render all components in a scrollable column
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            miniApp.components.forEach { component ->
                RenderComponent(
                    component = component,
                    componentStates = componentStates
                )
            }
        }
    }
}

@Composable
private fun RenderComponent(
    component: UIComponent,
    componentStates: MutableMap<String, MutableState<String>>,
    modifier: Modifier = Modifier
) {
    when (component.type) {
        ComponentType.SCREEN -> {
            // For screens, render the code directly
            // In a real implementation, this would dynamically compile and render the Compose code
            Surface(
                modifier = modifier.fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    // Render child components if any
                    component.children.forEach { child ->
                        RenderComponent(
                            component = child,
                            componentStates = componentStates,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }
        }

        ComponentType.BUTTON -> {
            val text = component.properties["text"] as? String ?: "Button"
            val onClick = component.properties["onClick"] as? () -> Unit ?: {}

            DynamicButton(
                text = text,
                onClick = onClick,
                properties = component.properties,
                modifier = modifier
            )
        }

        ComponentType.TEXT -> {
            val text = component.properties["text"] as? String ?: ""

            DynamicText(
                text = text,
                properties = component.properties,
                modifier = modifier
            )
        }

        ComponentType.INPUT -> {
            val id = component.id
            val state = componentStates.getOrPut(id) { mutableStateOf("") }

            DynamicInput(
                value = state.value,
                onValueChange = { state.value = it },
                properties = component.properties,
                modifier = modifier
            )
        }

        ComponentType.IMAGE -> {
            val source = component.properties["source"] as? String ?: ""
            val contentDescription = component.properties["contentDescription"] as? String

            DynamicImage(
                source = source,
                contentDescription = contentDescription,
                properties = component.properties,
                modifier = modifier
            )
        }

        ComponentType.CONTAINER -> {
            DynamicContainer(
                properties = component.properties,
                modifier = modifier
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    component.children.forEach { child ->
                        RenderComponent(
                            component = child,
                            componentStates = componentStates
                        )
                    }
                }
            }
        }

        ComponentType.LIST -> {
            val items = component.properties["items"] as? List<*> ?: emptyList<Any>()

            Column(
                modifier = modifier,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items.forEach { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = item.toString(),
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
        }

        ComponentType.CARD -> {
            Card(
                modifier = modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    component.children.forEach { child ->
                        RenderComponent(
                            component = child,
                            componentStates = componentStates
                        )
                    }
                }
            }
        }

        ComponentType.DIALOG -> {
            // Dialog would be shown conditionally based on state
            val showDialog = component.properties["show"] as? Boolean ?: false
            if (showDialog) {
                AlertDialog(
                    onDismissRequest = { /* Handle dismiss */ },
                    title = {
                        Text(component.properties["title"] as? String ?: "Dialog")
                    },
                    text = {
                        Column {
                            component.children.forEach { child ->
                                RenderComponent(
                                    component = child,
                                    componentStates = componentStates
                                )
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { /* Handle confirm */ }) {
                            Text("OK")
                        }
                    }
                )
            }
        }

        ComponentType.FEATURE -> {
            // Feature components would render based on their specific type
            val featureType = component.properties["featureType"] as? String
            when (featureType) {
                "chart" -> {
                    val data = component.properties["data"] as? List<ChartData> ?: emptyList()
                    DynamicChart(
                        data = data,
                        properties = component.properties,
                        modifier = modifier
                    )
                }
                else -> {
                    // Fallback for unknown feature types
                    Card(
                        modifier = modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Feature: ${component.name}",
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
        }

        ComponentType.CUSTOM -> {
            // For custom components, we would need to evaluate the code
            // In a real implementation, this might use dynamic compilation
            Card(
                modifier = modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = component.name,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Custom Component",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}