package com.example.expansionapp.core.di

// UIModule disabled temporarily for minimal build
/*
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

// Extension property for DataStore
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "expansion_preferences")

@Module
@InstallIn(SingletonComponent::class)
object UIModule {

    @Provides
    @Singleton
    fun provideDataStore(
        @ApplicationContext context: Context
    ): DataStore<Preferences> {
        return context.dataStore
    }

    @Provides
    @Singleton
    fun provideThemeManager(
        dataStore: DataStore<Preferences>
    ): ThemeManager {
        return ThemeManager(dataStore)
    }

    @Provides
    @Singleton
    fun provideNavigationManager(): NavigationManager {
        return NavigationManager()
    }
}

// Theme Manager
class ThemeManager(
    private val dataStore: DataStore<Preferences>
) {
    private val darkModeKey = androidx.datastore.preferences.core.booleanPreferencesKey("dark_mode")

    val isDarkMode: Flow<Boolean> = dataStore.data
        .map { preferences ->
            preferences[darkModeKey] ?: false
        }

    suspend fun toggleDarkMode() {
        dataStore.edit { preferences ->
            preferences[darkModeKey] = !(preferences[darkModeKey] ?: false)
        }
    }
}

// Navigation Manager
class NavigationManager {
    sealed class Screen(val route: String) {
        object Home : Screen("home")
        object CreateApp : Screen("create_app")
        object Library : Screen("library")
        data class MiniApp(val appId: String) : Screen("mini_app/$appId")
        object Settings : Screen("settings")
    }

    fun navigateToMiniApp(appId: String): String {
        return "mini_app/$appId"
    }
}
*/