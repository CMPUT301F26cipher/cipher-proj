package com.example.cipherappproject

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.cipherappproject.ui.admin.AdminHomeView
import com.example.cipherappproject.ui.admin.AdminNotificationsView
import com.example.cipherappproject.ui.admin.AdminProfileView
import com.example.cipherappproject.ui.admin.AdminSwitchViewButtons
import com.example.cipherappproject.ui.admin.PolicyDeleteDialog
import com.example.cipherappproject.ui.admin.adminHomeRows
import com.example.cipherappproject.ui.conversation.navegation.ConversationRoutes
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI tests for the admin screens that only take callbacks: Home, Profile, the view-switch
 * buttons, the admin Notifications tabs and the policy delete confirmation.
 */
@RunWith(AndroidJUnit4::class)
class AdminViewsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val noSuchUser = "test-user-that-does-not-exist"

    /** Every Home row is shown. */
    @Test
    fun homeShowsEveryRow() {
        composeRule.setContent { AdminHomeView() }
        composeRule.onNodeWithTag("adminHome").assertExists()
        for (row in adminHomeRows) {
            composeRule.onNodeWithTag("adminHome:${row.label}").assertIsDisplayed()
            composeRule.onNodeWithText(row.label).assertExists()
        }
    }

    /** Built rows open their screens. */
    @Test
    fun homeBuiltRowsOpenTheirRoutes() {
        val opened = mutableListOf<String>()
        composeRule.setContent { AdminHomeView(onOpen = { opened.add(it) }) }
        composeRule.onNodeWithTag("adminHome:CAMPSITES").performClick()
        composeRule.onNodeWithTag("adminHome:NOTIFICATIONS").performClick()
        composeRule.onNodeWithTag("adminHome:PROFILES").performClick()
        composeRule.onNodeWithTag("adminHome:RATINGS & REVIEWS").performClick()
        composeRule.runOnIdle {
            assertEquals(
                listOf(
                    AppRoutes.ADMIN_CAMPSITES, AppRoutes.ADMIN_NOTIFICATION_LOG,
                    AppRoutes.ADMIN_PROFILES, AppRoutes.ADMIN_RATINGS
                ),
                opened
            )
        }
    }

    /** The Messages row opens the admin message logs. */
    @Test
    fun homeMessagesRowOpensMessageLogs() {
        val opened = mutableListOf<String>()
        composeRule.setContent { AdminHomeView(onOpen = { opened.add(it) }) }
        composeRule.onNodeWithTag("adminHome:MESSAGES").performClick()
        composeRule.runOnIdle { assertEquals(listOf(ConversationRoutes.ADMIN_MESSAGES), opened) }
    }

    /** Admin Profile rows open Profile Settings and Notifications. */
    @Test
    fun profileRowsOpenTheirRoutes() {
        val opened = mutableListOf<String>()
        composeRule.setContent { AdminProfileView(onOpen = { opened.add(it) }) }
        composeRule.onNodeWithTag("adminProfile").assertExists()
        composeRule.onNodeWithTag("adminProfile:${AppRoutes.ADMIN_PROFILE_SETTINGS}").performClick()
        composeRule.onNodeWithTag("adminProfile:${AppRoutes.ADMIN_NOTIFICATIONS}").performClick()
        composeRule.runOnIdle {
            assertEquals(listOf(AppRoutes.ADMIN_PROFILE_SETTINGS, AppRoutes.ADMIN_NOTIFICATIONS), opened)
        }
    }

    /** Admin Profile can switch to owner or entrant, but not to admin. */
    @Test
    fun profileSwitchesToOwnerAndEntrant() {
        val switched = mutableListOf<UserRole>()
        composeRule.setContent { AdminProfileView(onOpen = {}, onSwitchTo = { switched.add(it) }) }
        composeRule.onNodeWithTag("switchView:ADMIN").assertDoesNotExist()
        composeRule.onNodeWithTag("switchView:OWNER").assertIsDisplayed()
        composeRule.onNodeWithText("Switch to Campsite Owner").assertExists()
        composeRule.onNodeWithTag("switchView:OWNER").performClick()
        composeRule.onNodeWithTag("switchView:ENTRANT").performClick()
        composeRule.runOnIdle { assertEquals(listOf(UserRole.OWNER, UserRole.ENTRANT), switched) }
    }

    /** From the owner view the admin can go back to admin or to entrant. */
    @Test
    fun switchButtonsFromOwnerView() {
        var switched: UserRole? = null
        composeRule.setContent { AdminSwitchViewButtons(currentRole = UserRole.OWNER, onSwitchTo = { switched = it }) }
        composeRule.onNodeWithTag("switchView:OWNER").assertDoesNotExist()
        composeRule.onNodeWithTag("switchView:ENTRANT").assertExists()
        composeRule.onNodeWithText("Switch to Admin").assertExists()
        composeRule.onNodeWithTag("switchView:ADMIN").performClick()
        composeRule.runOnIdle { assertEquals(UserRole.ADMIN, switched) }
    }

    /** From the entrant view the admin can go back to admin or to owner. */
    @Test
    fun switchButtonsFromEntrantView() {
        composeRule.setContent { AdminSwitchViewButtons(currentRole = UserRole.ENTRANT, onSwitchTo = {}) }
        composeRule.onNodeWithTag("switchView:ENTRANT").assertDoesNotExist()
        composeRule.onNodeWithTag("switchView:ADMIN").assertExists()
        composeRule.onNodeWithTag("switchView:OWNER").assertExists()
    }

    /** Admin Notifications start on Received and switch between the two tabs. */
    @Test
    fun notificationsTabsSwitch() {
        composeRule.setContent { AdminNotificationsView(noSuchUser) }
        composeRule.onNodeWithTag("adminNotifications").assertExists()
        composeRule.onNodeWithTag("notificationView").assertExists()
        composeRule.onNodeWithTag("sentNotificationView").assertDoesNotExist()

        composeRule.onNodeWithTag("adminNotificationsTab:Sent").performClick()
        composeRule.onNodeWithTag("sentNotificationView").assertExists()
        composeRule.onNodeWithTag("notificationView").assertDoesNotExist()

        composeRule.onNodeWithTag("adminNotificationsTab:Received").performClick()
        composeRule.onNodeWithTag("notificationView").assertExists()
    }

    /** The policy dialog names the item and its type. */
    @Test
    fun policyDialogShowsItem() {
        composeRule.setContent {
            PolicyDeleteDialog(itemType = "campsite", itemName = "Pine Camp", onConfirm = {}, onDismiss = {})
        }
        composeRule.onNodeWithTag("policyDeleteDialog").assertExists()
        composeRule.onNodeWithText("Delete Pine Camp?").assertIsDisplayed()
        composeRule.onNodeWithText("Do you wish to delete this campsite due to violation of app policy?")
            .assertIsDisplayed()
    }

    /** Confirm calls onConfirm only. */
    @Test
    fun policyDialogConfirm() {
        var confirmed = 0
        var dismissed = 0
        composeRule.setContent {
            PolicyDeleteDialog("profile", "Ann", onConfirm = { confirmed++ }, onDismiss = { dismissed++ })
        }
        composeRule.onNodeWithTag("confirmPolicyDelete").performClick()
        composeRule.runOnIdle {
            assertEquals(1, confirmed)
            assertEquals(0, dismissed)
        }
    }

    /** Cancel calls onDismiss only. */
    @Test
    fun policyDialogCancel() {
        var confirmed = 0
        var dismissed = 0
        composeRule.setContent {
            PolicyDeleteDialog("profile", "Ann", onConfirm = { confirmed++ }, onDismiss = { dismissed++ })
        }
        composeRule.onNodeWithText("Do you wish to delete this profile due to violation of app policy?").assertExists()
        composeRule.onNodeWithTag("cancelPolicyDelete").performClick()
        composeRule.runOnIdle {
            assertEquals(0, confirmed)
            assertEquals(1, dismissed)
        }
    }
}
/**
 * Lines 1-176:
 * This code was generated by Claude Opus 5.5 based on the following requests:
 * Create tests for all admin related functionality, including navigation, etc. Additionally, create tests for profile deletion and profile editing. The existing code has already been created with testing in mind. Create tests for where all unused test tags exist related to profiles and admin.
 */
