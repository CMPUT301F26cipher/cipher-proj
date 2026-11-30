package com.example.cipherappproject

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.cipherappproject.database.models.Lottery
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Intent tests for the notification screens and the Send-to-waitlist dialog
 * (US 01.03.01, 01.10.01, 02.10.01, 02.10.02).
 * */

/* Tests suggested by Anthropic Claude Opus 5.5, 2026-11-21
 */
class NotificationViewTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val noSuchUser = "test-user-that-does-not-exist"

    /** The inbox shows a message when there are no notifications. */
    @Test
    fun inboxShowsEmptyMessage() {
        composeTestRule.setContent { NotificationView(noSuchUser) }
        composeTestRule.onNodeWithTag("notificationView").assertExists()
        composeTestRule.onNodeWithText("No notifications yet.").assertIsDisplayed()
    }

    /** The Sent list shows a message when nothing was sent. */
    @Test
    fun sentListShowsEmptyMessage() {
        composeTestRule.setContent { SentNotificationView(noSuchUser) }
        composeTestRule.onNodeWithTag("sentNotificationView").assertExists()
        composeTestRule.onNodeWithText("You haven't sent any notifications.").assertIsDisplayed()
    }

    /** The Send dialog rejects a blank title and stays open (US 02.10.01). */
    @Test
    fun sendDialogRejectsBlankTitleAndStaysOpen() {
        var dismissed = false
        composeTestRule.setContent {
            SendNotificationDialog(Lottery(lotteryId = "test"), noSuchUser) { dismissed = true }
        }
        composeTestRule.onNodeWithTag("notifyMessage").performTextInput("Campsite flooded")
        composeTestRule.onNodeWithTag("notifySend").performClick()
        composeTestRule.onNodeWithText("Title cannot be empty.").assertIsDisplayed()
        assertFalse(dismissed)
    }

    /** The Send dialog rejects a blank message. */
    @Test
    fun sendDialogRejectsBlankMessage() {
        composeTestRule.setContent {
            SendNotificationDialog(Lottery(lotteryId = "test"), noSuchUser) {}
        }
        composeTestRule.onNodeWithTag("notifyTitle").performTextInput("Closed")
        composeTestRule.onNodeWithTag("notifySend").performClick()
        composeTestRule.onNodeWithText("Message cannot be empty.").assertIsDisplayed()
    }

    /** The Send dialog closes after a valid send. */
    @Test
    fun sendDialogClosesAfterValidSend() {
        var dismissed = false
        composeTestRule.setContent {
            SendNotificationDialog(Lottery(lotteryId = "test-no-entries"), noSuchUser) { dismissed = true }
        }
        composeTestRule.onNodeWithTag("notifyTitle").performTextInput("Closed")
        composeTestRule.onNodeWithTag("notifyMessage").performTextInput("Campsite flooded")
        composeTestRule.onNodeWithTag("notifySend").performClick()
        assertTrue(dismissed)
    }

    /** Cancel closes the Send dialog. */
    @Test
    fun sendDialogCancelCloses() {
        var dismissed = false
        composeTestRule.setContent {
            SendNotificationDialog(Lottery(lotteryId = "test"), noSuchUser) { dismissed = true }
        }
        composeTestRule.onNodeWithText("Cancel").performClick()
        assertTrue(dismissed)
    }

    /** Settings shows loading until the profile is found (US 01.10.01). */
    @Test
    fun settingsShowsLoadingForUnknownProfile() {
        composeTestRule.setContent { ProfileSettingsView(noSuchUser) }
        composeTestRule.onNodeWithTag("profileSettingsView").assertExists()
        composeTestRule.onNodeWithText("Loading profile...").assertIsDisplayed()
    }
}