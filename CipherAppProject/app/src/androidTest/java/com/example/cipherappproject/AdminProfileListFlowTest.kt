package com.example.cipherappproject

import androidx.compose.ui.test.hasScrollAction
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
import com.example.cipherappproject.database.enums.ProfileStatus
import com.example.cipherappproject.database.models.Profile
import com.example.cipherappproject.database.provider.RepositoryDatabase
import com.example.cipherappproject.ui.admin.AdminProfileListView
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI tests for the admin Profiles screen: entrant/owner tabs, profile summary cards,
 * and deleting a profile after the policy confirmation.
 * Seeded names start with "0000" so they sort to the top of the list.
 */
@RunWith(AndroidJUnit4::class)
class AdminProfileListFlowTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var seeder: AdminTestSeeder
    private lateinit var entrant: Profile
    private lateinit var owner: Profile
    private lateinit var admin: Profile
    private lateinit var deleted: Profile

    @Before
    fun setUp() {
        seeder = AdminTestSeeder(composeRule)
        val t = seeder.token
        entrant = seeder.profile("0000 Entrant $t", ProfileRole.ENTRANT, email = "entrant.$t@example.com", phone = "555-$t")
        owner = seeder.profile("0000 Owner $t", ProfileRole.OWNER)
        admin = seeder.profile("0000 Admin $t", ProfileRole.ADMIN)
        deleted = seeder.profile("0000 Deleted $t", ProfileRole.ENTRANT, status = ProfileStatus.DELETED)
        composeRule.setContent { AdminProfileListView() }
    }

    @After
    fun cleanUp() = seeder.cleanUp()

    private fun scrollTo(tag: String) {
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag(tag))
    }

    private fun assertCardGone(profileId: String) {
        composeRule.waitUntil(15_000) {
            composeRule.onAllNodesWithTag("profileSummary_$profileId").fetchSemanticsNodes().isEmpty()
        }
    }

    /** The entrant tab is shown first and lists the seeded entrant with all its details. */
    @Test
    fun entrantTabShowsEntrantCard() {
        composeRule.onNodeWithTag("adminProfileList").assertExists()
        composeRule.onNodeWithTag("adminProfileTab:ENTRANT").assertExists()
        composeRule.onNodeWithTag("adminProfileTab:OWNER").assertExists()
        scrollTo("profileSummary_${entrant.profileId}")
        composeRule.onNodeWithTag("profileSummary_${entrant.profileId}").assertExists()
        composeRule.onNodeWithText(entrant.name).assertExists()
        composeRule.onNodeWithText(entrant.email).assertExists()
        composeRule.onNodeWithText(entrant.phoneNumber).assertExists()
        composeRule.onNodeWithText(entrant.profileId).assertExists()
        composeRule.onNodeWithTag("deleteProfile_${entrant.profileId}").assertExists()
    }

    /** Owners, admins and deleted profiles are not under the entrant tab. */
    @Test
    fun entrantTabHidesOthers() {
        scrollTo("profileSummary_${entrant.profileId}")
        composeRule.onNodeWithText(owner.name).assertDoesNotExist()
        composeRule.onNodeWithText(admin.name).assertDoesNotExist()
        composeRule.onNodeWithText(deleted.name).assertDoesNotExist()
    }

    /** The owner tab lists owners and not entrants. */
    @Test
    fun ownerTabShowsOwners() {
        composeRule.onNodeWithTag("adminProfileTab:OWNER").performClick()
        scrollTo("profileSummary_${owner.profileId}")
        composeRule.onNodeWithTag("profileSummary_${owner.profileId}").assertExists()
        composeRule.onNodeWithText(entrant.name).assertDoesNotExist()
        composeRule.onNodeWithText(admin.name).assertDoesNotExist()

        composeRule.onNodeWithTag("adminProfileTab:ENTRANT").performClick()
        scrollTo("profileSummary_${entrant.profileId}")
        composeRule.onNodeWithText(owner.name).assertDoesNotExist()
    }

    /** Cancelling the policy dialog keeps the profile. */
    @Test
    fun cancelDeleteKeepsProfile() {
        scrollTo("deleteProfile_${entrant.profileId}")
        composeRule.onNodeWithTag("deleteProfile_${entrant.profileId}").performClick()
        composeRule.onNodeWithTag("policyDeleteDialog").assertExists()
        composeRule.onNodeWithText("Delete ${entrant.name}?").assertExists()
        composeRule.onNodeWithText("Do you wish to delete this profile due to violation of app policy?").assertExists()
        composeRule.onNodeWithTag("cancelPolicyDelete").performClick()
        composeRule.onNodeWithTag("policyDeleteDialog").assertDoesNotExist()
        composeRule.onNodeWithTag("profileSummary_${entrant.profileId}").assertExists()
        assertEquals(
            ProfileStatus.ACTIVE.name,
            RepositoryDatabase.profileRepository.getProfileFromListById(entrant.profileId)?.status
        )
    }

    /** Confirming deletes the entrant: it leaves the list and is marked deleted. */
    @Test
    fun confirmDeleteRemovesEntrant() {
        scrollTo("deleteProfile_${entrant.profileId}")
        composeRule.onNodeWithTag("deleteProfile_${entrant.profileId}").performClick()
        composeRule.onNodeWithTag("confirmPolicyDelete").performClick()
        assertCardGone(entrant.profileId)
        composeRule.waitUntil(15_000) {
            RepositoryDatabase.profileRepository.getProfileFromListById(entrant.profileId)?.status ==
                    ProfileStatus.DELETED.name
        }
    }

    /** Confirming deletes an owner from the owner tab. */
    @Test
    fun confirmDeleteRemovesOwner() {
        composeRule.onNodeWithTag("adminProfileTab:OWNER").performClick()
        scrollTo("deleteProfile_${owner.profileId}")
        composeRule.onNodeWithTag("deleteProfile_${owner.profileId}").performClick()
        composeRule.onNodeWithTag("confirmPolicyDelete").performClick()
        assertCardGone(owner.profileId)
        composeRule.waitUntil(15_000) {
            RepositoryDatabase.profileRepository.getProfileFromListById(owner.profileId)?.status ==
                    ProfileStatus.DELETED.name
        }
        // the entrant tab is unaffected
        composeRule.onNodeWithTag("adminProfileTab:ENTRANT").performClick()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText(entrant.name))
        composeRule.onNodeWithText(entrant.name).assertExists()
    }
}
/**
 * Lines 1-151:
 * This code was generated by Claude Opus 5.5 based on the following requests:
 * Create tests for all admin related functionality, including navigation, etc. Additionally, create tests for profile deletion and profile editing. The existing code has already been created with testing in mind. Create tests for where all unused test tags exist related to profiles and admin.
 */
