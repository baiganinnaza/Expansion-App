package com.example.expansionapp.ui.components.dynamic

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DynamicList(
    items: List<Map<String, Any>>,
    properties: Map<String, Any> = emptyMap(),
    onItemClick: (Map<String, Any>) -> Unit = { _ -> },
    onItemDelete: (Map<String, Any>) -> Unit = { _ -> },
    modifier: Modifier = Modifier
) {
    val title = properties["title"] as? String
    val searchable = properties["searchable"] as? Boolean ?: true
    val sortable = properties["sortable"] as? Boolean ?: true
    val filterable = properties["filterable"] as? Boolean ?: true
    val deletable = properties["deletable"] as? Boolean ?: false
    val itemHeight = properties["itemHeight"] as? Int ?: 72
    val backgroundColor = properties["backgroundColor"] as? String
    val cornerRadius = properties["cornerRadius"] as? Int ?: 12
    val showDividers = properties["showDividers"] as? Boolean ?: true
    val sortFields = (properties["sortFields"] as? List<*>)?.map { it.toString() } ?: emptyList()
    val filterFields = (properties["filterFields"] as? List<*>)?.map { it.toString() } ?: emptyList()
    
    // State management
    var searchQuery by remember { mutableStateOf("") }
    var sortField by remember { mutableStateOf("") }
    var sortAscending by remember { mutableStateOf(true) }
    var selectedFilter by remember { mutableStateOf("All") }
    var showSortDialog by remember { mutableStateOf(false) }
    var showFilterDialog by remember { mutableStateOf(false) }
    
    val keyboardController = LocalSoftwareKeyboardController.current
    
    // Process items based on search, sort, and filter
    val processedItems = remember(items, searchQuery, sortField, sortAscending, selectedFilter) {
        var result = items
        
        // Apply search
        if (searchQuery.isNotBlank()) {
            result = result.filter { item ->
                item.values.any { value ->
                    value.toString().contains(searchQuery, ignoreCase = true)
                }
            }
        }
        
        // Apply filter
        if (selectedFilter != "All" && filterFields.isNotEmpty()) {
            result = result.filter { item ->
                filterFields.any { field ->
                    item[field]?.toString()?.equals(selectedFilter, ignoreCase = true) == true
                }
            }
        }
        
        // Apply sort
        if (sortField.isNotBlank()) {
            result = if (sortAscending) {
                result.sortedWith { a, b ->
                    val valueA = a[sortField]
                    val valueB = b[sortField]
                    when {
                        valueA is Number && valueB is Number -> 
                            valueA.toDouble().compareTo(valueB.toDouble())
                        else -> 
                            (valueA?.toString() ?: "").compareTo(valueB?.toString() ?: "")
                    }
                }
            } else {
                result.sortedWith { a, b ->
                    val valueA = a[sortField]
                    val valueB = b[sortField]
                    when {
                        valueA is Number && valueB is Number -> 
                            valueB.toDouble().compareTo(valueA.toDouble())
                        else -> 
                            (valueB?.toString() ?: "").compareTo(valueA?.toString() ?: "")
                    }
                }
            }
        }
        
        result
    }
    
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
            modifier = Modifier.padding(16.dp)
        ) {
            // Title
            title?.let {
                Text(
                    text = it,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }
            
            // Search and controls row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Search field
                if (searchable) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search...") },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = "Search")
                        },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear search")
                                }
                            }
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = { keyboardController?.hide() }
                        ),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                
                // Sort button
                if (sortable && sortFields.isNotEmpty()) {
                    IconButton(
                        onClick = { showSortDialog = true }
                    ) {
                        Icon(
                            imageVector = if (sortAscending) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                            contentDescription = "Sort",
                            tint = if (sortField.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                
                // Filter button
                if (filterable && filterFields.isNotEmpty()) {
                    IconButton(
                        onClick = { showFilterDialog = true }
                    ) {
                        Icon(
                            Icons.Default.FilterList,
                            contentDescription = "Filter",
                            tint = if (selectedFilter != "All") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            
            // Items count
            Text(
                text = "${processedItems.size} item${if (processedItems.size != 1) "s" else ""}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            
            // Items list
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(if (showDividers) 1.dp else 8.dp)
            ) {
                items(processedItems) { item ->
                    ListItem(
                        item = item,
                        height = itemHeight,
                        showDivider = showDividers,
                        deletable = deletable,
                        onClick = { onItemClick(item) },
                        onDelete = { onItemDelete(item) }
                    )
                }
                
                if (processedItems.isEmpty()) {
                    item {
                        EmptyState(
                            hasSearch = searchQuery.isNotBlank(),
                            hasFilter = selectedFilter != "All"
                        )
                    }
                }
            }
        }
    }
    
    // Sort dialog
    if (showSortDialog) {
        AlertDialog(
            onDismissRequest = { showSortDialog = false },
            title = { Text("Sort by") },
            text = {
                Column {
                    sortFields.forEach { field ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (sortField == field) {
                                        sortAscending = !sortAscending
                                    } else {
                                        sortField = field
                                        sortAscending = true
                                    }
                                    showSortDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = sortField == field,
                                onClick = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = field.replaceFirstChar { it.titlecase() },
                                modifier = Modifier.weight(1f)
                            )
                            if (sortField == field) {
                                Icon(
                                    imageVector = if (sortAscending) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSortDialog = false }) {
                    Text("Done")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        sortField = ""
                        showSortDialog = false
                    }
                ) {
                    Text("Clear")
                }
            }
        )
    }
    
    // Filter dialog
    if (showFilterDialog) {
        val filterOptions = remember(items, filterFields) {
            val options = mutableSetOf("All")
            items.forEach { item ->
                filterFields.forEach { field ->
                    item[field]?.toString()?.let { value ->
                        options.add(value)
                    }
                }
            }
            options.toList().sorted()
        }
        
        AlertDialog(
            onDismissRequest = { showFilterDialog = false },
            title = { Text("Filter by") },
            text = {
                LazyColumn {
                    items(filterOptions) { option ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedFilter = option
                                    showFilterDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedFilter == option,
                                onClick = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = option)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showFilterDialog = false }) {
                    Text("Done")
                }
            }
        )
    }
}

@Composable
private fun ListItem(
    item: Map<String, Any>,
    height: Int,
    showDivider: Boolean,
    deletable: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(height.dp)
                .clickable { onClick() }
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Item content
            Column(
                modifier = Modifier.weight(1f)
            ) {
                // Primary text (first non-id field)
                val primaryText = item.entries
                    .firstOrNull { it.key != "id" && it.value.toString().isNotBlank() }
                    ?.value?.toString() ?: "Item"
                
                Text(
                    text = primaryText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                // Secondary text (second field or subtitle)
                val secondaryText = item.entries
                    .drop(1)
                    .firstOrNull { it.key != "id" && it.value.toString() != primaryText }
                    ?.value?.toString()
                
                secondaryText?.let {
                    Text(
                        text = it,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            // Delete button
            if (deletable) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
        
        // Divider
        if (showDivider) {
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant,
                thickness = 0.5.dp
            )
        }
    }
}

@Composable
private fun EmptyState(
    hasSearch: Boolean,
    hasFilter: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = when {
                hasSearch -> Icons.Default.SearchOff
                hasFilter -> Icons.Default.FilterListOff
                else -> Icons.Default.Inbox
            },
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = when {
                hasSearch -> "No results found"
                hasFilter -> "No items match filter"
                else -> "No items"
            },
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        if (hasSearch || hasFilter) {
            Text(
                text = "Try adjusting your search or filter",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}