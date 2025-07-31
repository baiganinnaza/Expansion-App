package com.example.expansionapp.ui.components.dynamic

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun DynamicInput(
    value: String,
    onValueChange: (String) -> Unit,
    properties: Map<String, Any> = emptyMap(),
    modifier: Modifier = Modifier
) {
    val label = properties["label"] as? String ?: ""
    val placeholder = properties["placeholder"] as? String ?: ""
    val enabled = properties["enabled"] as? Boolean ?: true
    val readOnly = properties["readOnly"] as? Boolean ?: false
    val singleLine = properties["singleLine"] as? Boolean ?: true
    val maxLines = properties["maxLines"] as? Int ?: if (singleLine) 1 else Int.MAX_VALUE
    val isPassword = properties["isPassword"] as? Boolean ?: false
    val keyboardType = when (properties["keyboardType"] as? String) {
        "number" -> KeyboardType.Number
        "phone" -> KeyboardType.Phone
        "email" -> KeyboardType.Email
        "password" -> KeyboardType.Password
        "decimal" -> KeyboardType.Decimal
        else -> KeyboardType.Text
    }
    val errorMessage = properties["error"] as? String
    val helperText = properties["helperText"] as? String

    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = if (label.isNotEmpty()) {{ Text(label) }} else null,
            placeholder = if (placeholder.isNotEmpty()) {{ Text(placeholder) }} else null,
            enabled = enabled,
            readOnly = readOnly,
            singleLine = singleLine,
            maxLines = maxLines,
            isError = errorMessage != null,
            visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            modifier = Modifier.fillMaxWidth()
        )

        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        } else if (helperText != null) {
            Text(
                text = helperText,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}