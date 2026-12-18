package com.example.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Looper
import androidx.core.content.ContextCompat
import com.example.data.remote.BigDataCloudResponseDto
import com.example.data.remote.NominatimResultDto
import com.example.data.remote.OpenMeteoClient
import com.example.data.remote.PhotonResponseDto
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Granularity
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class ResolvedDeviceLocation(
    val latitude: Double,
    val longitude: Double,
    val cityName: String,
    val region: String,
    val country: String
)

class LocationHelper(private val context: Context) {

    fun hasFineLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun hasCoarseLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun hasAnyLocationPermission(): Boolean = hasFineLocationPermission() || hasCoarseLocationPermission()

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): ResolvedDeviceLocation? {
        if (!hasAnyLocationPermission()) return null

        val fineGranted = hasFineLocationPermission()
        val fusedClient = LocationServices.getFusedLocationProviderClient(context)

        val fusedCurrent = requestFusedCurrentLocation(fusedClient, fine = fineGranted)

        val location = if (fineGranted) {
            if (fusedCurrent != null && fusedCurrent.hasAccuracy() && fusedCurrent.accuracy <= 120f) {
                fusedCurrent
            } else {
                val candidates = mutableListOf<Location>()
                if (fusedCurrent != null) candidates.add(fusedCurrent)

                requestLocationManagerCurrent(LocationManager.GPS_PROVIDER, timeoutMs = 6_000L)
                    ?.let { candidates.add(it) }

                if (candidates.none { it.hasAccuracy() && it.accuracy <= 120f }) {
                    getFusedLastLocation(fusedClient)?.let { candidates.add(it) }
                    collectLastKnownFromLocationManager(includeGps = true, out = candidates)
                    if (candidates.isEmpty()) {
                        requestLocationManagerCurrent(LocationManager.NETWORK_PROVIDER, timeoutMs = 4_000L)
                            ?.let { candidates.add(it) }
                    }
                }
                pickBestLocation(candidates)
            }
        } else {
            fusedCurrent ?: run {
                val candidates = mutableListOf<Location>()
                getFusedLastLocation(fusedClient)?.let { candidates.add(it) }
                collectLastKnownFromLocationManager(includeGps = false, out = candidates)
                if (candidates.isEmpty()) {
                    requestLocationManagerCurrent(LocationManager.NETWORK_PROVIDER, timeoutMs = 4_000L)
                        ?.let { candidates.add(it) }
                }
                pickBestLocation(candidates)
            }
        } ?: return null

        val (city, region, country) = reverseGeocodeNearestLocality(location.latitude, location.longitude)
        return ResolvedDeviceLocation(
            latitude = location.latitude,
            longitude = location.longitude,
            cityName = city,
            region = region,
            country = country
        )
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestFusedCurrentLocation(
        fusedClient: FusedLocationProviderClient,
        fine: Boolean
    ): Location? {
        val request = CurrentLocationRequest.Builder()
            .setPriority(
                if (fine) Priority.PRIORITY_HIGH_ACCURACY
                else Priority.PRIORITY_BALANCED_POWER_ACCURACY
            )
            .setGranularity(
                if (fine) Granularity.GRANULARITY_FINE
                else Granularity.GRANULARITY_COARSE
            )
            .setMaxUpdateAgeMillis(if (fine) 0L else 15_000L)
            .setDurationMillis(if (fine) 8_000L else 7_000L)
            .build()

        return withTimeoutOrNull(8_500L) {
            suspendCancellableCoroutine { cont ->
                val tokenSource = CancellationTokenSource()
                cont.invokeOnCancellation { tokenSource.cancel() }

                fusedClient.getCurrentLocation(request, tokenSource.token)
                    .addOnSuccessListener { loc -> if (cont.isActive) cont.resume(loc) }
                    .addOnFailureListener { if (cont.isActive) cont.resume(null) }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun getFusedLastLocation(fusedClient: FusedLocationProviderClient): Location? {
        return withTimeoutOrNull(2_500L) {
            suspendCancellableCoroutine { cont ->
                fusedClient.lastLocation
                    .addOnSuccessListener { last -> if (cont.isActive) cont.resume(last) }
                    .addOnFailureListener { if (cont.isActive) cont.resume(null) }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestLocationManagerCurrent(
        provider: String,
        timeoutMs: Long
    ): Location? {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val enabled = runCatching { lm.isProviderEnabled(provider) }.getOrDefault(false)
        if (!enabled) return null

        return withTimeoutOrNull(timeoutMs) {
            suspendCancellableCoroutine { cont ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    val cancelSignal = CancellationSignal()
                    cont.invokeOnCancellation { cancelSignal.cancel() }
                    runCatching {
                        lm.getCurrentLocation(provider, cancelSignal, context.mainExecutor) { loc ->
                            if (cont.isActive) cont.resume(loc)
                        }
                    }.onFailure {
                        if (cont.isActive) cont.resume(null)
                    }
                } else {
                    val listener = object : LocationListener {
                        override fun onLocationChanged(location: Location) {
                            if (cont.isActive) cont.resume(location)
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
                        override fun onProviderEnabled(provider: String) = Unit
                        override fun onProviderDisabled(provider: String) {
                            if (cont.isActive) cont.resume(null)
                        }
                    }
                    cont.invokeOnCancellation { runCatching { lm.removeUpdates(listener) } }
                    runCatching {
                        @Suppress("DEPRECATION")
                        lm.requestSingleUpdate(provider, listener, Looper.getMainLooper())
                    }.onFailure {
                        if (cont.isActive) cont.resume(null)
                    }
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun collectLastKnownFromLocationManager(includeGps: Boolean, out: MutableList<Location>) {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return
        val providers = buildList {
            if (includeGps) add(LocationManager.GPS_PROVIDER)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(LocationManager.FUSED_PROVIDER)
            }
            add(LocationManager.NETWORK_PROVIDER)
            add(LocationManager.PASSIVE_PROVIDER)
        }
        for (provider in providers) {
            val loc = runCatching { lm.getLastKnownLocation(provider) }.getOrNull() ?: continue
            out.add(loc)
        }
    }

    private fun pickBestLocation(candidates: List<Location>): Location? {
        if (candidates.isEmpty()) return null
        var best = candidates.first()
        for (i in 1 until candidates.size) {
            best = pickMoreAccurateFresher(best, candidates[i]) ?: best
        }
        return best
    }

    private fun pickMoreAccurateFresher(a: Location?, b: Location?): Location? {
        if (a == null) return b
        if (b == null) return a
        val timeDelta = b.time - a.time
        val aAcc = if (a.hasAccuracy()) a.accuracy else Float.MAX_VALUE
        val bAcc = if (b.hasAccuracy()) b.accuracy else Float.MAX_VALUE

        if (bAcc < aAcc * 0.5f && timeDelta > -900_000L) return b
        if (aAcc < bAcc * 0.5f && timeDelta < 900_000L) return a

        return when {
            timeDelta > 120_000L -> b
            timeDelta < -120_000L -> a
            bAcc < aAcc -> b
            else -> a
        }
    }

    private data class ParsedLocalityCandidate(
        val townOrCity: String? = null,
        val localSettlement: String? = null,
        val districtFallback: String? = null,
        val region: String = "",
        val country: String = "",
        val postalCode: String? = null
    )

    suspend fun reverseGeocodeNearestLocality(
        lat: Double,
        lon: Double
    ): Triple<String, String, String> = withContext(Dispatchers.IO) {
        coroutineScope {
            val androidGeoDeferred = async {
                fetchAndroidGeocoderAddresses(lat, lon)
            }
            val photonDeferred = async {
                withTimeoutOrNull(7_500L) {
                    runCatching {
                        OpenMeteoClient.photonService.reverseGeocode(
                            latitude = lat,
                            longitude = lon,
                            limit = 8,
                            radiusKm = 25
                        )
                    }.getOrNull()
                }
            }
            val bigDataCloudDeferred = async {
                withTimeoutOrNull(7_500L) {
                    runCatching {
                        OpenMeteoClient.bigDataCloudService.reverseGeocode(
                            latitude = lat,
                            longitude = lon
                        )
                    }.getOrNull()
                }
            }
            val nominatimDeferred = async {
                withTimeoutOrNull(7_500L) {
                    runCatching {
                        OpenMeteoClient.nominatimService.reverseGeocode(
                            latitude = lat,
                            longitude = lon,
                            zoom = 18
                        )
                    }.getOrNull()
                }
            }

            val androidGeo = parseAndroidGeocoderCandidate(androidGeoDeferred.await())
            val photon = photonDeferred.await()?.let(::parsePhotonCandidate)
            val bigDataCloud = bigDataCloudDeferred.await()?.let(::parseBigDataCloudCandidate)
            val nominatim = nominatimDeferred.await()?.let(::parseNominatimCandidate)

            val androidPin = androidGeo?.postalCode?.trim()
            fun ParsedLocalityCandidate?.respectsAndroidPin(): ParsedLocalityCandidate? {
                if (this == null) return null
                val candidatePin = this.postalCode?.trim()
                val conflicts = !androidPin.isNullOrBlank() &&
                    !candidatePin.isNullOrBlank() &&
                    !androidPin.equals(candidatePin, ignoreCase = true)
                return if (conflicts) null else this
            }

            val safePhoton = photon.respectsAndroidPin()
            val safeBigData = bigDataCloud.respectsAndroidPin()
            val safeNominatim = nominatim.respectsAndroidPin()

            val region = listOfNotNull(
                androidGeo?.region?.takeIf { it.isNotBlank() },
                safeBigData?.region?.takeIf { it.isNotBlank() },
                safePhoton?.region?.takeIf { it.isNotBlank() },
                safeNominatim?.region?.takeIf { it.isNotBlank() },
                bigDataCloud?.region?.takeIf { it.isNotBlank() },
                nominatim?.region?.takeIf { it.isNotBlank() }
            ).firstOrNull().orEmpty()

            val country = listOfNotNull(
                androidGeo?.country?.takeIf { it.isNotBlank() },
                safeBigData?.country?.takeIf { it.isNotBlank() },
                safePhoton?.country?.takeIf { it.isNotBlank() },
                safeNominatim?.country?.takeIf { it.isNotBlank() },
                bigDataCloud?.country?.takeIf { it.isNotBlank() },
                nominatim?.country?.takeIf { it.isNotBlank() }
            ).firstOrNull().orEmpty()

            // Step 1: Prefer nearest town or city name (Google first, then PIN-verified cloud geocoders)
            var resolvedName = androidGeo?.townOrCity
                ?: safePhoton?.townOrCity
                ?: safeBigData?.townOrCity
                ?: safeNominatim?.townOrCity
                ?: androidGeo?.localSettlement
                ?: safePhoton?.localSettlement
                ?: safeBigData?.localSettlement
                ?: safeNominatim?.localSettlement

            // Step 2: If street/locality lookup did not yield a town/city name, resolve Indian PIN area name
            val pinCandidate = androidPin
                ?: bigDataCloud?.postalCode?.trim()
                ?: photon?.postalCode?.trim()
                ?: nominatim?.postalCode?.trim()

            var pinRegionFallback: String? = null
            var pinCountryFallback: String? = null
            if (resolvedName == null && pinCandidate != null && Regex("""^\d{6}$""").matches(pinCandidate)) {
                val pinResult = lookupIndianPinPrimaryLocality(pinCandidate)
                if (pinResult != null) {
                    resolvedName = pinResult.first
                    pinRegionFallback = pinResult.second
                    pinCountryFallback = pinResult.third
                }
            }

            // Step 3: Broaden to non-conflicting cloud/district/region or offline nearest reference city
            val offlineNearest = if (resolvedName == null &&
                androidGeo?.districtFallback == null &&
                bigDataCloud?.districtFallback == null &&
                photon?.districtFallback == null &&
                nominatim?.districtFallback == null &&
                region.isBlank()
            ) {
                findNearestReferenceCity(lat, lon)
            } else null

            val finalName = resolvedName
                ?: photon?.townOrCity
                ?: bigDataCloud?.townOrCity
                ?: nominatim?.townOrCity
                ?: androidGeo?.districtFallback
                ?: bigDataCloud?.districtFallback
                ?: photon?.districtFallback
                ?: nominatim?.districtFallback
                ?: region.takeIf { it.isNotBlank() }
                ?: offlineNearest?.name
                ?: "New Delhi"

            val finalRegion = region.takeIf { it.isNotBlank() && !it.equals(finalName, ignoreCase = true) }
                ?: pinRegionFallback?.takeIf { it.isNotBlank() && !it.equals(finalName, ignoreCase = true) }
                ?: (androidGeo?.districtFallback
                    ?: bigDataCloud?.districtFallback
                    ?: photon?.districtFallback
                    ?: nominatim?.districtFallback)
                    ?.takeIf { !it.equals(finalName, ignoreCase = true) }
                ?: offlineNearest?.region?.takeIf { !it.equals(finalName, ignoreCase = true) }
                ?: ""

            val finalCountry = country.ifBlank {
                pinCountryFallback.orEmpty().ifBlank { offlineNearest?.country.orEmpty() }
            }

            Triple(finalName, finalRegion, finalCountry)
        }
    }

    private suspend fun lookupIndianPinPrimaryLocality(pin: String): Triple<String, String, String>? {
        return withTimeoutOrNull(4_500L) {
            runCatching {
                val offices = OpenMeteoClient.indiaPinCodeService.lookupPinCode(pin)
                    .firstOrNull()?.postOffice.orEmpty()
                if (offices.isEmpty()) return@runCatching null

                // Prefer Sub Post Office (SO) or Head Post Office (HO) as the PIN area's main town
                val mainOffice = offices.firstOrNull {
                    it.branchType?.contains("Sub Post Office", ignoreCase = true) == true
                } ?: offices.firstOrNull {
                    it.branchType?.contains("Head Post Office", ignoreCase = true) == true
                } ?: offices.first()

                val cleanedOfficeName = mainOffice.name?.trim()
                    ?.replace(Regex("""\s+(S\.?O\.?|H\.?O\.?|B\.?O\.?)$""", RegexOption.IGNORE_CASE), "")
                    ?.trim()
                    ?.takeIf { it.isNotBlank() }

                val blockName = mainOffice.block?.trim()
                    ?.takeIf { it.isNotBlank() && !it.equals("NA", ignoreCase = true) }

                val areaName = cleanedOfficeName ?: blockName ?: return@runCatching null
                val stateName = mainOffice.state?.trim().orEmpty()
                val countryName = mainOffice.country?.trim().orEmpty().ifBlank { "India" }
                Triple(areaName, stateName, countryName)
            }.getOrNull()
        }
    }

    private suspend fun fetchAndroidGeocoderAddresses(lat: Double, lon: Double): List<Address> {
        if (!Geocoder.isPresent()) return emptyList()
        val firstTry = queryGeocoderOnce(lat, lon, Locale.getDefault())
        if (firstTry.isNotEmpty()) return firstTry
        return queryGeocoderOnce(lat, lon, Locale.ENGLISH)
    }

    private suspend fun queryGeocoderOnce(lat: Double, lon: Double, locale: Locale): List<Address> {
        return try {
            val geocoder = Geocoder(context, locale)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                withTimeoutOrNull(8_000L) {
                    suspendCancellableCoroutine { cont ->
                        geocoder.getFromLocation(
                            lat,
                            lon,
                            6,
                            object : Geocoder.GeocodeListener {
                                override fun onGeocode(addresses: MutableList<Address>) {
                                    if (cont.isActive) cont.resume(addresses)
                                }

                                override fun onError(errorMessage: String?) {
                                    if (cont.isActive) cont.resume(emptyList())
                                }
                            }
                        )
                    }
                }.orEmpty()
            } else {
                @Suppress("DEPRECATION")
                geocoder.getFromLocation(lat, lon, 6).orEmpty()
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parsePhotonCandidate(dto: PhotonResponseDto): ParsedLocalityCandidate? {
        val features = dto.features.orEmpty()
        if (features.isEmpty()) return null

        val townCityValues = setOf("city", "town", "municipality")
        val finerValues = setOf("village", "hamlet", "suburb", "neighbourhood", "quarter", "isolated_dwelling")

        var townOrCity: String? = null
        var localSettlement: String? = null
        var districtFallback: String? = null
        var region = ""
        var country = ""
        var postalCode: String? = null

        for (feature in features) {
            val p = feature.properties ?: continue
            if (region.isBlank()) region = p.state?.trim().orEmpty()
            if (country.isBlank()) country = (p.country ?: p.countrycode?.uppercase(Locale.US))?.trim().orEmpty()
            if (districtFallback.isNullOrBlank()) districtFallback = (p.district ?: p.county)?.trim()
            if (postalCode.isNullOrBlank()) postalCode = p.postcode?.trim()

            val state = p.state?.trim()
            val ctry = (p.country ?: p.countrycode)?.trim()
            val dist = (p.district ?: p.county)?.trim()

            if (townOrCity == null) {
                val cityProp = p.city?.trim()?.takeIf { isValidPlaceToken(it, null, null, state, ctry, p.postcode) }
                val namedTown = p.name?.trim()?.takeIf {
                    p.osmValue in townCityValues && isValidPlaceToken(it, p.county, dist, state, ctry, p.postcode)
                }
                townOrCity = namedTown ?: cityProp
            }

            if (localSettlement == null) {
                val namedSettlement = p.name?.trim()?.takeIf {
                    (p.osmKey == "place" || p.osmValue in finerValues) &&
                        isValidPlaceToken(it, p.county, dist, state, ctry, p.postcode)
                }
                localSettlement = namedSettlement
                    ?: p.locality?.trim()?.takeIf { isValidPlaceToken(it, p.county, dist, state, ctry, p.postcode) }
            }
        }

        return ParsedLocalityCandidate(
            townOrCity = townOrCity,
            localSettlement = localSettlement,
            districtFallback = districtFallback,
            region = region,
            country = country,
            postalCode = postalCode
        )
    }

    private fun parseBigDataCloudCandidate(dto: BigDataCloudResponseDto): ParsedLocalityCandidate? {
        val state = dto.principalSubdivision?.trim().orEmpty()
        val country = (dto.countryName ?: dto.countryCode)?.trim().orEmpty()
        val postal = dto.postcode?.trim()
        val admins = dto.localityInfo?.administrative.orEmpty()

        val districtAdmin = admins.firstOrNull { (it.adminLevel ?: 0) in 5..6 }?.name?.trim()
        val finestAdmin = admins
            .filter { (it.adminLevel ?: 0) >= 7 }
            .sortedByDescending { it.adminLevel ?: 0 }
            .mapNotNull { it.name?.trim() }
            .firstOrNull { isValidPlaceToken(it, districtAdmin, districtAdmin, state, country, postal) }

        val cityCandidate = dto.city?.trim()?.takeIf {
            isValidPlaceToken(it, districtAdmin, districtAdmin, state, country, postal)
        }
        val localityCandidate = dto.locality?.trim()?.takeIf {
            isValidPlaceToken(it, districtAdmin, districtAdmin, state, country, postal)
        }

        val townOrCity = cityCandidate ?: localityCandidate
        val localSettlement = finestAdmin ?: localityCandidate

        if (townOrCity == null && localSettlement == null && districtAdmin == null && state.isBlank()) return null

        return ParsedLocalityCandidate(
            townOrCity = townOrCity,
            localSettlement = localSettlement,
            districtFallback = districtAdmin,
            region = state,
            country = country,
            postalCode = postal
        )
    }

    private fun parseNominatimCandidate(dto: NominatimResultDto): ParsedLocalityCandidate? {
        val addr = dto.address ?: return null
        val district = (addr.stateDistrict ?: addr.county)?.trim()?.takeIf { it.isNotBlank() }
        val state = addr.state?.trim()
        val country = (addr.country?.trim() ?: addr.countryCode?.uppercase(Locale.US)).orEmpty()

        val townOrCity = listOfNotNull(
            addr.town,
            addr.city,
            addr.municipality
        ).firstOrNull { isValidPlaceToken(it, null, null, state, country, addr.postcode) }?.trim()

        val localSettlement = listOfNotNull(
            addr.village,
            addr.hamlet,
            addr.isolatedDwelling,
            addr.suburb,
            addr.neighbourhood,
            addr.quarter,
            addr.residential,
            addr.cityDistrict,
            dto.name?.takeIf { isValidPlaceToken(it, addr.county, addr.stateDistrict, state, country, addr.postcode) },
            dto.displayName?.substringBefore(',')?.takeIf {
                isValidPlaceToken(it, addr.county, addr.stateDistrict, state, country, addr.postcode)
            }
        ).firstOrNull { isValidPlaceToken(it, null, null, state, country, addr.postcode) }?.trim()

        return ParsedLocalityCandidate(
            townOrCity = townOrCity,
            localSettlement = localSettlement,
            districtFallback = district,
            region = state.orEmpty(),
            country = country,
            postalCode = addr.postcode?.trim()
        )
    }

    private fun parseAndroidGeocoderCandidate(addresses: List<Address>): ParsedLocalityCandidate? {
        if (addresses.isEmpty()) return null

        var region = ""
        var country = ""
        var districtFallback: String? = null
        var postalCode: String? = null

        for (addr in addresses) {
            if (region.isBlank()) region = addr.adminArea?.trim().orEmpty()
            if (country.isBlank()) country = (addr.countryCode ?: addr.countryName)?.trim().orEmpty()
            if (districtFallback.isNullOrBlank()) districtFallback = addr.subAdminArea?.trim()
            if (postalCode.isNullOrBlank()) postalCode = addr.postalCode?.trim()
        }

        // Prefer non-district locality (nearest town/city) first; fall back to subLocality / featureName / address line
        val nonDistrictLocalityPass = addresses.firstNotNullOfOrNull { addr ->
            addr.locality?.trim()?.takeIf {
                isValidPlaceToken(
                    it,
                    addr.subAdminArea,
                    null,
                    addr.adminArea,
                    addr.countryCode ?: addr.countryName,
                    addr.postalCode
                )
            }
        }

        val subLocalityPass = addresses.firstNotNullOfOrNull { addr ->
            addr.subLocality?.trim()?.takeIf {
                isValidPlaceToken(
                    it,
                    addr.subAdminArea,
                    null,
                    addr.adminArea,
                    addr.countryCode ?: addr.countryName,
                    addr.postalCode
                )
            }
        }

        val featureNamePass = addresses.firstNotNullOfOrNull { addr ->
            addr.featureName?.trim()?.takeIf {
                isValidPlaceToken(
                    it,
                    addr.subAdminArea,
                    null,
                    addr.adminArea,
                    addr.countryCode ?: addr.countryName,
                    addr.postalCode
                )
            }
        }

        val addressLinePass = addresses.firstNotNullOfOrNull { addr ->
            extractAddressLineLocality(
                addr = addr,
                district = addr.subAdminArea?.trim(),
                state = addr.adminArea?.trim(),
                country = (addr.countryCode ?: addr.countryName)?.trim(),
                postal = addr.postalCode?.trim()
            )
        }

        val anyValidLocalityPass = addresses.firstNotNullOfOrNull { addr ->
            addr.locality?.trim()?.takeIf {
                isValidPlaceToken(
                    it,
                    null,
                    null,
                    addr.adminArea,
                    addr.countryCode ?: addr.countryName,
                    addr.postalCode
                )
            }
        }

        val localSettlement = subLocalityPass ?: featureNamePass ?: addressLinePass
        val townOrCity = nonDistrictLocalityPass ?: localSettlement ?: anyValidLocalityPass

        val finalDistrict = districtFallback ?: region.takeIf { it.isNotBlank() }
        return ParsedLocalityCandidate(
            townOrCity = townOrCity,
            localSettlement = localSettlement,
            districtFallback = finalDistrict,
            region = region,
            country = country,
            postalCode = postalCode
        )
    }

    private fun extractAddressLineLocality(
        addr: Address,
        district: String?,
        state: String?,
        country: String?,
        postal: String?
    ): String? {
        val maxLine = addr.maxAddressLineIndex
        if (maxLine < 0) return null
        for (lineIdx in 0..maxLine) {
            val line = addr.getAddressLine(lineIdx) ?: continue
            val parts = line.split(',')
            for (rawPart in parts) {
                val clean = rawPart.trim()
                if (!isValidPlaceToken(clean, district, null, state, country, postal)) continue
                if (state != null && clean.startsWith(state, ignoreCase = true)) continue
                if (postal != null && clean.contains(postal, ignoreCase = true)) continue
                if (Regex(""".*\b\d{4,6}$""").matches(clean)) continue
                return clean
            }
        }
        return null
    }

    private fun isValidPlaceToken(
        candidate: String?,
        county: String?,
        district: String?,
        state: String?,
        country: String?,
        postal: String? = null
    ): Boolean {
        val clean = candidate?.trim() ?: return false
        if (clean.length < 2) return false
        if (clean.contains('+') || clean.contains('°')) return false
        if (clean.equals("Unnamed Road", ignoreCase = true)) return false
        if (clean.all { it.isDigit() || it == '-' || it == '/' || it == ' ' }) return false
        if (postal != null && clean.equals(postal.trim(), ignoreCase = true)) return false
        if (county != null && clean.equals(county.trim(), ignoreCase = true)) return false
        if (district != null && clean.equals(district.trim(), ignoreCase = true)) return false
        if (state != null && clean.equals(state.trim(), ignoreCase = true)) return false
        if (country != null && clean.equals(country.trim(), ignoreCase = true)) return false
        val lower = clean.lowercase(Locale.US)
        if (lower.endsWith(" road") || lower.endsWith(" rd") || lower.endsWith(" street") ||
            lower.endsWith(" st") || lower.endsWith(" lane") || lower.endsWith(" marg") ||
            lower.endsWith(" highway") || lower.endsWith(" hwy") ||
            lower.startsWith("nh ") || lower.startsWith("sh ") ||
            lower.startsWith("plot ") || lower.endsWith(" district")
        ) return false
        return true
    }

    private data class ReferenceCity(
        val name: String,
        val region: String,
        val country: String,
        val lat: Double,
        val lon: Double
    )

    private fun findNearestReferenceCity(lat: Double, lon: Double): ReferenceCity? {
        return REFERENCE_CITIES.minByOrNull { ref -> haversineKm(lat, lon, ref.lat, ref.lon) }
    }

    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }

    companion object {
        fun isPlaceholderLocationName(name: String?): Boolean {
            val trimmed = name?.trim().orEmpty()
            if (trimmed.isBlank()) return true
            if (trimmed.equals("Current Location", ignoreCase = true)) return true
            if (trimmed.contains('°')) return true
            return false
        }

        private val REFERENCE_CITIES = listOf(
            // West Bengal & Eastern India towns/cities (for offline resilience)
            ReferenceCity("Bishnupur", "West Bengal", "India", 23.0736, 87.3199),
            ReferenceCity("Bankura", "West Bengal", "India", 23.2324, 87.0784),
            ReferenceCity("Durgapur", "West Bengal", "India", 23.5204, 87.3119),
            ReferenceCity("Bardhaman", "West Bengal", "India", 23.2324, 87.8615),
            ReferenceCity("Arambag", "West Bengal", "India", 22.8819, 87.7832),
            ReferenceCity("Asansol", "West Bengal", "India", 23.6739, 86.9524),
            ReferenceCity("Medinipur", "West Bengal", "India", 22.4257, 87.3199),
            ReferenceCity("Kolkata", "West Bengal", "India", 22.5726, 88.3639),
            ReferenceCity("Siliguri", "West Bengal", "India", 26.7271, 88.3953),
            // Major Indian metros
            ReferenceCity("New Delhi", "Delhi", "India", 28.6139, 77.2090),
            ReferenceCity("Mumbai", "Maharashtra", "India", 19.0760, 72.8777),
            ReferenceCity("Bengaluru", "Karnataka", "India", 12.9716, 77.5946),
            ReferenceCity("Hyderabad", "Telangana", "India", 17.3850, 78.4867),
            ReferenceCity("Chennai", "Tamil Nadu", "India", 13.0827, 80.2707),
            ReferenceCity("Pune", "Maharashtra", "India", 18.5204, 73.8567),
            ReferenceCity("Patna", "Bihar", "India", 25.5941, 85.1376),
            ReferenceCity("Ranchi", "Jharkhand", "India", 23.3441, 85.3096),
            ReferenceCity("Bhubaneswar", "Odisha", "India", 20.2961, 85.8245),
            // Major global cities
            ReferenceCity("London", "England", "United Kingdom", 51.5074, -0.1278),
            ReferenceCity("New York", "NY", "United States", 40.7128, -74.0060),
            ReferenceCity("San Francisco", "CA", "United States", 37.7749, -122.4194),
            ReferenceCity("Tokyo", "Tokyo", "Japan", 35.6762, 139.6503),
            ReferenceCity("Singapore", "Singapore", "Singapore", 1.3521, 103.8198),
            ReferenceCity("Dubai", "Dubai", "United Arab Emirates", 25.2048, 55.2708),
            ReferenceCity("Sydney", "NSW", "Australia", -33.8688, 151.2093)
        )
    }
}
