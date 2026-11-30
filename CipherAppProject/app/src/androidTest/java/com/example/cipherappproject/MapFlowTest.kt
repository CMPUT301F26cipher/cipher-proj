package com.example.cipherappproject

/*
--------------------------------------------------------------------------------------
Program Name: MapFlowTest.kt
Date Written: 2026-11-29
Author: Nethmini Mackenzy
Purpose: UI tests for the map features
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-29  Nethmini  1.01     Built
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

import android.Manifest
import android.app.Instrumentation
import android.content.Intent
import android.content.IntentFilter
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.cipherappproject.database.models.Campsite
import com.example.cipherappproject.reservations.ReservationRow
import com.example.cipherappproject.ui.campsite.CampsiteDetailView
import com.example.cipherappproject.ui.campsite.CampsiteFormFields
import com.example.cipherappproject.ui.campsite.CampsiteFormState
import com.example.cipherappproject.ui.campsite.FindOnMapButton
import com.example.cipherappproject.ui.campsite.RegisterCampsiteView
import com.example.cipherappproject.ui.map.CampsiteListMapToggle
import com.example.cipherappproject.ui.map.GeoPoint
import com.example.cipherappproject.ui.map.NearMeFilter
import com.example.cipherappproject.ui.map.SelectedCampsiteCards
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

/**
 * UI tests for the maps: campsite details, the List/Map switch, the owner's pin picker, the
 * entrant's Near me filter (WOW 3) and location suggestions. Nothing is saved to the database.
 */
@RunWith(AndroidJUnit4::class)
class MapFlowTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val edmonton = GeoPoint(53.5461, -113.4938)

    private fun campsite(id: String, vararg mapLocation: String) = Campsite(
        campsiteId = "test-map-$id",
        campsiteName = "Camp $id",
        mapLocation = mapLocation.toList(),
        maxGuests = 4
    )

    private val jasper = campsite("Jasper", "52.873", "-118.082", "Jasper, AB")
    private val invalid = campsite("Invalid", "x", "y", "Nowhere")

    private fun grantLocation() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        instrumentation.uiAutomation.grantRuntimePermission(
            instrumentation.targetContext.packageName, Manifest.permission.ACCESS_COARSE_LOCATION
        )
    }

    // ---------- details (Feature 7, US 01.01.05, 02.01.04) ----------

    @Test
    fun details_showMapAndOpenLargerOne() {
        composeRule.setContent { CampsiteDetailView(jasper, isOwner = false, onEditClick = {}) }
        composeRule.onNodeWithTag("campsiteLocationMap").assertIsDisplayed()

        composeRule.onNodeWithTag("expandMapButton").performClick()
        composeRule.onNodeWithTag("expandedMap").assertIsDisplayed()
        composeRule.onNodeWithTag("closeMapButton").performClick()
        composeRule.onNodeWithTag("expandedMap").assertDoesNotExist()
    }

    @Test
    fun details_invalidLocation_hasNoMapOrDirections() {
        composeRule.setContent { CampsiteDetailView(invalid, isOwner = false, onEditClick = {}) }
        composeRule.onNodeWithText("Camp Invalid").assertIsDisplayed()
        composeRule.onNodeWithTag("campsiteLocationMap").assertDoesNotExist()
        composeRule.onNodeWithTag("getDirectionsButton").assertDoesNotExist()
    }

    @Test
    fun details_directionsOpenMapApp() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val filter = IntentFilter(Intent.ACTION_VIEW).apply { addDataScheme("geo") }
        val monitor = Instrumentation.ActivityMonitor(filter, null, true)
        instrumentation.addMonitor(monitor)
        try {
            composeRule.setContent { CampsiteDetailView(jasper, isOwner = false, onEditClick = {}) }
            composeRule.onNodeWithTag("getDirectionsButton").performClick()
            composeRule.waitUntil(5_000) { monitor.hits == 1 }
        } finally {
            instrumentation.removeMonitor(monitor)
        }
    }

    // ---------- List/Map switch (US 02.03.01, 03.04.01, WOW 3) ----------

    private fun showToggle(campsites: List<Campsite>, onClick: (Campsite) -> Unit = {}) {
        composeRule.setContent {
            CampsiteListMapToggle(campsites, onClick, Modifier.fillMaxSize()) {
                androidx.compose.material3.Text("the list")
            }
        }
    }

    @Test
    fun toggle_switchesBetweenListAndMap() {
        showToggle(listOf(jasper))
        composeRule.onNodeWithText("the list").assertIsDisplayed()
        composeRule.onNodeWithTag("campsitesMap").assertDoesNotExist()

        composeRule.onNodeWithTag("mapViewButton").performClick()
        composeRule.onNodeWithTag("campsitesMap").assertIsDisplayed()
        composeRule.onNodeWithText("the list").assertDoesNotExist()
        composeRule.onNodeWithTag("mapNote").assertDoesNotExist()

        composeRule.onNodeWithTag("listViewButton").performClick()
        composeRule.onNodeWithText("the list").assertIsDisplayed()
    }

    @Test
    fun toggle_saysWhenCampsitesAreNotOnTheMap() {
        showToggle(listOf(jasper, invalid))
        composeRule.onNodeWithTag("mapViewButton").performClick()
        composeRule.onNodeWithText("1 campsite has no valid map location. See the list.").assertIsDisplayed()
    }

    @Test
    fun toggle_noCampsites_showsMessage() {
        showToggle(emptyList())
        composeRule.onNodeWithTag("mapViewButton").performClick()
        composeRule.onNodeWithText("No campsites to show on the map.").assertIsDisplayed()
    }

    /** Needs a real map: the only marker is in the middle, its icon just above the centre. */
    @Test
    fun toggle_markerTapShowsCardThenReportsCampsite() {
        var tapped: Campsite? = null
        showToggle(listOf(jasper)) { tapped = it }
        composeRule.onNodeWithTag("mapViewButton").performClick()

        composeRule.waitUntil(30_000) {
            composeRule.onNodeWithTag("campsitesMap").performTouchInput {
                down(center - Offset(0f, 45f))
                up()
            }
            Thread.sleep(1_500)
            composeRule.onAllNodesWithTag("mapCampsiteCard").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Camp Jasper").performClick()
        assertEquals(jasper.campsiteId, tapped?.campsiteId)
    }

    @Test
    fun cards_sharedLocation_listsEveryCampsiteWithDistance() {
        var tapped: Campsite? = null
        composeRule.setContent {
            SelectedCampsiteCards(
                campsites = listOf(jasper, jasper.copy(campsiteId = "test-2", campsiteName = "Second")),
                onCampsiteClick = { tapped = it },
                origin = edmonton
            )
        }
        composeRule.onNodeWithText("2 campsites at this location").assertIsDisplayed()
        composeRule.onAllNodesWithTag("campsiteDistance", useUnmergedTree = true).assertCountEquals(2)
        composeRule.onNodeWithText("Second").performScrollTo().performClick()
        assertEquals("test-2", tapped?.campsiteId)
    }

    // ---------- distance on cards ----------

    @Test
    fun summary_showsDistanceOnlyWhenKnown() {
        composeRule.setContent {
            Column {
                CampsiteSummary(onClick = {}, campsite = jasper, distanceKm = 23.2)
                CampsiteSummary(onClick = {}, campsite = jasper)
            }
        }
        composeRule.onAllNodesWithTag("campsiteDistance", useUnmergedTree = true).assertCountEquals(1)
        composeRule.onNodeWithText("23 km away").assertIsDisplayed()
    }

    // ---------- near me (WOW 3) ----------

    private var filter by mutableStateOf(SearchFilter(name = "pine"))
    private var nearestFirst by mutableStateOf(true)

    private fun showNearMe(location: GeoPoint?) {
        composeRule.setContent {
            NearMeFilter(
                searchFilter = filter,
                onFilterChange = { filter = it },
                nearestFirst = nearestFirst,
                onNearestFirstChange = { nearestFirst = it },
                getLocation = { location }
            )
        }
    }

    @Test
    fun nearMe_onAndOff_keepsOtherFilters() {
        grantLocation()
        showNearMe(edmonton)
        composeRule.onNodeWithTag("radiusOptions").assertDoesNotExist()
        composeRule.onNodeWithTag("nearestFirstChip").assertDoesNotExist()

        composeRule.onNodeWithTag("nearMeChip").performClick()
        composeRule.waitUntil(5_000) { filter.origin != null }
        assertEquals(edmonton, filter.origin)
        assertEquals(100.0, filter.radiusKm!!, 0.0)
        assertEquals("pine", filter.name)
        composeRule.onNodeWithTag("radius_100").assertIsSelected()

        composeRule.onNodeWithTag("nearMeChip").performClick()
        composeRule.runOnIdle { assertEquals(SearchFilter(name = "pine"), filter) }
    }

    @Test
    fun nearMe_radiusAndSortCanBeChanged() {
        grantLocation()
        showNearMe(edmonton)
        composeRule.onNodeWithTag("nearMeChip").performClick()
        composeRule.waitUntil(5_000) { filter.origin != null }

        composeRule.onNodeWithTag("radius_500").performScrollTo().performClick()
        composeRule.onNodeWithTag("radius_500").assertIsSelected()
        composeRule.onNodeWithTag("nearestFirstChip").performClick()
        composeRule.runOnIdle {
            assertEquals(500.0, filter.radiusKm!!, 0.0)
            assertFalse(nearestFirst)
        }
    }

    @Test
    fun nearMe_locationNotFound_staysOffWithMessage() {
        grantLocation()
        showNearMe(null)
        composeRule.onNodeWithTag("nearMeChip").performClick()
        composeRule.onNodeWithTag("nearMeMessage").assertIsDisplayed()
        composeRule.runOnIdle { assertNull(filter.origin) }
    }

    // ---------- location suggestions (US 01.01.02) ----------

    @Test
    fun locationSuggestions_pickFillsTheField() {
        var searched: SearchFilter? = null
        composeRule.setContent {
            SearchFiltersView(
                SearchFilter(), onSearch = { searched = it },
                locationNames = listOf("Jasper, AB", "Banff, AB", "jasper, ab")
            )
        }
        composeRule.onNodeWithTag("searchLocationBar").performTextInput("jas")
        composeRule.onAllNodesWithTag("locationSuggestion").assertCountEquals(1)
        composeRule.onNodeWithTag("locationSuggestion").performClick()
        composeRule.onNodeWithTag("locationSuggestion").assertDoesNotExist()
        composeRule.onNodeWithTag("searchButton").performClick()
        composeRule.runOnIdle { assertEquals("Jasper, AB", searched?.location) }
    }

    @Test
    fun locationSuggestions_freeTextStillWorksAndKeepsNearMe() {
        var searched: SearchFilter? = null
        composeRule.setContent {
            SearchFiltersView(
                SearchFilter(origin = edmonton, radiusKm = 50.0), onSearch = { searched = it },
                locationNames = listOf("Jasper, AB")
            )
        }
        composeRule.onNodeWithTag("searchLocationBar").performTextInput("jas")
        composeRule.onNodeWithTag("searchButton").performClick()
        composeRule.onNodeWithTag("locationSuggestion").assertDoesNotExist()
        composeRule.runOnIdle {
            assertEquals(SearchFilter(location = "jas", origin = edmonton, radiusKm = 50.0), searched)
        }
    }

    @Test
    fun hideFilters_keepsTypedText() {
        composeRule.setContent { SearchFiltersView(SearchFilter(), onSearch = {}) }
        composeRule.onNodeWithTag("searchGuestsField").performTextInput("3")
        composeRule.onNodeWithTag("toggleFiltersButton").performClick()
        composeRule.onNodeWithTag("searchGuestsField").assertDoesNotExist()
        composeRule.onNodeWithTag("toggleFiltersButton").performClick()
        composeRule.onNodeWithTag("searchGuestsField").assertTextContains("3")
    }

    // ---------- owner's pin picker (US 02.01.02, 02.01.03) ----------

    @Test
    fun picker_openingTheFormChangesNothing() {
        val state = CampsiteFormState(null)
        composeRule.setContent { CampsiteFormFields(state) }
        composeRule.onNodeWithTag("locationPicker").assertExists()
        Thread.sleep(2_000)
        composeRule.runOnIdle {
            assertEquals("", state.latitude)
            assertEquals("", state.longitude)
        }
    }

    /** Needs a real map: drags it and checks the pin's position is written to the form. */
    @Test
    fun picker_movingTheMapWritesCoordinates() {
        val state = CampsiteFormState(jasper)
        composeRule.setContent { CampsiteFormFields(state) }
        composeRule.waitUntil(30_000) {
            // real touches, the map ignores the test rule's swipes
            val bounds = composeRule.onNodeWithTag("locationPicker").fetchSemanticsNode().boundsInWindow
            val x = bounds.center.x.toInt()
            val y = bounds.center.y.toInt()
            InstrumentationRegistry.getInstrumentation().uiAutomation
                .executeShellCommand("input swipe $x $y $x ${y + 200} 400")
                // closing it early would stop the swipe
                .let { ParcelFileDescriptor.AutoCloseInputStream(it).use { out -> out.readBytes() } }
            // map moves in real time, the form is updated on the test clock
            Thread.sleep(1_500)
            composeRule.waitForIdle()
            composeRule.mainClock.advanceTimeBy(500)
            state.latitude != "52.873"
        }
        composeRule.waitForIdle()
        val point = state.point()
        assertNotNull(point)
        // dragged down, so the pin is further north
        assertTrue(point!!.latitude > 52.873)
        assertEquals(-118.082, point.longitude, 0.05)

        // typing after a drag is not overwritten by the map following it
        composeRule.onNodeWithTag("campsiteLatitudeField").performTextReplacement("51.2")
        composeRule.mainClock.advanceTimeBy(1_000)
        Thread.sleep(1_500)
        composeRule.waitForIdle()
        assertEquals("51.2", state.latitude)
    }

    @Test
    fun picker_typedCoordinatesAreKept() {
        val state = CampsiteFormState(jasper)
        composeRule.setContent { CampsiteFormFields(state) }
        composeRule.onNodeWithTag("campsiteLatitudeField").performTextReplacement("51.2")
        // longer than the delay before the map follows
        Thread.sleep(2_500)
        composeRule.runOnIdle {
            assertEquals("51.2", state.latitude)
            assertEquals("-118.082", state.longitude)
        }
    }

    @Test
    fun picker_isOnTheRegisterScreen() {
        composeRule.setContent { RegisterCampsiteView(ownerId = "test-owner", onSaveSuccess = {}) }
        composeRule.onNodeWithTag("locationPicker").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("findOnMapButton").assertIsNotEnabled()
    }

    @Test
    fun findOnMap_passesUpTheLocation() {
        var found: GeoPoint? = null
        var searched = ""
        composeRule.setContent {
            FindOnMapButton(" Hinton, AB ", onFound = { found = it }, findPlace = { searched = it; edmonton })
        }
        composeRule.onNodeWithTag("findOnMapButton").performClick()
        composeRule.runOnIdle {
            assertEquals("Hinton, AB", searched)
            assertEquals(edmonton, found)
        }
        composeRule.onNodeWithTag("findOnMapError").assertDoesNotExist()
    }

    @Test
    fun findOnMap_notFound_showsMessage() {
        var found = false
        composeRule.setContent { FindOnMapButton("zzz", onFound = { found = true }, findPlace = { null }) }
        composeRule.onNodeWithTag("findOnMapButton").performClick()
        composeRule.onNodeWithText("Location not found").assertIsDisplayed()
        assertFalse(found)
    }

    @Test
    fun findOnMap_noConnection_showsMessage() {
        composeRule.setContent {
            FindOnMapButton("Jasper", onFound = {}, findPlace = { throw IOException("offline") })
        }
        composeRule.onNodeWithTag("findOnMapButton").performClick()
        composeRule.onNodeWithText("Could not search", substring = true).assertIsDisplayed()
    }

    // ---------- reservations (US 01.06.01) ----------

    @Test
    fun reservationRow_directionsOnlyWhenThereIsALocation() {
        var clicked = false
        var hasLocation by mutableStateOf(true)
        composeRule.setContent {
            ReservationRow("", "Camp", "Owner", "Jul 1 - Jul 2",
                onDirectionsClick = if (hasLocation) ({ clicked = true }) else null)
        }
        composeRule.onNodeWithTag("reservationDirections").performClick()
        assertTrue(clicked)
        hasLocation = false
        composeRule.onNodeWithTag("reservationDirections").assertDoesNotExist()
    }
}
