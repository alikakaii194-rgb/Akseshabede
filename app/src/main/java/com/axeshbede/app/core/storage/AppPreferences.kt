package com.axeshbede.app.core.storage

import android.content.Context
import android.content.Intent

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

class AppPreferences(context: Context) {
    private val appContext = context.applicationContext
    private val preferences =
        appContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    fun loadThemeMode(): ThemeMode =
        preferences.getString(KEY_THEME_MODE, null)
            ?.let { storedValue -> ThemeMode.entries.firstOrNull { it.name == storedValue } }
            ?: ThemeMode.SYSTEM

    fun saveThemeMode(mode: ThemeMode) {
        preferences.edit().putString(KEY_THEME_MODE, mode.name).apply()
    }

    fun loadSelectedImages(): List<String> =
        preferences.getString(KEY_SELECTED_IMAGES, null)
            ?.lineSequence()
            ?.filter(String::isNotBlank)
            ?.toList()
            .orEmpty()

    fun addSelectedImage(uri: String) {
        val parsedUri = android.net.Uri.parse(uri)
        appContext.contentResolver.takePersistableUriPermission(
            parsedUri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION,
        )
        val updatedImages = (loadSelectedImages() + uri).distinct()
        preferences.edit().putString(KEY_SELECTED_IMAGES, updatedImages.joinToString("\n")).apply()
    }

    fun removeSelectedImage(uri: String) {
        val updatedImages = loadSelectedImages().filterNot { it == uri }
        preferences.edit().putString(KEY_SELECTED_IMAGES, updatedImages.joinToString("\n")).apply()
        appContext.contentResolver.releasePersistableUriPermission(
            android.net.Uri.parse(uri),
            Intent.FLAG_GRANT_READ_URI_PERMISSION,
        )
    }

    private companion object {
        const val PREFERENCES_NAME = "axeshbede_preferences"
        const val KEY_THEME_MODE = "theme_mode"
        const val KEY_SELECTED_IMAGES = "selected_images"
    }
}

internal fun mergeSelectedImageUris(current: List<String>, incoming: List<String>): List<String> =
    (current + incoming).distinct()
