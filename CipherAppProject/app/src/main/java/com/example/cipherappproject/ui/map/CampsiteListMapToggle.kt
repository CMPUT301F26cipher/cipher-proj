package com.example.cipherappproject.ui.map
/*
--------------------------------------------------------------------------------------
Program Name: CampsiteListMapToggle.kt
Date Written: 2026-11-29
Author: Nethmini
Purpose: List/Map switch used by the entrant search, owner campsites and admin campsites screens.
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-29  Nethmini   1.01     Built
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */
import com.example.cipherappproject.ui.components.SegmentedTabs
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.cipherappproject.CampsiteSummary
import com.example.cipherappproject.database.models.Campsite

/**
 * Switches between a campsite list and the same campsites on a map. Tapping a marker shows the
 * campsite's summary card, and tapping the card opens its details.
 * Needs a limited height, since the list or map fills the space left under the switch.
 *
 * @param campsites the campsites shown on the map
 * @param onCampsiteClick called with the campsite whose card is tapped
 * @param origin the entrant's location, if Near me is on
 * @param radiusKm the Near me radius
 * @param list the list view of the same campsites
 */
@Composable
fun CampsiteListMapToggle(
    campsites: List<Campsite>,
    onCampsiteClick: (Campsite) -> Unit,
    modifier: Modifier = Modifier,
    origin: GeoPoint? = null,
    radiusKm: Double? = null,
    list: @Composable () -> Unit,
) {
    var showMap by rememberSaveable { mutableStateOf(false) }

    Column(modifier = modifier) {
        SegmentedTabs(
            options = listOf(false, true),
            selected = showMap,
            onSelected = { showMap = it },
            label = { if (it) "Map" else "List" },
            fill = false,
            modifier = Modifier
                .align(Alignment.End)
                .padding(horizontal = 16.dp),
            optionModifier = { Modifier.testTag(if (it) "mapViewButton" else "listViewButton") }
        )

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (showMap) CampsitesOnMap(campsites, onCampsiteClick, origin, radiusKm)
            else list()
        }
    }
}

/**
 * The map half of CampsiteListMapToggle.
 */
@Composable
private fun CampsitesOnMap(
    campsites: List<Campsite>,
    onCampsiteClick: (Campsite) -> Unit,
    origin: GeoPoint?,
    radiusKm: Double?,
) {
    val groups = remember(campsites) { GeoUtils.groupByLocation(campsites) }
    val notOnMap = campsites.size - groups.values.sumOf { it.size }
    var selected by rememberSaveable { mutableStateOf<GeoPoint?>(null) }
    // empty if the selected campsites no longer match the filters
    val selectedCampsites = groups[selected].orEmpty()
    // keeps the marker above its card
    var cardHeight by remember { mutableStateOf(0.dp) }
    val density = LocalDensity.current

    Column(modifier = Modifier.fillMaxSize().padding(top = 4.dp)) {
        val note = when {
            campsites.isEmpty() -> "No campsites to show on the map."
            notOnMap == 1 -> "1 campsite has no valid map location. See the list."
            notOnMap > 1 -> "$notOnMap campsites have no valid map location. See the list."
            else -> null
        }
        note?.let {
            Text(
                it,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .testTag("mapNote")
            )
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            CampsiteMap(
                markers = groups.map { (point, here) ->
                    MapMarker(point, here.joinToString(", ") { it.campsiteName })
                },
                modifier = Modifier.fillMaxSize().testTag("campsitesMap"),
                origin = origin,
                radiusKm = radiusKm,
                selected = selected,
                onMarkerClick = { selected = it },
                onMapClick = { selected = null },
                bottomPadding = if (selectedCampsites.isEmpty()) 0.dp else cardHeight
            )
            if (selectedCampsites.isNotEmpty()) {
                SelectedCampsiteCards(
                    campsites = selectedCampsites,
                    onCampsiteClick = onCampsiteClick,
                    origin = origin,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .onSizeChanged { cardHeight = with(density) { it.height.toDp() } }
                )
            }
        }
    }
}

/**
 * Summary card(s) of the tapped marker. Campsites at the same location share a marker, so there can be several.
 */
@Composable
fun SelectedCampsiteCards(
    campsites: List<Campsite>,
    onCampsiteClick: (Campsite) -> Unit,
    origin: GeoPoint?,
    modifier: Modifier = Modifier,
) {
    ElevatedCard(
        shape = MaterialTheme.shapes.large,
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp)
            .testTag("mapCampsiteCard")
    ) {
        Column(
            modifier = Modifier
                .heightIn(max = 190.dp)
                .verticalScroll(rememberScrollState())
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (campsites.size > 1) {
                Text(
                    "${campsites.size} campsites at this location",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
            campsites.forEach { campsite ->
                CampsiteSummary(
                    onClick = { onCampsiteClick(campsite) },
                    campsite = campsite,
                    distanceKm = GeoUtils.distanceToCampsite(origin, campsite),
                    showPlaceholder = false
                )
            }
        }
    }
}
