package com.example.cipherappproject
/*
--------------------------------------------------------------------------------------
Program Name: CampsiteSearch.kt
Date Written: Nov 2 2026
Author: Bailey Parrish
Purpose: Home screen for entrants, allows searching from user input, and displays a list of campsites
that match the given filters. Campsites in list are clickable, allowing navigation to the details for that campsite.
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-02  Bailey      1.01     Built
2026-11-17  Madison     1.02     made it run, added loading/empty messages, keeps search on back
2026-11-27  Madison     1.03     hides campsites deleted by an admin
2026-11-29  Nethmini    1.04     List/Map switch, near me, nearest first
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

/*
 * Used Anthropic Claude Opus 5.5 to update this file to work with the new database API (commit aeaa669), 2026-11-19
 */

import androidx.compose.foundation.layout.PaddingValues
import com.example.cipherappproject.ui.components.EmptyState
import com.example.cipherappproject.ui.components.LoadingMessage
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.cipherappproject.database.models.Campsite
import com.example.cipherappproject.database.provider.RepositoryDatabase
import com.example.cipherappproject.ui.map.CampsiteListMapToggle
import com.example.cipherappproject.ui.map.GeoUtils

/**
 * Entrant home screen: search filters and the list of campsites that match them.
 *
 * @param onNavigateToCampsite called with the campsite the entrant taps on
 */
@Composable
fun CampsiteSearch(
    onNavigateToCampsite: (Campsite) -> Unit,
){
    val campsiteRepository = RepositoryDatabase.campsiteRepository
    val availabilityRepository = RepositoryDatabase.campsiteAvailabilityRepository
    // campsites deleted by an admin (INACTIVE) are hidden
    val allCampsites = AdminDeletionController.visibleCampsites(campsiteRepository.campsites.value)
    var searchFilter by rememberSaveable { mutableStateOf(SearchFilter()) }
    var nearestFirst by rememberSaveable { mutableStateOf(true) }

    val isLoading = !campsiteRepository.isCampsitesLoaded.value ||
        (searchFilter.checkIn != null && !availabilityRepository.isCampsiteAvailabilitiesLoaded.value)

    val campsiteList = CampsiteListFromFilters(
        allCampsites,
        searchFilter,
        availabilityRepository::getAvailableBookingDates
    )
    val filteredCampsites =
        if (nearestFirst) campsiteList.getListNearestFirst() else campsiteList.getList()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        SearchFiltersView(
            searchFilter,
            onSearch = { searchFilter = it },
            locationNames = allCampsites.map { it.mapLocation.getOrNull(2).orEmpty() },
            nearestFirst = nearestFirst,
            onNearestFirstChange = { nearestFirst = it }
        )
        CampsiteListMapToggle(
            campsites = filteredCampsites,
            onCampsiteClick = onNavigateToCampsite,
            modifier = Modifier.weight(1f),
            origin = searchFilter.origin,
            radiusKm = searchFilter.radiusKm
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("searchResults"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                when {
                    isLoading -> item {
                        LoadingMessage("Loading campsites…")
                    }
                    filteredCampsites.isEmpty() -> item {
                        EmptyState("No campsites match your search.")
                    }
                    else -> items(filteredCampsites) { campsite ->
                        CampsiteSummary(
                            onClick = { onNavigateToCampsite(campsite) },
                            campsite = campsite,
                            distanceKm = GeoUtils.distanceToCampsite(searchFilter.origin, campsite)
                        )
                    }
                }
            }
        }
    }
}