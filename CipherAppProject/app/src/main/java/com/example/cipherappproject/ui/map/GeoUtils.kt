package com.example.cipherappproject.ui.map
/*
--------------------------------------------------------------------------------------
Program Name: GeoUtils.kt
Date Written: 2026-11-29
Author: Nethmini
Purpose: Map location helpers shared by every map screen. No Android code, so it can be unit tested.
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-29  Nethmini   1.01     Built
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */
import com.example.cipherappproject.database.models.Campsite
import java.io.Serializable
import java.util.Locale
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/** A point on the map. Serializable so it can be kept in a SearchFilter. */
data class GeoPoint(val latitude: Double, val longitude: Double) : Serializable

/** A campsite's location, or null if its mapLocation ([lat, lng, name]) is missing or invalid. */
fun Campsite.latLngOrNull(): GeoPoint? =
    GeoUtils.parse(mapLocation.getOrNull(0).orEmpty(), mapLocation.getOrNull(1).orEmpty())

/** Middle of Alberta, shown when there is nothing else to show. */
val ALBERTA = GeoPoint(54.5, -115.0)

/**
 * Helpers for coordinates and distances.
 */
object GeoUtils {

    private const val EARTH_RADIUS_KM = 6371.0

    /** about 1 metre, in degrees */
    private const val SAME_POINT_DEGREES = 0.00001

    /** widest longitude span that still fits on a phone screen */
    private const val MAX_FIT_DEGREES = 60.0
    private const val AROUND_ALBERTA_KM = 1500.0

    /** Parses typed coordinates. Returns null if either is not a number or is out of range. */
    fun parse(latitude: String, longitude: String): GeoPoint? {
        val lat = latitude.trim().toDoubleOrNull()?.takeIf { it in -90.0..90.0 } ?: return null
        val lng = longitude.trim().toDoubleOrNull()?.takeIf { it in -180.0..180.0 } ?: return null
        return GeoPoint(lat, lng)
    }

    /** Distance between two points along the earth's surface (haversine). */
    fun distanceKm(a: GeoPoint, b: GeoPoint): Double {
        val dLat = Math.toRadians(b.latitude - a.latitude)
        val dLng = Math.toRadians(b.longitude - a.longitude)
        val h = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(a.latitude)) * cos(Math.toRadians(b.latitude)) * sin(dLng / 2).pow(2)
        return 2 * EARTH_RADIUS_KM * asin(sqrt(h.coerceIn(0.0, 1.0)))
    }

    /**
     * The points a map should start with in view. Points too far apart to see at once are
     * narrowed down to the ones around Alberta, if there are any.
     */
    fun pointsToFit(points: List<GeoPoint>): List<GeoPoint> {
        if (points.isEmpty()) return points
        val lngSpan = points.maxOf { it.longitude } - points.minOf { it.longitude }
        if (lngSpan <= MAX_FIT_DEGREES) return points
        return points.filter { distanceKm(it, ALBERTA) <= AROUND_ALBERTA_KM }.ifEmpty { points }
    }

    /** Distance from [origin] to a campsite, or null if either location is unknown. */
    fun distanceToCampsite(origin: GeoPoint?, campsite: Campsite): Double? {
        if (origin == null) return null
        return campsite.latLngOrNull()?.let { distanceKm(origin, it) }
    }

    /** Text for a campsite card, e.g. "23 km away". */
    fun distanceText(km: Double): String {
        return when {
            km < 1 -> "Less than 1 km away"
            km < 9.95 -> String.format(Locale.CANADA, "%.1f km away", km)
            else -> "${km.roundToInt()} km away"
        }
    }

    /** True if the points are within about a metre of each other. */
    fun isSamePoint(a: GeoPoint, b: GeoPoint): Boolean {
        return kotlin.math.abs(a.latitude - b.latitude) < SAME_POINT_DEGREES &&
            kotlin.math.abs(a.longitude - b.longitude) < SAME_POINT_DEGREES
    }

    /** A coordinate as text for the campsite form. Always uses a decimal point. */
    fun coordinateText(value: Double): String = String.format(Locale.US, "%.6f", value)

    /**
     * Groups campsites by their exact location, so campsites at the same place share one marker.
     * Campsites without a valid location are left out.
     */
    fun groupByLocation(campsites: List<Campsite>): Map<GeoPoint, List<Campsite>> {
        return campsites.mapNotNull { campsite -> campsite.latLngOrNull()?.let { it to campsite } }
            .groupBy({ it.first }, { it.second })
    }

    /**
     * Location names that match what the entrant has typed so far, without repeats.
     *
     * @return up to [limit] names, or none if the text is blank or already the only match
     */
    fun locationSuggestions(locationNames: List<String>, typed: String, limit: Int = 5): List<String> {
        val text = typed.trim()
        if (text.isEmpty()) return emptyList()
        val matches = locationNames.map { it.trim() }
            .filter { it.contains(text, ignoreCase = true) }
            .distinctBy { it.lowercase() }
            .sortedBy { it.lowercase() }
        if (matches.size == 1 && matches.first().equals(text, ignoreCase = true)) return emptyList()
        return matches.take(limit)
    }
}
