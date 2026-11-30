package com.example.cipherappproject.ui.map
/*
--------------------------------------------------------------------------------------
Program Name: NearMeFilter.kt
Date Written: 2026-11-29
Author: Nethmini
Purpose: Near me switch and radius choices on the entrant search screen. Asks for location permission when turned on.
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-29  Nethmini   1.01     Built
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */
import com.example.cipherappproject.ui.components.StarlitChip
import android.Manifest
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.cipherappproject.SearchFilter
import kotlinx.coroutines.launch

val RADIUS_OPTIONS_KM = listOf(25, 50, 100, 250, 500)
const val DEFAULT_RADIUS_KM = 100.0

/**
 * Near me and its radius. Changes apply right away, and combine with the other filters.
 *
 * @param searchFilter the current filter
 * @param onFilterChange called with the filter when Near me or the radius changes
 * @param nearestFirst true if the results are sorted by distance
 * @param onNearestFirstChange called when sorting by distance is turned on or off
 * @param getLocation finds the device's location, null if it can't be found
 * @param trailing shown at the end of the row
 */
@Composable
fun NearMeFilter(
    searchFilter: SearchFilter,
    onFilterChange: (SearchFilter) -> Unit,
    nearestFirst: Boolean,
    onNearestFirstChange: (Boolean) -> Unit,
    getLocation: suspend (Context) -> GeoPoint? = ::currentLocation,
    trailing: @Composable () -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isLocating by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val isOn = searchFilter.origin != null
    // the filter can change while the location is being found
    val currentFilter by rememberUpdatedState(searchFilter)
    val currentOnFilterChange by rememberUpdatedState(onFilterChange)

    fun locate() {
        isLocating = true
        scope.launch {
            try {
                val origin = getLocation(context)
                if (origin != null) {
                    currentOnFilterChange(
                        currentFilter.copy(
                            origin = origin,
                            radiusKm = currentFilter.radiusKm ?: DEFAULT_RADIUS_KM
                        )
                    )
                } else {
                    message = "Could not find your location. Check that location is turned on."
                }
            } finally {
                isLocating = false
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) locate()
        else message = "Near me needs location permission. You can allow it in the app's settings."
    }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StarlitChip(
                selected = isOn,
                enabled = !isLocating,
                onClick = {
                    message = null
                    when {
                        isOn -> onFilterChange(searchFilter.copy(origin = null, radiusKm = null))
                        hasLocationPermission(context) -> locate()
                        else -> permissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    }
                },
                label = { Text(if (isLocating) "Locating..." else "Near me") },
                modifier = Modifier.testTag("nearMeChip")
            )
            if (isOn) {
                StarlitChip(
                    selected = nearestFirst,
                    onClick = { onNearestFirstChange(!nearestFirst) },
                    label = { Text("Nearest first") },
                    modifier = Modifier.testTag("nearestFirstChip")
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            trailing()
        }

        if (isOn) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .testTag("radiusOptions"),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                RADIUS_OPTIONS_KM.forEach { km ->
                    StarlitChip(
                        selected = searchFilter.radiusKm == km.toDouble(),
                        onClick = { onFilterChange(searchFilter.copy(radiusKm = km.toDouble())) },
                        label = { Text("$km km") },
                        modifier = Modifier.testTag("radius_$km")
                    )
                }
            }
        }

        message?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .padding(vertical = 4.dp)
                    .testTag("nearMeMessage")
            )
        }
    }
}
