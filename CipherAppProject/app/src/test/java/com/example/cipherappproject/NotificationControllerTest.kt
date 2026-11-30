package com.example.cipherappproject

import com.example.cipherappproject.database.enums.LotteryEntryStatus
import com.example.cipherappproject.database.models.LotteryEntry
import com.example.cipherappproject.database.models.Notification
import com.example.cipherappproject.database.models.Lottery
import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 *  Unit tests for NotificationController: result messages, owner messages and the Sent list
 *  (US 01.03.01, 01.03.02, 02.05.01, 02.10.01, 02.10.02).
 *  */

/* Tests suggested by Anthropic Claude Opus 5.5, 2026-11-21
 */
class NotificationControllerTest {
    private val controller = NotificationController()

    private fun entry(status: LotteryEntryStatus) =
        LotteryEntry(lotteryEntryId = "e", lotteryId = "l", userId = "u", status = status.name)

    private fun sent(eventId: String, title: String, message: String, seconds: Long) =
        Notification(
            notificationId = "n$seconds", eventId = eventId, title = title,
            message = message, fromUserId = "owner", createdAt = Timestamp(seconds, 0)
        )

    /** A winner gets the win title and the campsite name. */
    @Test
    fun winnerGetsWinMessage() {
        val msg = controller.resultMessage(entry(LotteryEntryStatus.WINNER), "Pine Camp")
        assertEquals("You won the lottery!", msg!!.first)
        assertTrue(msg.second.contains("Pine Camp"))
    }

    /** A loser gets the results title and the campsite name. */
    @Test
    fun loserGetsLoseMessage() {
        val msg = controller.resultMessage(entry(LotteryEntryStatus.NOT_SELECTED), "Pine Camp")
        assertEquals("Lottery results", msg!!.first)
        assertTrue(msg.second.contains("Pine Camp"))

    }

    /** Entries that weren't part of the draw get no notification. */
    @Test
    fun otherStatusesGetNoNotification() {
        for (status in listOf(
            LotteryEntryStatus.REGISTERED, LotteryEntryStatus.WITHDRAWN,
            LotteryEntryStatus.DECLINED, LotteryEntryStatus.ACCEPTED
        )) {
            assertNull("$status should not notify", controller.resultMessage(entry(status), "x"))
        }
    }

    /** An owner message with a blank title is rejected. */
    @Test
    fun blankTitleIsRejected() {
        assertEquals("Title cannot be empty.", controller.validateMessage("", "Flood"))
    }

    /** A message of only spaces is rejected. */
    @Test
    fun whitespaceOnlyMessageIsRejected() {
        assertEquals("Message cannot be empty.", controller.validateMessage("Closed", "   "))
    }

    /** A message with a title and body is accepted. */
    @Test
    fun filledInMessageIsAccepted() {
        assertNull(controller.validateMessage("Closed", "Campsite flooded"))
    }

    /** One message sent to many entrants shows as one row in Sent (US 02.10.02). */
    @Test
    fun oneBroadcastIsOneRow() {
        val groups =
            controller.groupSent(List(3) { sent("lottery1", "Closed", "Flood", 100L + it) })
        assertEquals(1, groups.size)
        assertEquals(3, groups[0].recipientCount)
    }

    /** Different messages show as separate rows. */
    @Test
    fun differentMessagesAreSeparateRows() {
        val groups = controller.groupSent(
            listOf(
                sent("lottery1", "Closed", "Flood", 100),
                sent("lottery1", "Reopened", "Water's gone", 200)
            )
        )
        assertEquals(2, groups.size)
    }

    /** The sent list is newest first. */
    @Test
    fun sentListIsNewestFirst() {
        val groups = controller.groupSent(
            listOf(
                sent("l", "Old", "a", 100),
                sent("l", "New", "b", 300),
                sent("l", "Middle", "c", 200)
            )
        )
        assertEquals(listOf("New", "Middle", "Old"), groups.map { it.title })
    }

    /** An owner who sent nothing has an empty Sent list. */
    @Test
    fun noSentNotificationsGivesEmptyList() {
        assertTrue(controller.groupSent(emptyList()).isEmpty())
    }
    /**
     * Owner and co-owners each get one draw notification; duplicates and blanks are skipped.
     */
    @Test
    fun ownerAndCoOwnersAreNotifiedOnce() {
        val lottery = Lottery(ownerId = "o1", coOwnerIds = mutableListOf("o2", "o1", ""))
        assertEquals(listOf("o1", "o2"), controller.ownersToNotify(lottery))
    }

    /**
     * The owner's draw message has the winner count, entrant count and campsite name.
     * */
    @Test
    fun ownerDrawMessageCountsWinners() {
        val drawn = listOf(
            entry(LotteryEntryStatus.WINNER), entry(LotteryEntryStatus.WINNER),
            entry(LotteryEntryStatus.NOT_SELECTED)
        )
        val msg = controller.ownerDrawMessage("Pine Lake", drawn)
        assertTrue(msg.contains("2 winner(s) out of 3 entrant(s)"))
        assertTrue(msg.contains("Pine Lake"))
    }

    private fun entryFor(user: String, status: LotteryEntryStatus) =
        LotteryEntry(lotteryEntryId = "e$user", lotteryId = "l", userId = user, status = status.name)

    /**
     * Withdrawn entrants don't get waitlist messages.
     * */
    @Test
    fun waitlistSkipsWithdrawnEntrants() {
        val entries = listOf(
            entryFor("a", LotteryEntryStatus.REGISTERED),
            entryFor("b", LotteryEntryStatus.WITHDRAWN),
            entryFor("c", LotteryEntryStatus.WINNER)
        )
        assertEquals(listOf("a", "c"), controller.waitlistRecipients(entries))
    }

    /**
     * A user with two entries gets the message once.
     * */
    @Test
    fun waitlistSendsOncePerUser() {
        val entries = listOf(
            entryFor("a", LotteryEntryStatus.REGISTERED),
            entryFor("a", LotteryEntryStatus.REGISTERED)
        )
        assertEquals(listOf("a"), controller.waitlistRecipients(entries))
    }

    /**
     * No entrants means no one is messaged.
     * */
    @Test
    fun emptyWaitlistHasNoRecipients() {
        assertTrue(controller.waitlistRecipients(emptyList()).isEmpty())
    }
}
