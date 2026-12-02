package com.example.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.publifyDataStore by preferencesDataStore(name = "publify_ui_prefs")

data class LocalUiPreferences(
    val themePresetId: String = "ocean_blue",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val languageCode: String = "en",
    val showRevenueWidget: Boolean = true,
    val showPipelineWidget: Boolean = true,
    val showAiQuotaWidget: Boolean = true
)

class UserPreferencesStore(private val context: Context) {
    private object Keys {
        val THEME_PRESET = stringPreferencesKey("theme_preset_id")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE = stringPreferencesKey("language_code")
        val WIDGET_REVENUE = booleanPreferencesKey("widget_revenue")
        val WIDGET_PIPELINE = booleanPreferencesKey("widget_pipeline")
        val WIDGET_AI_QUOTA = booleanPreferencesKey("widget_ai_quota")
    }

    val preferencesFlow: Flow<LocalUiPreferences> = context.publifyDataStore.data.map { prefs ->
        LocalUiPreferences(
            themePresetId = prefs[Keys.THEME_PRESET] ?: "ocean_blue",
            themeMode = ThemeMode.entries.firstOrNull { it.name == prefs[Keys.THEME_MODE] } ?: ThemeMode.SYSTEM,
            languageCode = prefs[Keys.LANGUAGE] ?: "en",
            showRevenueWidget = prefs[Keys.WIDGET_REVENUE] ?: true,
            showPipelineWidget = prefs[Keys.WIDGET_PIPELINE] ?: true,
            showAiQuotaWidget = prefs[Keys.WIDGET_AI_QUOTA] ?: true
        )
    }

    suspend fun setTheme(presetId: String, mode: ThemeMode) {
        context.publifyDataStore.edit { prefs ->
            prefs[Keys.THEME_PRESET] = presetId
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun setLanguage(languageCode: String) {
        context.publifyDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = languageCode
        }
    }

    suspend fun setDashboardWidgets(revenue: Boolean, pipeline: Boolean, aiQuota: Boolean) {
        context.publifyDataStore.edit { prefs ->
            prefs[Keys.WIDGET_REVENUE] = revenue
            prefs[Keys.WIDGET_PIPELINE] = pipeline
            prefs[Keys.WIDGET_AI_QUOTA] = aiQuota
        }
    }
}
