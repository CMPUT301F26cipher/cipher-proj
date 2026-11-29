package com.example.cipherappproject

import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI tests for the entrant/owner Profile tab: the header, every menu row,
 * the Delete Profile button, and the switch buttons shown only to admins.
 */
@RunWith(AndroidJUnit4::class)
class ProfileMenuTest {

    @get:Rule
    val composeRule = createComposeRule()

    /** The header shows the profile's name and role. */
    @Test
    fun headerShowsNameAndRole() {
        composeRule.setContent { ProfileMenuView(role = UserRole.OWNER, onOpen = {}, userName = "Olive") }
        composeRule.onNodeWithTag("profileMenu").assertExists()
        composeRule.onNodeWithTag("profileMenuName").assertTextEquals("Olive")
        composeRule.onNodeWithText("Campsite Owner").assertExists()
    }

    /** A blank name shows a placeholder. */
    @Test
    fun blankNameShowsPlaceholder() {
        composeRule.setContent { ProfileMenuView(role = UserRole.ENTRANT, onOpen = {}) }
        composeRule.onNodeWithTag("profileMenuName").assertTextEquals("User Name")
        composeRule.onNodeWithText("Entrant").assertExists()
    }

    private fun checkEveryRowOpens(role: UserRole) {
        val opened = mutableListOf<String>()
        composeRule.setContent { ProfileMenuView(role = role, onOpen = { opened.add(it) }) }
        val items = profileMenuItemsFor(role)
        for (item in items) {
            composeRule.onNodeWithTag("profileMenu:${item.route}").performScrollTo().performClick()
            composeRule.onNodeWithText(item.label).assertExists()
        }
        composeRule.runOnIdle { assertEquals(items.map { it.route }, opened) }
    }

    /** Every entrant row opens its screen. */
    @Test
    fun entrantRowsOpenTheirRoutes() = checkEveryRowOpens(UserRole.ENTRANT)

    /** Every owner row opens its screen. */
    @Test
    fun ownerRowsOpenTheirRoutes() = checkEveryRowOpens(UserRole.OWNER)

    /** Owner rows are not in the entrant menu. */
    @Test
    fun entrantMenuHasNoOwnerRows() {
        composeRule.setContent { ProfileMenuView(role = UserRole.ENTRANT, onOpen = {}) }
        composeRule.onNodeWithTag("profileMenu:${AppRoutes.OWNER_CAMPSITES}").assertDoesNotExist()
        composeRule.onNodeWithTag("profileMenu:${AppRoutes.OWNER_RESERVATIONS}").assertDoesNotExist()
    }

    /** Delete Profile opens Profile Settings, where deletion is confirmed. */
    @Test
    fun deleteProfileOpensSettings() {
        var opened: String? = null
        composeRule.setContent { ProfileMenuView(role = UserRole.ENTRANT, onOpen = { opened = it }) }
        composeRule.onNodeWithTag("deleteProfileButton").performScrollTo().performClick()
        composeRule.runOnIdle { assertEquals(AppRoutes.PROFILE_SETTINGS, opened) }
    }

    /** Owners also get the Delete Profile button. */
    @Test
    fun ownerHasDeleteProfile() {
        composeRule.setContent { ProfileMenuView(role = UserRole.OWNER, onOpen = {}) }
        composeRule.onNodeWithTag("deleteProfileButton").performScrollTo()
        composeRule.onNodeWithText("Delete Profile").assertExists()
    }

    /** Non-admins see no switch buttons. */
    @Test
    fun noSwitchButtonsForNonAdmins() {
        composeRule.setContent { ProfileMenuView(role = UserRole.ENTRANT, onOpen = {}) }
        composeRule.onNodeWithTag("switchView:ADMIN").assertDoesNotExist()
        composeRule.onNodeWithTag("switchView:OWNER").assertDoesNotExist()
    }

    /** An admin in the entrant view can switch, and has no Delete Profile button. */
    @Test
    fun adminInEntrantViewCanSwitchButNotDelete() {
        val switched = mutableListOf<UserRole>()
        composeRule.setContent {
            ProfileMenuView(role = UserRole.ENTRANT, onOpen = {}, onSwitchView = { switched.add(it) })
        }
        composeRule.onNodeWithTag("deleteProfileButton").assertDoesNotExist()
        composeRule.onNodeWithTag("switchView:ENTRANT").assertDoesNotExist()
        composeRule.onNodeWithTag("switchView:ADMIN").performScrollTo().performClick()
        composeRule.onNodeWithTag("switchView:OWNER").performScrollTo().performClick()
        composeRule.runOnIdle { assertEquals(listOf(UserRole.ADMIN, UserRole.OWNER), switched) }
    }

    /** An admin in the owner view can switch back to admin or to entrant. */
    @Test
    fun adminInOwnerViewCanSwitch() {
        var switched: UserRole? = null
        composeRule.setContent {
            ProfileMenuView(role = UserRole.OWNER, onOpen = {}, onSwitchView = { switched = it })
        }
        composeRule.onNodeWithTag("deleteProfileButton").assertDoesNotExist()
        composeRule.onNodeWithTag("switchView:OWNER").assertDoesNotExist()
        composeRule.onNodeWithTag("switchView:ENTRANT").performScrollTo().performClick()
        composeRule.runOnIdle { assertEquals(UserRole.ENTRANT, switched) }
    }
}
/**
 * Lines 1-120:
 * This code was generated by Claude Opus 5.5 based on the following requests:
 * Create tests for all admin related functionality, including navigation, etc. Additionally, create tests for profile deletion and profile editing. The existing code has already been created with testing in mind. Create tests for where all unused test tags exist related to profiles and admin.
 */
