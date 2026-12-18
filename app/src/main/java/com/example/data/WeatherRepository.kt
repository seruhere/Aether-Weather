package com.example.data

import android.content.Context
import com.example.data.local.CachedWeatherEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.SavedCityEntity
import com.example.data.local.WeatherDao
import com.example.data.local.WeatherDatabase
import com.example.data.remote.AirQualityResponseDto
import com.example.data.remote.ForecastResponseDto
import com.example.data.remote.OpenMeteoClient
import com.example.model.AirQualityData
import com.example.model.DailyPoint
import com.example.model.GeocodingCity
import com.example.model.GlassTintPreset
import com.example.model.HourlyPoint
import com.example.model.UnitDisplayMode
import com.example.model.WeatherFormatters
import com.example.model.WeatherModelOption
import com.example.model.WeatherSnapshot
import com.example.model.WidgetPreferences
import com.example.util.LocationHelper
import com.squareup.moshi.Moshi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Locale

class WeatherRepository(private val context: Context) {

    private val database: WeatherDatabase = WeatherDatabase.getInstance(context)
    private val dao: WeatherDao = database.weatherDao()
    val preferencesManager: PreferencesManager = PreferencesManager(context)
    val locationHelper: LocationHelper = LocationHelper(context)

    private val moshi: Moshi = Moshi.Builder().build()
    private val snapshotAdapter = moshi.adapter(WeatherSnapshot::class.java)

    val savedCitiesFlow: Flow<List<SavedCityEntity>> = dao.observeSavedCities()

    val cachedSnapshotsFlow: Flow<Map<Long, WeatherSnapshot>> =
        dao.observeAllCachedWeather().map { rows ->
            rows.mapNotNull { entity ->
                parseSnapshot(entity.snapshotJson)?.let { entity.cityId to it }
            }.toMap()
        }

    val preferencesFlow: Flow<WidgetPreferences> = preferencesManager.preferencesFlow

    suspend fun getActiveOrPrimaryCity(): SavedCityEntity? = withContext(Dispatchers.IO) {
        val existing = dao.getAllCities()
        if (existing.isEmpty()) return@withContext null
        val activeId = preferencesManager.getCurrentPreferences().activeCityId
        existing.firstOrNull { it.id == activeId } ?: existing.firstOrNull()
    }

    suspend fun getCachedSnapshot(cityId: Long): WeatherSnapshot? = withContext(Dispatchers.IO) {
        dao.getCachedWeather(cityId)?.let { parseSnapshot(it.snapshotJson) }
    }

    suspend fun fetchAndCacheWeather(
        city: SavedCityEntity,
        model: WeatherModelOption
    ): Result<WeatherSnapshot> = withContext(Dispatchers.IO) {
        try {
            val (forecast, aqi) = coroutineScope {
                val forecastDeferred = async {
                    OpenMeteoClient.forecastService.getForecast(
                        latitude = city.latitude,
                        longitude = city.longitude,
                        models = model.apiValue
                    )
                }
                val aqiDeferred = async {
                    runCatching {
                        OpenMeteoClient.airQualityService.getAirQuality(
                            latitude = city.latitude,
                            longitude = city.longitude
                        )
                    }.getOrNull()
                }
                forecastDeferred.await() to aqiDeferred.await()
            }

            val snapshot = buildSnapshot(city, forecast, aqi, model)
            dao.upsertCachedWeather(
                CachedWeatherEntity(
                    cityId = city.id,
                    snapshotJson = snapshotAdapter.toJson(snapshot),
                    updatedAtMillis = snapshot.updatedAtMillis
                )
            )
            Result.success(snapshot)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchWidgetWeather(forceNetwork: Boolean = true): Pair<WeatherSnapshot?, WidgetPreferences> =
        withContext(Dispatchers.IO) {
            val prefs = preferencesManager.getCurrentPreferences()
            var primaryCity = dao.getWidgetPrimaryCity()
                ?: dao.getCityById(prefs.activeCityId)
                ?: getActiveOrPrimaryCity()
                ?: return@withContext null to prefs

            primaryCity = healCurrentLocationIfNeeded(primaryCity)

            if (forceNetwork) {
                val fresh = fetchAndCacheWeather(primaryCity, prefs.weatherModel).getOrNull()
                if (fresh != null) return@withContext fresh to prefs
            }
            val cached = getCachedSnapshot(primaryCity.id)
            cached to prefs
        }

    suspend fun searchCities(query: String): List<GeocodingCity> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@withContext emptyList()

        val looksLikePinOrPostal = Regex("""^[0-9]{4,6}$|^[A-Za-z0-9]{3,4}\s?[A-Za-z0-9]{2,4}$""").matches(trimmed) &&
            trimmed.any { it.isDigit() }
        val isIndianSixDigitPin = Regex("""^\d{6}$""").matches(trimmed)

        coroutineScope {
            val nominatimFreeDeferred = async {
                runCatching {
                    OpenMeteoClient.nominatimService.searchFreeform(query = trimmed)
                }.getOrDefault(emptyList())
            }
            val openMeteoDeferred = async {
                runCatching {
                    OpenMeteoClient.geocodingService.searchCities(query = trimmed).results.orEmpty()
                }.getOrDefault(emptyList())
            }
            val nominatimPostalDeferred = async {
                if (looksLikePinOrPostal) {
                    runCatching {
                        OpenMeteoClient.nominatimService.searchPostalCode(postalCode = trimmed)
                    }.getOrDefault(emptyList())
                } else emptyList()
            }
            val indiaPinDeferred = async {
                if (isIndianSixDigitPin) {
                    runCatching {
                        val responses = OpenMeteoClient.indiaPinCodeService.lookupPinCode(trimmed)
                        val offices = responses.firstOrNull()?.postOffice.orEmpty()
                        if (offices.isEmpty()) return@runCatching emptyList<GeocodingCity>()
                        // Anchor coordinates from Nominatim for the PIN or district+state
                        val firstOffice = offices.first()
                        val block = firstOffice.block?.trim()?.takeIf { it.isNotBlank() && !it.equals("NA", ignoreCase = true) }.orEmpty()
                        val district = firstOffice.district.orEmpty()
                        val state = firstOffice.state.orEmpty()
                        val pinCoords = runCatching {
                            OpenMeteoClient.nominatimService.searchPostalCode(
                                postalCode = trimmed,
                                limit = 3
                            )
                        }.getOrDefault(emptyList()).firstOrNull()
                            ?: runCatching {
                                OpenMeteoClient.nominatimService.searchFreeform(
                                    query = "$trimmed, $district, $state, India",
                                    limit = 3
                                )
                            }.getOrDefault(emptyList()).firstOrNull()
                            ?: if (block.isNotBlank()) {
                                runCatching {
                                    OpenMeteoClient.nominatimService.searchFreeform(
                                        query = "$block, $district, $state, India",
                                        limit = 2
                                    )
                                }.getOrDefault(emptyList()).firstOrNull()
                            } else {
                                null
                            }
                            ?: runCatching {
                                OpenMeteoClient.nominatimService.searchFreeform(
                                    query = "$district, $state, India",
                                    limit = 2
                                )
                            }.getOrDefault(emptyList()).firstOrNull()

                        val baseLat = pinCoords?.lat?.toDoubleOrNull()
                        val baseLon = pinCoords?.lon?.toDoubleOrNull()
                        if (baseLat == null || baseLon == null) return@runCatching emptyList<GeocodingCity>()

                        offices.take(20).mapNotNull { po ->
                            val officeName = po.name?.trim().orEmpty()
                            if (officeName.isBlank()) return@mapNotNull null
                            val regionLabel = listOf(po.district, po.state)
                                .mapNotNull { it?.trim()?.takeIf { s -> s.isNotBlank() } }
                                .distinct()
                                .joinToString(", ")
                            GeocodingCity(
                                name = officeName,
                                region = regionLabel,
                                country = po.country ?: "India",
                                latitude = baseLat,
                                longitude = baseLon,
                                postalCode = po.pincode ?: trimmed,
                                localityType = "PIN $trimmed"
                            )
                        }
                    }.getOrDefault(emptyList())
                } else emptyList()
            }

            val combined = mutableListOf<GeocodingCity>()

            // 1. Dedicated PIN code results first when searching a PIN code
            combined.addAll(indiaPinDeferred.await())

            // 2. Nominatim Postal results (US ZIP, UK, EU, IN, Global postal codes)
            nominatimPostalDeferred.await().mapNotNullTo(combined) { mapNominatimResult(it, trimmed) }

            // 3. Nominatim Freeform results (villages, towns, neighborhoods, districts, cities)
            nominatimFreeDeferred.await().mapNotNullTo(combined) { mapNominatimResult(it, "") }

            // 4. Open-Meteo global cities & towns
            openMeteoDeferred.await().mapNotNullTo(combined) { item ->
                val name = item.name ?: return@mapNotNullTo null
                val lat = item.latitude ?: return@mapNotNullTo null
                val lon = item.longitude ?: return@mapNotNullTo null
                val regionText = listOfNotNull(
                    item.admin2?.takeIf { it.isNotBlank() && !it.equals(name, ignoreCase = true) },
                    item.admin1?.takeIf { it.isNotBlank() }
                ).distinct().joinToString(", ")
                GeocodingCity(
                    name = name,
                    region = regionText,
                    country = item.country.orEmpty(),
                    latitude = lat,
                    longitude = lon,
                    postalCode = item.postcodes?.firstOrNull().orEmpty(),
                    localityType = "City"
                )
            }

            // Smart deduplication preserving richest metadata (postal code & region)
            val deduped = mutableListOf<GeocodingCity>()
            for (candidate in combined) {
                val duplicate = deduped.any { existing ->
                    existing.name.equals(candidate.name, ignoreCase = true) &&
                        kotlin.math.abs(existing.latitude - candidate.latitude) < 0.08 &&
                        kotlin.math.abs(existing.longitude - candidate.longitude) < 0.08
                }
                if (!duplicate) {
                    deduped.add(candidate)
                }
                if (deduped.size >= 24) break
            }
            deduped
        }
    }

    private fun mapNominatimResult(
        item: com.example.data.remote.NominatimResultDto,
        fallbackPostal: String
    ): GeocodingCity? {
        val lat = item.lat?.toDoubleOrNull() ?: return null
        val lon = item.lon?.toDoubleOrNull() ?: return null
        val addr = item.address
        val primaryName = listOfNotNull(
            addr?.village,
            addr?.hamlet,
            addr?.suburb,
            addr?.neighbourhood,
            addr?.town,
            addr?.city,
            addr?.municipality,
            item.name,
            item.displayName?.substringBefore(',')
        ).firstOrNull { it.isNotBlank() }?.trim() ?: return null

        val stateText = addr?.state.orEmpty()
        val districtText = (addr?.stateDistrict ?: addr?.county).orEmpty()
            .takeIf { it.isNotBlank() && !it.equals(primaryName, ignoreCase = true) && !it.equals(stateText, ignoreCase = true) }
        val regionText = listOfNotNull(districtText, stateText.takeIf { it.isNotBlank() })
            .distinct()
            .joinToString(", ")
        val postal = addr?.postcode?.takeIf { it.isNotBlank() } ?: fallbackPostal
        val typeLabel = item.addresstype?.replaceFirstChar { it.uppercase() }
            ?.replace("_", " ")
            .orEmpty()

        return GeocodingCity(
            name = primaryName,
            region = regionText,
            country = addr?.country.orEmpty(),
            latitude = lat,
            longitude = lon,
            postalCode = postal,
            localityType = typeLabel
        )
    }

    suspend fun addAndSelectCity(geo: GeocodingCity, setAsWidgetPrimary: Boolean = false): SavedCityEntity =
        withContext(Dispatchers.IO) {
            val all = dao.getAllCities()
            val existing = all.firstOrNull {
                kotlin.math.abs(it.latitude - geo.latitude) < 0.05 &&
                    kotlin.math.abs(it.longitude - geo.longitude) < 0.05 &&
                    !it.isCurrentLocation
            }
            val cityId = if (existing != null) {
                existing.id
            } else {
                dao.upsertCity(
                    SavedCityEntity(
                        name = geo.name,
                        region = geo.region,
                        country = geo.country,
                        latitude = geo.latitude,
                        longitude = geo.longitude,
                        isCurrentLocation = false,
                        isWidgetPrimary = setAsWidgetPrimary || all.isEmpty(),
                        sortOrder = all.size
                    )
                )
            }
            if (setAsWidgetPrimary) {
                dao.clearWidgetPrimary()
                dao.markWidgetPrimary(cityId)
            }
            preferencesManager.setActiveCityId(cityId)
            dao.getCityById(cityId)!!
        }

    suspend fun updateGpsLocationCity(): SavedCityEntity? = withContext(Dispatchers.IO) {
        val resolved = locationHelper.getCurrentLocation() ?: return@withContext null
        val existingGps = dao.getCurrentLocationCity()
        val movedSignificantly = existingGps != null && (
            kotlin.math.abs(existingGps.latitude - resolved.latitude) > 0.01 ||
                kotlin.math.abs(existingGps.longitude - resolved.longitude) > 0.01 ||
                !existingGps.name.equals(resolved.cityName, ignoreCase = true)
            )
        val entity = SavedCityEntity(
            id = existingGps?.id ?: 0L,
            name = resolved.cityName,
            region = resolved.region,
            country = resolved.country,
            latitude = resolved.latitude,
            longitude = resolved.longitude,
            isCurrentLocation = true,
            isWidgetPrimary = true,
            isSaved = existingGps?.isSaved ?: false,
            sortOrder = -1
        )
        dao.clearWidgetPrimary()
        val savedId = dao.upsertCity(entity)
        if (movedSignificantly) {
            dao.deleteCachedWeather(savedId)
        }
        dao.markWidgetPrimary(savedId)
        preferencesManager.setActiveCityId(savedId)
        dao.getCityById(savedId)
    }

    suspend fun healCurrentLocationIfNeeded(city: SavedCityEntity): SavedCityEntity = withContext(Dispatchers.IO) {
        if (!city.isCurrentLocation) return@withContext city
        if (!LocationHelper.isPlaceholderLocationName(city.name)) {
            return@withContext city
        }
        val (resolvedName, resolvedRegion, resolvedCountry) =
            locationHelper.reverseGeocodeNearestLocality(city.latitude, city.longitude)
        if (LocationHelper.isPlaceholderLocationName(resolvedName)) {
            return@withContext city
        }
        val updated = city.copy(
            name = resolvedName,
            region = resolvedRegion.ifBlank { city.region },
            country = resolvedCountry.ifBlank { city.country }
        )
        dao.upsertCity(updated)
        dao.deleteCachedWeather(city.id)
        updated
    }

    suspend fun selectCity(cityId: Long) = withContext(Dispatchers.IO) {
        preferencesManager.setActiveCityId(cityId)
    }

    suspend fun setWidgetPrimaryCity(cityId: Long) = withContext(Dispatchers.IO) {
        dao.clearWidgetPrimary()
        dao.markWidgetPrimary(cityId)
        preferencesManager.setActiveCityId(cityId)
    }

    suspend fun toggleCitySaved(cityId: Long): Boolean = withContext(Dispatchers.IO) {
        val current = dao.getCityById(cityId) ?: return@withContext false
        val newSaved = !current.isSaved
        dao.setCitySaved(cityId, newSaved)
        newSaved
    }

    suspend fun deleteCity(cityId: Long): Boolean = withContext(Dispatchers.IO) {
        val all = dao.getAllCities()
        val target = all.firstOrNull { it.id == cityId } ?: return@withContext false
        dao.deleteCity(cityId)
        dao.deleteCachedWeather(cityId)
        val remaining = dao.getAllCities()
        val fallback = remaining.firstOrNull() ?: return@withContext true
        if (target.isWidgetPrimary) {
            dao.markWidgetPrimary(fallback.id)
        }
        val activeId = preferencesManager.getCurrentPreferences().activeCityId
        if (activeId == cityId) {
            preferencesManager.setActiveCityId(fallback.id)
        }
        true
    }

    suspend fun setWeatherModel(model: WeatherModelOption) = preferencesManager.setWeatherModel(model)
    suspend fun setUnitMode(mode: UnitDisplayMode) = preferencesManager.setUnitMode(mode)
    suspend fun setUse24HourClock(use24h: Boolean) = preferencesManager.setUse24HourClock(use24h)
    suspend fun setGlassOpacity(opacity: Float) = preferencesManager.setGlassOpacity(opacity)
    suspend fun setGlassTint(tint: GlassTintPreset) = preferencesManager.setGlassTint(tint)
    suspend fun setThemeMode(mode: com.example.model.AppThemeMode) = preferencesManager.setThemeMode(mode)
    suspend fun setDynamicWeatherAppearance(enabled: Boolean) =
        preferencesManager.setDynamicWeatherAppearance(enabled)
    suspend fun setRefreshInterval(interval: com.example.model.WidgetRefreshInterval) =
        preferencesManager.setRefreshInterval(interval)
    suspend fun setExtremeAlertsEnabled(enabled: Boolean) =
        preferencesManager.setExtremeAlertsEnabled(enabled)
    suspend fun setDailyNotificationEnabled(enabled: Boolean) =
        preferencesManager.setDailyNotificationEnabled(enabled)
    suspend fun setDailyNotificationTime(hour: Int, minute: Int) =
        preferencesManager.setDailyNotificationTime(hour, minute)

    private fun parseSnapshot(json: String): WeatherSnapshot? =
        runCatching { snapshotAdapter.fromJson(json) }.getOrNull()

    private fun buildSnapshot(
        city: SavedCityEntity,
        forecast: ForecastResponseDto,
        aqi: AirQualityResponseDto?,
        model: WeatherModelOption
    ): WeatherSnapshot {
        val current = forecast.current
        val hourlyDto = forecast.hourly
        val dailyDto = forecast.daily

        val currentTimePrefix = current?.time?.take(13) // "yyyy-MM-ddTHH"
        val hourlyTimes = hourlyDto?.time.orEmpty()
        val startIndex = if (currentTimePrefix != null) {
            hourlyTimes.indexOfFirst { it.startsWith(currentTimePrefix) }.coerceAtLeast(0)
        } else {
            0
        }

        val aqiHourlyUvMap = buildMap {
            val times = aqi?.hourly?.time.orEmpty()
            val uvs = aqi?.hourly?.uvIndex.orEmpty()
            for (i in times.indices) {
                uvs.getOrNull(i)?.let { put(times[i], it) }
            }
        }

        fun mapHourlyAt(index: Int, markNow: Boolean): HourlyPoint {
            val iso = hourlyTimes[index]
            val temp = hourlyDto?.temperature2m?.getOrNull(index) ?: current?.temperature2m ?: 68.0
            val precip = hourlyDto?.precipitationProbability?.getOrNull(index) ?: 0
            val precipMm = (hourlyDto?.precipitation?.getOrNull(index) ?: 0.0).coerceAtLeast(0.0)
            val code = hourlyDto?.weatherCode?.getOrNull(index) ?: current?.weatherCode ?: 2
            val windMph = (hourlyDto?.windSpeed10m?.getOrNull(index) ?: current?.windSpeed10m ?: 0.0).coerceAtLeast(0.0)
            val windDeg = hourlyDto?.windDirection10m?.getOrNull(index) ?: current?.windDirection10m ?: 0
            val humidity = (hourlyDto?.relativeHumidity2m?.getOrNull(index) ?: current?.relativeHumidity2m ?: 50).coerceIn(0, 100)
            val isDay = (hourlyDto?.isDay?.getOrNull(index) ?: current?.isDay ?: 1) == 1
            val uv = hourlyDto?.uvIndex?.getOrNull(index) ?: aqiHourlyUvMap[iso] ?: 0.0
            return HourlyPoint(
                timeIso = iso,
                hourLabel = if (markNow) "Now" else WeatherFormatters.formatHourLabelFromIso(iso, false),
                tempF = temp,
                precipProbability = precip.coerceIn(0, 100),
                weatherCode = code,
                isDay = isDay,
                uvIndex = uv,
                precipMm = precipMm,
                windMph = windMph,
                windDirectionDeg = windDeg,
                humidityPercent = humidity
            )
        }

        val hourlyList = mutableListOf<HourlyPoint>()
        val endIndex = (startIndex + 24).coerceAtMost(hourlyTimes.size)
        for (i in startIndex until endIndex) {
            hourlyList.add(mapHourlyAt(i, markNow = i == startIndex))
        }

        val todayDatePrefix = current?.time?.take(10) ?: dailyDto?.time?.firstOrNull()
        val todayHourlyList = if (!todayDatePrefix.isNullOrBlank()) {
            hourlyTimes.indices
                .filter { hourlyTimes[it].startsWith(todayDatePrefix) }
                .map { idx -> mapHourlyAt(idx, markNow = idx == startIndex) }
        } else {
            hourlyList
        }

        val dayInputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dayShortFormat = SimpleDateFormat("EEE", Locale.getDefault())
        val dayFullFormat = SimpleDateFormat("EEEE", Locale.getDefault())
        val dayDateFormat = SimpleDateFormat("MMM d", Locale.getDefault())

        val dailyTimes = dailyDto?.time.orEmpty()
        val dailyList = dailyTimes.indices.map { idx ->
            val dateStr = dailyTimes[idx]
            val parsedDate = runCatching { dayInputFormat.parse(dateStr) }.getOrNull()
            val shortName = if (parsedDate != null) dayShortFormat.format(parsedDate) else "Day"
            val fullName = if (idx == 0) "Today" else if (parsedDate != null) dayFullFormat.format(parsedDate) else shortName
            val dateLabel = if (parsedDate != null) dayDateFormat.format(parsedDate) else dateStr.takeLast(5)
            DailyPoint(
                dateIso = dateStr,
                dayShort = shortName,
                dayFull = fullName,
                weatherCode = dailyDto?.weatherCode?.getOrNull(idx) ?: 2,
                highF = dailyDto?.temperature2mMax?.getOrNull(idx) ?: 72.0,
                lowF = dailyDto?.temperature2mMin?.getOrNull(idx) ?: 56.0,
                precipProbability = (dailyDto?.precipitationProbabilityMax?.getOrNull(idx) ?: 0).coerceIn(0, 100),
                windMaxMph = dailyDto?.windSpeed10mMax?.getOrNull(idx) ?: 8.0,
                uvMax = dailyDto?.uvIndexMax?.getOrNull(idx) ?: 5.0,
                sunriseIso = dailyDto?.sunrise?.getOrNull(idx).orEmpty(),
                sunsetIso = dailyDto?.sunset?.getOrNull(idx).orEmpty(),
                dateLabel = dateLabel
            )
        }

        val todayDaily = dailyList.firstOrNull()
        val currentUv = aqi?.current?.uvIndex
            ?: hourlyList.firstOrNull()?.uvIndex
            ?: todayDaily?.uvMax
            ?: 3.0

        val currentVisibilityMeters = hourlyDto?.visibility?.getOrNull(startIndex) ?: 16093.0
        val currentPrecipProb = hourlyList.firstOrNull()?.precipProbability
            ?: todayDaily?.precipProbability
            ?: 0

        val airQuality = AirQualityData(
            usAqi = aqi?.current?.usAqi ?: 34,
            europeanAqi = aqi?.current?.europeanAqi ?: 28,
            pm25 = aqi?.current?.pm25 ?: 6.4,
            pm10 = aqi?.current?.pm10 ?: 12.8,
            ozone = aqi?.current?.ozone ?: 54.0,
            no2 = aqi?.current?.nitrogenDioxide ?: 8.2,
            uvIndex = currentUv
        )

        return WeatherSnapshot(
            cityId = city.id,
            cityName = city.name,
            region = city.region,
            country = city.country,
            latitude = city.latitude,
            longitude = city.longitude,
            isCurrentLocation = city.isCurrentLocation,
            currentTempF = current?.temperature2m ?: 68.0,
            feelsLikeF = current?.apparentTemperature ?: current?.temperature2m ?: 68.0,
            highF = todayDaily?.highF ?: ((current?.temperature2m ?: 68.0) + 6.0),
            lowF = todayDaily?.lowF ?: ((current?.temperature2m ?: 68.0) - 8.0),
            humidityPercent = current?.relativeHumidity2m ?: 60,
            precipProbability = currentPrecipProb,
            windMph = current?.windSpeed10m ?: 8.0,
            windDirectionDeg = current?.windDirection10m ?: 270,
            pressureHpa = current?.surfacePressure ?: 1015.0,
            visibilityMiles = (currentVisibilityMeters / 1609.34).coerceIn(0.5, 30.0),
            weatherCode = current?.weatherCode ?: 2,
            isDay = (current?.isDay ?: 1) == 1,
            uvIndex = currentUv,
            sunriseIso = todayDaily?.sunriseIso.orEmpty(),
            sunsetIso = todayDaily?.sunsetIso.orEmpty(),
            airQuality = airQuality,
            hourly = hourlyList,
            daily = dailyList,
            modelUsedName = model.name,
            updatedAtMillis = System.currentTimeMillis(),
            todayHourly = todayHourlyList
        )
    }

    companion object {
        @Volatile
        private var INSTANCE: WeatherRepository? = null

        fun getInstance(context: Context): WeatherRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: WeatherRepository(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
