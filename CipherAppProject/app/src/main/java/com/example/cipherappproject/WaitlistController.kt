package com.example.cipherappproject
import com.example.cipherappproject.database.enums.LotteryEntryStatus
import com.example.cipherappproject.database.enums.LotteryStatus
import com.example.cipherappproject.database.models.Lottery
import com.example.cipherappproject.database.models.LotteryEntry
import com.example.cipherappproject.database.provider.RepositoryDatabase
import java.time.LocalDate
/*
--------------------------------------------------------------------------------------
Program Name:
Date Written:
Author:
Purpose:
US: 01.02.01
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-05  Hye Sung   1.01     Adding DB variables, implementing usable join function
2026-11-21  Nethmini   1.02     Join by open registration period instead of stay dates
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

/*
 * Used Anthropic Claude Sonnet 5.5 to update this file to work with the new database API (commit f1ca6fb), 2026-11-19
 * Used Anthropic Claude Opus 5.5 to update this file to work with the new database API (commit 14d75c2), 2026-11-19
 */


/**
 * Implements lottery waiting lists for US 01.01.06, 01.01.07, 01.02.01, 02.09.01
 *
 * Entrants use it to find open lotteries, join a waiting list and leave it again; owners
 * use it to see who joined and the status of each entry.
 */
class WaitlistController {
    // Shared instances (see Database_Documentation.md): never create new repositories here
    private val lotteryRepository get() = RepositoryDatabase.lotteryRepository
    private val entryRepository get() = RepositoryDatabase.lotteryEntryRepository

    /**
     * Whether the live list of lottery entries has finished loading.
     *
     * @return true once the entries have loaded, false while loading is still in progress.
     */
    fun isEntriesLoaded(): Boolean = entryRepository.isLotteriesEntriesLoaded.value

    /**
     * Get everyone who joined a Lottery waiting list and is still part of it (US 02.09.01),
     * from the live list, so the owner's screen updates as entrants join or leave
     * Kept after the draw too, when their status shows the result
     *
     * @param lotteryId id of the lottery whose waiting list is requested.
     * @return the lottery's entries excluding withdrawn ones; empty if nobody has joined.
     */
    fun getJoinedEntrants(lotteryId: String): List<LotteryEntry> =
        joinedOf(entryRepository.getLotteryEntriesFromListByLotteryId(lotteryId))

    /**
     * Status of an entry for the owner's waitlist screen.
     *
     * @param entry the entry to describe
     * @return a readable entry status
     */
    fun statusLabel(entry: LotteryEntry): String = when (entry.status) {
        LotteryEntryStatus.REGISTERED.name -> "Waiting for the draw"
        LotteryEntryStatus.WINNER.name, LotteryEntryStatus.OFFER_PENDING.name -> "Won, hasn't reserved yet"
        LotteryEntryStatus.ACCEPTED.name -> "Won and reserved"
        LotteryEntryStatus.DECLINED.name -> "Won, declined"
        LotteryEntryStatus.NOT_SELECTED.name -> "Not selected"
        LotteryEntryStatus.EXPIRED.name -> "Offer expired"
        else -> entry.status
    }

    /**
     * Entries still on the list (those who left are dropped).
     *
     * @param entries entries to filter.
     * @return entries without those whose status is WITHDRAWN, in their original order.
     */
    fun joinedOf(entries: List<LotteryEntry>): List<LotteryEntry> =
        entries.filter { it.status != LotteryEntryStatus.WITHDRAWN.name }

    companion object {
        /**
         * True while entrants can join [lottery]: it is OPEN and [today] is inside its
         * registration period (the lottery's startDate to endDate, both inclusive).
         *
         * @param lottery the lottery to check.
         * @param today the date to check against; defaults to the current date.
         * @return true if registration is open; false if the lottery is not open
         */
        fun isRegistrationOpen(lottery: Lottery, today: LocalDate = LocalDate.now()): Boolean {
            if (lottery.status != LotteryStatus.OPEN.name) return false
            val start = DateUtils.parse(lottery.startDate) ?: return false
            val end = DateUtils.parse(lottery.endDate) ?: return false
            return !today.isBefore(start) && !today.isAfter(end)
        }

        /**
         * The lotteries in [lotteries] for [campsiteId] that can be joined today, closing soonest first.
         *
         * @param lotteries candidate lotteries.
         * @param campsiteId id of the campsite the lottery must be listed for.
         * @param today the date to check registration against; defaults to the current date.
         * @return matching lotteries with open registration, sorted by end date ascending.
         */
        fun openLotteriesFor(
            lotteries: List<Lottery>,
            campsiteId: String,
            today: LocalDate = LocalDate.now()
        ): List<Lottery> =
            lotteries
                .filter { campsiteId in it.campsiteIds && isRegistrationOpen(it, today) }
                .sortedBy { it.endDate } // yyyy-MM-dd sorts correctly as text
    }

    /**
     * Lotteries the campsite is listed in whose registration is open today (US 01.01.06).
     * Reads the repository's live list, so a screen calling this updates as lotteries change.
     *
     * @param campsiteId id of the campsite to find lotteries for.
     * @param today the date to check registration against; defaults to the current date.
     * @return open lotteries for the campsite, closing soonest first.
     * @see openLotteriesFor
     */
    fun getOpenLotteries(campsiteId: String, today: LocalDate = LocalDate.now()): List<Lottery> =
        openLotteriesFor(lotteryRepository.lotteries.value, campsiteId, today)

    /**
     * The entrant's entry in [lotteryId] from the live list, or null if they never joined.
     *
     * @param lotteryId id of the lottery.
     * @param userId id of the entrant.
     * @return the entry (including a WITHDRAWN one), or null if none exists.
     */
    fun getEntry(lotteryId: String, userId: String): LotteryEntry? =
        entryRepository.getLotteryEntryFromListByLotteryIdAndUserId(lotteryId, userId)

    /** Why a join attempt succeeded or failed (shown to the entrant by the campsite page). */
    enum class JoinResult {
        /** The entrant was added to (or re-registered on) the waiting list. */
        JOINED,

        /** The entrant is already on the waiting list. */
        ALREADY_JOINED,

        /** The owner's waitlist capacity has been reached. */
        FULL,

        /** The lottery's registration period is not open. */
        CLOSED,

        /** Data has not loaded yet, an id is blank, or the lottery could not be found. */
        NOT_READY,

        /** The attempt was valid but saving the entry failed. */
        FAILED
    }

    /**
     * Register an entrant on a lottery's waiting list.
     * Reports ALREADY_JOINED if they are on it, FULL if the owner's capacity is reached,
     * NOT_READY if data hasn't loaded yet or an id is blank.
     *
     * A previously WITHDRAWN entry is re-registered rather than duplicated. The outcome is
     * delivered through [result]; it may be called synchronously (for rejections) or after
     * the repository write completes.
     *
     * @param lotteryId id of the lottery to join.
     * @param userId id of the entrant joining.
     * @param result callback receiving the [JoinResult] of the attempt.
     */
    fun joinWaitlist(
        lotteryId: String,
        userId: String,
        result: (JoinResult) -> Unit
    ) {
        if (lotteryId.isBlank() || userId.isBlank() ||
            !entryRepository.isLotteriesEntriesLoaded.value
        ) {
            result(JoinResult.NOT_READY)
            return
        }

        // Already joined? (uses the repository's locally cached entries)
        val existingEntry = entryRepository
            .getLotteryEntryFromListByLotteryIdAndUserId(lotteryId, userId)

        // A withdrawn entry doesn't count as joined: the entrant may rejoin (re-registers it)
        if (existingEntry != null && existingEntry.status != LotteryEntryStatus.WITHDRAWN.name) {
            result(JoinResult.ALREADY_JOINED)
            return
        }

        // Respect the owner's optional waitlist capacity (US 02.04.07)
        val lottery = lotteryRepository.getLotteryFromListById(lotteryId)
        if (lottery == null) {
            result(JoinResult.NOT_READY)
            return
        }
        if (!isRegistrationOpen(lottery)) {
            result(JoinResult.CLOSED)
            return
        }
        if (LotteryController().isWaitlistFull(lottery)) {
            result(JoinResult.FULL)
            return
        }

        if (existingEntry != null) {
            entryRepository.updateLotteryEntry(
                existingEntry.copy(status = LotteryEntryStatus.REGISTERED.name)
            ) { r -> result(if (r.isSuccess) JoinResult.JOINED else JoinResult.FAILED) }
            return
        }

        entryRepository.addLotteryEntry(
            lotteryId = lotteryId,
            userId = userId,
            status = LotteryEntryStatus.REGISTERED.name,
            positionLottery = -1
        ) { addResult ->
            result(if (addResult.isSuccess) JoinResult.JOINED else JoinResult.FAILED)
        }
    }

    /**
     * Take an entrant off a lottery's waiting list (US 01.01.07).
     * Only allowed while the entry is still REGISTERED, i.e. before the draw. The entry is
     * marked WITHDRAWN, which frees a spot if the owner capped the waitlist.
     *
     * @param entry the entrant's current entry.
     * @param result callback receiving true if the entry was withdrawn, or false if it was
     *   not REGISTERED (so nothing changed) or the update failed.
     */
    fun leaveWaitlist(entry: LotteryEntry, result: (Boolean) -> Unit) {
        if (entry.status != LotteryEntryStatus.REGISTERED.name) {
            result(false)
            return
        }
        entryRepository.updateLotteryEntry(
            entry.copy(status = LotteryEntryStatus.WITHDRAWN.name)
        ) { r -> result(r.isSuccess) }
    }
}
