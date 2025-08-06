package com.example.expansionapp.ui.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CompilationModeSettings(
    currentMode: CompilationMode,
    onModeChanged: (CompilationMode) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = "Code Execution Mode",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        Text(
            text = "Choose how AI-generated code should be executed:",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        CompilationModeOption(
            mode = CompilationMode.INTERPRETATION,
            currentMode = currentMode,
            onModeChanged = onModeChanged,
            title = "🔄 Interpretation Mode (Default)",
            description = "Fast startup, secure execution through dynamic components. Code is parsed and interpreted at runtime.",
            pros = listOf(
                "✅ Fast startup",
                "✅ Completely secure",
                "✅ No compilation errors",
                "✅ Works on all devices"
            ),
            cons = listOf(
                "⚠️ Limited to predefined components",
                "⚠️ Can't execute arbitrary Kotlin code"
            )
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        CompilationModeOption(
            mode = CompilationMode.REAL_COMPILATION,
            currentMode = currentMode,
            onModeChanged = onModeChanged,
            title = "🔨 Real Compilation Mode (Experimental)",
            description = "True Kotlin compilation and execution. AI code is compiled to bytecode and executed directly.",
            pros = listOf(
                "✅ Full Kotlin language support",
                "✅ Can execute any valid Kotlin code",
                "✅ True mini-applications",
                "✅ Access to all Android APIs"
            ),
            cons = listOf(
                "⚠️ Slower startup",
                "⚠️ Potential security risks",
                "⚠️ May fail on some devices",
                "⚠️ Compilation errors possible"
            )
        )
        
        if (currentMode == CompilationMode.REAL_COMPILATION) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "⚠️ Security Warning",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Text(
                        text = "Real compilation mode executes AI-generated code directly. Only use this mode if you trust the AI model and understand the security implications.",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CompilationModeOption(
    mode: CompilationMode,
    currentMode: CompilationMode,
    onModeChanged: (CompilationMode) -> Unit,
    title: String,
    description: String,
    pros: List<String>,
    cons: List<String>
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = currentMode == mode,
                onClick = { onModeChanged(mode) }
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (currentMode == mode) 
                MaterialTheme.colorScheme.primaryContainer 
            else 
                MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = currentMode == mode,
                    onClick = { onModeChanged(mode) }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp
                )
            }
            
            Text(
                text = description,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Advantages:",
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    pros.forEach { pro ->
                        Text(
                            text = pro,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(start = 8.dp, top = 2.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Limitations:",
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    cons.forEach { con ->
                        Text(
                            text = con,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(start = 8.dp, top = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

enum class CompilationMode {
    INTERPRETATION,
    REAL_COMPILATION
}