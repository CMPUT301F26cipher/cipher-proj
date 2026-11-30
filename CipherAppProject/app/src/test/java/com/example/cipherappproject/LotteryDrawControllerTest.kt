package com.example.cipherappproject

import com.example.cipherappproject.database.enums.LotteryEntryStatus
import com.example.cipherappproject.database.enums.LotteryStatus
import com.example.cipherappproject.database.models.Lottery
import com.example.cipherappproject.database.models.LotteryEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import kotlin.random.Random

/**
 * Unit tests for LotteryDrawController: picking winners and deciding when a lottery is ready to draw (US 02.05.01).
 * */

/* Tests suggested by Anthropic Claude Opus 5.5, 2026-11-19
 */

class LotteryDrawControllerTest {
    private val controller = LotteryDrawController()
    private val today = LocalDate.of(2026, 11, 19)

    private fun entry(id: String, status: String =
    LotteryEntryStatus.REGISTERED.name) = LotteryEntry(lotteryEntryId = id, lotteryId = "lottery1", userId =
    "user$id", status = status)

    private fun lottery(endDate: String, status: String = LotteryStatus.OPEN.name)
    = Lottery(lotteryId = "lottery1", ownerId = "owner1", numWinners = 2,
    endDate = endDate, status = status)

    private fun countStatus(entries: List<LotteryEntry>, status:
    LotteryEntryStatus) = entries.count { it.status == status.name }

    // picking winners test

    /**
     * The draw picks exactly numWinners winners
     */
    @Test
    fun drawsExactlyTheNumberOfWinners() {
        val entries = (1..5).map { entry("$it") }
        val drawn = controller.pickWinners(entries, 2, Random(42))

        assertEquals(5, drawn.size)
        assertEquals(2, countStatus(drawn, LotteryEntryStatus.WINNER))
        assertEquals(3, countStatus(drawn, LotteryEntryStatus.NOT_SELECTED))
    }

    /**
     * Everyone wins when there are fewer entrants than winners
     */
    @Test
    fun everyoneWinsWhenFewerEntrantsThanWinners() {
        val drawn = controller.pickWinners(listOf(entry("1")), 3, Random(42))

        assertEquals(1, drawn.size)
        assertEquals(LotteryEntryStatus.WINNER.name, drawn[0].status)
    }

    /**
     * A lottery with no entrants draws no one
     */
    @Test
    fun noEntrantsGivesEmptyResult() {
        assertTrue(controller.pickWinners(emptyList(), 2, Random(42)).isEmpty())
    }

    /**
     * Withdrawn and other non-registered entries are left out of the draw
     */
    @Test
    fun onlyRegisteredEntriesAreDrawn() {
        val entries = listOf(
            entry("1"),
            entry("2", LotteryEntryStatus.WITHDRAWN.name),
            entry("3")
        )
        val drawn = controller.pickWinners(entries, 1, Random(42))

        assertEquals(2, drawn.size)
        assertFalse(drawn.any { it.lotteryEntryId == "2" })
    }

    /**
     * Drawn entries are number 1-N with no duplicates
     */
    @Test
    fun positionsAreOneToNWithoutDuplicates() {
        val entries = (1..6).map { entry("$it") }
        val positions = controller.pickWinners(entries, 2, Random(42)).map {it.positionLottery }

        assertEquals((1..6).toList(), positions.sortedBy { it })
    }

    /**
     * Winners hold the first positions, so a declined spot goes to the next in line
     */
    @Test
    fun winnersHaveTheLowestPositions() {
        val entries = (1..5).map { entry("$it") }
        val drawn = controller.pickWinners(entries, 2, Random(42))

        drawn.filter { it.status == LotteryEntryStatus.WINNER.name }
            .forEach { assertTrue(it.positionLottery!! <= 2) }

    }

    /**
     * The draw keeps each entry's id and user
     */
    @Test
    fun drawKeepsEntryIdsAndUsers() {
          val entries = (1..4).map { entry("$it") }
          val drawn = controller.pickWinners(entries, 2, Random(42))

          assertEquals(entries.map { it.lotteryEntryId }.toSet(), drawn.map {it.lotteryEntryId }.toSet())
          drawn.forEach { assertEquals("user${it.lotteryEntryId}", it.userId) }
    }

    /**
     * A lottery is ready to draw the day after registration ends
     */
    @Test
    fun readyTheDayAfterRegistrationEnds() {
        assertTrue(controller.isReadyToDraw(lottery("2026-11-18"), today))
    }

    /**
     * A lottery isn't drawn on its last registeration day
     */
    @Test
    fun notReadyOnTheLastRegistrationDay() {
        assertFalse(controller.isReadyToDraw(lottery("2026-11-19"), today))
    }

    /**
     * Only OPEN lotteries are drawn
     */
    @Test
    fun notReadyIfNotOpen() {
        assertFalse(controller.isReadyToDraw(lottery("2026-11-18", LotteryStatus.COMPLETED.name), today))
        assertFalse(controller.isReadyToDraw(lottery("2026-11-18", LotteryStatus.PROCESSING.name), today))
    }

    /**
     * A lottery with an unreadable und date is not drawn
     */
    @Test
    fun notReadyWithBadEndDate() {
        assertFalse(controller.isReadyToDraw(lottery("not a date"), today))

    }
}