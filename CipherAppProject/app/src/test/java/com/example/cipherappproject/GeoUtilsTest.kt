package com.example.cipherappproject

/*
--------------------------------------------------------------------------------------
Program Name: GeoUtilsTest.kt
Date Written: 2026-11-29
Author: Nethmini Mackenzy
Purpose: Unit tests for GeoUtils
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-29  Nethmini  1.01     Built
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

import com.example.cipherappproject.database.models.Campsite
import com.example.cipherappproject.ui.map.ALBERTA
import com.example.cipherappproject.ui.map.GeoPoint
import com.example.cipherappproject.ui.map.GeoUtils
import com.example.cipherappproject.ui.map.directionsUri
import com.example.cipherappproject.ui.map.latLngOrNull
import com.example.cipherappproject.ui.map.pickedPoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

/**
 * Tests the map helpers: reading a campsite's location, distances, marker groups, location
 * suggestions, the pin picker rule and the directions link.
 */
class GeoUtilsTest {

    private val edmonton = GeoPoint(53.5461, -113.4938)
    private val calgary = GeoPoint(51.0447, -114.0719)

    private fun campsite(vararg mapLocation: String, id: String = "1") =
        Campsite(campsiteId = id, mapLocation = mapLocation.toList())

    // ---------- latLngOrNull ----------

    @Test
    fun latLng_validLocation_isParsed() {
        assertEquals(GeoPoint(52.87, -118.08), campsite("52.87", "-118.08", "Jasper, AB").latLngOrNull())
        assertEquals(GeoPoint(43.0, -120.0), campsite(" 43 ", "-120", "Edmonton").latLngOrNull())
        // the name is not needed
        assertEquals(GeoPoint(1.0, 2.0), campsite("1", "2").latLngOrNull())
    }

    @Test
    fun latLng_missingLocation_isNull() {
        assertNull(campsite().latLngOrNull())
        assertNull(campsite("52.87").latLngOrNull())
        assertNull(campsite("", "", "Jasper").latLngOrNull())
    }

    @Test
    fun latLng_invalidNumbers_areNull() {
        assertNull(campsite("abc", "-118").latLngOrNull())
        assertNull(campsite("52", "x").latLngOrNull())
        assertNull(campsite("NaN", "0").latLngOrNull())
        assertNull(campsite("0", "Infinity").latLngOrNull())
    }

    @Test
    fun latLng_outOfRange_isNull() {
        assertNull(campsite("90.1", "0").latLngOrNull())
        assertNull(campsite("0", "-180.1").latLngOrNull())
        assertEquals(GeoPoint(-90.0, 180.0), campsite("-90", "180").latLngOrNull())
    }

    // ---------- distance ----------

    @Test
    fun distance_knownCities() {
        assertEquals(281.0, GeoUtils.distanceKm(edmonton, calgary), 3.0)
    }

    @Test
    fun distance_isSymmetricAndZeroForSamePoint() {
        assertEquals(GeoUtils.distanceKm(edmonton, calgary), GeoUtils.distanceKm(calgary, edmonton), 1e-9)
        assertEquals(0.0, GeoUtils.distanceKm(edmonton, edmonton), 0.0)
    }

    @Test
    fun distance_acrossDateLineAndPoles() {
        assertEquals(22.2, GeoUtils.distanceKm(GeoPoint(0.0, 179.9), GeoPoint(0.0, -179.9)), 0.2)
        assertEquals(20015.0, GeoUtils.distanceKm(GeoPoint(90.0, 0.0), GeoPoint(-90.0, 0.0)), 1.0)
    }

    @Test
    fun distanceToCampsite_unknownIsNull() {
        assertNull(GeoUtils.distanceToCampsite(null, campsite("52", "-118")))
        assertNull(GeoUtils.distanceToCampsite(edmonton, campsite("x", "y")))
        assertEquals(0.0, GeoUtils.distanceToCampsite(edmonton, campsite("53.5461", "-113.4938"))!!, 1e-9)
    }

    @Test
    fun distanceText_isRounded() {
        assertEquals("Less than 1 km away", GeoUtils.distanceText(0.4))
        assertEquals("1.0 km away", GeoUtils.distanceText(1.0))
        assertEquals("9.9 km away", GeoUtils.distanceText(9.94))
        assertEquals("10 km away", GeoUtils.distanceText(9.96))
        assertEquals("23 km away", GeoUtils.distanceText(23.4))
    }

    // ---------- markers ----------

    @Test
    fun groupByLocation_sharesMarkersAndSkipsInvalid() {
        val groups = GeoUtils.groupByLocation(
            listOf(
                campsite("1", "2", id = "a"), campsite("1.0", "2.0", id = "b"),
                campsite("3", "4", id = "c"), campsite("bad", "4", id = "d")
            )
        )
        assertEquals(2, groups.size)
        assertEquals(listOf("a", "b"), groups[GeoPoint(1.0, 2.0)]!!.map { it.campsiteId })
        assertEquals(listOf("c"), groups[GeoPoint(3.0, 4.0)]!!.map { it.campsiteId })
    }

    @Test
    fun pointsToFit_closePoints_areAllKept() {
        assertEquals(listOf(edmonton, calgary), GeoUtils.pointsToFit(listOf(edmonton, calgary)))
        assertTrue(GeoUtils.pointsToFit(emptyList()).isEmpty())
    }

    @Test
    fun pointsToFit_farApart_keepsOnesAroundAlberta() {
        val farAway = GeoPoint(67.0, 67.0)
        assertEquals(listOf(edmonton), GeoUtils.pointsToFit(listOf(edmonton, farAway)))
        // none near Alberta, so all are kept
        val alsoFar = GeoPoint(0.0, -10.0)
        assertEquals(listOf(farAway, alsoFar), GeoUtils.pointsToFit(listOf(farAway, alsoFar)))
    }

    // ---------- location suggestions ----------

    private val names = listOf("Jasper, AB", "Banff, AB", "jasper, ab", "", "  ", "Hinton, AB ")

    @Test
    fun suggestions_matchAnyPartIgnoringCaseWithoutRepeats() {
        assertEquals(listOf("Jasper, AB"), GeoUtils.locationSuggestions(names, "JAS"))
        assertEquals(listOf("Banff, AB", "Hinton, AB", "Jasper, AB"), GeoUtils.locationSuggestions(names, ", a"))
    }

    @Test
    fun suggestions_blankOrNoMatch_isEmpty() {
        assertTrue(GeoUtils.locationSuggestions(names, "  ").isEmpty())
        assertTrue(GeoUtils.locationSuggestions(names, "zzz").isEmpty())
        assertTrue(GeoUtils.locationSuggestions(emptyList(), "a").isEmpty())
    }

    @Test
    fun suggestions_alreadyTypedInFull_isEmpty() {
        assertTrue(GeoUtils.locationSuggestions(names, "banff, ab").isEmpty())
    }

    @Test
    fun suggestions_areLimited() {
        val many = (1..9).map { "Place $it" }
        assertEquals(5, GeoUtils.locationSuggestions(many, "place").size)
    }

    // ---------- pin picker ----------

    @Test
    fun pickedPoint_onlyWhenOwnerMovedTheMap() {
        assertNull(pickedPoint(edmonton, null, movedByOwner = false))
        assertNull(pickedPoint(edmonton, calgary, movedByOwner = false))
        assertEquals(edmonton, pickedPoint(edmonton, null, movedByOwner = true))
        assertEquals(edmonton, pickedPoint(edmonton, calgary, movedByOwner = true))
    }

    @Test
    fun pickedPoint_sameSpot_isNotRewritten() {
        val almost = edmonton.copy(latitude = edmonton.latitude + 0.000001)
        assertNull(pickedPoint(almost, edmonton, movedByOwner = true))
        assertTrue(GeoUtils.isSamePoint(almost, edmonton))
        assertFalse(GeoUtils.isSamePoint(ALBERTA, edmonton))
    }

    @Test
    fun coordinateText_usesDecimalPointInEveryLocale() {
        val original = Locale.getDefault()
        try {
            Locale.setDefault(Locale.GERMANY)
            assertEquals("52.873000", GeoUtils.coordinateText(52.873))
            assertEquals("-118.082346", GeoUtils.coordinateText(-118.0823456))
        } finally {
            Locale.setDefault(original)
        }
    }

    // ---------- directions ----------

    @Test
    fun directionsUri_hasPointAndEncodedLabel() {
        assertEquals(
            "geo:52.5,-118.0?q=52.5%2C-118.0%28Pine%20%26%20Ridge%29",
            directionsUri(GeoPoint(52.5, -118.0), "Pine & Ridge")
        )
    }

    @Test
    fun directionsUri_bracketsInNameAreRemoved() {
        assertTrue(directionsUri(edmonton, "Site (A)").endsWith("%28Site%20A%29"))
    }
}
