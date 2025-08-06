package com.example.expansionapp.data.local.preferences

import android.content.Context
import android.content.SharedPreferences
import com.example.expansionapp.core.constants.AppConstants
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppPreferences @Inject constructor(
    context: Context
) {
    private val prefs: SharedPreferences = context.getSharedPreferences(
        AppConstants.PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun isFirstLaunch(): Boolean {
        return prefs.getBoolean(AppConstants.PREF_FIRST_LAUNCH, true)
    }

    fun setFirstLaunch(isFirst: Boolean) {
        prefs.edit().putBoolean(AppConstants.PREF_FIRST_LAUNCH, isFirst).apply()
    }

    fun isDarkMode(): Boolean {
        return prefs.getBoolean(AppConstants.PREF_DARK_MODE, false)
    }

    fun setDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean(AppConstants.PREF_DARK_MODE, enabled).apply()
    }

    fun getModelPath(): String? {
        return prefs.getString(AppConstants.PREF_MODEL_PATH, null)
    }

    fun setModelPath(path: String) {
        prefs.edit().putString(AppConstants.PREF_MODEL_PATH, path).apply()
    }

    fun getGenerationTemperature(): Float {
        return prefs.getFloat(AppConstants.PREF_GENERATION_TEMPERATURE, AppConstants.DEFAULT_TEMPERATURE)
    }

    fun setGenerationTemperature(temperature: Float) {
        prefs.edit().putFloat(AppConstants.PREF_GENERATION_TEMPERATURE, temperature).apply()
    }

    fun getMaxTokens(): Int {
        return prefs.getInt(AppConstants.PREF_MAX_TOKENS, AppConstants.DEFAULT_MAX_TOKENS)
    }

    fun setMaxTokens(maxTokens: Int) {
        prefs.edit().putInt(AppConstants.PREF_MAX_TOKENS, maxTokens).apply()
    }

    fun getBooleanPreference(key: String, defaultValue: Boolean): Boolean {
        return prefs.getBoolean(key, defaultValue)
    }

    fun setBooleanPreference(key: String, value: Boolean) {
        prefs.edit().putBoolean(key, value).apply()
    }

    fun getLastUsedAppType(): String {
        return prefs.getString("last_app_type", "utility") ?: "utility"
    }

    fun setLastUsedAppType(type: String) {
        prefs.edit().putString("last_app_type", type).apply()
    }

    fun clear() {
        prefs.edit().clear().apply()
    }
}