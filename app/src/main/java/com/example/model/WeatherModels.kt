package com.example.model

import com.squareup.moshi.JsonClass
import kotlin.math.roundToInt

enum class WeatherModelOption(
    val apiValue: String?,
    val displayName: String,
    val shortBadge: String,
    val provider: String,
    val resolution: String,
    val description: String
) {
    BEST_MATCH(
        apiValue = null,
        displayName = "Auto Best Match",
        shortBadge = "Best Match",
        provider = "Open-Meteo Seamless",
        resolution = "1–9 km",
        description = "Widest global & rural coverage — blends local and global weather models automatically"
    ),
    ECMWF_IFS(
        apiValue = "ecmwf_ifs025",
        displayName = "ECMWF IFS",
        shortBadge = "ECMWF",
        provider = "European Centre",
        resolution = "9 km Global",
        description = "Widely regarded as the most accurate global weather model"
    ),
    NOAA_GFS(
        apiValue = "gfs_seamless",
        displayName = "NOAA GFS",
        shortBadge = "NOAA GFS",
        provider = "US National Weather",
        resolution = "3–13 km",
        description = "Blends HRRR high-resolution US forecasts with global GFS"
    ),
    DWD_ICON(
        apiValue = "icon_seamless",
        displayName = "DWD ICON",
        shortBadge = "DWD ICON",
        provider = "German Weather Service",
        resolution = "2–11 km",
        description = "High-resolution ICON-D2 regional and global coverage"
    );

    companion object {
        fun fromName(name: String?): WeatherModelOption =
            entries.firstOrNull { it.name == name } ?: BEST_MATCH
    }
}

enum class UnitDisplayMode(val label: String, val subtitle: String) {
    DUAL_F_C("Dual (°F / °C)", "°F primary, °C secondary & mph"),
    DUAL_C_F("Dual (°C / °F)", "°C primary, °F secondary & km/h"),
    IMPERIAL("Imperial", "°F & mph only"),
    METRIC("Metric", "°C & km/h only");

    companion object {
        fun fromName(name: String?): UnitDisplayMode =
            entries.firstOrNull { it.name == name } ?: METRIC
    }
}

enum class AppThemeMode(val label: String) {
    SYSTEM("Auto"),
    LIGHT("Light"),
    DARK("Dark");

    companion object {
        fun fromName(name: String?): AppThemeMode =
            entries.firstOrNull { it.name == name } ?: DARK
    }
}

enum class GlassTintPreset(val label: String) {
    LIQUID_CRYSTAL("Liquid Glass"),
    WARM_DAWN("Warm Dawn"),
    DEEP_SLATE("Deep Slate"),
    CRISP_MIST("Crisp Mist");

    companion object {
        fun fromName(name: String?): GlassTintPreset =
            entries.firstOrNull { it.name == name } ?: LIQUID_CRYSTAL
    }
}

enum class WeatherConditionType {
    CLEAR_DAY,
    CLEAR_NIGHT,
    PARTLY_CLOUDY_DAY,
    PARTLY_CLOUDY_NIGHT,
    OVERCAST,
    FOG,
    SHOWERS_SUN,
    DRIZZLE,
    RAIN,
    SNOW,
    THUNDERSTORM
}

enum class WidgetRefreshInterval(
    val label: String,
    val shortLabel: String,
    val intervalMinutes: Long
) {
    MANUAL("Manual only", "Manual", 0L),
    MIN_15("Every 15 min", "15m", 15L),
    MIN_30("Every 30 min", "30m", 30L),
    HOUR_1("Every 1 hour", "1h", 60L),
    HOUR_3("Every 3 hours", "3h", 180L),
    HOUR_6("Every 6 hours", "6h", 360L);

    companion object {
        fun fromName(name: String?): WidgetRefreshInterval =
            entries.firstOrNull { it.name == name } ?: MIN_30
    }
}

data class WidgetPreferences(
    val weatherModel: WeatherModelOption = WeatherModelOption.BEST_MATCH,
    val unitMode: UnitDisplayMode = UnitDisplayMode.METRIC,
    val use24HourClock: Boolean = false,
    val glassOpacity: Float = 0.24f,
    val glassTint: GlassTintPreset = GlassTintPreset.LIQUID_CRYSTAL,
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val dynamicWeatherAppearance: Boolean = true,
    val activeCityId: Long = 1L,
    val refreshInterval: WidgetRefreshInterval = WidgetRefreshInterval.MIN_30,
    val extremeAlertsEnabled: Boolean = true,
    val dailyNotificationEnabled: Boolean = true,
    val dailyNotificationHour: Int = 8,
    val dailyNotificationMinute: Int = 0
)

@JsonClass(generateAdapter = true)
data class HourlyPoint(
    val timeIso: String,
    val hourLabel: String,
    val tempF: Double,
    val precipProbability: Int,
    val weatherCode: Int,
    val isDay: Boolean,
    val uvIndex: Double,
    val precipMm: Double = 0.0,
    val windMph: Double = 0.0,
    val windDirectionDeg: Int = 0,
    val humidityPercent: Int = 0
)

@JsonClass(generateAdapter = true)
data class DailyPoint(
    val dateIso: String,
    val dayShort: String,
    val dayFull: String,
    val weatherCode: Int,
    val highF: Double,
    val lowF: Double,
    val precipProbability: Int,
    val windMaxMph: Double,
    val uvMax: Double,
    val sunriseIso: String,
    val sunsetIso: String,
    val dateLabel: String = ""
)

@JsonClass(generateAdapter = true)
data class AirQualityData(
    val usAqi: Int,
    val europeanAqi: Int,
    val pm25: Double,
    val pm10: Double,
    val ozone: Double,
    val no2: Double,
    val uvIndex: Double
)

@JsonClass(generateAdapter = true)
data class WeatherSnapshot(
    val cityId: Long,
    val cityName: String,
    val region: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val isCurrentLocation: Boolean,
    val currentTempF: Double,
    val feelsLikeF: Double,
    val highF: Double,
    val lowF: Double,
    val humidityPercent: Int,
    val precipProbability: Int,
    val windMph: Double,
    val windDirectionDeg: Int,
    val pressureHpa: Double,
    val visibilityMiles: Double,
    val weatherCode: Int,
    val isDay: Boolean,
    val uvIndex: Double,
    val sunriseIso: String,
    val sunsetIso: String,
    val airQuality: AirQualityData,
    val hourly: List<HourlyPoint>,
    val daily: List<DailyPoint>,
    val modelUsedName: String,
    val updatedAtMillis: Long,
    val todayHourly: List<HourlyPoint> = emptyList()
) {
    val displayLocation: String
        get() = if (region.isNotBlank() && region != cityName) "$cityName, $region" else if (country.isNotBlank()) "$cityName, $country" else cityName

    val conditionType: WeatherConditionType
        get() = WeatherFormatters.mapWmoToCondition(weatherCode, isDay, precipProbability)

    val conditionLabel: String
        get() = WeatherFormatters.wmoLabel(weatherCode)

    val todaySummary: String
        get() = WeatherFormatters.buildTodaySummary(weatherCode, windMph, precipProbability)

    val isWindy: Boolean
        get() = windMph >= 12.0

    val dynamicReportBadge: String
        get() = when {
            conditionType == WeatherConditionType.THUNDERSTORM -> "Live • Storm Activity"
            conditionType == WeatherConditionType.SNOW -> "Live • Snowfall"
            conditionType == WeatherConditionType.RAIN -> "Live • Active Rain"
            conditionType == WeatherConditionType.DRIZZLE -> "Live • Light Drizzle"
            conditionType == WeatherConditionType.SHOWERS_SUN -> "Live • Passing Showers"
            isWindy -> "Live • Windy Gusts"
            conditionType == WeatherConditionType.CLEAR_DAY -> "Live • Bright & Clear"
            conditionType == WeatherConditionType.CLEAR_NIGHT -> "Live • Clear Starlight"
            conditionType == WeatherConditionType.PARTLY_CLOUDY_DAY -> "Live • Sun & Clouds"
            conditionType == WeatherConditionType.PARTLY_CLOUDY_NIGHT -> "Live • Calm Night"
            conditionType == WeatherConditionType.OVERCAST -> "Live • Cloud Cover"
            else -> "Live • Misty Air"
        }

    val modelOption: WeatherModelOption
        get() = WeatherModelOption.fromName(modelUsedName)
}

data class GeocodingCity(
    val name: String,
    val region: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val postalCode: String = "",
    val localityType: String = ""
) {
    val subtitle: String
        get() = listOf(region, country).filter { it.isNotBlank() }.joinToString(", ")
}

object WeatherFormatters {

    fun fahrenheitToCelsius(f: Double): Double = (f - 32.0) * 5.0 / 9.0

    fun mphToKmh(mph: Double): Double = mph * 1.60934

    fun formatPrimaryTemp(tempF: Double, mode: UnitDisplayMode): String {
        return when (mode) {
            UnitDisplayMode.DUAL_F_C, UnitDisplayMode.IMPERIAL -> "${tempF.roundToInt()}°F"
            UnitDisplayMode.DUAL_C_F, UnitDisplayMode.METRIC -> "${fahrenheitToCelsius(tempF).roundToInt()}°C"
        }
    }

    fun formatCompactTemp(tempF: Double, mode: UnitDisplayMode): String {
        return when (mode) {
            UnitDisplayMode.DUAL_F_C, UnitDisplayMode.IMPERIAL -> "${tempF.roundToInt()}°"
            UnitDisplayMode.DUAL_C_F, UnitDisplayMode.METRIC -> "${fahrenheitToCelsius(tempF).roundToInt()}°"
        }
    }

    fun formatSecondaryTemp(tempF: Double, mode: UnitDisplayMode): String? {
        return when (mode) {
            UnitDisplayMode.DUAL_F_C -> "${fahrenheitToCelsius(tempF).roundToInt()}°C"
            UnitDisplayMode.DUAL_C_F -> "${tempF.roundToInt()}°F"
            UnitDisplayMode.IMPERIAL, UnitDisplayMode.METRIC -> null
        }
    }

    fun formatWind(mph: Double, mode: UnitDisplayMode): String {
        return when (mode) {
            UnitDisplayMode.DUAL_F_C, UnitDisplayMode.IMPERIAL -> "${mph.roundToInt()} mph"
            UnitDisplayMode.DUAL_C_F, UnitDisplayMode.METRIC -> "${mphToKmh(mph).roundToInt()} km/h"
        }
    }

    fun formatRelativeUpdated(updatedAtMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
        val diffMinutes = ((nowMillis - updatedAtMillis) / 60_000L).coerceAtLeast(0L)
        return when {
            diffMinutes < 1L -> "Updated just now"
            diffMinutes < 60L -> "Updated ${diffMinutes}m ago"
            diffMinutes < 1440L -> "Updated ${diffMinutes / 60L}h ago"
            else -> "Updated ${diffMinutes / 1440L}d ago"
        }
    }

    fun formatClockFromIso(iso: String, use24h: Boolean): String {
        // Expected format "2026-12-15T06:52"
        val timePart = iso.substringAfter('T', "")
        if (timePart.length < 5) return "--:--"
        val hour = timePart.substring(0, 2).toIntOrNull() ?: return timePart.take(5)
        val minute = timePart.substring(3, 5).toIntOrNull() ?: 0
        return if (use24h) {
            String.format("%02d:%02d", hour, minute)
        } else {
            val suffix = if (hour >= 12) "PM" else "AM"
            val h12 = when {
                hour == 0 -> 12
                hour > 12 -> hour - 12
                else -> hour
            }
            String.format("%d:%02d %s", h12, minute, suffix)
        }
    }

    fun formatHourLabelFromIso(iso: String, use24h: Boolean): String {
        val timePart = iso.substringAfter('T', "")
        val hour = timePart.take(2).toIntOrNull() ?: return ""
        return if (use24h) {
            String.format("%02d:00", hour)
        } else {
            val suffix = if (hour >= 12) "PM" else "AM"
            val h12 = when {
                hour == 0 -> 12
                hour > 12 -> hour - 12
                else -> hour
            }
            "$h12 $suffix"
        }
    }

    fun windCardinal(degrees: Int): String {
        val dirs = arrayOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
        val index = (((degrees % 360) + 360) % 360 + 22) / 45 % 8
        return dirs[index]
    }

    fun aqiCategory(usAqi: Int): String = when {
        usAqi <= 50 -> "Good"
        usAqi <= 100 -> "Moderate"
        usAqi <= 150 -> "Sensitive"
        usAqi <= 200 -> "Unhealthy"
        usAqi <= 300 -> "Very Unhealthy"
        else -> "Hazardous"
    }

    fun uvCategory(uv: Double): String = when {
        uv < 3.0 -> "Low"
        uv < 6.0 -> "Moderate"
        uv < 8.0 -> "High"
        uv < 11.0 -> "Very High"
        else -> "Extreme"
    }

    fun wmoLabel(code: Int): String = when (code) {
        0 -> "Clear Sky"
        1 -> "Mostly Clear"
        2 -> "Partly Cloudy"
        3 -> "Overcast"
        45, 48 -> "Foggy"
        51, 53, 55 -> "Light Drizzle"
        56, 57 -> "Freezing Drizzle"
        61 -> "Light Rain"
        63 -> "Moderate Rain"
        65 -> "Heavy Rain"
        66, 67 -> "Freezing Rain"
        71, 73, 75, 77 -> "Snowfall"
        80, 81, 82 -> "Rain Showers"
        85, 86 -> "Snow Showers"
        95 -> "Thunderstorm"
        96, 99 -> "Severe Storm"
        else -> "Partly Cloudy"
    }

    fun mapWmoToCondition(code: Int, isDay: Boolean, precipProb: Int = 0): WeatherConditionType = when (code) {
        0 -> if (isDay) WeatherConditionType.CLEAR_DAY else WeatherConditionType.CLEAR_NIGHT
        1, 2 -> when {
            isDay && precipProb >= 30 -> WeatherConditionType.SHOWERS_SUN
            isDay -> WeatherConditionType.PARTLY_CLOUDY_DAY
            else -> WeatherConditionType.PARTLY_CLOUDY_NIGHT
        }
        3 -> WeatherConditionType.OVERCAST
        45, 48 -> WeatherConditionType.FOG
        51, 53, 55, 56, 57 -> if (isDay) WeatherConditionType.SHOWERS_SUN else WeatherConditionType.DRIZZLE
        61, 63, 65, 66, 67 -> WeatherConditionType.RAIN
        80, 81, 82 -> if (isDay) WeatherConditionType.SHOWERS_SUN else WeatherConditionType.RAIN
        71, 73, 75, 77, 85, 86 -> WeatherConditionType.SNOW
        95, 96, 99 -> WeatherConditionType.THUNDERSTORM
        else -> if (isDay) WeatherConditionType.PARTLY_CLOUDY_DAY else WeatherConditionType.PARTLY_CLOUDY_NIGHT
    }

    fun buildTodaySummary(code: Int, windMph: Double, precipProb: Int): String {
        val breeze = when {
            windMph < 5.0 -> "calm winds"
            windMph < 13.0 -> "light breeze"
            windMph < 22.0 -> "moderate breeze"
            else -> "gusty winds"
        }
        return when (code) {
            0 -> "Clear skies with $breeze"
            1, 2 -> if (precipProb >= 30) "Sunny intervals with passing showers" else "Sunny intervals with $breeze"
            3 -> "Cloudy skies with $breeze"
            45, 48 -> "Misty conditions with low visibility"
            51, 53, 55, 80, 81, 82 -> "Scattered showers and $breeze"
            61, 63, 65 -> "Steady rainfall with $breeze"
            71, 73, 75, 77, 85, 86 -> "Snowy periods with chilly air"
            95, 96, 99 -> "Stormy conditions — stay weather-aware"
            else -> "Partly cloudy with $breeze"
        }
    }
}
