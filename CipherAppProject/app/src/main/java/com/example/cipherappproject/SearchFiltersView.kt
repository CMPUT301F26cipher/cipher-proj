package com.example.cipherappproject
/*
--------------------------------------------------------------------------------------
Program Name: SearchFiltersView.kt
Date Written: Nov 2 2026
Author: Bailey Parrish
Purpose: Search bar and filter inputs for the entrant search screen
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-02  Bailey      1.01     Built (name only)
2026-11-18  Madison     1.02     Added location, guests, dates and error message
2026-11-29  Nethmini    1.03     Location suggestions, near me, hide filters
--------------------------------------------------------------------------------------
Future Enhancements
ability to search by tags, price
 */
import androidx.compose.foundation.layout.height
import com.example.cipherappproject.ui.components.StarlitButton
import com.example.cipherappproject.ui.components.StarlitTextButton
import com.example.cipherappproject.ui.components.StarlitTextField
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.cipherappproject.ui.map.GeoUtils
import com.example.cipherappproject.ui.map.NearMeFilter

/**
 * Lets the entrant type their filters. When Search is pressed, the input is checked and the new SearchFilter is passed up, or an error message is shown.
 *
 * @param searchFilter the current filter, used to fill in the fields
 * @param onSearch called with the new filter when the entrant presses Search or changes Near me
 * @param locationNames location names to suggest while the entrant types
 * @param nearestFirst true if the results are sorted by distance
 * @param onNearestFirstChange called when the entrant turns sorting by distance on or off
 */
@Composable
fun SearchFiltersView(
    searchFilter: SearchFilter,
    onSearch: (SearchFilter) -> Unit,
    locationNames: List<String> = emptyList(),
    nearestFirst: Boolean = true,
    onNearestFirstChange: (Boolean) -> Unit = {},
) {
    var name by rememberSaveable { mutableStateOf(searchFilter.name) }
    var location by rememberSaveable { mutableStateOf(searchFilter.location) }
    var guests by rememberSaveable { mutableStateOf(searchFilter.guests?.toString() ?: "") }
    var checkIn by rememberSaveable { mutableStateOf(searchFilter.checkIn?.toString() ?: "") }
    var checkOut by rememberSaveable { mutableStateOf(searchFilter.checkOut?.toString() ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    // hidden to leave more room for the map
    var showFilters by rememberSaveable { mutableStateOf(true) }
    var showSuggestions by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, top = 4.dp, end = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StarlitTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Campsite Name") },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
                    .testTag("searchNameBar")
            )
            StarlitButton(
                modifier = Modifier.padding(top = 8.dp).height(56.dp).testTag("searchButton"),
                onClick = {
                    showSuggestions = false
                    try {
                        onSearch(
                            SearchFilter.fromInput(
                                name, location, guests, checkIn, checkOut,
                                searchFilter.origin, searchFilter.radiusKm
                            )
                        )
                        errorMessage = null
                    } catch (e: SearchException) {
                        errorMessage = e.message
                    }
                }
            ) {
                Text("Search")
            }
        }
        if (showFilters) {
            Row(modifier = Modifier.fillMaxWidth()) {
                LocationField(
                    value = location,
                    onValueChange = {
                        location = it
                        showSuggestions = true
                    },
                    suggestions = if (showSuggestions) GeoUtils.locationSuggestions(locationNames, location) else emptyList(),
                    onPick = {
                        location = it
                        showSuggestions = false
                    },
                    onDismiss = { showSuggestions = false },
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                )
                StarlitTextField(
                    value = guests,
                    onValueChange = { guests = it },
                    label = { Text("Guests") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .weight(0.6f)
                        .testTag("searchGuestsField")
                )
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                StarlitTextField(
                    value = checkIn,
                    onValueChange = { checkIn = it },
                    label = { Text("Check-in") },
                    placeholder = { Text("yyyy-MM-dd") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                        .testTag("searchCheckInField")
                )
                StarlitTextField(
                    value = checkOut,
                    onValueChange = { checkOut = it },
                    label = { Text("Check-out") },
                    placeholder = { Text("yyyy-MM-dd") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("searchCheckOutField")
                )
            }
        }

        NearMeFilter(
            searchFilter = searchFilter,
            onFilterChange = onSearch,
            nearestFirst = nearestFirst,
            onNearestFirstChange = onNearestFirstChange,
            trailing = {
                StarlitTextButton(
                    onClick = {
                        showFilters = !showFilters
                        showSuggestions = false
                    },
                    modifier = Modifier.testTag("toggleFiltersButton")
                ) { Text(if (showFilters) "Hide filters" else "Show filters") }
            }
        )

        errorMessage?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .padding(top = 0.dp)
                    .testTag("searchError")
            )
        }
    }
}

/**
 * Location text box with a dropdown of matching location names. Any text can still be typed.
 *
 * @param suggestions names to show, or none to hide the dropdown
 * @param onPick called with the name the entrant taps
 * @param onDismiss called when the dropdown is closed
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LocationField(
    value: String,
    onValueChange: (String) -> Unit,
    suggestions: List<String>,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ExposedDropdownMenuBox(
        expanded = suggestions.isNotEmpty(),
        onExpandedChange = {},
        modifier = modifier
    ) {
        StarlitTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text("Location") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable)
                .testTag("searchLocationBar")
        )
        ExposedDropdownMenu(
            expanded = suggestions.isNotEmpty(),
            onDismissRequest = onDismiss
        ) {
            suggestions.forEach { name ->
                DropdownMenuItem(
                    text = { Text(name) },
                    onClick = { onPick(name) },
                    modifier = Modifier.testTag("locationSuggestion")
                )
            }
        }
    }
}
