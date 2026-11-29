package com.example.cipherappproject

import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.cipherappproject.database.enums.CampsiteAvailabilityStatus
import com.example.cipherappproject.database.enums.CampsiteStatus
import com.example.cipherappproject.database.enums.LotteryStatus
import com.example.cipherappproject.database.enums.ReservationStatus
import com.example.cipherappproject.database.provider.RepositoryDatabase
import com.example.cipherappproject.ui.admin.AdminCampsiteDetailView
import com.example.cipherappproject.ui.admin.AdminCampsiteListView
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI tests for admin campsite browsing and deleting a campsite that violates app policy,
 * including the clean-up of its reservations, lotteries and availability.
 */
@RunWith(AndroidJUnit4::class)
class AdminCampsiteFlowTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var seeder: AdminTestSeeder

    @Before
    fun setUp() {
        seeder = AdminTestSeeder(composeRule)
    }

    @After
    fun cleanUp() = seeder.cleanUp()

    /** The list shows active campsites and hides inactive (deleted) ones. */
    @Test
    fun listShowsActiveOnly() {
        val active = seeder.campsite("0000 Active ${seeder.token}")
        val inactive = seeder.campsite("0000 Inactive ${seeder.token}", status = CampsiteStatus.INACTIVE)
        var tapped: String? = null
        composeRule.setContent { AdminCampsiteListView(onCampsiteClick = { tapped = it }) }

        composeRule.onNodeWithTag("adminCampsiteList").assertExists()
        composeRule.onNodeWithTag("adminCampsiteList").performScrollToNode(hasText(active.campsiteName))
        composeRule.onNodeWithText(active.campsiteName).assertExists()
        composeRule.onNodeWithText(inactive.campsiteName).assertDoesNotExist()

        composeRule.onNodeWithText(active.campsiteName).performClick()
        composeRule.runOnIdle { assertEquals(active.campsiteId, tapped) }
    }

    /** The detail page shows the campsite and the admin delete button, without an edit button. */
    @Test
    fun detailShowsCampsiteAndDelete() {
        val campsite = seeder.campsite("Detail ${seeder.token}")
        composeRule.setContent { AdminCampsiteDetailView(campsite.campsiteId, onDeleted = {}) }
        composeRule.onNodeWithTag("adminCampsiteDetail").assertExists()
        composeRule.onNodeWithText(campsite.campsiteName).assertExists()
        composeRule.onNodeWithTag("adminDeleteCampsite").assertExists()
        composeRule.onNodeWithText("Edit Campsite").assertDoesNotExist()
    }

    /** An unknown id shows a message instead of details. */
    @Test
    fun unknownCampsiteNotFound() {
        composeRule.setContent { AdminCampsiteDetailView("test-no-such-campsite", onDeleted = {}) }
        composeRule.onNodeWithText("Campsite not found.").assertExists()
        composeRule.onNodeWithTag("adminDeleteCampsite").assertDoesNotExist()
    }

    /** Cancelling the confirmation keeps the campsite active. */
    @Test
    fun cancelDeleteKeepsCampsite() {
        val campsite = seeder.campsite("Keep ${seeder.token}")
        var deleted = false
        composeRule.setContent { AdminCampsiteDetailView(campsite.campsiteId, onDeleted = { deleted = true }) }

        composeRule.onNodeWithTag("adminDeleteCampsite").performClick()
        composeRule.onNodeWithTag("policyDeleteDialog").assertExists()
        composeRule.onNodeWithText("Delete ${campsite.campsiteName}?").assertExists()
        composeRule.onNodeWithText("Do you wish to delete this campsite due to violation of app policy?").assertExists()
        composeRule.onNodeWithTag("cancelPolicyDelete").performClick()

        composeRule.onNodeWithTag("policyDeleteDialog").assertDoesNotExist()
        composeRule.runOnIdle { assertEquals(false, deleted) }
        assertEquals(
            CampsiteStatus.ACTIVE.name,
            RepositoryDatabase.campsiteRepository.getCampsiteFromListById(campsite.campsiteId)?.status
        )
    }

    /** Confirming hides the campsite and cancels what depends on it. */
    @Test
    fun confirmDeleteCleansUpCampsite() {
        val campsite = seeder.campsite("Delete ${seeder.token}")
        val upcoming = seeder.reservation("test-entrant", campsite.campsiteId)
        val ended = seeder.reservation(
            "test-entrant", campsite.campsiteId,
            start = java.time.LocalDate.now().minusDays(10), end = java.time.LocalDate.now().minusDays(8)
        )
        val lottery = seeder.lottery(campsite.ownerId, listOf(campsite.campsiteId))
        val availability = seeder.availability(campsite.campsiteId)
        var deleted = false
        composeRule.setContent { AdminCampsiteDetailView(campsite.campsiteId, onDeleted = { deleted = true }) }

        composeRule.onNodeWithTag("adminDeleteCampsite").performClick()
        composeRule.onNodeWithTag("confirmPolicyDelete").performClick()

        composeRule.waitUntil(15_000) { deleted }
        composeRule.waitUntil(15_000) {
            RepositoryDatabase.campsiteRepository.getCampsiteFromListById(campsite.campsiteId)?.status ==
                    CampsiteStatus.INACTIVE.name
        }
        composeRule.waitUntil(15_000) {
            RepositoryDatabase.reservationRepository.getReservationFromListById(upcoming.reservationId)?.status ==
                    ReservationStatus.CANCELED.name
        }
        composeRule.waitUntil(15_000) {
            RepositoryDatabase.lotteryRepository.getLotteryFromListById(lottery.lotteryId)?.status ==
                    LotteryStatus.CANCELLED.name
        }
        composeRule.waitUntil(15_000) {
            RepositoryDatabase.campsiteAvailabilityRepository
                .getCampsiteAvailabilityFromListById(campsite.campsiteId, availability.campsiteAvailabilityId)
                ?.status == CampsiteAvailabilityStatus.INACTIVE.name
        }
        // past stays are history and are left alone
        assertEquals(
            ReservationStatus.ACTIVE.name,
            RepositoryDatabase.reservationRepository.getReservationFromListById(ended.reservationId)?.status
        )
    }

    /** A deleted campsite disappears from the admin list. */
    @Test
    fun deletedCampsiteLeavesList() {
        val campsite = seeder.campsite("0000 Gone ${seeder.token}")
        composeRule.setContent { AdminCampsiteListView(onCampsiteClick = {}) }
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText(campsite.campsiteName))
        composeRule.onNodeWithText(campsite.campsiteName).assertExists()

        AdminDeletionController().deleteCampsite(campsite)
        composeRule.waitUntil(15_000) {
            RepositoryDatabase.campsiteRepository.getCampsiteFromListById(campsite.campsiteId)?.status ==
                    CampsiteStatus.INACTIVE.name
        }
        composeRule.onNodeWithText(campsite.campsiteName).assertDoesNotExist()
    }
}
/**
 * Lines 1-159:
 * This code was generated by Claude Opus 5.5 based on the following requests:
 * Create tests for all admin related functionality, including navigation, etc. Additionally, create tests for profile deletion and profile editing. The existing code has already been created with testing in mind. Create tests for where all unused test tags exist related to profiles and admin.
 */
