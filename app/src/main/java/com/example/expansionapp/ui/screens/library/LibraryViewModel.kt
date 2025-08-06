package com.example.expansionapp.ui.screens.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expansionapp.domain.models.MiniApp
import com.example.expansionapp.domain.repositories.MiniAppRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import android.util.Log

@OptIn(ExperimentalCoroutinesApi::class)
class LibraryViewModel(
    private val miniAppRepository: MiniAppRepository? = null
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _filterType = MutableStateFlow<String?>(null)

    // Load real MiniApp objects from repository
    val miniApps: StateFlow<List<MiniApp>> = combine(
        _searchQuery,
        _filterType
    ) { query, filter ->
        Pair(query, filter)
    }.flatMapLatest { (query, filter) ->
        try {
            if (miniAppRepository != null) {
                when {
                    query.isNotEmpty() -> miniAppRepository.searchMiniApps(query)
                    filter != null -> flow { emit(miniAppRepository.getMiniAppsByType(filter)) }
                    else -> miniAppRepository.getAllMiniApps()
                }
            } else {
                // Fallback to empty list if no repository
                flowOf(emptyList())
            }
        } catch (e: Exception) {
            Log.e("LibraryViewModel", "Error loading mini apps", e)
            flowOf(emptyList())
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