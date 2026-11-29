package com.example.cipherappproject

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.cipherappproject.database.enums.CampsiteStatus
import com.example.cipherappproject.database.enums.LotteryEntryStatus
import com.example.cipherappproject.database.enums.LotteryStatus
import com.example.cipherappproject.database.enums.ProfileRole
import com.example.cipherappproject.database.enums.ProfileStatus
import com.example.cipherappproject.database.enums.ReservationStatus
import com.example.cipherappproject.database.provider.RepositoryDatabase
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI tests for an entrant or owner deleting their own profile from Profile Settings,
 * and the clean-up that follows (reservations, lottery spots, campsites, lotteries).
 */
@RunWith(AndroidJUnit4::class)
class ProfileDeletionFlowTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var seeder: AdminTestSeeder

    @Before
    fun setUp() {
        seeder = AdminTestSeeder(composeRule)
    }

    @After
    fun cleanUp() = seeder.cleanUp()

    private fun statusOf(profileId: String) =
        RepositoryDatabase.profileRepository.getProfileFromListById(profileId)?.status

    /** Delete opens a confirmation, and Cancel keeps the profile. */
    @Test
    fun cancelKeepsProfile() {
        val entrant = seeder.profile("Keep ${seeder.token}", ProfileRole.ENTRANT)
        composeRule.setContent { ProfileSettingsView(entrant.profileId) }

        composeRule.onNodeWithTag("deleteOwnProfileButton").performClick()
        composeRule.onNodeWithText("Delete your profile?").assertExists()
        composeRule.onNodeWithText("This cancels your upcoming reservations and lottery spots and can't be undone.")
            .assertExists()
        composeRule.onNodeWithTag("confirmDeleteOwnProfile").assertExists()
        composeRule.onNodeWithText("Cancel").performClick()

        composeRule.onNodeWithText("Delete your profile?").assertDoesNotExist()
        assertEquals(ProfileStatus.ACTIVE.name, statusOf(entrant.profileId))
    }

    /** Deleting an entrant cancels upcoming reservations and withdraws lottery spots. */
    @Test
    fun entrantDeletionCleansUp() {
        val deviceId = seeder.newId()
        val entrant = seeder.profile("Leaving ${seeder.token}", ProfileRole.ENTRANT, deviceId = deviceId)
        val campsite = seeder.campsite("Booked ${seeder.token}")
        val reservation = seeder.reservation(entrant.profileId, campsite.campsiteId)
        val lottery = seeder.lottery(campsite.ownerId, listOf(campsite.campsiteId))
        val registered = seeder.entry(lottery.lotteryId, entrant.profileId, LotteryEntryStatus.REGISTERED)
        val declined = seeder.entry(lottery.lotteryId, entrant.profileId, LotteryEntryStatus.DECLINED)
        assertNotNull(AccountController().findProfile(deviceId))

        composeRule.setContent { ProfileSettingsView(entrant.profileId) }
        composeRule.onNodeWithTag("deleteOwnProfileButton").performClick()
        composeRule.onNodeWithTag("confirmDeleteOwnProfile").performClick()

        composeRule.waitUntil(15_000) { statusOf(entrant.profileId) == ProfileStatus.DELETED.name }
        composeRule.waitUntil(15_000) {
            RepositoryDatabase.reservationRepository.getReservationFromListById(reservation.reservationId)?.status ==
                    ReservationStatus.CANCELED.name
        }
        composeRule.waitUntil(15_000) {
            RepositoryDatabase.lotteryEntryRepository
                .getLotteryEntryFromListById(lottery.lotteryId, registered.lotteryEntryId)?.status ==
                    LotteryEntryStatus.WITHDRAWN.name
        }
        // finished entries are history, and the campsite and lottery stay open for others
        assertEquals(
            LotteryEntryStatus.DECLINED.name,
            RepositoryDatabase.lotteryEntryRepository.getLotteryEntryFromListById(lottery.lotteryId, declined.lotteryEntryId)?.status
        )
        assertEquals(LotteryStatus.OPEN.name, RepositoryDatabase.lotteryRepository.getLotteryFromListById(lottery.lotteryId)?.status)
        assertEquals(CampsiteStatus.ACTIVE.name, RepositoryDatabase.campsiteRepository.getCampsiteFromListById(campsite.campsiteId)?.status)

        // the device no longer has a profile, so it can register again
        assertNull(AccountController().findProfile(deviceId))
    }

    /** Deleting an owner deletes their campsites and cancels their open lotteries. */
    @Test
    fun ownerDeletionCleansUp() {
        val owner = seeder.profile("Owner Leaving ${seeder.token}", ProfileRole.OWNER)
        val campsite = seeder.campsite("Owned ${seeder.token}", ownerId = owner.profileId)
        val reservation = seeder.reservation("test-entrant", campsite.campsiteId)
        val lottery = seeder.lottery(owner.profileId, listOf(campsite.campsiteId))

        composeRule.setContent { ProfileSettingsView(owner.profileId) }
        composeRule.onNodeWithTag("deleteOwnProfileButton").performClick()
        composeRule.onNodeWithTag("confirmDeleteOwnProfile").performClick()

        composeRule.waitUntil(15_000) { statusOf(owner.profileId) == ProfileStatus.DELETED.name }
        composeRule.waitUntil(15_000) {
            RepositoryDatabase.campsiteRepository.getCampsiteFromListById(campsite.campsiteId)?.status ==
                    CampsiteStatus.INACTIVE.name
        }
        composeRule.waitUntil(15_000) {
            RepositoryDatabase.lotteryRepository.getLotteryFromListById(lottery.lotteryId)?.status ==
                    LotteryStatus.CANCELLED.name
        }
        composeRule.waitUntil(15_000) {
            RepositoryDatabase.reservationRepository.getReservationFromListById(reservation.reservationId)?.status ==
                    ReservationStatus.CANCELED.name
        }
    }

    /** An admin deleting a profile from the controller has the same effect. */
    @Test
    fun controllerDeleteMarksProfileDeleted() {
        val entrant = seeder.profile("Controller ${seeder.token}", ProfileRole.ENTRANT)
        var result: Result<Unit>? = null
        AdminDeletionController().deleteProfile(entrant) { result = it }
        composeRule.waitUntil(15_000) { result != null }
        assertEquals(true, result?.isSuccess)
        composeRule.waitUntil(15_000) { statusOf(entrant.profileId) == ProfileStatus.DELETED.name }
    }

    /** Deleting a profile that doesn't exist reports a failure. */
    @Test
    fun deletingMissingProfileFails() {
        var result: Result<Unit>? = null
        AdminDeletionController().deleteProfile(
            com.example.cipherappproject.database.models.Profile(profileId = "test-no-such-profile")
        ) { result = it }
        composeRule.waitUntil(15_000) { result != null }
        assertEquals(true, result?.isFailure)
    }
}
/**
 * Lines 1-150:
 * This code was generated by Claude Opus 5.5 based on the following requests:
 * Create tests for all admin related functionality, including navigation, etc. Additionally, create tests for profile deletion and profile editing. The existing code has already been created with testing in mind. Create tests for where all unused test tags exist related to profiles and admin.
 */
