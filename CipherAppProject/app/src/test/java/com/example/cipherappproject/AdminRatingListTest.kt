package com.example.cipherappproject

/*
--------------------------------------------------------------------------------------
Program Name: AdminRatingListTest.kt
Date Written: 2026-11-29
Author: Nethmini Mackenzy
Purpose: Unit tests for the admin rating list
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-29  Nethmini  1.01     Built
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

import com.example.cipherappproject.database.enums.RatingStatus
import com.example.cipherappproject.database.models.Campsite
import com.example.cipherappproject.database.models.Profile
import com.example.cipherappproject.database.models.Rating
import com.example.cipherappproject.ui.admin.adminRatingEntries
import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tests which ratings the admin sees, their order and the names shown.
 * US 03.09.01 (remove ratings that violate app policy).
 */
class AdminRatingListTest {

    private val campsites = listOf(
        Campsite(campsiteId = "c1", campsiteName = "Lakeview"),
        Campsite(campsiteId = "c2", campsiteName = " ")
    )
    private val profiles = listOf(
        Profile(profileId = "u1", name = "Riley"),
        Profile(profileId = "u2", name = "")
    )

    private fun rating(
        id: String,
        seconds: Long = 0,
        status: String = RatingStatus.ACTIVE.name,
        review: String = "Great",
        campsiteId: String = "c1",
        userId: String = "u1"
    ) = Rating(
        ratingId = id, userId = userId, campsiteId = campsiteId, review = review,
        rating = 4.0, status = status, createdAt = Timestamp(seconds, 0)
    )

    private fun entries(vararg ratings: Rating) = adminRatingEntries(ratings.toList(), campsites, profiles)

    @Test
    fun newestFirst() {
        assertEquals(
            listOf("new", "middle", "old"),
            entries(rating("middle", 200), rating("old", 100), rating("new", 300)).map { it.rating.ratingId }
        )
    }

    @Test
    fun removedRatingsAreNotListed() {
        val removed = rating("gone", status = RatingStatus.REMOVED.name)
        assertTrue(entries(removed).isEmpty())
    }

    @Test
    fun ratingsWithoutReviewAndHiddenRatingsAreListed() {
        val listed = entries(
            rating("starsOnly", 200, review = ""),
            rating("hidden", 100, status = RatingStatus.HIDDEN.name)
        )
        assertEquals(listOf("starsOnly", "hidden"), listed.map { it.rating.ratingId })
    }

    @Test
    fun namesInsteadOfIds() {
        val entry = entries(rating("r")).single()
        assertEquals("Lakeview", entry.campsiteName)
        assertEquals("Riley", entry.userName)
    }

    @Test
    fun missingAndBlankNames() {
        val unknown = entries(rating("r", campsiteId = "nope", userId = "nope")).single()
        assertEquals("Unknown campsite", unknown.campsiteName)
        assertEquals("Unknown profile", unknown.userName)
        val blank = entries(rating("r", campsiteId = "c2", userId = "u2")).single()
        assertEquals("Unnamed campsite", blank.campsiteName)
        assertEquals("Unnamed profile", blank.userName)
    }
}
