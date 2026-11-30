package com.example.cipherappproject

/*
--------------------------------------------------------------------------------------
Program Name: AdminRatingFlowTest.kt
Date Written: 2026-11-29
Author: Nethmini Mackenzy
Purpose: UI tests for admin rating removal
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-29  Nethmini  1.01     Built
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.cipherappproject.database.enums.ProfileRole
import com.example.cipherappproject.database.enums.RatingStatus
import com.example.cipherappproject.database.enums.ReservationStatus
import com.example.cipherappproject.database.models.Campsite
import com.example.cipherappproject.database.models.Profile
import com.example.cipherappproject.database.models.Rating
import com.example.cipherappproject.database.provider.RepositoryDatabase
import com.example.cipherappproject.ratings.CampsiteReviewsSection
import com.example.cipherappproject.ratings.RateCampsiteView
import com.example.cipherappproject.ratings.RatingController
import com.example.cipherappproject.ui.admin.AdminRatingListView
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/**
 * UI tests for the admin ratings list and removing a rating.
 * US 03.09.01 (remove ratings that violate app policy), US 03.10.01 (remove reviews, as part of their rating).
 */
@RunWith(AndroidJUnit4::class)
class AdminRatingFlowTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val ratingRepo = RepositoryDatabase.ratingRepository
    private lateinit var seeder: AdminTestSeeder
    private lateinit var entrant: Profile
    private lateinit var campsite: Campsite

    @Before
    fun setUp() {
        seeder = AdminTestSeeder(composeRule)
        entrant = seeder.profile("Rater ${seeder.token}", ProfileRole.ENTRANT)
        campsite = seeder.campsite("Rated ${seeder.token}")
    }

    @After
    fun cleanUp() = seeder.cleanUp()

    private fun card(rating: Rating) = "adminRating_${rating.ratingId}"

    private fun scrollTo(rating: Rating) {
        composeRule.onNodeWithTag("adminRatingList").performScrollToNode(hasTestTag(card(rating)))
    }

    private fun tapDelete(rating: Rating) {
        scrollTo(rating)
        composeRule.onNodeWithTag("deleteRating_${rating.ratingId}").performClick()
    }

    private fun status(rating: Rating) = ratingRepo.getRatingFromListById(rating.ratingId)?.status

    /** A card shows the campsite, stars, review and author. */
    @Test
    fun cardShowsRating() {
        val rating = seeder.rating(entrant.profileId, campsite.campsiteId, 2.0, "Rude words ${seeder.token}")
        composeRule.setContent { AdminRatingListView() }
        scrollTo(rating)
        for (text in listOf(campsite.campsiteName, "★★☆☆☆", rating.review, entrant.name)) {
            composeRule.onNodeWithTag(card(rating)).assert(hasAnyDescendant(hasText(text, substring = true)))
        }
    }

    /** A rating without a review is listed; a removed one is not. */
    @Test
    fun listsStarsOnlyButNotRemoved() {
        val starsOnly = seeder.rating(entrant.profileId, campsite.campsiteId, 1.0)
        val removed = seeder.rating(entrant.profileId, campsite.campsiteId, 1.0, status = RatingStatus.REMOVED)
        composeRule.setContent { AdminRatingListView() }
        scrollTo(starsOnly)
        composeRule.onNodeWithTag(card(starsOnly)).assert(hasAnyDescendant(hasText("No written review")))
        composeRule.onNodeWithTag(card(removed)).assertDoesNotExist()
    }

    /** Cancelling the confirmation keeps the rating. */
    @Test
    fun cancelKeepsRating() {
        val rating = seeder.rating(entrant.profileId, campsite.campsiteId, 1.0, "Keep me")
        composeRule.setContent { AdminRatingListView() }
        tapDelete(rating)
        composeRule.onNodeWithTag("policyDeleteDialog").assertIsDisplayed()
        composeRule.onNodeWithText("Do you wish to delete this rating and its review due to violation of app policy?").assertIsDisplayed()
        composeRule.onNodeWithTag("cancelPolicyDelete").performClick()
        composeRule.onNodeWithTag("policyDeleteDialog").assertDoesNotExist()
        composeRule.onNodeWithTag(card(rating)).assertExists()
        assertEquals(RatingStatus.ACTIVE.name, status(rating))
    }

    /** Confirming removes only that rating, from the list and the campsite's average and reviews. */
    @Test
    fun confirmRemovesRating() {
        val bad = seeder.rating(entrant.profileId, campsite.campsiteId, 1.0, "Bad ${seeder.token}")
        val good = seeder.rating(entrant.profileId, campsite.campsiteId, 5.0, "Good ${seeder.token}")
        composeRule.setContent {
            Column {
                CampsiteReviewsSection(campsite.campsiteId)
                AdminRatingListView()
            }
        }
        composeRule.onNodeWithTag("campsiteAverageRating").assertTextEquals("★ 3.0 (2)")

        tapDelete(bad)
        composeRule.onNodeWithTag("confirmPolicyDelete").performClick()

        composeRule.waitUntil(15_000) { status(bad) == RatingStatus.REMOVED.name }
        composeRule.waitUntil(5_000) { composeRule.onAllNodesWithTag(card(bad)).fetchSemanticsNodes().isEmpty() }
        scrollTo(good)
        composeRule.onNodeWithTag("campsiteAverageRating").assertTextEquals("★ 5.0 (1)")
        composeRule.onNodeWithText(bad.review).assertDoesNotExist()
        assertEquals(RatingStatus.ACTIVE.name, status(good))
        // everything but the status is kept
        assertEquals(bad.copy(status = RatingStatus.REMOVED.name), ratingRepo.getRatingFromListById(bad.ratingId))
    }

    /** The entrant can't edit or replace a rating an admin removed. */
    @Test
    fun entrantIsLockedOutAfterRemoval() {
        val today = LocalDate.now()
        val reservation = seeder.reservation(
            entrant.profileId, campsite.campsiteId, ReservationStatus.PAST, today.minusDays(5), today.minusDays(3)
        )
        val rating = seeder.rating(
            entrant.profileId, campsite.campsiteId, 1.0, "Bad", reservationId = reservation.reservationId
        )
        RatingController().removeRating(rating) {}
        composeRule.waitUntil(15_000) { status(rating) == RatingStatus.REMOVED.name }

        composeRule.setContent { RateCampsiteView(reservation.reservationId, entrant.profileId, onDone = {}) }
        composeRule.onNodeWithText("Your rating was removed by an admin and can't be changed.").assertIsDisplayed()
        var failed = false
        RatingController().submit(reservation, entrant.profileId, 5, "Again") { failed = it.isFailure }
        assertTrue(failed)
        assertEquals(1, ratingRepo.getRatingsFromListByReservationId(reservation.reservationId).size)
    }
}
