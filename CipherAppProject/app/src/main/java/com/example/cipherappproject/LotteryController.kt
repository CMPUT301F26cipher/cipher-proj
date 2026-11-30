package com.example.cipherappproject

/*
--------------------------------------------------------------------------------------
Program Name: LotteryController.kt
Date Written: 2026-11-03
Author: Justin Ham, Nethmini Mackenzy
Purpose: Owner lottery creation, editing, validation and waitlist capacity
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-03  Justin  1.01     Built
2026-11-28  Justin  1.02     Updated
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

/*
 * Used Anthropic Claude Opus 5.5 to update this file to work with the new database API (commit 14d75c2), 2026-11-19
 * Used Anthropic CLaude Opus 5.5 to imlement owner waitlist notifications and co-owners suppoert, 2026-11-24
 */

import com.example.cipherappproject.database.enums.LotteryEntryStatus
import com.example.cipherappproject.database.enums.LotteryStatus
import com.example.cipherappproject.database.exceptions.PermissionException
import com.example.cipherappproject.database.exceptions.ValidationException
import com.example.cipherappproject.database.models.Lottery
import com.example.cipherappproject.database.provider.RepositoryDatabase
import com.example.cipherappproject.database.enums.ProfileRole
import com.example.cipherappproject.database.models.Campsite
import java.time.LocalDate
import com.example.cipherappproject.database.models.Profile

/**
 * Handles owner lottery creation, editing and validation.
 * Meets US 02.04.01, 02.04.02, 02.04.03, 02.04.05, 02.04.06, 02.04.07, 02.04.08 and 02.05.01.
 *
 * Co-owners (US 02.04.08): a lottery can include campsites from other owners.
 * Their profile ids are kept in Lottery.coOwnerIds, and every campsite in the
 * lottery must belong to the owner or one of the co-owners.
 *
 */

class LotteryController {
    // Shared instances (see Database_Documentation.md): never create new repositories here
    private val repository get() = RepositoryDatabase.lotteryRepository
    private val campsiteRepository get() = RepositoryDatabase.campsiteRepository

    /** Validates settings and constructs a lottery; persistence is separate.
     * @param coOwnerIds profile ids of other owners whose campsites may be in this lottery (US 02.04.08)
     * */
    fun createLottery(
        ownerId: String,
        campsiteIds: List<String>,
        startDate: String,
        endDate: String,
        numberOfWinners: Int,
        capacity: Int? = null,
        coOwnerIds: List<String> = emptyList()
    ): Lottery {
        require(ownerId.isNotBlank()) { "Missing owner" }
        require(campsiteIds.isNotEmpty()) { "Select at least one campsite" }
        require(isValidRegistrationPeriod(startDate, endDate)) { "Invalid registration period" }
        require(isValidWinnerCount(numberOfWinners)) { "Invalid number of winners" }
        require(isValidCapacity(capacity, numberOfWinners)) { "Invalid capacity" }

        return Lottery(
            ownerId = ownerId,
            campsiteIds = campsiteIds.toMutableList(),
            numWinners = numberOfWinners,
            startDate = startDate.trim(),
            endDate = endDate.trim(),
            maxParticipants = capacity ?: LotteryConstants.UNLIMITED_PARTICIPANTS,
            status = LotteryStatus.OPEN.name,
            coOwnerIds = coOwnerIds.toMutableList()
        )
    }

    /*
        Validates owner's form, constructs a lottery, and requests its save. 

        Report validation/persistence failures through function onFailure
        Reports the saved lottery ID through onSuccess
     */
    fun createAndSaveLottery( // validate the owner's settings and save the lotter
        ownerId: String,
        input: LotteryFormInput,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        if (ownerId.isBlank()) {
            onFailure("An owner is required.")
            return
        }

        val error = validate(input)

        if (error != null) {
            onFailure(error)
            return
        }

        val lottery = try {
            createLottery(
                ownerId = ownerId,
                campsiteIds = input.campsiteIds.toList(),
                startDate = input.registrationStart,
                endDate = input.registrationEnd,
                numberOfWinners = input.numWinners.trim().toInt(),
                capacity = parseCapacity(input.capacity),
                coOwnerIds = input.coOwnerIds.toList()
            )
        } catch (error: IllegalArgumentException) {
            onFailure(error.message ?: "Invalid lottery settings.")
            return
        }

        saveNewLottery(lottery) { saveResult ->
            saveResult
                .onSuccess { lotteryId -> onSuccess(lotteryId) }
                .onFailure { exception ->
                    onFailure(exception.message ?: "Could not save lottery. Please try again.")
                }
        }
    }

    /**
     * Checks the registration period (US 02.04.03): both dates must be yyyy-MM-dd
     * and the end must be on or after the start.
     * @param startDate the first day entrants can join
     * @param endDate the last day entrants can join
     * @return true if the period is valid
     */
    fun isValidRegistrationPeriod(startDate: String, endDate: String): Boolean {
        val start = DateUtils.parse(startDate) ?: return false
        val end = DateUtils.parse(endDate) ?: return false
        return !end.isBefore(start)
    }

    /**
     * Checks the number of winners (US 02.04.05).
     *
     * @param numberOfWinners how many winners the owner wants
     * @return true if it is above 0
     */
    fun isValidWinnerCount(numberOfWinners: Int): Boolean {
        return numberOfWinners > 0
    }

    /**
     * Checks the optional waitlist capacity (US 02.04.07).
     * A capacity must be at least the number of winners, so every winner can come from the waitlist.
     *
     * @param capacity the waitlist limit, or null for unlimited
     * @param numberOfWinners how many winners will be drawn
     * @return true if there is no limit, or the limit is at least the number of winners
     */
    fun isValidCapacity(capacity: Int?, numberOfWinners: Int): Boolean {
        if (capacity == null) return true
        return capacity >= numberOfWinners
    }

    // Added functions - Neth

    /**
     * Checks every field of the lottery form before saving (US 02.04.01–02.04.07):
     * at least one campsite, a valid registration period that doesn't end in the past,
     * a positive winner count, and a capacity that is blank or at least the winner count.
     *
     * @param input the form values
     * @param today used to reject an end date in the past; tests can pass a fixed date
     * @return the first error message to show, or null if the form is valid
     */
    fun validate(input: LotteryFormInput, today: LocalDate = LocalDate.now()): String? {
        val winners = input.numWinners.trim().toIntOrNull()
        val capacityIsNumberOrBlank =
            input.capacity.isBlank() || input.capacity.trim().toIntOrNull() != null
        val registrationEnd = DateUtils.parse(input.registrationEnd)

        return when {
            input.campsiteIds.isEmpty() ->
                "Select at least one campsite"
            !isValidRegistrationPeriod(input.registrationStart, input.registrationEnd) ->
                "Registration dates must be yyyy-MM-dd, and it must end on or after the day it opens"
            registrationEnd != null && registrationEnd.isBefore(today) ->
                "Registration cannot end in the past"
            winners == null || !isValidWinnerCount(winners) ->
                "Number of winners must be a whole number above 0"
            !capacityIsNumberOrBlank ->
                "Waitlist capacity must be a number, or empty for unlimited"
            !isValidCapacity(parseCapacity(input.capacity), winners) ->
                "Waitlist capacity must be at least the number of winners"
            else -> null
        }
    }

    /**
     * Converts the waitlist capacity text into a number (US 02.04.07).
     *
     * @param capacityText what the owner typed in the capacity field
     * @return the capacity, or null if the field is blank or not a number
     */
    fun parseCapacity(capacityText: String): Int? = capacityText.trim().toIntOrNull()

    /**
     * Checks whether a lottery can still be edited (US 02.04.06).
     *
     * @param lottery the lottery to check
     * @return true only while the lottery is OPEN (not yet drawn)
     */
    fun canEdit(lottery: Lottery): Boolean = lottery.status == LotteryStatus.OPEN.name

    /**
     * Fills the edit form with a saved lottery's values (US 02.04.06).
     * An unlimited waitlist is shown as an empty capacity field.
     *
     * @param lottery the saved lottery
     * @return the form input to show in EditLotteryView
     */
    fun toFormInput(lottery: Lottery): LotteryFormInput {
        // UNLIMITED_PARTICIPANTS is stored in Firestore, but shown as an empty field in the form
        val capacityText =
            if (lottery.maxParticipants == LotteryConstants.UNLIMITED_PARTICIPANTS) ""
            else lottery.maxParticipants?.toString() ?: ""

        return LotteryFormInput(
            campsiteIds = lottery.campsiteIds.toSet(),
            coOwnerIds = lottery.coOwnerIds.toSet(),
            registrationStart = lottery.startDate,
            registrationEnd = lottery.endDate,
            numWinners = lottery.numWinners.toString(),
            capacity = capacityText
        )
    }

    /**
     * Copies the owner's form changes onto the original lottery (US 02.04.06).
     * A blank capacity is saved as UNLIMITED_PARTICIPANTS.
     * Call only after the input passes validation.
     *
     * @param original the lottery before editing
     * @param input the validated form input
     * @return an updated copy of the lottery to save
     */
    fun applyChanges(original: Lottery, input: LotteryFormInput): Lottery {
        return original.copy(
            campsiteIds = input.campsiteIds.toMutableList(),
            startDate = input.registrationStart.trim(),
            endDate = input.registrationEnd.trim(),
            numWinners = input.numWinners.trim().toInt(),
            maxParticipants = parseCapacity(input.capacity) ?: LotteryConstants.UNLIMITED_PARTICIPANTS,
            coOwnerIds = input.coOwnerIds.toMutableList()
        )
    }

    /** Loads one lottery from Firestore. */
    fun loadLottery(lotteryId: String, onResult: (Result<Lottery>) -> Unit) {
        repository.getLotteryById(lotteryId, onResult)
    }

    /**
     * Checks that every campsite exists and belongs to [ownerId].
     *
     * This replaces the check that used to live in LotteryRepository.saveNewLottery
     * (now commented out): it uses the campsite repository's local list, so
     * the campsites must have finished loading.
     */

    /**
    * Lists every campsite that can be put in this lottery: the owner's plus each co-owner's.
    * @param ownerId the lottery's main owner
    * @param coOwnerIds the co-owners added to the lottery
    * @param campsitesOf looks up an owner's campsites; tests pass a fake list
    * @return the campsites of all owners, with no owner counted twice
    */
    fun campsitesForOwners(
        ownerId: String,
        coOwnerIds: Collection<String>,
        campsitesOf: (String) -> List<Campsite> = { campsiteRepository.getCampsiteFromListByOwnerId(it) }
    ): List<Campsite> =
        (listOf(ownerId) + coOwnerIds).distinct().flatMap { campsitesOf(it) }

    /**
     * Adds the owner with this email as a co-owner of the lottery (US 02.04.08).
     * Fails if no account uses the email, if it is the lottery's own owner,
     * if they are already a co-owner, or if the account is not a campsite owner.
     * @param input the current form state
     * @param email the email typed into the form; spaces are trimmed
     * @param ownerId the lottery's main owner
     * @param findByEmail looks up a profile by email; tests pass a fake list
     * @return the updated form on success, or a ValidationException with a message to show
     */
    fun addCoOwner(
        input: LotteryFormInput,
        email: String,
        ownerId: String,
        findByEmail: (String) -> Profile? = { RepositoryDatabase.profileRepository.getProfileFromListByEmail(it) }
    ): Result<LotteryFormInput> {
        val profile = findByEmail(email.trim())
            ?: return Result.failure(ValidationException("No account uses that email"))
        return when {
            profile.profileId == ownerId ->
                Result.failure(ValidationException("You already own this lottery"))
            profile.profileId in input.coOwnerIds ->
                Result.failure(ValidationException("That owner is already a co-owner"))
            ProfileRole.OWNER.name !in profile.role ->
                Result.failure(ValidationException("That user is not a campsite owner"))
            else -> Result.success(input.copy(coOwnerIds = input.coOwnerIds + profile.profileId))
        }
    }

    /**
     * Removes a co-owner and unticks all of their campsites, so the lottery
     * cannot keep campsites from someone who is no longer a co-owner.
     * @return the updated form state
     */
    fun removeCoOwner(
        input: LotteryFormInput,
        coOwnerId: String,
        campsitesOf: (String) -> List<Campsite> = { campsiteRepository.getCampsiteFromListByOwnerId(it) }
    ): LotteryFormInput {
        // Untick their campsites too, or the lottery would keep sites from a non-co-owner
        val theirs = campsitesOf(coOwnerId).map { it.campsiteId }.toSet()
        return input.copy(coOwnerIds = input.coOwnerIds - coOwnerId, campsiteIds = input.campsiteIds - theirs)
    }

    /**
     * Checks that every campsite belongs to the owner or one of the co-owners.
     * Kept separate from the repository so it can be unit tested.
     * @param ownerOf returns a campsite's owner id, or null if the campsite is unknown
     * @return true only if every campsite is owned by someone in the lottery
     */
    fun ownsAll(
        ownerId: String,
        campsiteIds: Collection<String>,
        coOwnerIds: Collection<String>,
        ownerOf: (String) -> String?
    ): Boolean {
        val owners = setOf(ownerId) + coOwnerIds
        return campsiteIds.all { ownerOf(it) in owners }
    }

    /**
     * Checks ownership against the loaded campsites before saving.
     * @param coOwnerIds campsites owned by these co-owners are also accepted (US 02.04.08)
     * @return failure if campsites are still loading or any campsite isn't owned by the owner or a co-owner
     */
    fun checkCampsiteOwnership(ownerId: String, campsiteIds: Collection<String>, coOwnerIds: Collection<String> = emptyList()): Result<Unit> {
        if (!campsiteRepository.isCampsitesLoaded.value) {
            return Result.failure(ValidationException("Campsites are still loading. Please try again."))
        }
        val allOwned = ownsAll(ownerId, campsiteIds, coOwnerIds) {
            campsiteRepository.getCampsiteFromListById(it)?.ownerId
        }
        return if (allOwned) Result.success(Unit)
        else Result.failure(PermissionException("You can only list your own campsites owned by you or your co-owners."))
    }

    /** Saves a new lottery after checking campsite ownership. Result holds the new lottery id. */
    fun saveNewLottery(lottery: Lottery, onResult: (Result<String>) -> Unit = {}) {
        val ownership = checkCampsiteOwnership(lottery.ownerId, lottery.campsiteIds, lottery.coOwnerIds)
        if (ownership.isFailure) {
            onResult(Result.failure(ownership.exceptionOrNull()!!))
            return
        }

        repository.createLottery(
            ownerId = lottery.ownerId,
            campsiteIds = lottery.campsiteIds.toMutableList(),
            numWinners = lottery.numWinners,
            startDate = lottery.startDate,
            endDate = lottery.endDate,
            maxParticipants = lottery.maxParticipants ?: LotteryConstants.UNLIMITED_PARTICIPANTS,
            status = lottery.status,
            coOwnerIds= lottery.coOwnerIds.toMutableList(),
            result = onResult
        )
    }

    /** Returns a validation message, or null if the form was valid and the save was requested. */
    fun createFromForm(
        ownerId: String,
        input: LotteryFormInput,
        onResult: (Result<String>) -> Unit = {}
    ): String? {
        val error = validate(input)
        if (error != null) return error

        val lottery = createLottery(
            ownerId = ownerId,
            campsiteIds = input.campsiteIds.toList(),
            startDate = input.registrationStart,
            endDate = input.registrationEnd,
            numberOfWinners = input.numWinners.trim().toInt(),
            capacity = parseCapacity(input.capacity),
            coOwnerIds = input.coOwnerIds.toList()
        )
        saveNewLottery(lottery, onResult)
        return null
    }

    /** Returns a validation message, or null if the form was valid and the update was requested. */
    fun updateLottery(
        original: Lottery,
        input: LotteryFormInput,
        onResult: (Result<Unit>) -> Unit = {}
    ): String? {
        if (!canEdit(original)) {
            return "This lottery has already been drawn and can no longer be edited"
        }
        val error = validate(input)
        if (error != null) return error

        val ownership = checkCampsiteOwnership(original.ownerId, input.campsiteIds, input.coOwnerIds)
        if (ownership.isFailure) return ownership.exceptionOrNull()?.message

        val capacityError = checkCapacityFitsWaitlist(original.lotteryId, parseCapacity(input.capacity))
        if (capacityError != null) return capacityError

        repository.updateLottery(applyChanges(original, input), onResult)
        return null
    }

    // ------------------------- Waitlist capacity (US 02.04.07) -------------------------

    private val entryRepository get() = RepositoryDatabase.lotteryEntryRepository

    /**
     * Number of entrants currently on the lottery's waitlist (everyone who joined and has not
     * left), or null while the entries are still loading.
     */
    fun getWaitlistSize(lotteryId: String): Int? {
        if (!entryRepository.isLotteriesEntriesLoaded.value) return null
        return entryRepository.getLotteryEntriesFromListByLotteryId(lotteryId)
            .count { it.status != LotteryEntryStatus.WITHDRAWN.name }
    }

    /** True if [capacity] is a set limit that [waitlistSize] entrants have already reached. */
    fun isFull(capacity: Int?, waitlistSize: Int): Boolean {
        if (capacity == null || capacity == LotteryConstants.UNLIMITED_PARTICIPANTS) return false
        return waitlistSize >= capacity
    }

    /**
     * True if the lottery's waitlist has reached its capacity, so no one else can join.
     * Treated as full while the entries are still loading, so the limit can't be skipped.
     * For the join-waitlist flow to call before adding an entry.
     */
    fun isWaitlistFull(lottery: Lottery): Boolean {
        val size = getWaitlistSize(lottery.lotteryId) ?: return true
        return isFull(lottery.maxParticipants, size)
    }

    /** Error message if [capacity] is lower than the number already on the waitlist, else null. */
    fun checkCapacityFitsWaitlist(lotteryId: String, capacity: Int?): String? {
        if (capacity == null) return null
        val size = getWaitlistSize(lotteryId)
            ?: return "The waitlist is still loading. Please try again."
        return capacityBelowWaitlistError(capacity, size)
    }

    /** Error message if [capacity] is below [waitlistSize], else null. */
    fun capacityBelowWaitlistError(capacity: Int, waitlistSize: Int): String? {
        return if (capacity < waitlistSize) {
            "Waitlist capacity can't be lower than the $waitlistSize entrants already on it"
        } else null
    }

    // ------------------------- Viewing / filtering (owner list) -------------------------

    /** The owner's lotteries with [status] (a LotteryStatus name), or all of them when null. */
    fun filterByStatus(lotteries: List<Lottery>, status: String?): List<Lottery> {
        return if (status == null) lotteries else lotteries.filter { it.status == status }
    }

    /** Readable text for a lottery status. */
    fun statusText(status: String): String {
        return when (status) {
            LotteryStatus.OPEN.name -> "Open"
            LotteryStatus.PROCESSING.name -> "Drawing"
            LotteryStatus.COMPLETED.name -> "Drawn"
            LotteryStatus.CANCELLED.name -> "Cancelled"
            else -> status
        }
    }
}

    /**
     * What the owner has typed into the lottery form.
     *
     *  @property campsiteIds the owner's campsites included in this lottery (US 02.04.02)
     *  @property registrationStart first day of registration, yyyy-MM-dd (US 02.04.03)
     *  @property registrationEnd last day of registration, yyyy-MM-dd (US 02.04.03)
     *  @property numWinners number of winners as typed (US 02.04.05)
     *  @property capacity optional waitlist capacity; blank means unlimited (US 02.04.07)
     *  @property coOwnerIds profile ids of the co-owners added in the form (US 02.04.08
     */
data class LotteryFormInput(
    val campsiteIds: Set<String> = emptySet(),
    val registrationStart: String = "",
    val registrationEnd: String = "",
    val numWinners: String = "",
    val capacity: String = "",
    val coOwnerIds: Set<String> = emptySet()
)