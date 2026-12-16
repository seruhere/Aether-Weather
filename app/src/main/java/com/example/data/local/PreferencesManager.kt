package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppThemeMode
import com.example.model.GlassTintPreset
import com.example.model.UnitDisplayMode
import com.example.model.WeatherModelOption
import com.example.model.WidgetPreferences
import com.example.model.WidgetRefreshInterval
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.weatherPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "aether_weather_prefs"
)

class PreferencesManager(private val context: Context) {

    private object Keys {
        val WEATHER_MODEL = stringPreferencesKey("weather_model")
        val UNIT_MODE = stringPreferencesKey("unit_mode")
        val USE_24H_CLOCK = booleanPreferencesKey("use_24h_clock")
        val GLASS_OPACITY = floatPreferencesKey("glass_opacity")
        val GLASS_TINT = stringPreferencesKey("glass_tint")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_WEATHER_APPEARANCE = booleanPreferencesKey("dynamic_weather_appearance")
        val ACTIVE_CITY_ID = longPreferencesKey("active_city_id")
        val REFRESH_INTERVAL = stringPreferencesKey("refresh_interval")
    }

    val preferencesFlow: Flow<WidgetPreferences> = context.weatherPreferencesDataStore.data.map { prefs ->
        WidgetPreferences(
            weatherModel = WeatherModelOption.fromName(prefs[Keys.WEATHER_MODEL]),
            unitMode = UnitDisplayMode.fromName(prefs[Keys.UNIT_MODE]),
            use24HourClock = prefs[Keys.USE_24H_CLOCK] ?: false,
            glassOpacity = (prefs[Keys.GLASS_OPACITY] ?: 0.24f).coerceIn(0.12f, 0.48f),
            glassTint = GlassTintPreset.fromName(prefs[Keys.GLASS_TINT]),
            themeMode = AppThemeMode.fromName(prefs[Keys.THEME_MODE]),
            dynamicWeatherAppearance = prefs[Keys.DYNAMIC_WEATHER_APPEARANCE] ?: true,
            activeCityId = prefs[Keys.ACTIVE_CITY_ID] ?: 1L,
            refreshInterval = WidgetRefreshInterval.fromName(prefs[Keys.REFRESH_INTERVAL])
        )
    }

    suspend fun getCurrentPreferences(): WidgetPreferences = preferencesFlow.first()

    suspend fun setWeatherModel(model: WeatherModelOption) {
        context.weatherPreferencesDataStore.edit { it[Keys.WEATHER_MODEL] = model.name }
    }

    suspend fun setUnitMode(mode: UnitDisplayMode) {
        context.weatherPreferencesDataStore.edit { it[Keys.UNIT_MODE] = mode.name }
    }

    suspend fun setUse24HourClock(use24h: Boolean) {
        context.weatherPreferencesDataStore.edit { it[Keys.USE_24H_CLOCK] = use24h }
    }

    suspend fun setGlassOpacity(opacity: Float) {
        context.weatherPreferencesDataStore.edit {
            it[Keys.GLASS_OPACITY] = opacity.coerceIn(0.12f, 0.48f)
        }
    }

    suspend fun setGlassTint(tint: GlassTintPreset) {
        context.weatherPreferencesDataStore.edit { it[Keys.GLASS_TINT] = tint.name }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.weatherPreferencesDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setDynamicWeatherAppearance(enabled: Boolean) {
        context.weatherPreferencesDataStore.edit { it[Keys.DYNAMIC_WEATHER_APPEARANCE] = enabled }
    }

    suspend fun setActiveCityId(cityId: Long) {
        context.weatherPreferencesDataStore.edit { it[Keys.ACTIVE_CITY_ID] = cityId }
    }

    suspend fun setRefreshInterval(interval: WidgetRefreshInterval) {
        context.weatherPreferencesDataStore.edit { it[Keys.REFRESH_INTERVAL] = interval.name }
    }
}
