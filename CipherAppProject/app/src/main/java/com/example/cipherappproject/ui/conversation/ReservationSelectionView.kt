package com.example.cipherappproject.ui.conversation

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.example.cipherappproject.database.enums.ConversationStatus
import com.example.cipherappproject.database.provider.RepositoryDatabase
import com.example.cipherappproject.ui.conversation.components.LoadingScreen
import com.example.cipherappproject.ui.conversation.navegation.ConversationRoutes

@Composable
fun ReservationSelectionView(
    navController: NavController,
    currentUserId: String,
){

    // ---------------------------------------- Load repositories ----------------------------------------
    val databaseConversationsRepository = RepositoryDatabase.conversationRepository
    val databaseReservationRepository = RepositoryDatabase.reservationRepository
    val databaseCampsiteRepository = RepositoryDatabase.campsiteRepository


    // --> Wait for repositories to load
    if (!databaseConversationsRepository.isConversationsLoaded.value ||
        !databaseReservationRepository.isReservationsLoaded.value ||
        !databaseCampsiteRepository.isCampsitesLoaded.value){

        LoadingScreen()

        Log.d("MessageTest", "Conversations are loading")

    }

    else {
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
        ReservationSelectionScreen(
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
}