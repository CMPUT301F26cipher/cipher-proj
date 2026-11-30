package com.example.cipherappproject

/*
--------------------------------------------------------------------------------------
Program Name: AdminDeletionController.kt
Date Written: Nov 27 2026
Author: Madison
Purpose: Admin removes a campsite or a profile for violating app policy.
Campsite and profile are not fully deleted from database, they are set to inactive/deleted.
All dependencies are cleaned up. nobody is left with a booking, lottery or waitlist spot that can't happen.
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-27  Madison    1.01    Built
--------------------------------------------------------------------------------------
Future Enhancements
na
 */

import android.util.Log
import com.example.cipherappproject.database.enums.CampsiteAvailabilityStatus
import com.example.cipherappproject.database.enums.CampsiteStatus
import com.example.cipherappproject.database.enums.LotteryEntryStatus
import com.example.cipherappproject.database.enums.LotteryStatus
import com.example.cipherappproject.database.enums.ProfileRole
import com.example.cipherappproject.database.enums.ProfileStatus
import com.example.cipherappproject.database.enums.ReservationStatus
import com.example.cipherappproject.database.models.Campsite
import com.example.cipherappproject.database.models.Lottery
import com.example.cipherappproject.database.models.Profile
import com.example.cipherappproject.database.models.Reservation
import com.example.cipherappproject.database.provider.RepositoryDatabase
import com.example.cipherappproject.reservations.ReservationList
import com.google.firebase.Timestamp
import java.time.LocalDate

/**
 * Sets campsites and profiles to inactive/deleted, and cleans up what depends on them.
 */
class AdminDeletionController {
    companion object {
        private const val TAG = "AdminDeletion"

        /**
         * filters out inactive campsites
         */
        fun visibleCampsites(campsites: List<Campsite>): List<Campsite> =
            campsites.filter { it.status != CampsiteStatus.INACTIVE.name }

        /**
         * filters out deleted profiles
         */
        fun visibleProfiles(profiles: List<Profile>): List<Profile> =
            profiles.filter { it.status != ProfileStatus.DELETED.name }

        /**
         * filters for reservations that have not passed yet
         */
        fun upcomingReservations(reservations: List<Reservation>, today: LocalDate): List<Reservation> =
            reservations.filter {
                (it.status == ReservationStatus.ACTIVE.name || it.status == ReservationStatus.PENDING.name) &&  !ReservationList.hasEnded(it, today)
            }

        /**
         * filters for lotteries associated with the campsite id
         */
        fun lotteriesToCancelForCampsite(lotteries: List<Lottery>, campsiteId: String): List<Lottery> =
            lotteries.filter {
                it.status == LotteryStatus.OPEN.name && it.campsiteIds.all { id -> id == campsiteId } && campsiteId in it.campsiteIds
            }

        val ENTRY_STATUSES_TO_WITHDRAW = setOf(
            LotteryEntryStatus.REGISTERED.name,
            LotteryEntryStatus.WINNER.name,
            LotteryEntryStatus.OFFER_PENDING.name
        )
    }

    private val campsiteRepository get() = RepositoryDatabase.campsiteRepository
    private val profileRepository get() = RepositoryDatabase.profileRepository
    private val reservationRepository get() = RepositoryDatabase.reservationRepository
    private val lotteryRepository get() = RepositoryDatabase.lotteryRepository
    private val entryRepository get() = RepositoryDatabase.lotteryEntryRepository
    private val availabilityRepository get() = RepositoryDatabase.campsiteAvailabilityRepository
    private val notificationController = NotificationController()

    /**
     * Deletes a campsite for violating app policy.
     * campsite becomes INACTIVE (hidden from search, owner list and admin list)
     * upcoming reservations becomes CANCELLED, entrant notified
     * open lotteries for only this campsite becomes CANCELLED
     * availability becomes INACTIVE
     * Ratings, conversations, notifications and past reservations are kept as history.
     *
     * @param onResult success once the campsite is hidden; failure if that first update failed
     */
    fun deleteCampsite(campsite: Campsite, onResult: (Result<Unit>) -> Unit = {}) {
        campsiteRepository.updateCampsite(campsite.copy(status = CampsiteStatus.INACTIVE.name)) { result ->
            result
                .onSuccess {
                    cleanUpCampsite(campsite.campsiteId)
                    onResult(Result.success(Unit))
                }
                .onFailure { onResult(Result.failure(it)) }
        }
    }

    /**
     * Cancels everything tied to a campsite: upcoming reservations (notifying and refunding entrants),
     * its lotteries and its availability.
     *
     * @param campsiteId the campsite being removed
     */
    private fun cleanUpCampsite(campsiteId: String) {
        val today = LocalDate.now()

        upcomingReservations(reservationRepository.getReservationsFromListByCampsiteId(campsiteId), today)
            .forEach { reservation ->
                cancelReservation(reservation) {
                    notificationController.notifyReservationCancelled(it, refund = it.totalPrice)
                }
            }

        lotteriesToCancelForCampsite(lotteryRepository.lotteries.value, campsiteId)
            .forEach { cancelLottery(it) }

        availabilityRepository.getCampsiteAvailabilitiesFromListByCampsiteId(campsiteId)
            .filter { it.status != CampsiteAvailabilityStatus.INACTIVE.name }
            .forEach { availability ->
                availabilityRepository.updateCampsiteAvailability(
                    availability.copy(status = CampsiteAvailabilityStatus.INACTIVE.name)
                ) { result ->
                    result.onFailure { Log.e(TAG, "Availability ${availability.campsiteAvailabilityId} not deactivated", it) }
                }
            }
    }

    /**
     * Deletes a profile for violating app policy.
     * profile becomes deleted (hidden from admin lists, the device can register again)
     * as an entrant upcoming reservations becomes CANCELLED (owner told the dates are open), lottery spots are withdrawn
     * as an owner every campsite is deleted with same functionality as campsite deletion
     *
     * @param onResult success once the profile is marked deleted; failure if that first update failed
     */
    fun deleteProfile(profile: Profile, onResult: (Result<Unit>) -> Unit = {}) {
        profileRepository.updateProfile(profile.copy(status = ProfileStatus.DELETED.name)) { result ->
            result
                .onSuccess {
                    cleanUpProfile(profile)
                    onResult(Result.success(Unit))
                }
                .onFailure { onResult(Result.failure(it)) }
        }
    }

    /**
     * Cancels everything tied to a profile. Entrants have their upcoming reservations cancelled and
     * their lottery entries closed; owners have their campsites cleaned up.
     *
     * @param profile the profile being removed
     */
    private fun cleanUpProfile(profile: Profile) {
        val profileId = profile.profileId

        if (ProfileRole.ENTRANT.name in profile.role) {
            upcomingReservations(reservationRepository.getReservationFromListByUserId(profileId), LocalDate.now())
                .forEach { reservation ->
                    cancelReservation(reservation) { notificationController.notifyOwnerReservationCancelled(it) }
                }

            entryRepository.getLotteryEntriesFromListByUserId(profileId)
                .filter { it.status in ENTRY_STATUSES_TO_WITHDRAW }
                .forEach { entry ->
                    entryRepository.updateLotteryEntry(
                        entry.copy(status = LotteryEntryStatus.WITHDRAWN.name)
                    ) { result ->
                        result.onFailure { Log.e(TAG, "Entry ${entry.lotteryEntryId} not withdrawn", it) }
                    }
                }
        }

        if (ProfileRole.OWNER.name in profile.role) {
            visibleCampsites(campsiteRepository.getCampsiteFromListByOwnerId(profileId))
                .forEach { deleteCampsite(it) }

            lotteryRepository.getLotteriesFromListByOwnerId(profileId)
                .filter { it.status == LotteryStatus.OPEN.name }
                .forEach { cancelLottery(it) }
        }
    }

    /**
     * Marks a reservation as cancelled and runs [notify] once the change is saved.
     *
     * @param reservation the reservation to cancel
     * @param notify called with the cancelled reservation after it is saved
     */
    private fun cancelReservation(reservation: Reservation, notify: (Reservation) -> Unit) {
        val cancelled = reservation.copy(status = ReservationStatus.CANCELED.name, cancelledAt = Timestamp.now())
        reservationRepository.updateReservation(cancelled) { result ->
            result
                .onSuccess { notify(cancelled) }
                .onFailure { Log.e(TAG, "Reservation ${reservation.reservationId} not cancelled", it) }
        }
    }

    /**
     * Sets a lottery to cancelled so nobody is left waiting on it.
     *
     * @param lottery the lottery to cancel
     */
    private fun cancelLottery(lottery: Lottery) {
        lotteryRepository.updateLottery(lottery.copy(status = LotteryStatus.CANCELLED.name)) { result ->
            result.onFailure { Log.e(TAG, "Lottery ${lottery.lotteryId} not cancelled", it) }
        }
    }
}
