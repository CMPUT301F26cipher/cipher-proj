package com.example.cipherappproject.ui.map
/*
--------------------------------------------------------------------------------------
Program Name: LocationPicker.kt
Date Written: 2026-11-29
Author: Nethmini
Purpose: Map with a fixed centre pin, used by the owner to place a campsite.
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
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.MapsInitializer
import com.google.android.gms.maps.model.CameraPosition
import com.google.maps.android.compose.CameraMoveStartedReason
import com.google.maps.android.compose.CameraPositionState
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filterNotNull

/** wait for the owner to stop typing before moving the map */
private const val TYPING_DELAY_MS = 600L
private const val PICKER_ZOOM = 14f

/** The map's centre once the owner has stopped moving it, or null if there is nothing new to write. */
fun pickedPoint(centre: GeoPoint, current: GeoPoint?, movedByOwner: Boolean): GeoPoint? {
    if (!movedByOwner) return null
    if (current != null && GeoUtils.isSamePoint(centre, current)) return null
    return centre
}

/**
 * Map with a fixed pin in the middle. The owner moves the map under the pin.
 * Only reports a point after the owner moves the map, so opening the form changes nothing.
 *
 * @param point the location in the form, or null if it is blank or invalid. The map follows it.
 * @param onPointPicked called with the map's centre when the owner stops moving it
 * @param onTouch called with true while the map is touched, so the page can stop scrolling
 * @param enabled false while saving, so the map can't be moved
 */
@Composable
fun LocationPicker(
    point: GeoPoint?,
    onPointPicked: (GeoPoint) -> Unit,
    onTouch: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val context = LocalContext.current
    val camera = remember {
        // CameraUpdateFactory needs this
        MapsInitializer.initialize(context)
        CameraPositionState(
            CameraPosition.fromLatLngZoom(
                (point ?: ALBERTA).toLatLng(),
                if (point != null) PICKER_ZOOM else ALBERTA_ZOOM
            )
        )
    }
    val currentPoint by rememberUpdatedState(point)
    val currentOnPointPicked by rememberUpdatedState(onPointPicked)
    val currentOnTouch by rememberUpdatedState(onTouch)

    // map -> form
    LaunchedEffect(camera) {
        // position while still, null while moving
        snapshotFlow { if (camera.isMoving) null else camera.position }
            .filterNotNull()
            .collect { position ->
                pickedPoint(
                    centre = GeoPoint(position.target.latitude, position.target.longitude),
                    current = currentPoint,
                    movedByOwner = camera.cameraMoveStartedReason == CameraMoveStartedReason.GESTURE
                )?.let { currentOnPointPicked(it) }
            }
    }

    // form -> map
    LaunchedEffect(point) {
        if (point == null) return@LaunchedEffect
        val target = camera.position.target
        if (GeoUtils.isSamePoint(point, GeoPoint(target.latitude, target.longitude))) return@LaunchedEffect
        delay(TYPING_DELAY_MS)
        camera.move(
            CameraUpdateFactory.newLatLngZoom(point.toLatLng(), maxOf(camera.position.zoom, PICKER_ZOOM))
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(280.dp)
            .clip(RoundedCornerShape(12.dp))
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    currentOnTouch(true)
                    try {
                        do {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                        } while (event.changes.any { it.pressed })
                    } finally {
                        currentOnTouch(false)
                    }
                }
            }
            .testTag("locationPicker"),
        contentAlignment = Alignment.Center
    ) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = camera,
            uiSettings = MapUiSettings(
                scrollGesturesEnabled = enabled,
                zoomGesturesEnabled = enabled,
                zoomControlsEnabled = enabled,
                // keeps the pin in place while zooming
                scrollGesturesEnabledDuringRotateOrZoom = false,
                rotationGesturesEnabled = false,
                tiltGesturesEnabled = false,
                mapToolbarEnabled = false
            )
        )
        // raised so the tip of the icon is on the point
        Icon(
            Icons.Default.LocationOn,
            contentDescription = "Campsite pin",
            tint = Color.Red,
            modifier = Modifier
                .size(48.dp)
                .offset(y = (-20).dp)
        )
    }
}
