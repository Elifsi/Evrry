package com.elifsi.evrry.consumer.network

import com.elifsi.evrry.consumer.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.functions.functions
import kotlinx.serialization.Serializable
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Evrry Map & Routing Service (Consumer Android)
 * Elifsi Technologies Private Limited
 *
 * Interacts with the Supabase Routing Edge Function (powered by self-hosted OSRM)
 * to compute road navigation paths, turn-by-turn steps, and live ETAs with
 * ZERO Google Directions API charges.
 *
 * Map visual tiles and markers are rendered using Google Maps SDK for Android
 * (free unlimited mobile tier).
 */

@Serializable
data class LatLngDto(
    val lat: Double,
    val lng: Double
)

@Serializable
data class RouteStepDto(
    val name: String,
    val distance_meters: Long,
    val duration_seconds: Long,
    val instruction: String,
    val modifier: String? = null
)

@Serializable
data class RouteRequestPayload(
    val action: String = "route",
    val origin: LatLngDto,
    val destination: LatLngDto,
    val waypoints: List<LatLngDto> = emptyList(),
    val mode: String = "driving"
)

@Serializable
data class RouteResponsePayload(
    val ok: Boolean,
    val provider: String,
    val distance_meters: Long,
    val duration_seconds: Long,
    val duration_minutes: Int,
    val polyline: String,
    val steps: List<RouteStepDto> = emptyList()
)

@Serializable
data class SnapRequestPayload(
    val action: String = "nearest",
    val point: LatLngDto
)

@Serializable
data class SnappedPointDto(
    val lat: Double,
    val lng: Double,
    val distance_from_point_m: Long,
    val street_name: String
)

@Serializable
data class SnapResponsePayload(
    val ok: Boolean,
    val provider: String,
    val snapped: SnappedPointDto
)

@Singleton
class EvrryMapRoutingService @Inject constructor(
    private val supabaseClient: SupabaseClient = io.github.jan.supabase.DefaultSupabaseClient()
) {
    /**
     * Calculates the turn-by-turn driving route and encoded polyline between two locations
     * using Baato.io Routing API (with Supabase Edge Function fallback).
     */
    suspend fun getRoute(
        originLat: Double,
        originLng: Double,
        destLat: Double,
        destLng: Double,
        waypoints: List<LatLngDto> = emptyList(),
        mode: String = "driving"
    ): Result<RouteResponsePayload> = runCatching {
        // 1. Attempt live Baato.io Routing for Nepal
        val baatoMode = if (mode.contains("bike", ignoreCase = true) || mode.contains("moto", ignoreCase = true)) "bike" else "car"
        if (BAATO_ACCESS_TOKEN.isNotBlank()) try {
            val url = java.net.URL("$BAATO_API_BASE/directions?key=$BAATO_ACCESS_TOKEN&points[]=$originLat,$originLng&points[]=$destLat,$destLng&mode=$baatoMode")
            val conn = url.openConnection() as java.net.HttpURLConnection
            conn.connectTimeout = 3000
            conn.readTimeout = 4000
            if (conn.responseCode in 200..299) {
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val root = org.json.JSONObject(body)
                val data = root.optJSONArray("data")
                if (data != null && data.length() > 0) {
                    val first = data.getJSONObject(0)
                    val polyline = first.optString("encodedPolyline", "")
                    val distanceMeters = first.optDouble("distanceInMeters", 0.0).toLong()
                    val timeMs = first.optLong("timeInMs", 0L)
                    val durationSec = timeMs / 1000L
                    val durationMin = maxOf(1, (durationSec / 60).toInt())
                    if (polyline.isNotBlank()) {
                        return@runCatching RouteResponsePayload(
                            ok = true,
                            provider = "baato.io",
                            distance_meters = distanceMeters,
                            duration_seconds = durationSec,
                            duration_minutes = durationMin,
                            polyline = polyline,
                            steps = emptyList()
                        )
                    }
                }
            }
        } catch (_: Exception) {}

        // 2. Fallback to Supabase Edge Function proxy
        val payload = RouteRequestPayload(
            action = "route",
            origin = LatLngDto(originLat, originLng),
            destination = LatLngDto(destLat, destLng),
            waypoints = waypoints,
            mode = mode
        )
        supabaseClient.functions.invoke("routing", body = payload)
    }

    /**
     * Snaps a raw GPS point to the nearest drivable road segment in Nepal.
     */
    suspend fun snapToRoad(lat: Double, lng: Double): Result<SnapResponsePayload> = runCatching {
        val payload = SnapRequestPayload(
            action = "nearest",
            point = LatLngDto(lat, lng)
        )
        supabaseClient.functions.invoke("routing", body = payload)
    }

    companion object {
        val BAATO_ACCESS_TOKEN: String get() = BuildConfig.BAATO_ACCESS_TOKEN
        const val BAATO_API_BASE = "https://api.baato.io/api/v1"

        /**
         * Decodes a Google/OSRM/Baato encoded polyline string into a list of latitude/longitude pairs
         * for rendering in Google Maps Compose (Polyline).
         */
        fun decodePolyline(encoded: String): List<Pair<Double, Double>> {
            val poly = ArrayList<Pair<Double, Double>>()
            var index = 0
            val len = encoded.length
            var lat = 0
            var lng = 0

            while (index < len) {
                var b: Int
                var shift = 0
                var result = 0
                do {
                    b = encoded[index++].code - 63
                    result = result or ((b and 0x1f) shl shift)
                    shift += 5
                } while (b >= 0x20)
                val dlat = if ((result and 1) != 0) (result shr 1).inv() else (result shr 1)
                lat += dlat

                shift = 0
                result = 0
                do {
                    b = encoded[index++].code - 63
                    result = result or ((b and 0x1f) shl shift)
                    shift += 5
                } while (b >= 0x20)
                val dlng = if ((result and 1) != 0) (result shr 1).inv() else (result shr 1)
                lng += dlng

                poly.add(Pair(lat / 1e5, lng / 1e5))
            }
            return poly
        }

        /**
         * Calculates the heading/bearing angle in degrees (0..360) between two coordinates,
         * used to rotate 3D isometric vehicle markers smoothly along the road.
         */
        fun calculateBearing(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Float {
            val phi1 = Math.toRadians(lat1)
            val phi2 = Math.toRadians(lat2)
            val deltaLambda = Math.toRadians(lng2 - lng1)
            val y = Math.sin(deltaLambda) * Math.cos(phi2)
            val x = Math.cos(phi1) * Math.sin(phi2) - Math.sin(phi1) * Math.cos(phi2) * Math.cos(deltaLambda)
            val theta = Math.atan2(y, x)
            val bearing = (Math.toDegrees(theta) + 360) % 360
            return bearing.toFloat()
        }
    }
}
