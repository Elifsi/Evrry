package com.elifsi.evrry.consumer.ui.components

import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import com.elifsi.evrry.consumer.BuildConfig
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.elifsi.evrry.consumer.ui.theme.*

/**
 * 3D Isometric Vehicle Types supported by Evrry Super App
 */
enum class VehicleType {
    SCOOTER,     // Delivery Moped with Insulated Thermal Box (Quick Mart / Food)
    MOTORCYCLE,  // Two-Wheeler Moto Ride (Pathao style)
    CAB,         // City Cab / EV Sedan (Mobility)
}

/**
 * Render an authentic 3D Isometric Vehicle Marker with drop shadow,
 * radar pulse ring, and smooth heading rotation.
 */
@Composable
fun IsometricVehicleMarker(
    vehicleType: VehicleType,
    bearingDegrees: Float,
    modifier: Modifier = Modifier,
    accentColor: Color = EvrryPrimaryBlue
) {
    // Pulse animation for real-time GPS telemetry socket
    val infiniteTransition = rememberInfiniteTransition(label = "gps_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_scale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_alpha"
    )

    // Smooth heading rotation interpolation
    val animatedBearing by animateFloatAsState(
        targetValue = bearingDegrees,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "vehicle_bearing"
    )

    Box(
        modifier = modifier.size(64.dp),
        contentAlignment = Alignment.Center
    ) {
        // 1. Live Radar GPS Pulse Ring
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val baseRadius = size.width * 0.22f
            drawCircle(
                color = accentColor.copy(alpha = pulseAlpha),
                radius = baseRadius * pulseScale,
                center = center
            )
        }

        // 2. Ground Contact Ambient Shadow
        Canvas(
            modifier = Modifier
                .size(46.dp, 26.dp)
                .offset(y = 12.dp)
        ) {
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x55000000), Color(0x15000000), Color.Transparent),
                    center = Offset(size.width / 2f, size.height / 2f)
                ),
                topLeft = Offset.Zero,
                size = size
            )
        }

        // 3. 3D Isometric Vehicle Canvas (Rotated by bearing)
        Canvas(
            modifier = Modifier
                .size(48.dp)
                .graphicsLayer {
                    rotationZ = animatedBearing
                }
        ) {
            when (vehicleType) {
                VehicleType.SCOOTER -> drawIsometricDeliveryScooter(accentColor)
                VehicleType.MOTORCYCLE -> drawIsometricMotorcycle(accentColor)
                VehicleType.CAB -> drawIsometricCab(accentColor)
            }
        }
    }
}

/**
 * Draw 3D Isometric Delivery Scooter (with rear delivery cube)
 */
private fun DrawScope.drawIsometricDeliveryScooter(accent: Color) {
    val cx = size.width / 2f
    val cy = size.height / 2f

    // Under-chassis shadow
    drawOval(
        color = Color(0x33000000),
        topLeft = Offset(cx - 14f, cy - 4f),
        size = Size(28f, 16f)
    )

    // Rear Delivery Thermal Box (Elevated 3D Cube)
    // Box bottom base
    val boxBase = Path().apply {
        moveTo(cx - 9f, cy + 2f)
        lineTo(cx + 9f, cy + 2f)
        lineTo(cx + 7f, cy + 18f)
        lineTo(cx - 7f, cy + 18f)
        close()
    }
    drawPath(boxBase, color = Color(0xFF0038B3))

    // Box top facet (lit)
    val boxTop = Path().apply {
        moveTo(cx - 8f, cy - 2f)
        lineTo(cx + 8f, cy - 2f)
        lineTo(cx + 7f, cy + 10f)
        lineTo(cx - 7f, cy + 10f)
        close()
    }
    drawPath(boxTop, color = accent)

    // White "E" logo on the delivery box lid
    drawCircle(
        color = Color.White,
        radius = 3.5f,
        center = Offset(cx, cy + 4f)
    )

    // Main Scooter Chassis Body (Streamlined aero cowl)
    val bodyPath = Path().apply {
        moveTo(cx, cy - 18f)        // Front nose tip
        lineTo(cx + 6f, cy - 10f)   // Right shoulder
        lineTo(cx + 5f, cy + 4f)    // Right footboard
        lineTo(cx - 5f, cy + 4f)    // Left footboard
        lineTo(cx - 6f, cy - 10f)   // Left shoulder
        close()
    }
    drawPath(
        bodyPath,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF3880FF), accent, Color(0xFF002C99))
        )
    )

    // Dark Footboard & Rider Seat
    drawRoundRect(
        color = Color(0xFF1E293B),
        topLeft = Offset(cx - 4.5f, cy - 6f),
        size = Size(9f, 11f),
        cornerRadius = CornerRadius(3f, 3f)
    )

    // Front Windshield (Glass reflection)
    val visorPath = Path().apply {
        moveTo(cx - 3.5f, cy - 15f)
        lineTo(cx + 3.5f, cy - 15f)
        lineTo(cx + 2.5f, cy - 11f)
        lineTo(cx - 2.5f, cy - 11f)
        close()
    }
    drawPath(visorPath, color = Color(0xCCBAE6FD))

    // Front Headlight Beam (Bright Xenon Gleam)
    drawCircle(
        color = Color(0xFFFEF08A),
        radius = 2.5f,
        center = Offset(cx, cy - 18.5f)
    )

    // Handlebar & Side Mirrors
    drawLine(
        color = Color(0xFF334155),
        start = Offset(cx - 9f, cy - 12f),
        end = Offset(cx + 9f, cy - 12f),
        strokeWidth = 2.2f,
        cap = StrokeCap.Round
    )
    // Left & Right Mirrors
    drawCircle(color = Color(0xFFCBD5E1), radius = 1.8f, center = Offset(cx - 8.5f, cy - 13.5f))
    drawCircle(color = Color(0xFFCBD5E1), radius = 1.8f, center = Offset(cx + 8.5f, cy - 13.5f))
}

/**
 * Draw 3D Isometric Commuter Motorcycle
 */
private fun DrawScope.drawIsometricMotorcycle(accent: Color) {
    val cx = size.width / 2f
    val cy = size.height / 2f

    // Front & Rear Tires
    drawRoundRect(color = Color(0xFF0F172A), topLeft = Offset(cx - 2f, cy - 20f), size = Size(4f, 8f), cornerRadius = CornerRadius(2f, 2f))
    drawRoundRect(color = Color(0xFF0F172A), topLeft = Offset(cx - 2.5f, cy + 10f), size = Size(5f, 9f), cornerRadius = CornerRadius(2f, 2f))

    // Long Tank & Chassis Frame
    val tankPath = Path().apply {
        moveTo(cx, cy - 14f)
        lineTo(cx + 5.5f, cy - 7f)
        lineTo(cx + 4f, cy + 6f)
        lineTo(cx - 4f, cy + 6f)
        lineTo(cx - 5.5f, cy - 7f)
        close()
    }
    drawPath(tankPath, color = accent)

    // Double Rider Cushion Seat
    drawRoundRect(
        color = Color(0xFF334155),
        topLeft = Offset(cx - 3.5f, cy - 3f),
        size = Size(7f, 12f),
        cornerRadius = CornerRadius(3f, 3f)
    )

    // Handlebar
    drawLine(
        color = Color(0xFF64748B),
        start = Offset(cx - 10f, cy - 11f),
        end = Offset(cx + 10f, cy - 11f),
        strokeWidth = 2.4f,
        cap = StrokeCap.Round
    )
}

/**
 * Draw 3D Isometric City Cab / Car
 */
private fun DrawScope.drawIsometricCab(accent: Color) {
    val cx = size.width / 2f
    val cy = size.height / 2f

    // Cab Body Base
    drawRoundRect(
        color = Color(0xFFF59E0B), // Vibrant Taxi Amber
        topLeft = Offset(cx - 9f, cy - 18f),
        size = Size(18f, 36f),
        cornerRadius = CornerRadius(6f, 6f)
    )

    // Windshield & Windows (Glass)
    drawRoundRect(
        color = Color(0xFF0F172A),
        topLeft = Offset(cx - 7f, cy - 11f),
        size = Size(14f, 20f),
        cornerRadius = CornerRadius(3f, 3f)
    )

    // Roof Top
    drawRoundRect(
        color = Color(0xFFD97706),
        topLeft = Offset(cx - 6f, cy - 6f),
        size = Size(12f, 13f),
        cornerRadius = CornerRadius(3f, 3f)
    )

    // Taxi Roof Light Beacon
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(cx - 3.5f, cy - 4f),
        size = Size(7f, 3f),
        cornerRadius = CornerRadius(1.5f, 1.5f)
    )

    // Headlights
    drawCircle(color = Color(0xFFFEF08A), radius = 2f, center = Offset(cx - 6f, cy - 17f))
    drawCircle(color = Color(0xFFFEF08A), radius = 2f, center = Offset(cx + 6f, cy - 17f))
}

/**
 * High-Performance Interactive Map View powered by Baato.io Vector Tiles
 * and real Kathmandu navigation polylines.
 */
@Composable
fun EvrryLiveTrackingMap(
    vendorName: String,
    destinationAddress: String,
    vehicleType: VehicleType = VehicleType.SCOOTER,
    riderName: String? = "Bikash Tamang",
    etaMinutes: Int = 12,
    speedKmh: Int = 26,
    modifier: Modifier = Modifier
) {
    val baatoKey = BuildConfig.BAATO_ACCESS_TOKEN
    val vehicleEmoji = if (vehicleType == VehicleType.CAB) "🚕" else "🛵"

    val htmlContent = remember(vendorName, destinationAddress, vehicleEmoji) {
        """
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="utf-8" />
            <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
            <link rel="stylesheet" href="https://unpkg.com/maplibre-gl@3.6.2/dist/maplibre-gl.css" />
            <style>
                body, html { margin: 0; padding: 0; width: 100%; height: 100%; overflow: hidden; background: #e5e7eb; font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; }
                #map { width: 100%; height: 100%; }
                .marker {
                    display: flex;
                    align-items: center;
                    justify-content: center;
                    border-radius: 50%;
                    box-shadow: 0 3px 10px rgba(0,0,0,0.35);
                }
                .start-marker { width: 34px; height: 34px; background: #10B981; color: white; font-size: 16px; border: 2.5px solid white; }
                .dest-marker { width: 34px; height: 34px; background: #004CE8; color: white; font-size: 16px; border: 2.5px solid white; }
                .rider-marker { width: 38px; height: 38px; background: white; border: 2.5px solid #004CE8; font-size: 19px; }
            </style>
        </head>
        <body>
            <div id="map"></div>
            <script src="https://unpkg.com/maplibre-gl@3.6.2/dist/maplibre-gl.js"></script>
            <script>
                const key = '$baatoKey';
                const startPt = [85.3185, 27.7017];
                const destPt = [85.3168, 27.6782];

                const map = new maplibregl.Map({
                    container: 'map',
                    style: 'https://api.baato.io/api/v1/styles/breeze?key=' + key,
                    center: [85.3176, 27.6900],
                    zoom: 13,
                    attributionControl: false
                });

                map.on('load', () => {
                    const elStart = document.createElement('div');
                    elStart.className = 'marker start-marker';
                    elStart.innerHTML = '🏪';
                    new maplibregl.Marker(elStart).setLngLat(startPt).addTo(map);

                    const elDest = document.createElement('div');
                    elDest.className = 'marker dest-marker';
                    elDest.innerHTML = '📍';
                    new maplibregl.Marker(elDest).setLngLat(destPt).addTo(map);

                    const dirUrl = 'https://api.baato.io/api/v1/directions?key=' + key + '&points[]=' + startPt[1] + ',' + startPt[0] + '&points[]=' + destPt[1] + ',' + destPt[0] + '&mode=car';

                    fetch(dirUrl)
                        .then(r => r.json())
                        .then(res => {
                            let coords = [];
                            if (res.data && res.data.length > 0 && res.data[0].encodedPolyline) {
                                coords = decode(res.data[0].encodedPolyline);
                            }
                            if (!coords || coords.length === 0) {
                                coords = [startPt, [85.3190, 27.6950], [85.3180, 27.6880], destPt];
                            }
                            drawRoute(coords);
                            startVehicle(coords);
                        })
                        .catch(e => {
                            const fallback = [startPt, [85.3190, 27.6950], [85.3180, 27.6880], destPt];
                            drawRoute(fallback);
                            startVehicle(fallback);
                        });
                });

                function drawRoute(coords) {
                    map.addSource('route', {
                        'type': 'geojson',
                        'data': {
                            'type': 'Feature',
                            'properties': {},
                            'geometry': {
                                'type': 'LineString',
                                'coordinates': coords
                            }
                        }
                    });

                    map.addLayer({
                        'id': 'route-casing',
                        'type': 'line',
                        'source': 'route',
                        'paint': {
                            'line-color': '#ffffff',
                            'line-width': 8,
                            'line-opacity': 0.85
                        }
                    });

                    map.addLayer({
                        'id': 'route-line',
                        'type': 'line',
                        'source': 'route',
                        'paint': {
                            'line-color': '#004CE8',
                            'line-width': 5
                        }
                    });

                    const bounds = new maplibregl.LngLatBounds();
                    coords.forEach(c => bounds.extend(c));
                    map.fitBounds(bounds, { padding: 45 });
                }

                function startVehicle(coords) {
                    const elRider = document.createElement('div');
                    elRider.className = 'marker rider-marker';
                    elRider.innerHTML = '$vehicleEmoji';
                    const marker = new maplibregl.Marker(elRider).setLngLat(coords[0]).addTo(map);

                    let idx = 0;
                    setInterval(() => {
                        idx = (idx + 1) % coords.length;
                        marker.setLngLat(coords[idx]);
                    }, 1200);
                }

                function decode(str) {
                    let index = 0, len = str.length;
                    let lat = 0, lng = 0;
                    let coordinates = [];
                    while (index < len) {
                        let b, shift = 0, result = 0;
                        do {
                            b = str.charCodeAt(index++) - 63;
                            result |= (b & 0x1f) << shift;
                            shift += 5;
                        } while (b >= 0x20);
                        let dlat = ((result & 1) != 0 ? ~(result >> 1) : (result >> 1));
                        lat += dlat;

                        shift = 0;
                        result = 0;
                        do {
                            b = str.charCodeAt(index++) - 63;
                            result |= (b & 0x1f) << shift;
                            shift += 5;
                        } while (b >= 0x20);
                        let dlng = ((result & 1) != 0 ? ~(result >> 1) : (result >> 1));
                        lng += dlng;

                        coordinates.push([lng * 1e-5, lat * 1e-5]);
                    }
                    return coordinates;
                }
            </script>
        </body>
        </html>
        """.trimIndent()
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(240.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFFE2E8F0))
            .border(1.dp, EvrrySubtleBorder, RoundedCornerShape(20.dp))
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                WebView(context).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.loadWithOverviewMode = true
                    settings.useWideViewPort = true
                    settings.cacheMode = WebSettings.LOAD_DEFAULT
                    webViewClient = WebViewClient()
                    webChromeClient = WebChromeClient()
                    loadDataWithBaseURL("https://api.baato.io", htmlContent, "text/html", "UTF-8", null)
                }
            }
        )

        // Top Floating HUD (Live Baato Telemetry, Speed & ETA)
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 10.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xEEFFFFFF))
                .border(1.dp, EvrrySubtleBorder, RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF10B981))
            )
            Text(
                text = "Baato.io Live Map",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = EvrryDarkCharcoal
            )
            Text(
                text = "•",
                fontSize = 11.sp,
                color = EvrryMutedText
            )
            Text(
                text = "$speedKmh km/h",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = EvrryPrimaryBlue
            )
            Text(
                text = "•",
                fontSize = 11.sp,
                color = EvrryMutedText
            )
            Text(
                text = "ETA: ~$etaMinutes min",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF047857)
            )
        }

        // Bottom Location Pill (Kathmandu Corridor)
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 12.dp, bottom = 10.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xDD0F172A))
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Navigation,
                contentDescription = "Bearing",
                tint = Color.White,
                modifier = Modifier.size(11.dp)
            )
            Text(
                text = "$vendorName → $destinationAddress",
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
