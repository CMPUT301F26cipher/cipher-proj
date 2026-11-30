package com.example.cipherappproject.reservations

/*
--------------------------------------------------------------------------------------
Program Name: ReservationList.kt
Date Written: November 5, 2026
Author: Shira Li
Purpose: Reservation display screen for both past and active reservations, and for
both Entrants and Owners
US: 02.07.01, 02.07.02 (owners), 01.06.01, 01.06.02 (entrants)
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-05  Shira      1.01     Modifying to fit DB variables
2026-11-06  Shira      1.02     Fixed Date mismatch types in updating list
2026-11-21  Nethmini   1.03     Pure list filters, rejected shown with cancelled
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

/*
 * Used Anthropic Claude Opus 5.5 to update this file to work with the new database API (commit aeaa669), 2026-11-19
 */


import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.cipherappproject.DateUtils
import com.example.cipherappproject.database.enums.ReservationStatus
import com.example.cipherappproject.database.models.Reservation
import com.example.cipherappproject.database.provider.RepositoryDatabase
import com.google.firebase.Timestamp
import java.time.LocalDate
import java.util.Date

// This file contains sections that uses formatting generate by the following prompt:
// Anthropic, Claude Opus 5.5, “clarify if i pull a copy of a list from a firebase database,
// should that be in a model then the model call the view to update it? or should it only be
// some times if the data needs to be sorted into different lists?”, 2026-11-05
// "what if the repo already has getters and setters?"
// "if i don't want to keep updating it constantly by time is there a way that i can update it
// only if i read that the date has passed?"

// Additional AI Contribution: Provided the state-tracking pattern using derivedStateOf paired with
// the lastTimeChecked watchdog trigger to auto-filter time-dependent lists.
/**
 * Provides a user's reservations split into active, past and cancelled lists for display.
 *
 * For an owner, the reservations are those made at any of their campsites; for an entrant,
 * they are the reservations they made themselves. The lists are Compose state ([derivedStateOf]),
 * so they only re-filter when the underlying repository data or [lastTimeChecked] changes.
 *
 * @param userID the ID of the signed-in user whose reservations are shown
 * @param isOwner true to list reservations made at the user's campsites, false to list the
 * reservations the user made as an entrant
 */
class ReservationList(
    userID: String = "",
    isOwner: Boolean = false
) {
    // Shared repository instances (see Database_Documentation.md)
    private val reservationRepo = RepositoryDatabase.reservationRepository
    private val campsiteRepo = RepositoryDatabase.campsiteRepository

    ////////////////////////////////////// UI STATE //////////////////////////////////////////
    /** The categories a reservation can be displayed under. */
    enum class Status {ACTIVE, CANCELLED, PAST}

    /** Pure (state-free) filter, sort and pagination helpers, kept here so they are unit testable. */
    companion object {
        /** Number of reservations shown per page. */
        const val PAGE_SIZE = 10

        /** Reservations by the date reserved for (start date), newest first. */
        fun newestFirst(list: List<Reservation>): List<Reservation> =
            list.sortedByDescending { it.bookStartDate } // yyyy-MM-dd sorts correctly as text

        /** Reservations by start date, soonest first (the entrant's upcoming stays). */
        fun soonestFirst(list: List<Reservation>): List<Reservation> =
            list.sortedBy { it.bookStartDate }

        /** When the reservation was cancelled or rejected, falling back to when it was made. */
        fun cancellationTime(r: Reservation): Timestamp = r.cancelledAt ?: r.createdAt

        /** True if the stay ended before [today] (unparseable dates count as ended). */
        fun hasEnded(r: Reservation, today: LocalDate): Boolean =
            DateUtils.parse(r.bookEndDate)?.isBefore(today) ?: true

        /** Confirmed stays that haven't ended yet. */
        fun isActive(r: Reservation, today: LocalDate): Boolean =
            r.status == ReservationStatus.ACTIVE.name && !hasEnded(r, today)

        /** Stays that went ahead and are over (not cancelled or rejected). */
        fun isPast(r: Reservation, today: LocalDate): Boolean =
            r.status == ReservationStatus.PAST.name ||
                    (r.status == ReservationStatus.ACTIVE.name && hasEnded(r, today))

        /** Cancelled by the entrant or rejected by the owner (US 02.07.03). */
        fun isCancelled(r: Reservation): Boolean =
            r.status == ReservationStatus.CANCELED.name || r.status == ReservationStatus.REJECTED.name

        /** The reservations in [list] that are active as of [today]. */
        fun activeOf(list: List<Reservation>, today: LocalDate) = list.filter { isActive(it, today) }

        /** The reservations in [list] that are past as of [today]. */
        fun pastOf(list: List<Reservation>, today: LocalDate) = list.filter { isPast(it, today) }

        /** Cancelled and rejected reservations, most recently cancelled first. */
        fun cancelledOf(list: List<Reservation>) =
            list.filter { isCancelled(it) }.sortedByDescending { cancellationTime(it) }

        /** Number of pages for [itemCount] items (at least 1, so an empty list is "page 1 of 1"). */
        fun pageCount(itemCount: Int, pageSize: Int = PAGE_SIZE): Int =
            maxOf(1, (itemCount + pageSize - 1) / pageSize)

        /** The items on [page] (0-based); out-of-range pages are clamped to the last page. */
        fun <T> pageOf(items: List<T>, page: Int, pageSize: Int = PAGE_SIZE): List<T> {
            val p = page.coerceIn(0, pageCount(items.size, pageSize) - 1)
            return items.drop(p * pageSize).take(pageSize)
        }
    }


    ////////////////////////////////////// UPDATING LISTS //////////////////////////////////////////

    /**
     * The date the lists were last evaluated against. Reading it inside [derivedStateOf] makes
     * the lists time dependent, so changing it triggers a re-filter.
     */
    var lastTimeChecked by mutableStateOf(LocalDate.now())

    /**
     * Sets [lastTimeChecked] to today's date, making the active, past and cancelled lists
     * re-filter (e.g. when a reservation's end date has passed since the last check).
     */
    fun refreshTime() { lastTimeChecked = LocalDate.now() }

    // derivedStateOf will remember results and only re-filter when there is change
    // filter is read only and returns a copy of the original list with condition applied
    // lastTimeChecked lets derivedStateOf know it is time dependent

    // filtering user's list of reservations by that individual reservation status (active, past,
    // cancelled)
    private val reservations by derivedStateOf {
        lastTimeChecked
        if (isOwner) {
            val campsiteIds = campsiteRepo.getCampsiteFromListByOwnerId(userID).map { it.campsiteId }
            reservationRepo.reservations.value.filter { it.campsiteId in campsiteIds }
        } else {
            reservationRepo.getReservationFromListByUserId(userID)
        }

    }
    private val _activeReservations by derivedStateOf {
        lastTimeChecked
        activeOf(reservations, lastTimeChecked)
    }
    private val _pastReservations by derivedStateOf {
        lastTimeChecked
        pastOf(reservations, lastTimeChecked)
    }

    private val _nextExpiry by derivedStateOf { _activeReservations.mapNotNull { DateUtils.parse(it.bookEndDate) }.minOrNull() }

    /** @return the earliest end date among the active reservations, or null if there are none */
    fun getNextExpiry(): LocalDate? = _nextExpiry

    // cancelled and rejected reservations, newest first (older ones without a cancel date use createdAt)
    private val _cancelledReservations by derivedStateOf { cancelledOf(reservations) }

    /** @return the cancelled and rejected reservations, most recently cancelled first */
    fun getCancelledReservations() = _cancelledReservations

    /** @return the confirmed reservations that have not ended yet */
    fun getActiveReservations() = _activeReservations

    /** @return the reservations that went ahead and have ended */
    fun getPastReservations() = _pastReservations



}

/**
 * Display helpers that format a single [Reservation] and look up its related campsite and
 * profile data for the reservation screens.
 *
 * @param reservation the reservation being displayed
 * @param isOwner true if the viewer is the campsite owner (shows the booker's name), false if
 * the viewer is the entrant (shows the owner's name)
 */
class ReservationListHelpers(
    private val reservation: Reservation,
    private val isOwner: Boolean
) {
    private val campsiteRepo = RepositoryDatabase.campsiteRepository
    private val profileRepo = RepositoryDatabase.profileRepository


    ////////////////////////////////////// CAMPSITES RESERVATION HELPERS //////////////////////////////////////////
    /**
     * Formats the booking period for display.
     *
     * @return the start and end dates as a display string, separated by " - "
     */
    fun formattedBookingPeriod(): String {
        return DateUtils.display(DateUtils.parse(reservation.bookStartDate)!!) + " - " + DateUtils.display(
            DateUtils.parse(reservation.bookEndDate)!!)
    }

    /**
     * Gets the name of the other party in the reservation: the user who made it when viewed by
     * the owner, or the campsite's owner when viewed by the entrant.
     *
     * @return the profile name, or "Unknown" if it cannot be found
     */
    fun formattedUserName(): String {
        // first returns first campsite where conditions are true
        val campsite = campsiteRepo.getCampsiteFromListById(reservation.campsiteId)
        val nameId = if (isOwner) reservation.userId else campsite?.ownerId
        return nameId?.let { profileRepo.getProfileFromListById(it)?.name } ?: "Unknown"
    }

    /** @return the reserved campsite's name, or "Unknown campsite" if it cannot be found */
    fun formattedCampsiteName(): String {
        return campsiteRepo.getCampsiteFromListById(reservation.campsiteId)?.campsiteName ?: "Unknown campsite"
    }

    /** @return the reserved campsite's image path, or an empty string if there is none */
    fun getCampsiteImg(): String {
        return campsiteRepo.getCampsiteFromListById(reservation.campsiteId)?.imagePath.orEmpty()
    }

}
