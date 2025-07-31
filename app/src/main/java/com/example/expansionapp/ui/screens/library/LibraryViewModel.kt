package com.example.expansionapp.ui.screens.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
// import com.example.expansionapp.domain.models.MiniApp
// import com.example.expansionapp.domain.usecases.LoadMiniAppUseCase
// import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
// import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
// Temporary minimal ViewModel without DI
class LibraryViewModel : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _filterType = MutableStateFlow<String?>(null)

    // Placeholder mini apps list
    val miniApps: StateFlow<List<String>> = _searchQuery.map { query ->
        if (query.isNotEmpty()) {
            listOf("Filtered App: $query")
        } else {
            listOf("Sample App 1", "Sample App 2", "Sample App 3")
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun filterByType(type: String?) {
        _filterType.value = type
    }

    fun deleteApp(appId: String) {
        viewModelScope.launch {
            // Delete functionality would be implemented here
        }
    }
}

/*
@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val loadMiniAppUseCase: LoadMiniAppUseCase
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _filterType = MutableStateFlow<String?>(null)

    val miniApps: StateFlow<List<MiniApp>> = combine(
        _searchQuery,
        _filterType
    ) { query, filter ->
        Pair(query, filter)
    }.flatMapLatest { (query, filter) ->
        when {
            query.isNotEmpty() -> loadMiniAppUseCase.searchMiniApps(query)
            filter != null -> flow { emit(loadMiniAppUseCase.getMiniAppsByType(filter)) }
            else -> loadMiniAppUseCase.getAllMiniApps()
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun filterByType(type: String?) {
        _filterType.value = type
    }

    fun deleteApp(appId: String) {
        viewModelScope.launch {
            // Delete functionality would be implemented here
        }
    }
}
*/