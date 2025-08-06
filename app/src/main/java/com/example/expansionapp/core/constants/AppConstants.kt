package com.example.expansionapp.core.constants

object AppConstants {
    // Model constants
    const val MODEL_FILE_NAME = "gemma-3n-E4B-it-Q2_K.gguf"
    const val MODEL_DOWNLOAD_URL = "https://huggingface.co/unsloth/gemma-3n-E4B-it-GGUF/resolve/main/gemma-3n-E4B-it-Q2_K.gguf"
    const val MODEL_SIZE_BYTES = 1_500_000_000L // ~1.5GB

    // Directory names
    const val DIR_MODELS = "models"
    const val DIR_GENERATED_APPS = "generated_apps"
    const val DIR_TEMP = "temp"
    const val DIR_EXPORTS = "exports"

    // Database
    const val DATABASE_NAME = "expansion_database"
    const val DATABASE_VERSION = 1

    // Preferences
    const val PREFS_NAME = "expansion_prefs"
    const val PREF_DARK_MODE = "dark_mode"
    const val PREF_MODEL_PATH = "model_path"
    const val PREF_FIRST_LAUNCH = "first_launch"
    const val PREF_GENERATION_TEMPERATURE = "generation_temperature"
    const val PREF_MAX_TOKENS = "max_tokens"

    // AI Generation
    const val DEFAULT_MAX_TOKENS = 2048
    const val DEFAULT_TEMPERATURE = 0.2f  // Lower temperature for code generation
    const val DEFAULT_TOP_P = 0.9f        // More focused sampling
    const val DEFAULT_TOP_K = 20          // Smaller top-k for consistency
    const val DEFAULT_CONTEXT_SIZE = 2048

    // UI
    const val ANIMATION_DURATION = 300
    const val DEBOUNCE_TIMEOUT = 500L
    const val MAX_APP_NAME_LENGTH = 50
    const val MAX_DESCRIPTION_LENGTH = 200

    // File extensions
    const val EXT_KOTLIN = ".kt"
    const val EXT_JSON = ".json"
    const val EXT_GGUF = ".gguf"

    // Request codes
    const val REQUEST_CODE_PERMISSIONS = 1001
    const val REQUEST_CODE_FILE_PICKER = 1002

    // Error messages
    const val ERROR_MODEL_NOT_FOUND = "AI model not found. Please download it first."
    const val ERROR_GENERATION_FAILED = "Failed to generate app. Please try again."
    const val ERROR_INVALID_INPUT = "Please provide valid input."

    // Success messages
    const val SUCCESS_APP_CREATED = "App created successfully!"
    const val SUCCESS_APP_SAVED = "App saved to library."
    const val SUCCESS_EXPORT_COMPLETE = "Export completed."
}