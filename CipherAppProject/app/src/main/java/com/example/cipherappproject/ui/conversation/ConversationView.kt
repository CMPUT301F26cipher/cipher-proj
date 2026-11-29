package com.example.cipherappproject.ui.conversation

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.example.cipherappproject.UserRole
import com.example.cipherappproject.database.provider.RepositoryDatabase
import com.example.cipherappproject.ui.conversation.components.LoadingScreen
import com.example.cipherappproject.ui.conversation.navegation.ConversationRoutes


/*
composable(AppRoutes.MESSAGES) {
    ConversationView(
        navController = navController,
        currentUserId = currentUserId,
        role = role
    )
}

val conversations = when (role) {
    UserRole.ENTRANT,
    UserRole.OWNER -> {
        conversationRepository
            .getConversationsFromListByUserIdSorted(currentUserId)
    }

    UserRole.ADMIN -> {
        conversationRepository.conversations.value
    }
}

composable(AppRoutes.MESSAGES) {
    ConversationView(
        navController = navController,
        currentUserId = currentUserId,
        role = role
    )
}

composable(ConversationRoutes.RESERVATION_SELECTION) {
    ReservationSelectionView(
        navController = navController,
        currentUserId = currentUserId
    )
}
 */



@Composable
fun ConversationView(
    navController: NavController,
    currentUserId: String,
    role: UserRole
) {
    // ---------------------------------------- Load repositories ----------------------------------------
    // reference the repositories needed
    val databaseConversationsRepository = RepositoryDatabase.conversationRepository
    val databaseProfileRepository  = RepositoryDatabase.profileRepository
    val databaseReservationRepository = RepositoryDatabase.reservationRepository
    val databaseCampsiteRepository = RepositoryDatabase.campsiteRepository

    // --> Wait for repositories to load

    if (!databaseConversationsRepository.isConversationsLoaded.value ||
        !databaseProfileRepository.isProfilesLoaded.value ||
        !databaseReservationRepository.isReservationsLoaded.value ||
        !databaseCampsiteRepository.isCampsitesLoaded.value){

        LoadingScreen()

        Log.d("MessageTest", "Conversations are loading")

    }

    // ---------------------------------------- retrieving conversations  ----------------------------------------

    else {
        when (role) {
            // use existing owner and entrant messaging flow
            UserRole.ENTRANT,
            UserRole.OWNER -> {

                // ---------------------------------------- get information for the screens ----------------------------------------

                // --> Retrieve their conversations
                // get conversations from current user
                val conversationsUser = databaseConversationsRepository.getConversationsFromListByUserIdSorted(currentUserId)

                // --> Retrieve profiles
                // get the current user profile object
                val currentUserProfile = databaseProfileRepository.getProfileFromListById(currentUserId)


                // associate loop througth the loop and makes the map
                val conversationProfiles = conversationsUser.associate { conversation -> // for each conversation

                    // if current is owner --> get entrant
                    val otherUserId = if(currentUserId == conversation.ownerId) {
                        conversation.userId

                    } else { // if current is entrant --> get owner
                        conversation.ownerId
                    }

                    // create the single map as Map<conversation ID, Profile>
                    conversation.conversationId to databaseProfileRepository.getProfileFromListById(otherUserId)
                }


                // Display ConversationsScreen
                ConversationsScreen(
                    currentUserId = currentUserId,
                    currentUserProfile = currentUserProfile,
                    userConversations = conversationsUser,
                    conversationProfiles = conversationProfiles,

                    // Navigate to ConversationScreen
                    onConversationClick = { conversationId ->
                        navController.navigate(
                            ConversationRoutes.conversation(conversationId)
                        )
                    },

                    // Navigate to back
                    onBackClick = {
                        navController.popBackStack()
                    },

                    // Navigate to ReservationSelectionScreen
                    onCreateConversationClick = {
                        navController.navigate(
                            ConversationRoutes.RESERVATION_SELECTION
                        )
                    }
                )


            }

            UserRole.ADMIN -> {
                // Admin message logs flow

                // Retrieve all conversations
                // Display AdminMessageLogsScreen
                // Navigate to ConversationScreen(readOnly = true)
            }
        }
    }
}