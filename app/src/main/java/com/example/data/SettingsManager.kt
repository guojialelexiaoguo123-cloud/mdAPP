package com.example.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SettingsManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("markdown_prefs", Context.MODE_PRIVATE)

    companion object {
        const val KEY_FONT_SIZE = "font_size"
        const val KEY_LINE_SPACING = "line_spacing"
        const val KEY_DARK_MODE = "dark_mode"
        const val KEY_MONET = "monet"
        const val KEY_AUTO_SAVE = "auto_save"
        const val KEY_DEFAULT_PAGE = "default_page"
    }

    private val _fontSize = MutableStateFlow(prefs.getInt(KEY_FONT_SIZE, 16))
    val fontSize: StateFlow<Int> = _fontSize

    private val _lineSpacing = MutableStateFlow(prefs.getFloat(KEY_LINE_SPACING, 1.5f))
    val lineSpacing: StateFlow<Float> = _lineSpacing

    private val _darkMode = MutableStateFlow(prefs.getBoolean(KEY_DARK_MODE, true))
    val darkMode: StateFlow<Boolean> = _darkMode

    private val _monet = MutableStateFlow(prefs.getBoolean(KEY_MONET, false))
    val monet: StateFlow<Boolean> = _monet

    private val _autoSave = MutableStateFlow(prefs.getBoolean(KEY_AUTO_SAVE, true))
    val autoSave: StateFlow<Boolean> = _autoSave

    private val _defaultPage = MutableStateFlow(prefs.getString(KEY_DEFAULT_PAGE, "最近使用") ?: "最近使用")
    val defaultPage: StateFlow<String> = _defaultPage

    fun setFontSize(size: Int) {
        prefs.edit().putInt(KEY_FONT_SIZE, size).apply()
        _fontSize.value = size
    }

    fun setLineSpacing(spacing: Float) {
        prefs.edit().putFloat(KEY_LINE_SPACING, spacing).apply()
        _lineSpacing.value = spacing
    }

    fun setDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply()
        _darkMode.value = enabled
    }

    fun setMonet(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_MONET, enabled).apply()
        _monet.value = enabled
    }

    fun setAutoSave(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_SAVE, enabled).apply()
        _autoSave.value = enabled
    }

    fun setDefaultPage(page: String) {
        prefs.edit().putString(KEY_DEFAULT_PAGE, page).apply()
        _defaultPage.value = page
    }
}
