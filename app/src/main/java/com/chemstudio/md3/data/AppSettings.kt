package com.chemstudio.md3.data

import android.content.Context
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class ThemeMode(val label: String) {
    System("跟随系统"),
    Light("浅色"),
    Dark("深色"),
}

@Immutable
data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.System,
    val dynamicColor: Boolean = true,
    val expressiveMotion: Boolean = true,
    val reduceAnimation: Boolean = false,
)

class SettingsRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun load(): AppSettings {
        val themeOrdinal = prefs.getInt(KEY_THEME_MODE, ThemeMode.System.ordinal)
            .coerceIn(0, ThemeMode.entries.lastIndex)
        return AppSettings(
            themeMode = ThemeMode.entries[themeOrdinal],
            dynamicColor = prefs.getBoolean(KEY_DYNAMIC_COLOR, true),
            expressiveMotion = prefs.getBoolean(KEY_EXPRESSIVE_MOTION, true),
            reduceAnimation = prefs.getBoolean(KEY_REDUCE_ANIMATION, false),
        )
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putInt(KEY_THEME_MODE, mode.ordinal).apply()
        _settings.update { it.copy(themeMode = mode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DYNAMIC_COLOR, enabled).apply()
        _settings.update { it.copy(dynamicColor = enabled) }
    }

    fun setExpressiveMotion(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_EXPRESSIVE_MOTION, enabled).apply()
        _settings.update { it.copy(expressiveMotion = enabled) }
    }

    fun setReduceAnimation(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_REDUCE_ANIMATION, enabled).apply()
        _settings.update { it.copy(reduceAnimation = enabled) }
    }

    private companion object {
        const val PREFS_NAME = "chemstudio_settings"
        const val KEY_THEME_MODE = "theme_mode"
        const val KEY_DYNAMIC_COLOR = "dynamic_color"
        const val KEY_EXPRESSIVE_MOTION = "expressive_motion"
        const val KEY_REDUCE_ANIMATION = "reduce_animation"
    }
}
