package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.engine.AngleUnit
import com.example.engine.AppLanguage
import com.example.ui.theme.FontSizePreset
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "smart_calc_settings")

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val angleUnit: AngleUnit = AngleUnit.DEG,
    val decimalPrecision: Int = 8,
    val hapticEnabled: Boolean = true,
    val soundEnabled: Boolean = false,
    val fontSizePreset: FontSizePreset = FontSizePreset.STANDARD,
    val language: AppLanguage = AppLanguage.EN,
    val autoSaveHistory: Boolean = true
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ANGLE_UNIT = stringPreferencesKey("angle_unit")
        val PRECISION = intPreferencesKey("decimal_precision")
        val HAPTIC = booleanPreferencesKey("haptic_enabled")
        val SOUND = booleanPreferencesKey("sound_enabled")
        val FONT_SIZE = stringPreferencesKey("font_size")
        val LANGUAGE = stringPreferencesKey("language")
        val AUTO_SAVE = booleanPreferencesKey("auto_save_history")
    }

    val settingsFlow: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        AppSettings(
            themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM,
            angleUnit = prefs[Keys.ANGLE_UNIT]?.let { runCatching { AngleUnit.valueOf(it) }.getOrNull() } ?: AngleUnit.DEG,
            decimalPrecision = (prefs[Keys.PRECISION] ?: 8).coerceIn(2, 12),
            hapticEnabled = prefs[Keys.HAPTIC] ?: true,
            soundEnabled = prefs[Keys.SOUND] ?: false,
            fontSizePreset = prefs[Keys.FONT_SIZE]?.let { runCatching { FontSizePreset.valueOf(it) }.getOrNull() } ?: FontSizePreset.STANDARD,
            language = prefs[Keys.LANGUAGE]?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() } ?: AppLanguage.EN,
            autoSaveHistory = prefs[Keys.AUTO_SAVE] ?: true
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAngleUnit(unit: AngleUnit) {
        context.settingsDataStore.edit { it[Keys.ANGLE_UNIT] = unit.name }
    }

    suspend fun setDecimalPrecision(precision: Int) {
        context.settingsDataStore.edit { it[Keys.PRECISION] = precision.coerceIn(2, 12) }
    }

    suspend fun setHapticEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.HAPTIC] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.SOUND] = enabled }
    }

    suspend fun setFontSizePreset(preset: FontSizePreset) {
        context.settingsDataStore.edit { it[Keys.FONT_SIZE] = preset.name }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.settingsDataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun setAutoSaveHistory(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.AUTO_SAVE] = enabled }
    }

    suspend fun resetDefaults() {
        context.settingsDataStore.edit { it.clear() }
    }
}
