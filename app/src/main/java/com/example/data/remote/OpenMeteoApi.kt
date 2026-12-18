package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class ForecastResponseDto(
    val latitude: Double?,
    val longitude: Double?,
    val timezone: String?,
    val current: CurrentWeatherDto?,
    val hourly: HourlyWeatherDto?,
    val daily: DailyWeatherDto?
)

@JsonClass(generateAdapter = true)
data class CurrentWeatherDto(
    val time: String?,
    @Json(name = "temperature_2m") val temperature2m: Double?,
    @Json(name = "relative_humidity_2m") val relativeHumidity2m: Int?,
    @Json(name = "apparent_temperature") val apparentTemperature: Double?,
    @Json(name = "is_day") val isDay: Int?,
    val precipitation: Double?,
    @Json(name = "weather_code") val weatherCode: Int?,
    @Json(name = "wind_speed_10m") val windSpeed10m: Double?,
    @Json(name = "wind_direction_10m") val windDirection10m: Int?,
    @Json(name = "surface_pressure") val surfacePressure: Double?
)

@JsonClass(generateAdapter = true)
data class HourlyWeatherDto(
    val time: List<String>?,
    @Json(name = "temperature_2m") val temperature2m: List<Double?>?,
    @Json(name = "precipitation_probability") val precipitationProbability: List<Int?>?,
    val precipitation: List<Double?>?,
    @Json(name = "weather_code") val weatherCode: List<Int?>?,
    @Json(name = "wind_speed_10m") val windSpeed10m: List<Double?>?,
    @Json(name = "wind_direction_10m") val windDirection10m: List<Int?>?,
    @Json(name = "relative_humidity_2m") val relativeHumidity2m: List<Int?>?,
    @Json(name = "uv_index") val uvIndex: List<Double?>?,
    val visibility: List<Double?>?,
    @Json(name = "is_day") val isDay: List<Int?>?
)

@JsonClass(generateAdapter = true)
data class DailyWeatherDto(
    val time: List<String>?,
    @Json(name = "weather_code") val weatherCode: List<Int?>?,
    @Json(name = "temperature_2m_max") val temperature2mMax: List<Double?>?,
    @Json(name = "temperature_2m_min") val temperature2mMin: List<Double?>?,
    val sunrise: List<String>?,
    val sunset: List<String>?,
    @Json(name = "uv_index_max") val uvIndexMax: List<Double?>?,
    @Json(name = "precipitation_probability_max") val precipitationProbabilityMax: List<Int?>?,
    @Json(name = "wind_speed_10m_max") val windSpeed10mMax: List<Double?>?
)

@JsonClass(generateAdapter = true)
data class AirQualityResponseDto(
    val current: CurrentAirQualityDto?,
    val hourly: HourlyAirQualityDto?
)

@JsonClass(generateAdapter = true)
data class CurrentAirQualityDto(
    @Json(name = "us_aqi") val usAqi: Int?,
    @Json(name = "european_aqi") val europeanAqi: Int?,
    val pm10: Double?,
    @Json(name = "pm2_5") val pm25: Double?,
    val ozone: Double?,
    @Json(name = "nitrogen_dioxide") val nitrogenDioxide: Double?,
    @Json(name = "uv_index") val uvIndex: Double?
)

@JsonClass(generateAdapter = true)
data class HourlyAirQualityDto(
    val time: List<String>?,
    @Json(name = "uv_index") val uvIndex: List<Double?>?
)

@JsonClass(generateAdapter = true)
data class GeocodingResponseDto(
    val results: List<GeocodingResultDto>?
)

@JsonClass(generateAdapter = true)
data class GeocodingResultDto(
    val id: Long?,
    val name: String?,
    val latitude: Double?,
    val longitude: Double?,
    val country: String?,
    @Json(name = "country_code") val countryCode: String?,
    val admin1: String?,
    val admin2: String?,
    val postcodes: List<String>?
)

// OpenStreetMap Nominatim Global Geocoder (villages, towns, suburbs, cities & global postal/PIN codes)
@JsonClass(generateAdapter = true)
data class NominatimAddressDto(
    val village: String?,
    val hamlet: String?,
    @Json(name = "isolated_dwelling") val isolatedDwelling: String? = null,
    val suburb: String?,
    val neighbourhood: String?,
    val quarter: String? = null,
    val residential: String? = null,
    val town: String?,
    val city: String?,
    @Json(name = "city_district") val cityDistrict: String? = null,
    val municipality: String?,
    val county: String?,
    @Json(name = "state_district") val stateDistrict: String?,
    val state: String?,
    val country: String?,
    @Json(name = "country_code") val countryCode: String?,
    val postcode: String?
)

@JsonClass(generateAdapter = true)
data class NominatimResultDto(
    val lat: String?,
    val lon: String?,
    val name: String?,
    @Json(name = "display_name") val displayName: String?,
    val addresstype: String?,
    val address: NominatimAddressDto?
)

// India Post PIN Code Directory (resolves every 6-digit Indian PIN code to villages/towns/districts)
@JsonClass(generateAdapter = true)
data class IndiaPinCodeResponseDto(
    @Json(name = "Status") val status: String?,
    @Json(name = "PostOffice") val postOffice: List<IndiaPostOfficeDto>?
)

@JsonClass(generateAdapter = true)
data class IndiaPostOfficeDto(
    @Json(name = "Name") val name: String?,
    @Json(name = "BranchType") val branchType: String? = null,
    @Json(name = "Block") val block: String?,
    @Json(name = "District") val district: String?,
    @Json(name = "State") val state: String?,
    @Json(name = "Country") val country: String?,
    @Json(name = "Pincode") val pincode: String?
)

// Photon (Komoot OpenStreetMap reverse geocoder — fast nearest settlements without Nominatim rate blocks)
@JsonClass(generateAdapter = true)
data class PhotonResponseDto(
    val features: List<PhotonFeatureDto>?
)

@JsonClass(generateAdapter = true)
data class PhotonFeatureDto(
    val properties: PhotonPropertiesDto?
)

@JsonClass(generateAdapter = true)
data class PhotonPropertiesDto(
    val name: String?,
    @Json(name = "osm_key") val osmKey: String?,
    @Json(name = "osm_value") val osmValue: String?,
    val locality: String?,
    val district: String?,
    val city: String?,
    val county: String?,
    val state: String?,
    val country: String?,
    val countrycode: String?,
    val postcode: String?
)

// BigDataCloud Client Reverse Geocoder (global CDN, no API key required)
@JsonClass(generateAdapter = true)
data class BigDataCloudResponseDto(
    val locality: String?,
    val city: String?,
    val principalSubdivision: String?,
    val countryName: String?,
    val countryCode: String?,
    val postcode: String?,
    val localityInfo: BigDataCloudLocalityInfoDto?
)

@JsonClass(generateAdapter = true)
data class BigDataCloudLocalityInfoDto(
    val administrative: List<BigDataCloudAdminDto>?
)

@JsonClass(generateAdapter = true)
data class BigDataCloudAdminDto(
    val name: String?,
    val adminLevel: Int?
)

interface OpenMeteoForecastService {
    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,apparent_temperature,is_day,precipitation,weather_code,wind_speed_10m,wind_direction_10m,surface_pressure",
        @Query("hourly") hourly: String = "temperature_2m,precipitation_probability,precipitation,weather_code,wind_speed_10m,wind_direction_10m,relative_humidity_2m,visibility,is_day",
        @Query("daily") daily: String = "weather_code,temperature_2m_max,temperature_2m_min,sunrise,sunset,uv_index_max,precipitation_probability_max,wind_speed_10m_max",
        @Query("temperature_unit") temperatureUnit: String = "fahrenheit",
        @Query("wind_speed_unit") windSpeedUnit: String = "mph",
        @Query("precipitation_unit") precipitationUnit: String = "mm",
        @Query("timezone") timezone: String = "auto",
        @Query("forecast_days") forecastDays: Int = 10,
        @Query("models") models: String? = null
    ): ForecastResponseDto
}

interface OpenMeteoAirQualityService {
    @GET("v1/air-quality")
    suspend fun getAirQuality(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "us_aqi,european_aqi,pm10,pm2_5,ozone,nitrogen_dioxide,uv_index",
        @Query("hourly") hourly: String = "uv_index",
        @Query("timezone") timezone: String = "auto",
        @Query("forecast_days") forecastDays: Int = 2
    ): AirQualityResponseDto
}

interface OpenMeteoGeocodingService {
    @GET("v1/search")
    suspend fun searchCities(
        @Query("name") query: String,
        @Query("count") count: Int = 15,
        @Query("language") language: String = "en",
        @Query("format") format: String = "json"
    ): GeocodingResponseDto
}

interface NominatimGeocodingService {
    @GET("search")
    suspend fun searchFreeform(
        @Query("q") query: String,
        @Query("format") format: String = "jsonv2",
        @Query("addressdetails") addressDetails: Int = 1,
        @Query("limit") limit: Int = 12,
        @Query("accept-language") language: String = "en"
    ): List<NominatimResultDto>

    @GET("search")
    suspend fun searchPostalCode(
        @Query("postalcode") postalCode: String,
        @Query("format") format: String = "jsonv2",
        @Query("addressdetails") addressDetails: Int = 1,
        @Query("limit") limit: Int = 10,
        @Query("accept-language") language: String = "en"
    ): List<NominatimResultDto>

    @GET("reverse")
    suspend fun reverseGeocode(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("zoom") zoom: Int = 18,
        @Query("format") format: String = "jsonv2",
        @Query("addressdetails") addressDetails: Int = 1,
        @Query("accept-language") language: String = "en"
    ): NominatimResultDto
}

interface IndiaPinCodeService {
    @GET("pincode/{pincode}")
    suspend fun lookupPinCode(
        @Path("pincode") pincode: String
    ): List<IndiaPinCodeResponseDto>
}

interface PhotonGeocodingService {
    @GET("reverse")
    suspend fun reverseGeocode(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("limit") limit: Int = 8,
        @Query("radius") radiusKm: Int = 25,
        @Query("lang") language: String = "en"
    ): PhotonResponseDto
}

interface BigDataCloudGeocodingService {
    @GET("data/reverse-geocode-client")
    suspend fun reverseGeocode(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("localityLanguage") language: String = "en"
    ): BigDataCloudResponseDto
}

object OpenMeteoClient {
    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                    .header("User-Agent", "AetherWeatherAndroid/1.0 (Weather Forecast Client)")
                    .build()
                chain.proceed(req)
            }
            .build()
    }

    private fun buildRetrofit(baseUrl: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()

    val forecastService: OpenMeteoForecastService by lazy {
        buildRetrofit("https://api.open-meteo.com/").create(OpenMeteoForecastService::class.java)
    }

    val airQualityService: OpenMeteoAirQualityService by lazy {
        buildRetrofit("https://air-quality-api.open-meteo.com/").create(OpenMeteoAirQualityService::class.java)
    }

    val geocodingService: OpenMeteoGeocodingService by lazy {
        buildRetrofit("https://geocoding-api.open-meteo.com/").create(OpenMeteoGeocodingService::class.java)
    }

    val nominatimService: NominatimGeocodingService by lazy {
        buildRetrofit("https://nominatim.openstreetmap.org/").create(NominatimGeocodingService::class.java)
    }

    val indiaPinCodeService: IndiaPinCodeService by lazy {
        buildRetrofit("https://api.postalpincode.in/").create(IndiaPinCodeService::class.java)
    }

    val photonService: PhotonGeocodingService by lazy {
        buildRetrofit("https://photon.komoot.io/").create(PhotonGeocodingService::class.java)
    }

    val bigDataCloudService: BigDataCloudGeocodingService by lazy {
        buildRetrofit("https://api.bigdatacloud.net/").create(BigDataCloudGeocodingService::class.java)
    }
}
