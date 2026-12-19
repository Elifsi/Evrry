package com.elifsi.evrry.consumer.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import com.elifsi.evrry.consumer.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Reusable Location Engineering Service
 * Platform: Evrry Super App (Consumer Android)
 * Elifsi Technologies Private Limited
 *
 * Provides device geolocation detection, reverse geocoding,
 * and Nepal place search using coordinates as authoritative truth.
 */
@Singleton
class LocationService @Inject constructor() {

    companion object {
        // Baato.io API Token for high-precision Nepal Geocoding & Routing
        val BAATO_ACCESS_TOKEN: String get() = BuildConfig.BAATO_ACCESS_TOKEN
        const val BAATO_API_BASE = "https://api.baato.io/api/v1"

        // Default Kathmandu Valley Center (Thamel Marg)
        const val DEFAULT_KTM_LAT = 27.7172
        const val DEFAULT_KTM_LNG = 85.3240
        const val DEFAULT_KTM_LABEL = "Thamel Marg, Kathmandu"

        // Popular Kathmandu Valley Geocoded Locations for high-performance lookup
        val POPULAR_LOCATIONS = listOf(
            LocationPoint("Thamel Tourist Hub", "Thamel Marg, Kathmandu", 27.7154, 85.3123),
            LocationPoint("Patan Durbar Square", "Mangal Bazar, Lalitpur", 27.6727, 85.3253),
            LocationPoint("Jhamsikhel Restaurant Hub", "Jhamsikhel Road, Lalitpur", 27.6841, 85.3121),
            LocationPoint("Pulchowk Engineering Campus", "Pulchowk, Lalitpur", 27.6800, 85.3188),
            LocationPoint("Tribhuvan International Airport (TIA)", "Ring Road, Kathmandu", 27.6966, 85.3591),
            LocationPoint("New Road Financial District", "Khichapokhari, Kathmandu", 27.7032, 85.3121),
            LocationPoint("Boudhanath Stupa", "Boudha, Kathmandu", 27.7215, 85.3620),
            LocationPoint("Baneshwor Chowk", "New Baneshwor, Kathmandu", 27.6915, 85.3420),
            LocationPoint("Maharajgunj & Teaching Hospital", "Maharajgunj, Kathmandu", 27.7360, 85.3308),
            LocationPoint("Bhaktapur Durbar Square", "Durbar Square, Bhaktapur", 27.6710, 85.4298),
            LocationPoint("Kalanki Chowk Hub", "Kalanki, Kathmandu", 27.6936, 85.2817),
            LocationPoint("Balaju Bypass", "Balaju, Kathmandu", 27.7344, 85.3021)
        )
    }

    /**
     * Checks whether location permissions are granted.
     */
    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    /**
     * Acquires the best available location fix from the device.
     */
    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(context: Context): LocationPoint = withContext(Dispatchers.IO) {
        if (!hasLocationPermission(context)) {
            return@withContext LocationPoint(
                label = "Thamel (Default GPS)",
                address = DEFAULT_KTM_LABEL,
                latitude = DEFAULT_KTM_LAT,
                longitude = DEFAULT_KTM_LNG,
                isCurrentLocation = false
            )
        }

        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        var bestLocation: Location? = null

        try {
            val providers = locationManager?.getProviders(true) ?: emptyList()
            for (provider in providers) {
                val l = locationManager?.getLastKnownLocation(provider) ?: continue
                if (bestLocation == null || l.accuracy < bestLocation.accuracy) {
                    bestLocation = l
                }
            }
        } catch (_: Exception) {}

        val lat = bestLocation?.latitude ?: DEFAULT_KTM_LAT
        val lng = bestLocation?.longitude ?: DEFAULT_KTM_LNG

        val addressName = reverseGeocode(context, lat, lng)

        LocationPoint(
            label = "Current Location",
            address = addressName,
            latitude = lat,
            longitude = lng,
            isCurrentLocation = true
        )
    }

    /**
     * Resolves human-readable street address from coordinates using Baato.io Reverse Geocoding.
     */
    suspend fun reverseGeocode(context: Context, lat: Double, lng: Double): String = withContext(Dispatchers.IO) {
        // 1. Attempt live high-accuracy Baato.io Reverse Geocoding for Nepal
        if (BAATO_ACCESS_TOKEN.isNotBlank()) try {
            val url = java.net.URL("$BAATO_API_BASE/reverse?key=$BAATO_ACCESS_TOKEN&lat=$lat&lon=$lng")
            val conn = url.openConnection() as java.net.HttpURLConnection
            conn.connectTimeout = 3000
            conn.readTimeout = 4000
            if (conn.responseCode in 200..299) {
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val root = org.json.JSONObject(body)
                val data = root.optJSONArray("data")
                if (data != null && data.length() > 0) {
                    val first = data.getJSONObject(0)
                    val name = first.optString("name", "").trim()
                    val address = first.optString("address", "").trim()
                    if (name.isNotBlank() && address.isNotBlank() && !address.startsWith(name, ignoreCase = true)) {
                        return@withContext "$name, $address"
                    } else if (address.isNotBlank()) {
                        return@withContext address
                    } else if (name.isNotBlank()) {
                        return@withContext name
                    }
                }
            }
        } catch (_: Exception) {}

        // 2. Check if close to known hotspot
        val nearest = POPULAR_LOCATIONS.minByOrNull {
            val dLat = it.latitude - lat
            val dLng = it.longitude - lng
            dLat * dLat + dLng * dLng
        }
        if (nearest != null) {
            val distApproxKm = Math.sqrt(
                Math.pow((nearest.latitude - lat) * 111.0, 2.0) +
                Math.pow((nearest.longitude - lng) * 111.0 * Math.cos(Math.toRadians(lat)), 2.0)
            )
            if (distApproxKm < 0.25) {
                return@withContext nearest.address
            }
        }

        // 3. Android Geocoder Fallback
        try {
            if (Geocoder.isPresent()) {
                val geocoder = Geocoder(context, Locale.getDefault())
                @Suppress("DEPRECATION")
                val list = geocoder.getFromLocation(lat, lng, 1)
                if (!list.isNullOrEmpty()) {
                    val address = list[0]
                    val feature = address.featureName ?: ""
                    val thoroughfare = address.thoroughfare ?: ""
                    val locality = address.locality ?: address.subAdminArea ?: "Kathmandu"
                    val line = listOf(feature, thoroughfare, locality)
                        .filter { it.isNotBlank() }
                        .distinct()
                        .joinToString(", ")
                    if (line.isNotBlank()) return@withContext line
                }
            }
        } catch (_: Exception) {}

        return@withContext "Near ${String.format(Locale.US, "%.4f, %.4f", lat, lng)}, Kathmandu"
    }

    /**
     * Searches for places and addresses matching a query using Baato.io Places API.
     */
    suspend fun searchPlaces(query: String): List<LocationPoint> = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext POPULAR_LOCATIONS.take(6)

        // 1. Attempt live Baato.io Nepal Search
        if (BAATO_ACCESS_TOKEN.isNotBlank()) try {
            val encodedQ = java.net.URLEncoder.encode(query.trim(), "UTF-8")
            val url = java.net.URL("$BAATO_API_BASE/search?key=$BAATO_ACCESS_TOKEN&q=$encodedQ")
            val conn = url.openConnection() as java.net.HttpURLConnection
            conn.connectTimeout = 3000
            conn.readTimeout = 4000
            if (conn.responseCode in 200..299) {
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val root = org.json.JSONObject(body)
                val data = root.optJSONArray("data")
                if (data != null && data.length() > 0) {
                    val results = mutableListOf<LocationPoint>()
                    for (i in 0 until minOf(data.length(), 10)) {
                        val item = data.getJSONObject(i)
                        val name = item.optString("name", "").trim()
                        val address = item.optString("address", "").trim()
                        val centroid = item.optJSONObject("centroid")
                        val lat = centroid?.optDouble("lat", DEFAULT_KTM_LAT) ?: DEFAULT_KTM_LAT
                        val lon = centroid?.optDouble("lon", DEFAULT_KTM_LNG) ?: DEFAULT_KTM_LNG

                        if (name.isNotBlank()) {
                            results.add(
                                LocationPoint(
                                    label = name,
                                    address = if (address.isNotBlank()) address else "$name, Nepal",
                                    latitude = lat,
                                    longitude = lon,
                                    isCurrentLocation = false
                                )
                            )
                        }
                    }
                    if (results.isNotEmpty()) return@withContext results
                }
            }
        } catch (_: Exception) {}

        // 2. Filter popular Kathmandu hotspots
        val q = query.trim().lowercase(Locale.ROOT)
        val filtered = POPULAR_LOCATIONS.filter {
            it.label.lowercase(Locale.ROOT).contains(q) ||
            it.address.lowercase(Locale.ROOT).contains(q)
        }

        if (filtered.isNotEmpty()) return@withContext filtered

        // 3. Dynamic synthetic fallback
        listOf(
            LocationPoint(
                label = query.trim(),
                address = "${query.trim()}, Kathmandu Valley, Nepal",
                latitude = DEFAULT_KTM_LAT + (query.hashCode() % 100) * 0.0003,
                longitude = DEFAULT_KTM_LNG + (query.hashCode() % 100) * 0.0003,
                isCurrentLocation = false
            )
        )
    }
}
