package com.example.cipherappproject

import androidx.compose.ui.test.junit4.ComposeTestRule
import com.example.cipherappproject.database.enums.CampsiteAvailabilityStatus
import com.example.cipherappproject.database.enums.CampsiteStatus
import com.example.cipherappproject.database.enums.LotteryEntryStatus
import com.example.cipherappproject.database.enums.LotteryStatus
import com.example.cipherappproject.database.enums.NotificationEventType
import com.example.cipherappproject.database.enums.ProfileRole
import com.example.cipherappproject.database.enums.ProfileStatus
import com.example.cipherappproject.database.enums.RatingStatus
import com.example.cipherappproject.database.enums.ReservationStatus
import com.example.cipherappproject.database.models.Campsite
import com.example.cipherappproject.database.models.CampsiteAvailability
import com.example.cipherappproject.database.models.Lottery
import com.example.cipherappproject.database.models.LotteryEntry
import com.example.cipherappproject.database.models.Notification
import com.example.cipherappproject.database.models.Profile
import com.example.cipherappproject.database.models.Rating
import com.example.cipherappproject.database.models.Reservation
import com.example.cipherappproject.database.provider.RepositoryDatabase
import com.google.android.gms.tasks.Tasks
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.firestore
import java.time.LocalDate
import java.util.UUID
import java.util.concurrent.TimeUnit

/**
 * Writes test-<uuid> documents to Firestore for the admin and profile UI tests, waits for
 * the shared repositories to receive them, and deletes everything it wrote in [cleanUp].
 * Notifications sent while a seeded reservation is cancelled are deleted too.
 */
class AdminTestSeeder(private val rule: ComposeTestRule) {
    private val db = Firebase.firestore
    private val written = mutableListOf<DocumentReference>()
    private val reservationIds = mutableListOf<String>()

    /** unique word put in seeded names so tests don't depend on other data */
    val token = "Zq${UUID.randomUUID().toString().take(6)}"

    private val today: LocalDate = LocalDate.now()

    fun newId() = "test-${UUID.randomUUID()}"

    private fun put(ref: DocumentReference, value: Any) {
        Tasks.await(ref.set(value), 15, TimeUnit.SECONDS)
        written.add(ref)
    }

    private fun waitFor(condition: () -> Boolean) = rule.waitUntil(15_000) { condition() }

    fun profile(
        name: String,
        vararg roles: ProfileRole,
        status: ProfileStatus = ProfileStatus.ACTIVE,
        email: String = "test@example.com",
        phone: String = "780-555-0100",
        deviceId: String = newId(),
        notificationsEnabled: Boolean = true,
        imagePath: String = ""
    ): Profile {
        val profile = Profile(
            profileId = newId(), name = name, email = email, role = roles.map { it.name },
            deviceId = deviceId, status = status.name, phoneNumber = phone,
            notificationsEnabled = notificationsEnabled, imageProfilePath = imagePath
        )
        put(db.collection("profiles").document(profile.profileId), profile)
        waitFor { RepositoryDatabase.profileRepository.getProfileFromListById(profile.profileId) != null }
        return profile
    }

    fun campsite(name: String, ownerId: String = "test-owner", status: CampsiteStatus = CampsiteStatus.ACTIVE, imagePath: String = ""): Campsite {
        val campsite = Campsite(
            campsiteId = newId(), ownerId = ownerId, campsiteName = name,
            description = "Seeded description", mapLocation = listOf("52.87", "-118.08", "Jasper"),
            maxGuests = 4, pricePerNight = 40.0, status = status.name, imagePath = imagePath
        )
        put(db.collection("campsites").document(campsite.campsiteId), campsite)
        waitFor { RepositoryDatabase.campsiteRepository.getCampsiteFromListById(campsite.campsiteId) != null }
        return campsite
    }

    /** An upcoming reservation (starts in 10 days) unless other dates are given. */
    fun reservation(
        userId: String,
        campsiteId: String,
        status: ReservationStatus = ReservationStatus.ACTIVE,
        start: LocalDate = today.plusDays(10),
        end: LocalDate = today.plusDays(12)
    ): Reservation {
        val reservation = Reservation(
            reservationId = newId(), userId = userId, campsiteId = campsiteId, status = status.name,
            bookStartDate = start.toString(), bookEndDate = end.toString(),
            pricePerNight = 40.0, totalPrice = 80.0
        )
        put(db.collection("reservations").document(reservation.reservationId), reservation)
        reservationIds.add(reservation.reservationId)
        waitFor { RepositoryDatabase.reservationRepository.getReservationFromListById(reservation.reservationId) != null }
        return reservation
    }

    fun lottery(ownerId: String, campsiteIds: List<String>, status: LotteryStatus = LotteryStatus.OPEN): Lottery {
        val lottery = Lottery(
            lotteryId = newId(), ownerId = ownerId, campsiteIds = campsiteIds.toMutableList(),
            numWinners = 1, startDate = today.minusDays(1).toString(),
            endDate = today.plusDays(30).toString(), status = status.name
        )
        put(db.collection("lotteries").document(lottery.lotteryId), lottery)
        waitFor { RepositoryDatabase.lotteryRepository.getLotteryFromListById(lottery.lotteryId) != null }
        return lottery
    }

    fun entry(lotteryId: String, userId: String, status: LotteryEntryStatus = LotteryEntryStatus.REGISTERED): LotteryEntry {
        val entry = LotteryEntry(lotteryEntryId = newId(), lotteryId = lotteryId, userId = userId, status = status.name)
        put(
            db.collection("lotteries").document(lotteryId).collection("entries").document(entry.lotteryEntryId),
            entry
        )
        waitFor {
            RepositoryDatabase.lotteryEntryRepository.getLotteryEntryFromListById(lotteryId, entry.lotteryEntryId) != null
        }
        return entry
    }

    fun availability(campsiteId: String): CampsiteAvailability {
        val availability = CampsiteAvailability(
            campsiteAvailabilityId = newId(), campsiteId = campsiteId,
            startDate = today.toString(), endDate = today.plusDays(60).toString(),
            status = CampsiteAvailabilityStatus.ACTIVE.name
        )
        put(
            db.collection("campsites").document(campsiteId)
                .collection("availability").document(availability.campsiteAvailabilityId),
            availability
        )
        waitFor {
            RepositoryDatabase.campsiteAvailabilityRepository
                .getCampsiteAvailabilityFromListById(campsiteId, availability.campsiteAvailabilityId) != null
        }
        return availability
    }

    fun notification(
        fromUserId: String,
        toUserId: String,
        title: String,
        createdAtSeconds: Long,
        isRead: Boolean = false,
        eventType: NotificationEventType = NotificationEventType.SYSTEM
    ): Notification {
        val notification = Notification(
            notificationId = newId(), eventId = newId(), eventType = eventType.name,
            toUserId = toUserId, fromUserId = fromUserId, title = title,
            message = "Seeded message $token", createdAt = Timestamp(createdAtSeconds, 0), isRead = isRead
        )
        put(db.collection("notifications").document(notification.notificationId), notification)
        waitFor {
            RepositoryDatabase.notificationRepository.getNotificationFromListById(notification.notificationId) != null
        }
        return notification
    }

    fun rating(
        userId: String,
        campsiteId: String,
        stars: Double,
        review: String = "",
        status: RatingStatus = RatingStatus.ACTIVE,
        reservationId: String = newId(),
        createdAtSeconds: Long = 4_000_000_000L
    ): Rating {
        val rating = Rating(
            ratingId = newId(), userId = userId, campsiteId = campsiteId, reservationId = reservationId,
            review = review, rating = stars, status = status.name, createdAt = Timestamp(createdAtSeconds, 0)
        )
        put(db.collection("ratings").document(rating.ratingId), rating)
        waitFor { RepositoryDatabase.ratingRepository.getRatingFromListById(rating.ratingId) != null }
        return rating
    }

    /** Deletes everything written (children before parents) and notifications about seeded reservations. */
    fun cleanUp() {
        for (reservationId in reservationIds) {
            try {
                val sent = Tasks.await(
                    db.collection("notifications").whereEqualTo("eventId", reservationId).get(),
                    15, TimeUnit.SECONDS
                )
                sent.documents.forEach { Tasks.await(it.reference.delete(), 15, TimeUnit.SECONDS) }
            } catch (_: Exception) {
            }
        }
        for (ref in written.reversed()) {
            try {
                Tasks.await(ref.delete(), 15, TimeUnit.SECONDS)
            } catch (_: Exception) {
            }
        }
    }
}
/**
 * Lines 1-182:
 * This code was generated by Claude Opus 5.5 based on the following requests:
 * Create tests for all admin related functionality, including navigation, etc. Additionally, create tests for profile deletion and profile editing. The existing code has already been created with testing in mind. Create tests for where all unused test tags exist related to profiles and admin.
 */
