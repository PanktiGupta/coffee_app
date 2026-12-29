package com.neatroots.coffee_app.data.location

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
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

data class DeliveryLocation(
    val displayAddress: String = "Indiranagar, Bengaluru",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val isFromGps: Boolean = false,
)

sealed class LocationFetchResult {
    data class Success(val location: DeliveryLocation) : LocationFetchResult()
    data class Error(val message: String) : LocationFetchResult()
}

class LocationTracker(private val context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val locationManager =
        appContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    private val _currentLocation = MutableStateFlow(readSavedLocation())
    val currentLocation: StateFlow<DeliveryLocation> = _currentLocation.asStateFlow()

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun isLocationEnabled(): Boolean =
        locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
            locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)

    fun saveManualAddress(address: String) {
        val trimmed = address.trim()
        if (trimmed.isEmpty()) return
        val updated = DeliveryLocation(
            displayAddress = trimmed,
            latitude = null,
            longitude = null,
            isFromGps = false,
        )
        persistLocation(updated)
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentLocation(): LocationFetchResult {
        if (!hasLocationPermission()) {
            return LocationFetchResult.Error("Location permission is required to detect your address.")
        }
        if (!isLocationEnabled()) {
            return LocationFetchResult.Error("Please turn on GPS / Location services on your device.")
        }

        val freshOrLast: Location? = withTimeoutOrNull(LOCATION_TIMEOUT_MS) {
            getSingleCurrentFix()
        } ?: getBestLastKnownLocation()

        if (freshOrLast == null) {
            return LocationFetchResult.Error(
                "Could not acquire a GPS fix right now. Try moving near a window or enter your address manually.",
            )
        }

        val addressLabel = reverseGeocode(freshOrLast.latitude, freshOrLast.longitude)
        val deliveryLocation = DeliveryLocation(
            displayAddress = addressLabel,
            latitude = freshOrLast.latitude,
            longitude = freshOrLast.longitude,
            isFromGps = true,
        )
        persistLocation(deliveryLocation)
        return LocationFetchResult.Success(deliveryLocation)
    }

    @SuppressLint("MissingPermission")
    private suspend fun getSingleCurrentFix(): Location? = suspendCancellableCoroutine { cont ->
        val provider = when {
            locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ->
                LocationManager.GPS_PROVIDER
            locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) ->
                LocationManager.NETWORK_PROVIDER
            else -> {
                cont.resume(null)
                return@suspendCancellableCoroutine
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val cancellationSignal = CancellationSignal()
            cont.invokeOnCancellation { cancellationSignal.cancel() }
            try {
                locationManager.getCurrentLocation(
                    provider,
                    cancellationSignal,
                    ContextCompat.getMainExecutor(appContext),
                ) { location ->
                    if (cont.isActive) cont.resume(location)
                }
            } catch (_: SecurityException) {
                if (cont.isActive) cont.resume(null)
            }
        } else {
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    locationManager.removeUpdates(this)
                    if (cont.isActive) cont.resume(location)
                }
            }
            cont.invokeOnCancellation {
                locationManager.removeUpdates(listener)
            }
            try {
                @Suppress("DEPRECATION")
                locationManager.requestSingleUpdate(provider, listener, appContext.mainLooper)
            } catch (_: SecurityException) {
                if (cont.isActive) cont.resume(null)
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun getBestLastKnownLocation(): Location? {
        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER,
        )
        return providers.mapNotNull { provider ->
            runCatching { locationManager.getLastKnownLocation(provider) }.getOrNull()
        }.minByOrNull { it.accuracy }
    }

    private suspend fun reverseGeocode(lat: Double, lng: Double): String = withContext(Dispatchers.IO) {
        val fallback = "Lat %.4f, Lng %.4f".format(Locale.US, lat, lng)
        if (!Geocoder.isPresent()) return@withContext fallback

        val geocoder = Geocoder(appContext, Locale.getDefault())
        val address: Address? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine { cont ->
                try {
                    geocoder.getFromLocation(lat, lng, 1) { addresses ->
                        if (cont.isActive) cont.resume(addresses.firstOrNull())
                    }
                } catch (_: Exception) {
                    if (cont.isActive) cont.resume(null)
                }
            }
        } else {
            try {
                @Suppress("DEPRECATION")
                geocoder.getFromLocation(lat, lng, 1)?.firstOrNull()
            } catch (_: Exception) {
                null
            }
        }

        if (address == null) return@withContext fallback
        val parts = listOfNotNull(
            address.subLocality?.takeIf { it.isNotBlank() },
            address.locality?.takeIf { it.isNotBlank() },
            address.adminArea?.takeIf { it.isNotBlank() && address.subLocality.isNullOrBlank() },
        )
        parts.joinToString(", ").ifBlank {
            address.getAddressLine(0) ?: fallback
        }
    }

    private fun persistLocation(location: DeliveryLocation) {
        prefs.edit()
            .putString(KEY_ADDRESS, location.displayAddress)
            .putBoolean(KEY_IS_GPS, location.isFromGps)
            .apply {
                if (location.latitude != null && location.longitude != null) {
                    putString(KEY_LAT, location.latitude.toString())
                    putString(KEY_LNG, location.longitude.toString())
                } else {
                    remove(KEY_LAT)
                    remove(KEY_LNG)
                }
            }
            .apply()
        _currentLocation.value = location
    }

    private fun readSavedLocation(): DeliveryLocation {
        val addr = prefs.getString(KEY_ADDRESS, "Indiranagar, Bengaluru") ?: "Indiranagar, Bengaluru"
        val isGps = prefs.getBoolean(KEY_IS_GPS, false)
        val lat = prefs.getString(KEY_LAT, null)?.toDoubleOrNull()
        val lng = prefs.getString(KEY_LNG, null)?.toDoubleOrNull()
        return DeliveryLocation(
            displayAddress = addr,
            latitude = lat,
            longitude = lng,
            isFromGps = isGps,
        )
    }

    companion object {
        private const val PREFS_NAME = "neatroot_location_prefs"
        private const val KEY_ADDRESS = "address"
        private const val KEY_LAT = "lat"
        private const val KEY_LNG = "lng"
        private const val KEY_IS_GPS = "is_gps"
        private const val LOCATION_TIMEOUT_MS = 10_000L
    }
}
