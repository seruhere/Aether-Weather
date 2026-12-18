package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.WeatherRepository
import com.example.data.local.SavedCityEntity
import com.example.model.GeocodingCity
import com.example.model.GlassTintPreset
import com.example.model.UnitDisplayMode
import com.example.model.WeatherModelOption
import com.example.model.WeatherSnapshot
import com.example.model.WidgetPreferences
import com.example.model.WidgetRefreshInterval
import com.example.notifications.WeatherNotificationHelper
import com.example.widget.WeatherClockWidgetProvider
import com.example.widget.WidgetRefreshScheduler
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WeatherUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val snapshot: WeatherSnapshot? = null,
    val savedCities: List<SavedCityEntity> = emptyList(),
    val citySnapshots: Map<Long, WeatherSnapshot> = emptyMap(),
    val preferences: WidgetPreferences = WidgetPreferences(),
    val errorMessage: String? = null,
    val isOfflineFallback: Boolean = false,
    val searchQuery: String = "",
    val searchResults: List<GeocodingCity> = emptyList(),
    val isSearching: Boolean = false,
    val isLocatingGps: Boolean = false,
    val locationPermissionDeniedNeedsManual: Boolean = false
)

class WeatherViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WeatherRepository.getInstance(application)

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private var searchJob: Job? = null
    private var fetchJob: Job? = null

    init {
        viewModelScope.launch {
            var initialCity = repository.getActiveOrPrimaryCity()
            val prefs = repository.preferencesManager.getCurrentPreferences()
            WidgetRefreshScheduler.schedule(getApplication(), prefs.refreshInterval)
            WeatherNotificationHelper.ensureChannels(getApplication())
            WeatherNotificationHelper.scheduleDailyNotification(
                context = getApplication(),
                enabled = prefs.dailyNotificationEnabled,
                hour = prefs.dailyNotificationHour,
                minute = prefs.dailyNotificationMinute
            )
            if (initialCity != null) {
                initialCity = repository.healCurrentLocationIfNeeded(initialCity)
                val cached = repository.getCachedSnapshot(initialCity.id)
                if (cached != null) {
                    _uiState.update { it.copy(snapshot = cached, isLoading = false) }
                }
                refreshCityWeather(initialCity, prefs.weatherModel, silent = cached != null)
                if (initialCity.isCurrentLocation && repository.locationHelper.hasAnyLocationPermission()) {
                    val freshGpsCity = repository.updateGpsLocationCity()
                    if (freshGpsCity != null) {
                        refreshCityWeather(freshGpsCity, prefs.weatherModel, silent = true)
                    }
                }
            } else if (repository.locationHelper.hasAnyLocationPermission()) {
                useGpsLocation()
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }

        viewModelScope.launch {
            combine(
                repository.savedCitiesFlow,
                repository.cachedSnapshotsFlow,
                repository.preferencesFlow
            ) { cities, cachedMap, prefs ->
                Triple(cities, cachedMap, prefs)
            }.collect { (cities, cachedMap, prefs) ->
                val activeCity = cities.firstOrNull { it.id == prefs.activeCityId } ?: cities.firstOrNull()
                val activeCached = activeCity?.let { cachedMap[it.id] }
                _uiState.update { current ->
                    current.copy(
                        savedCities = cities,
                        citySnapshots = cachedMap,
                        preferences = prefs,
                        snapshot = if (activeCity == null) null else (activeCached ?: current.snapshot),
                        isLoading = when {
                            activeCached != null -> false
                            activeCity == null && !current.isLocatingGps -> false
                            else -> current.isLoading
                        }
                    )
                }
            }
        }
    }

    fun refreshCurrentCity() {
        val state = _uiState.value
        val activeCity = state.savedCities.firstOrNull { it.id == state.preferences.activeCityId }
            ?: state.savedCities.firstOrNull()
            ?: return
        refreshCityWeather(activeCity, state.preferences.weatherModel, silent = state.snapshot != null)
    }

    private fun refreshCityWeather(
        city: SavedCityEntity,
        model: WeatherModelOption,
        silent: Boolean
    ) {
        fetchJob?.cancel()
        fetchJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = !silent && it.snapshot == null,
                    isRefreshing = true,
                    errorMessage = null
                )
            }
            val resolvedCity = repository.healCurrentLocationIfNeeded(city)
            val result = repository.fetchAndCacheWeather(resolvedCity, model)
            result.onSuccess { fresh ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        snapshot = fresh,
                        errorMessage = null,
                        isOfflineFallback = false
                    )
                }
                WeatherClockWidgetProvider.requestAllWidgetsUpdate(getApplication())
                WeatherNotificationHelper.maybeNotifyExtremeWeather(
                    context = getApplication(),
                    snapshot = fresh,
                    prefs = _uiState.value.preferences,
                    prefsManager = repository.preferencesManager
                )
            }.onFailure { err ->
                val cached = repository.getCachedSnapshot(city.id)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        snapshot = cached ?: it.snapshot,
                        isOfflineFallback = cached != null,
                        errorMessage = if (cached == null) {
                            err.localizedMessage ?: "Unable to fetch forecast. Check your connection."
                        } else null
                    )
                }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        if (query.trim().length < 2) {
            _uiState.update { it.copy(searchResults = emptyList(), isSearching = false) }
            return
        }
        searchJob = viewModelScope.launch {
            delay(320L)
            _uiState.update { it.copy(isSearching = true) }
            val results = runCatching { repository.searchCities(query) }.getOrDefault(emptyList())
            _uiState.update { it.copy(searchResults = results, isSearching = false) }
        }
    }

    fun addCity(geo: GeocodingCity) {
        viewModelScope.launch {
            val saved = repository.addAndSelectCity(geo, setAsWidgetPrimary = _uiState.value.savedCities.isEmpty())
            _uiState.update {
                it.copy(
                    searchQuery = "",
                    searchResults = emptyList(),
                    isSearching = false,
                    locationPermissionDeniedNeedsManual = false
                )
            }
            refreshCityWeather(saved, _uiState.value.preferences.weatherModel, silent = false)
            _events.tryEmit("Added ${saved.name}")
        }
    }

    fun selectCity(city: SavedCityEntity) {
        viewModelScope.launch {
            repository.selectCity(city.id)
            val cached = repository.getCachedSnapshot(city.id)
            if (cached != null) {
                _uiState.update { it.copy(snapshot = cached, isLoading = false, isOfflineFallback = false) }
            }
            refreshCityWeather(city, _uiState.value.preferences.weatherModel, silent = cached != null)
        }
    }

    fun setWidgetPrimaryCity(city: SavedCityEntity) {
        viewModelScope.launch {
            repository.setWidgetPrimaryCity(city.id)
            refreshCityWeather(city, _uiState.value.preferences.weatherModel, silent = true)
            WeatherClockWidgetProvider.requestAllWidgetsUpdate(getApplication())
            _events.tryEmit("${city.name} set as Home Widget city")
        }
    }

    fun toggleSaveCity(city: SavedCityEntity) {
        viewModelScope.launch {
            val savedNow = repository.toggleCitySaved(city.id)
            _events.tryEmit(
                if (savedNow) "Saved ${city.name} to Saved Cities"
                else "Removed ${city.name} from Saved Cities"
            )
        }
    }

    fun deleteCity(city: SavedCityEntity) {
        viewModelScope.launch {
            val deleted = repository.deleteCity(city.id)
            WeatherClockWidgetProvider.requestAllWidgetsUpdate(getApplication())
            if (deleted) {
                _events.tryEmit("Removed ${city.name}")
            } else {
                _events.tryEmit("Keep at least one location — add another city first")
            }
        }
    }

    fun onLocationPermissionDenied() {
        _uiState.update {
            it.copy(
                isLoading = false,
                isLocatingGps = false,
                locationPermissionDeniedNeedsManual = true
            )
        }
    }

    fun useGpsLocation() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLocatingGps = true, locationPermissionDeniedNeedsManual = false) }
            val gpsCity = repository.updateGpsLocationCity()
            _uiState.update { it.copy(isLocatingGps = false) }
            if (gpsCity != null) {
                refreshCityWeather(gpsCity, _uiState.value.preferences.weatherModel, silent = false)
                _events.tryEmit("Updated GPS location: ${gpsCity.name}")
            } else {
                _events.tryEmit("Could not obtain GPS fix — please enter a location manually")
            }
        }
    }

    fun setWeatherModel(model: WeatherModelOption) {
        viewModelScope.launch {
            repository.setWeatherModel(model)
            val state = _uiState.value
            val activeCity = state.savedCities.firstOrNull { it.id == state.preferences.activeCityId }
                ?: state.savedCities.firstOrNull()
            if (activeCity != null) {
                refreshCityWeather(activeCity, model, silent = true)
            }
            _events.tryEmit("Switched forecast model to ${model.displayName}")
        }
    }

    fun setUnitMode(mode: UnitDisplayMode) {
        viewModelScope.launch {
            repository.setUnitMode(mode)
            WeatherClockWidgetProvider.requestAllWidgetsUpdate(getApplication())
        }
    }

    fun setUse24HourClock(use24h: Boolean) {
        viewModelScope.launch {
            repository.setUse24HourClock(use24h)
            WeatherClockWidgetProvider.requestAllWidgetsUpdate(getApplication())
        }
    }

    fun setGlassOpacity(opacity: Float) {
        viewModelScope.launch {
            repository.setGlassOpacity(opacity)
            WeatherClockWidgetProvider.requestAllWidgetsUpdate(getApplication())
        }
    }

    fun setGlassTint(tint: GlassTintPreset) {
        viewModelScope.launch {
            repository.setGlassTint(tint)
            WeatherClockWidgetProvider.requestAllWidgetsUpdate(getApplication())
        }
    }

    fun setThemeMode(mode: com.example.model.AppThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
            WeatherClockWidgetProvider.requestAllWidgetsUpdate(getApplication())
        }
    }

    fun cycleThemeMode() {
        val next = when (_uiState.value.preferences.themeMode) {
            com.example.model.AppThemeMode.DARK -> com.example.model.AppThemeMode.LIGHT
            com.example.model.AppThemeMode.LIGHT -> com.example.model.AppThemeMode.SYSTEM
            com.example.model.AppThemeMode.SYSTEM -> com.example.model.AppThemeMode.DARK
        }
        setThemeMode(next)
        _events.tryEmit("Theme switched to ${next.label} Liquid Glass")
    }

    fun setDynamicWeatherAppearance(enabled: Boolean) {
        viewModelScope.launch {
            repository.setDynamicWeatherAppearance(enabled)
            WeatherClockWidgetProvider.requestAllWidgetsUpdate(getApplication())
            _events.tryEmit(
                if (enabled) "Dynamic weather reporting enabled" else "Using fixed glass preset"
            )
        }
    }

    fun setRefreshInterval(interval: WidgetRefreshInterval) {
        viewModelScope.launch {
            repository.setRefreshInterval(interval)
            WidgetRefreshScheduler.schedule(getApplication(), interval)
            WeatherClockWidgetProvider.requestAllWidgetsUpdate(getApplication())
            _events.tryEmit("Widget refresh schedule set to ${interval.label}")
        }
    }

    fun setExtremeAlertsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setExtremeAlertsEnabled(enabled)
            if (enabled) {
                val current = _uiState.value.snapshot
                if (current != null) {
                    WeatherNotificationHelper.maybeNotifyExtremeWeather(
                        context = getApplication(),
                        snapshot = current,
                        prefs = _uiState.value.preferences.copy(extremeAlertsEnabled = true),
                        prefsManager = repository.preferencesManager
                    )
                }
            }
            _events.tryEmit(
                if (enabled) "Extreme weather alerts enabled"
                else "Extreme weather alerts paused"
            )
        }
    }

    fun setDailyNotificationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setDailyNotificationEnabled(enabled)
            val prefs = _uiState.value.preferences
            WeatherNotificationHelper.scheduleDailyNotification(
                context = getApplication(),
                enabled = enabled,
                hour = prefs.dailyNotificationHour,
                minute = prefs.dailyNotificationMinute
            )
            _events.tryEmit(
                if (enabled) {
                    val label = WeatherNotificationHelper.formatTimeLabel(
                        prefs.dailyNotificationHour,
                        prefs.dailyNotificationMinute,
                        prefs.use24HourClock
                    )
                    "Daily weather notification set for $label"
                } else {
                    "Daily weather notifications turned off"
                }
            )
        }
    }

    fun setDailyNotificationTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            repository.setDailyNotificationTime(hour, minute)
            WeatherNotificationHelper.scheduleDailyNotification(
                context = getApplication(),
                enabled = true,
                hour = hour,
                minute = minute
            )
            val label = WeatherNotificationHelper.formatTimeLabel(
                hour = hour,
                minute = minute,
                use24Hour = _uiState.value.preferences.use24HourClock
            )
            _events.tryEmit("Daily weather notification set for $label")
        }
    }
}
