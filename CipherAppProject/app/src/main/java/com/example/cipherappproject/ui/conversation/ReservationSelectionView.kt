package com.example.cipherappproject.ui.conversation

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.example.cipherappproject.UserRole
import com.example.cipherappproject.database.enums.ConversationStatus
import com.example.cipherappproject.database.provider.RepositoryDatabase
import com.example.cipherappproject.ui.conversation.components.LoadingScreen
import com.example.cipherappproject.ui.conversation.entrant.ReservationSelectionScreenEntrant
import com.example.cipherappproject.ui.conversation.navegation.ConversationRoutes
import com.example.cipherappproject.ui.conversation.owner.ReservationSelectionScreenOwner

/*
--------------------------------------------------------------------------------------
Program Name: ReservationSelectionView.kt
Date Written: November 28, 2026
Author: Sofia Arturo Gomez
Purpose: Manage logic for creating a new conversation according to user role
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-28  Sofia      1.01     added skeleton
2026-11-29  Sofia      1.01     added selection by role
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

/**
 * Manages the loading and logic of the screen according to role of the user.
 *
 * @param navController
 * @param currentUserId
 * @param role
 * @return NA
 */
@Composable
fun ReservationSelectionView(
    navController: NavController,
    currentUserId: String,
    role: UserRole
){

    // ---------------------------------------- Load repositories ----------------------------------------
    val databaseConversationsRepository = RepositoryDatabase.conversationRepository
    val databaseReservationRepository = RepositoryDatabase.reservationRepository
    val databaseCampsiteRepository = RepositoryDatabase.campsiteRepository
    val databaseProfileRepository = RepositoryDatabase.profileRepository


    // --> Wait for repositories to load
    if (!databaseConversationsRepository.isConversationsLoaded.value ||
        !databaseReservationRepository.isReservationsLoaded.value ||
        !databaseProfileRepository.isProfilesLoaded.value ||
        !databaseCampsiteRepository.isCampsitesLoaded.value){

        LoadingScreen()

        Log.d("MessageTest", "Conversations are loading")

    }

    else {

        when (role) {

            UserRole.ENTRANT -> {
                // --> Retrieve their conversations
                // get conversations from current user
                val conversationsUser = databaseConversationsRepository.getConversationsFromListByUserIdSorted(currentUserId)

                Log.d("MessageTest", "conversationsUser: $conversationsUser")


                // --> Get available reservations
                // get the reservations for the user that are available
                val reservationsUser = databaseReservationRepository.getReservationFromListByUserId(currentUserId)
                Log.d("MessageTest", "reservationsUser: $reservationsUser")

                /*Learned and taken from OpenAI, ChatGPT on 2026-11-28
                    on "How can I compare two lists? using filter?"*/
                // get the reservations that are not already in conversations
                val availableReservations = reservationsUser.filter { reservation -> // for each reservation
                    conversationsUser.none { conversation -> // if reservation id in conversation match with teh current reservation id in the outer loop do not add it
                        conversation.reservationId == reservation.reservationId
                    }
                }
                Log.d("MessageTest", "availableReservations: $availableReservations")


                /*Learned and taken from OpenAI, ChatGPT on 2026-11-28
                    on "how can I create a map that has reservation and campsite, can you do that?"*/
                // get the local cache list --> List<Pair<Reservation, Campsite>>
                val campsites = databaseCampsiteRepository.campsites.value

                // do a map with campsite and reservation
                val campsiteReservations = availableReservations.mapNotNull { reservation ->
                    val campsite = campsites.find { campsite ->
                        campsite.campsiteId == reservation.campsiteId
                    }

                    campsite?.let { reservation to it }
                }

                // Display ReservationSelectionScreen
                ReservationSelectionScreenEntrant(
                    conversationCampsiteAndReservations = campsiteReservations,
                    onBackClick = {

                        navController.popBackStack()
                    },
                    onReservationSelected = { reservation, campsite ->

                        databaseConversationsRepository.addConversation(
                            campsiteId = campsite.campsiteId,
                            reservationId = reservation.reservationId,
                            ownerId = campsite.ownerId,
                            userId = reservation.userId,
                            lastMessage = "",
                            status = ConversationStatus.OPEN.name
                        ) { result ->

                            result.onSuccess { conversationId ->
                                navController.navigate(
                                    ConversationRoutes.conversation(conversationId)
                                ) {
                                    // If creating the conversation succeeds, open that conversation using its ID, and remove the reservation-selection screen from navigation history so that pressing Back returns to the inbox instead.
                                    popUpTo(ConversationRoutes.RESERVATION_SELECTION) {
                                        inclusive = true
                                    }
                                }

                                Log.d("MessageTest", "Created conversation: $conversationId")
                            }

                            result.onFailure { exception ->
                                Log.e("MessageTest", "Failed to create conversation", exception)
                            }
                        }
                    }

                )
            }

            UserRole.OWNER -> {
                // --> Retrieve their conversations
                // get conversations from current user
                val conversationsOwner = databaseConversationsRepository.getConversationsFromListByOwnerIdSorted(currentUserId)

                val ownerCampsites = databaseCampsiteRepository.getCampsiteFromListByOwnerId(currentUserId )

                val ownerReservations = ownerCampsites.flatMap { campsite ->
                    databaseReservationRepository.getReservationsFromListByCampsiteId(campsite.campsiteId)
                }

                val availableReservations = ownerReservations.filter { reservation ->
                    conversationsOwner.none { conversation ->
                        conversation.reservationId == reservation.reservationId
                    }
                }



                Log.d("MessageTest", "ownerCampsites: $ownerCampsites")
                Log.d("MessageTest", "ownerReservations: $ownerReservations")
                Log.d("MessageTest", "availableReservations: $availableReservations")


                val ownerCampsiteReservationsAndProfiles =
                    availableReservations.mapNotNull { reservation ->

                        val campsite = ownerCampsites.find {
                            it.campsiteId == reservation.campsiteId
                        }

                        campsite?.let {
                            val entrantProfile = databaseProfileRepository.getProfileFromListById(reservation.userId)

                            Triple(reservation, it, entrantProfile)
                        }
                    }

                ReservationSelectionScreenOwner(
                    conversationCampsiteReservationsAndProfiles =
                        ownerCampsiteReservationsAndProfiles,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onReservationSelected = { reservation, campsite ->

                        databaseConversationsRepository.addConversation(
                            campsiteId = campsite.campsiteId,
                            reservationId = reservation.reservationId,
                            ownerId = campsite.ownerId,
                            userId = reservation.userId,
                            lastMessage = "",
                            status = ConversationStatus.OPEN.name
                        ) { result ->

                            result.onSuccess { conversationId ->
                                navController.navigate(
                                    ConversationRoutes.conversation(conversationId)
                                ) {
                                    popUpTo(ConversationRoutes.RESERVATION_SELECTION) {
                                        inclusive = true
                                    }
                                }

                                Log.d("MessageTest", "Created conversation: $conversationId")
                            }

                            result.onFailure { exception ->
                                Log.e(
                                    "MessageTest",
                                    "Failed to create conversation",
                                    exception
                                )
                            }
                        }
                    }
                )
            }

            UserRole.ADMIN -> {
                // Admin does not use reservation selection
            }
        }



    }
}