package com.example.cipherappproject

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.cipherappproject.database.enums.NotificationEventType
import com.example.cipherappproject.database.enums.ProfileRole
import com.example.cipherappproject.database.models.Notification
import com.example.cipherappproject.database.models.Profile
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI tests for the admin notification log: every notification, newest first, read-only.
 * Seeded notifications are dated in the 2090s so they are the newest in the log.
 */
@RunWith(AndroidJUnit4::class)
class AdminNotificationLogFlowTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var seeder: AdminTestSeeder
    private lateinit var owner: Profile
    private lateinit var entrant: Profile
    private lateinit var oldest: Notification
    private lateinit var middle: Notification
    private lateinit var newest: Notification

    /** Some time in 2096. */
    private val base = 4_000_000_000L

    @Before
    fun setUp() {
        seeder = AdminTestSeeder(composeRule)
        owner = seeder.profile("Log Owner ${seeder.token}", ProfileRole.OWNER)
        entrant = seeder.profile("Log Entrant ${seeder.token}", ProfileRole.ENTRANT)
        oldest = seeder.notification(owner.profileId, entrant.profileId, "Oldest ${seeder.token}", base + 1,
            isRead = true, eventType = NotificationEventType.RESERVATION)
        middle = seeder.notification("", entrant.profileId, "Middle ${seeder.token}", base + 2)
        newest = seeder.notification(entrant.profileId, owner.profileId, "Newest ${seeder.token}", base + 3,
            eventType = NotificationEventType.LOTTERY)
        composeRule.setContent { com.example.cipherappproject.ui.admin.AdminNotificationLogView() }
    }

    @After
    fun cleanUp() = seeder.cleanUp()

    private fun card(n: Notification) = "notificationLog_${n.notificationId}"

    private fun top(n: Notification): Float {
        composeRule.onNodeWithTag("adminNotificationLog").performScrollToNode(hasTestTag(card(n)))
        return composeRule.onNodeWithTag(card(n)).fetchSemanticsNode().boundsInRoot.top
    }

    private fun assertCardHas(n: Notification, text: String) {
        composeRule.onNodeWithTag(card(n)).assert(hasAnyDescendant(hasText(text, substring = true)))
    }

    /** The log screen and all seeded notifications are shown. */
    @Test
    fun showsSeededNotifications() {
        composeRule.onNodeWithTag("adminNotificationLog").assertExists()
        for (n in listOf(newest, middle, oldest)) {
            composeRule.onNodeWithTag("adminNotificationLog").performScrollToNode(hasTestTag(card(n)))
            composeRule.onNodeWithTag(card(n)).assertExists()
            assertCardHas(n, n.title)
            assertCardHas(n, n.message)
        }
    }

    /** Newest notifications come first. */
    @Test
    fun newestFirst() {
        val newestTop = top(newest)
        val middleTop = top(middle)
        val oldestTop = top(oldest)
        assertTrue("newest above middle", newestTop < middleTop)
        assertTrue("middle above oldest", middleTop < oldestTop)
    }

    /** Sender and recipient are shown by name; a blank sender is the system. */
    @Test
    fun showsNamesAndSystemSender() {
        top(newest)
        assertCardHas(newest, "From ${entrant.name} → To ${owner.name}")
        top(middle)
        assertCardHas(middle, "From System → To ${entrant.name}")
        top(oldest)
        assertCardHas(oldest, "From ${owner.name} → To ${entrant.name}")
    }

    /** Event type and read status are shown. */
    @Test
    fun showsTypeAndReadStatus() {
        top(oldest)
        assertCardHas(oldest, "RESERVATION · Read ·")
        top(newest)
        assertCardHas(newest, "LOTTERY · Unread ·")
        top(middle)
        assertCardHas(middle, "SYSTEM · Unread ·")
    }

    /** The log is read-only: nothing on a card can be tapped. */
    @Test
    fun cardsAreReadOnly() {
        for (n in listOf(newest, middle, oldest)) {
            top(n)
            assertEquals(1, composeRule.onAllNodesWithTag(card(n)).fetchSemanticsNodes().size)
            composeRule.onNodeWithTag(card(n)).assert(hasClickAction().not())
            assertEquals(
                0,
                composeRule.onAllNodes(hasClickAction() and hasAnyAncestor(hasTestTag(card(n))))
                    .fetchSemanticsNodes().size
            )
        }
        assertEquals(0, composeRule.onAllNodes(hasClickAction() and hasAnyAncestor(hasTestTag("adminNotificationLog")))
            .fetchSemanticsNodes().size)
    }
}
/**
 * Lines 1-133:
 * This code was generated by Claude Opus 5.5 based on the following requests:
 * Create tests for all admin related functionality, including navigation, etc. Additionally, create tests for profile deletion and profile editing. The existing code has already been created with testing in mind. Create tests for where all unused test tags exist related to profiles and admin.
 */
