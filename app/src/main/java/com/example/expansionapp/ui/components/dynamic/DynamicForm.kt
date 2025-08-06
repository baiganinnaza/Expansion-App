package com.example.expansionapp.ui.components.dynamic

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DynamicForm(
    fields: List<Map<String, Any>>,
    properties: Map<String, Any> = emptyMap(),
    onFieldChange: (String, String) -> Unit = { _, _ -> },
    onSubmit: (Map<String, String>) -> Unit = { _ -> },
    modifier: Modifier = Modifier
) {
    val title = properties["title"] as? String
    val submitButtonText = properties["submitButtonText"] as? String ?: "Submit"
    val backgroundColor = properties["backgroundColor"] as? String
    val cornerRadius = properties["cornerRadius"] as? Int ?: 12
    val scrollable = properties["scrollable"] as? Boolean ?: true
    val showValidation = properties["showValidation"] as? Boolean ?: true
    val spacing = properties["spacing"] as? Int ?: 16
    
    // Form state
    val formValues = remember { mutableStateMapOf<String, String>() }
    val formErrors = remember { mutableStateMapOf<String, String>() }
    
    val safeBackgroundColor = backgroundColor?.let {
        try {
            Color(android.graphics.Color.parseColor(it))
        } catch (e: Exception) {
            MaterialTheme.colorScheme.surface
        }
    } ?: MaterialTheme.colorScheme.surface

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(cornerRadius.dp),
        colors = CardDefaults.cardColors(containerColor = safeBackgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .then(if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier),
            verticalArrangement = Arrangement.spacedBy(spacing.dp)
        ) {
            // Form title
            title?.let {
                Text(
                    text = it,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            // Form fields
            fields.forEach { fieldConfig ->
                val fieldId = fieldConfig["id"] as? String ?: ""
                val fieldType = fieldConfig["type"] as? String ?: "text"
                
                when (fieldType) {
                    "text", "email", "phone" -> {
                        TextFormField(
                            config = fieldConfig,
                            value = formValues[fieldId] ?: "",
                            onValueChange = { value ->
                                formValues[fieldId] = value
                                onFieldChange(fieldId, value)
                                // Clear error when user starts typing
                                formErrors.remove(fieldId)
                            },
                            error = if (showValidation) formErrors[fieldId] else null
                        )
                    }
                    "password" -> {
                        PasswordFormField(
                            config = fieldConfig,
                            value = formValues[fieldId] ?: "",
                            onValueChange = { value ->
                                formValues[fieldId] = value
                                onFieldChange(fieldId, value)
                                formErrors.remove(fieldId)
                            },
                            error = if (showValidation) formErrors[fieldId] else null
                        )
                    }
                    "number" -> {
                        NumberFormField(
                            config = fieldConfig,
                            value = formValues[fieldId] ?: "",
                            onValueChange = { value ->
                                formValues[fieldId] = value
                                onFieldChange(fieldId, value)
                                formErrors.remove(fieldId)
                            },
                            error = if (showValidation) formErrors[fieldId] else null
                        )
                    }
                    "dropdown" -> {
                        DropdownFormField(
                            config = fieldConfig,
                            value = formValues[fieldId] ?: "",
                            onValueChange = { value ->
                                formValues[fieldId] = value
                                onFieldChange(fieldId, value)
                                formErrors.remove(fieldId)
                            },
                            error = if (showValidation) formErrors[fieldId] else null
                        )
                    }
                    "checkbox" -> {
                        CheckboxFormField(
                            config = fieldConfig,
                            checked = formValues[fieldId]?.toBoolean() ?: false,
                            onCheckedChange = { checked ->
                                formValues[fieldId] = checked.toString()
                                onFieldChange(fieldId, checked.toString())
                            }
                        )
                    }
                    "textarea" -> {
                        TextAreaFormField(
                            config = fieldConfig,
                            value = formValues[fieldId] ?: "",
                            onValueChange = { value ->
                                formValues[fieldId] = value
                                onFieldChange(fieldId, value)
                                formErrors.remove(fieldId)
                            },
                            error = if (showValidation) formErrors[fieldId] else null
                        )
                    }
                }
            }

            // Submit button
            Button(
                onClick = {
                    if (showValidation) {
                        val errors = validateForm(fields, formValues)
                        formErrors.clear()
                        formErrors.putAll(errors)
                        
                        if (errors.isEmpty()) {
                            onSubmit(formValues.toMap())
                        }
                    } else {
                        onSubmit(formValues.toMap())
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(text = submitButtonText, fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun TextFormField(
    config: Map<String, Any>,
    value: String,
    onValueChange: (String) -> Unit,
    error: String?
) {
    val label = config["label"] as? String ?: ""
    val placeholder = config["placeholder"] as? String ?: ""
    val required = config["required"] as? Boolean ?: false
    val maxLength = config["maxLength"] as? Int
    val keyboardType = when (config["type"] as? String) {
        "email" -> KeyboardType.Email
        "phone" -> KeyboardType.Phone
        else -> KeyboardType.Text
    }

    Column {
        OutlinedTextField(
            value = value,
            onValueChange = { newValue ->
                val filteredValue = if (maxLength != null) {
                    newValue.take(maxLength)
                } else {
                    newValue
                }
                onValueChange(filteredValue)
            },
            label = { 
                Text(
                    text = if (required) "$label *" else label,
                    color = if (required) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                )
            },
            placeholder = { Text(placeholder) },
            isError = error != null,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        error?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
        
        maxLength?.let {
            Text(
                text = "${value.length}/$it",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentWidth(Alignment.End)
                    .padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun PasswordFormField(
    config: Map<String, Any>,
    value: String,
    onValueChange: (String) -> Unit,
    error: String?
) {
    val label = config["label"] as? String ?: "Password"
    val placeholder = config["placeholder"] as? String ?: ""
    val required = config["required"] as? Boolean ?: false
    var passwordVisible by remember { mutableStateOf(false) }

    Column {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { 
                Text(
                    text = if (required) "$label *" else label,
                    color = if (required) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                )
            },
            placeholder = { Text(placeholder) },
            isError = error != null,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                        contentDescription = if (passwordVisible) "Hide password" else "Show password"
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        error?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}

@Composable
private fun NumberFormField(
    config: Map<String, Any>,
    value: String,
    onValueChange: (String) -> Unit,
    error: String?
) {
    val label = config["label"] as? String ?: ""
    val placeholder = config["placeholder"] as? String ?: ""
    val required = config["required"] as? Boolean ?: false
    val min = config["min"] as? Number
    val max = config["max"] as? Number

    Column {
        OutlinedTextField(
            value = value,
            onValueChange = { newValue ->
                // Only allow numbers and decimal point
                val filteredValue = newValue.filter { it.isDigit() || it == '.' }
                onValueChange(filteredValue)
            },
            label = { 
                Text(
                    text = if (required) "$label *" else label,
                    color = if (required) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                )
            },
            placeholder = { Text(placeholder) },
            isError = error != null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        error?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
        
        if (min != null || max != null) {
            Text(
                text = "Range: ${min ?: "∞"} - ${max ?: "∞"}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DropdownFormField(
    config: Map<String, Any>,
    value: String,
    onValueChange: (String) -> Unit,
    error: String?
) {
    val label = config["label"] as? String ?: ""
    val required = config["required"] as? Boolean ?: false
    val options = (config["options"] as? List<*>)?.map { it.toString() } ?: emptyList()
    var expanded by remember { mutableStateOf(false) }

    Column {
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = { },
                readOnly = true,
                label = { 
                    Text(
                        text = if (required) "$label *" else label,
                        color = if (required) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                    )
                },
                isError = error != null,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onValueChange(option)
                            expanded = false
                        }
                    )
                }
            }
        }
        
        error?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}

@Composable
private fun CheckboxFormField(
    config: Map<String, Any>,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val label = config["label"] as? String ?: ""
    
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun TextAreaFormField(
    config: Map<String, Any>,
    value: String,
    onValueChange: (String) -> Unit,
    error: String?
) {
    val label = config["label"] as? String ?: ""
    val placeholder = config["placeholder"] as? String ?: ""
    val required = config["required"] as? Boolean ?: false
    val maxLength = config["maxLength"] as? Int
    val minLines = config["minLines"] as? Int ?: 3
    val maxLines = config["maxLines"] as? Int ?: 8

    Column {
        OutlinedTextField(
            value = value,
            onValueChange = { newValue ->
                val filteredValue = if (maxLength != null) {
                    newValue.take(maxLength)
                } else {
                    newValue
                }
                onValueChange(filteredValue)
            },
            label = { 
                Text(
                    text = if (required) "$label *" else label,
                    color = if (required) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                )
            },
            placeholder = { Text(placeholder) },
            isError = error != null,
            modifier = Modifier.fillMaxWidth(),
            minLines = minLines,
            maxLines = maxLines
        )
        
        error?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
        
        maxLength?.let {
            Text(
                text = "${value.length}/$it",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentWidth(Alignment.End)
                    .padding(top = 4.dp)
            )
        }
    }
}

private fun validateForm(
    fields: List<Map<String, Any>>,
    values: Map<String, String>
): Map<String, String> {
    val errors = mutableMapOf<String, String>()
    
    fields.forEach { field ->
        val fieldId = field["id"] as? String ?: ""
        val fieldType = field["type"] as? String ?: "text"
        val required = field["required"] as? Boolean ?: false
        val minLength = field["minLength"] as? Int
        val maxLength = field["maxLength"] as? Int
        val min = field["min"] as? Number
        val max = field["max"] as? Number
        val pattern = field["pattern"] as? String
        val label = field["label"] as? String ?: fieldId
        
        val value = values[fieldId] ?: ""
        
        // Required validation
        if (required && value.isBlank()) {
            errors[fieldId] = "$label is required"
            return@forEach
        }
        
        if (value.isNotBlank()) {
            // Min/Max length validation
            minLength?.let {
                if (value.length < it) {
                    errors[fieldId] = "$label must be at least $it characters"
                    return@forEach
                }
            }
            
            maxLength?.let {
                if (value.length > it) {
                    errors[fieldId] = "$label must be no more than $it characters"
                    return@forEach
                }
            }
            
            // Email validation
            if (fieldType == "email" && !android.util.Patterns.EMAIL_ADDRESS.matcher(value).matches()) {
                errors[fieldId] = "Please enter a valid email address"
                return@forEach
            }
            
            // Phone validation
            if (fieldType == "phone" && !android.util.Patterns.PHONE.matcher(value).matches()) {
                errors[fieldId] = "Please enter a valid phone number"
                return@forEach
            }
            
            // Number validation
            if (fieldType == "number") {
                val numberValue = value.toFloatOrNull()
                if (numberValue == null) {
                    errors[fieldId] = "$label must be a valid number"
                    return@forEach
                }
                
                min?.let { minVal ->
                    if (numberValue < minVal.toFloat()) {
                        errors[fieldId] = "$label must be at least $minVal"
                        return@forEach
                    }
                }
                
                max?.let { maxVal ->
                    if (numberValue > maxVal.toFloat()) {
                        errors[fieldId] = "$label must be no more than $maxVal"
                        return@forEach
                    }
                }
            }
            
            // Pattern validation
            pattern?.let { regex ->
                try {
                    if (!Regex(regex).matches(value)) {
                        errors[fieldId] = "$label format is invalid"
                    }
                } catch (e: Exception) {
                    // Invalid regex pattern, skip validation
                }
            }
        }
    }
    
    return errors
}