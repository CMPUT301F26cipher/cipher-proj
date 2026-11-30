package com.example.cipherappproject.ui.map
/*
--------------------------------------------------------------------------------------
Program Name: CampsiteMap.kt
Date Written: 2026-11-29
Author: Nethmini
Purpose: Map with one or more campsite markers, and the single campsite map on the details page.
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-29  Nethmini   1.01     Built
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

/*
 * Used Anthropic Claude Opus 5.5 heavily for Google Maps and location API interaction, 2026-11-29
 */
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.toArgb
import com.example.cipherappproject.ui.components.StarlitTextButton
import com.example.cipherappproject.ui.theme.White
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.Circle
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapEffect
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.MapsComposeExperimentalApi
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min

const val ALBERTA_ZOOM = 5f
const val CAMPSITE_ZOOM = 12f

private const val KM_PER_DEGREE = 111.32

/** wider than this (in degrees) is fitted to its bounds, smaller is shown at CAMPSITE_ZOOM */
private const val MIN_FIT_DEGREES = 0.02

/** Converts to the point type the Google Maps library uses. */
fun GeoPoint.toLatLng() = LatLng(latitude, longitude)

/**
 * One marker on a CampsiteMap.
 *
 * @property title shown above the marker when it is tapped
 */
data class MapMarker(val point: GeoPoint, val title: String)

/**
 * Map with markers. Starts with every marker (and the radius circle) in view.
 * A marker tap is passed up if [onMarkerClick] is given, otherwise the marker's title is shown.
 *
 * @param markers the markers to show
 * @param origin the entrant's location, shown as a blue dot
 * @param radiusKm radius of the circle around the origin
 * @param selected the marker to highlight
 * @param onMarkerClick called with the tapped marker's location
 * @param onMapClick called when the map is tapped outside a marker
 * @param scrollEnabled false inside a scrolling page, so a swipe scrolls the page instead
 * @param bottomPadding space at the bottom covered by something else
 */
@OptIn(MapsComposeExperimentalApi::class)
@Composable
fun CampsiteMap(
    markers: List<MapMarker>,
    modifier: Modifier = Modifier,
    origin: GeoPoint? = null,
    radiusKm: Double? = null,
    selected: GeoPoint? = null,
    onMarkerClick: ((GeoPoint) -> Unit)? = null,
    onMapClick: () -> Unit = {},
    scrollEnabled: Boolean = true,
    bottomPadding: Dp = 0.dp,
) {
    val camera = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            (markers.singleOrNull()?.point ?: ALBERTA).toLatLng(),
            if (markers.size == 1) CAMPSITE_ZOOM else ALBERTA_ZOOM
        )
    }
    // what the camera was last fitted to, so coming back to the map keeps the user's position
    var fittedTo by rememberSaveable { mutableStateOf("") }
    val fitKey = "${markers.map { it.point }}|$origin|$radiusKm"

    val accent = MaterialTheme.colorScheme.primary
    val markerHue = hueOf(MaterialTheme.colorScheme.secondary)
    val selectedHue = hueOf(MaterialTheme.colorScheme.tertiary)

    BoxWithConstraints(modifier = modifier) {
        val widthPx = constraints.maxWidth
        val heightPx = constraints.maxHeight
        val bottomPaddingPx = with(LocalDensity.current) { bottomPadding.roundToPx() }

        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = camera,
            uiSettings = MapUiSettings(
                scrollGesturesEnabled = scrollEnabled,
                scrollGesturesEnabledDuringRotateOrZoom = scrollEnabled,
                rotationGesturesEnabled = false,
                tiltGesturesEnabled = false,
                // directions have their own button
                mapToolbarEnabled = false
            ),
            contentPadding = PaddingValues(bottom = bottomPadding),
            onMapClick = { onMapClick() }
        ) {
            MapEffect(fitKey) { map ->
                val points = GeoUtils.pointsToFit(markers.map { it.point }) + circlePoints(origin, radiusKm)
                if (fitKey == fittedTo || points.isEmpty()) return@MapEffect
                val bounds = boundsOf(points)
                val small = bounds.northeast.latitude - bounds.southwest.latitude < MIN_FIT_DEGREES &&
                    bounds.northeast.longitude - bounds.southwest.longitude < MIN_FIT_DEGREES
                map.moveCamera(
                    if (small) CameraUpdateFactory.newLatLngZoom(bounds.center, CAMPSITE_ZOOM)
                    else CameraUpdateFactory.newLatLngBounds(
                        bounds, widthPx, heightPx, min(widthPx, heightPx) / 8
                    )
                )
                fittedTo = fitKey
            }

            // moves the selected marker out from under the card
            MapEffect(selected, bottomPadding) { map ->
                if (selected == null || bottomPadding == 0.dp) return@MapEffect
                val y = map.projection.toScreenLocation(selected.toLatLng()).y
                if (y > heightPx - bottomPaddingPx) {
                    map.animateCamera(CameraUpdateFactory.newLatLng(selected.toLatLng()))
                }
            }

            markers.forEach { marker ->
                key(marker.point) {
                    Marker(
                        state = rememberUpdatedMarkerState(position = marker.point.toLatLng()),
                        title = marker.title,
                        icon = BitmapDescriptorFactory.defaultMarker(
                            if (marker.point == selected) selectedHue
                            else markerHue
                        ),
                        // above the location dot
                        zIndex = if (marker.point == selected) 2f else 1f,
                        onClick = {
                            onMarkerClick?.invoke(marker.point)
                            onMarkerClick != null
                        }
                    )
                }
            }

            if (origin != null) {
                Marker(
                    state = rememberUpdatedMarkerState(position = origin.toLatLng()),
                    title = "You are here",
                    icon = remember { locationDot(accent.toArgb()) },
                    anchor = Offset(0.5f, 0.5f)
                )
                if (radiusKm != null) {
                    Circle(
                        center = origin.toLatLng(),
                        radius = radiusKm * 1000,
                        fillColor = accent.copy(alpha = 0.13f),
                        strokeColor = accent,
                        strokeWidth = 4f
                    )
                }
            }
        }
    }
}

/** Blue dot with a white edge. */
private fun locationDot(color: Int): BitmapDescriptor {
    val size = 56
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    paint.color = White.toArgb()
    canvas.drawCircle(size / 2f, size / 2f, size / 2f, paint)
    paint.color = color
    canvas.drawCircle(size / 2f, size / 2f, size / 2f - 8, paint)
    return BitmapDescriptorFactory.fromBitmap(bitmap)
}

private fun hueOf(color: Color): Float {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(color.toArgb(), hsv)
    return hsv[0]
}

/** Points at the edges of the radius circle, so the whole circle can be kept in view. */
private fun circlePoints(origin: GeoPoint?, radiusKm: Double?): List<GeoPoint> {
    if (origin == null) return emptyList()
    if (radiusKm == null) return listOf(origin)
    val dLat = radiusKm / KM_PER_DEGREE
    val dLng = dLat / max(0.1, cos(Math.toRadians(origin.latitude)))
    return listOf(
        origin.copy(latitude = (origin.latitude + dLat).coerceAtMost(90.0)),
        origin.copy(latitude = (origin.latitude - dLat).coerceAtLeast(-90.0)),
        origin.copy(longitude = origin.longitude + dLng),
        origin.copy(longitude = origin.longitude - dLng)
    )
}

private fun boundsOf(points: List<GeoPoint>): LatLngBounds {
    val builder = LatLngBounds.builder()
    points.forEach { builder.include(it.toLatLng()) }
    return builder.build()
}

/**
 * A single campsite on a map with a directions button, for the details page. The map can be opened full screen to move around.
 *
 * @param point the campsite's location
 * @param title the campsite's name
 */
@Composable
fun CampsiteLocationMap(point: GeoPoint, title: String, modifier: Modifier = Modifier) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val markers = listOf(MapMarker(point, title))

    Column(modifier = modifier) {
        CampsiteMap(
            markers = markers,
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(MaterialTheme.shapes.medium)
                .testTag("campsiteLocationMap"),
            onMapClick = { expanded = true },
            scrollEnabled = false
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            DirectionsButton(point = point, label = title)
            StarlitTextButton(
                onClick = { expanded = true },
                modifier = Modifier.testTag("expandMapButton")
            ) { Text("View larger map") }
        }
    }

    if (expanded) {
        Dialog(
            onDismissRequest = { expanded = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(modifier = Modifier.fillMaxSize().safeDrawingPadding().testTag("expandedMap")) {
                CampsiteMap(markers = markers, modifier = Modifier.fillMaxSize())
                FilledTonalIconButton(
                    onClick = { expanded = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .testTag("closeMapButton")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close map")
                }
            }
        }
    }
}
