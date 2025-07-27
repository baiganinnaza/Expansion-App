package com.expansion.ui.screens.main

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
// import com.example.expansionapp.domain.models.MiniApp
// import com.expansion.domain.usecases.LoadMiniAppUseCase
// import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
// import javax.inject.Inject

// Temporary minimal ViewModel without DI
class MainViewModel : ViewModel() {

    private val _recentApps = mutableStateListOf<String>()
    val recentApps: List<String> = _recentApps

    init {
        loadRecentApps()
    }

    private fun loadRecentApps() {
        viewModelScope.launch {
            // Placeholder implementation
            _recentApps.clear()
            _recentApps.addAll(listOf("Sample App 1", "Sample App 2", "Sample App 3"))
        }
    }
}

/*
@HiltViewModel
class MainViewModel @Inject constructor(
    private val loadMiniAppUseCase: LoadMiniAppUseCase
) : ViewModel() {

    private val _recentApps = mutableStateListOf<MiniApp>()
    val recentApps: List<MiniApp> = _recentApps

    init {
        loadRecentApps()
    }

    private fun loadRecentApps() {
        viewModelScope.launch {
            loadMiniAppUseCase.getAllMiniApps().collect { apps ->
                _recentApps.clear()
                _recentApps.addAll(
                    apps.sortedByDescending { it.lastModified }.take(5)
                )
            }
        }
    }
}
*/