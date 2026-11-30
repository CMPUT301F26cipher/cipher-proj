package com.example.cipherappproject.ui.conversation.admin

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.example.cipherappproject.database.provider.RepositoryDatabase
import com.example.cipherappproject.ui.conversation.components.LoadingScreen
import com.example.cipherappproject.ui.conversation.navegation.ConversationRoutes
/*
--------------------------------------------------------------------------------------
Program Name: AdminMessageLogsView.kt
Date Written: November 29, 2026
Author: Sofia Arturo Gomez
Purpose: Logic and UI for conversations for admin
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-29  Sofia      1.01     added skeleton
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

/**
 * Admin entry point for message logs: loads conversations and profiles, then shows the conversation list.
 *
 * @param navController used to open a conversation's log
 * @param currentUserId id of the signed-in admin
 */
@Composable
fun AdminMessageLogsView(
    navController: NavController,
    currentUserId: String
){
    // ---------------------------------------- Load repositories ----------------------------------------
    // reference the repositories needed
    val databaseConversationsRepository = RepositoryDatabase.conversationRepository
    val databaseProfileRepository  = RepositoryDatabase.profileRepository

    // --> Wait for repositories to load

    if (!databaseConversationsRepository.isConversationsLoaded.value ||
        !databaseProfileRepository.isProfilesLoaded.value){

        LoadingScreen()

        Log.d("MessageTest", "Conversations are loading")

    }

    // ---------------------------------------- retrieving conversations  ----------------------------------------

    else {
        // --> Retrieve their conversations
        // get conversations from current user
        val allConversations = databaseConversationsRepository.conversations.value

        // --> Retrieve profiles
        // get the current user profile object
        val currentUserProfile = databaseProfileRepository.getProfileFromListById(currentUserId)


        // associate loop througth the loop and makes the map but for admin
        // conversationId --> (ownerProfile, entrantProfile)
        val conversationProfiles = allConversations.associate { conversation ->

            val ownerProfile = databaseProfileRepository.getProfileFromListById(conversation.ownerId)

            val entrantProfile = databaseProfileRepository.getProfileFromListById(conversation.userId)

            conversation.conversationId to Pair(ownerProfile, entrantProfile)
        }


        AdminConversationLogScreen(
            userConversations = allConversations,
            conversationProfiles = conversationProfiles,
            onConversationClick = { conversationId ->
                navController.navigate(
                    ConversationRoutes.adminConversation(conversationId)
                )
            },
            onBackClick = {
                navController.popBackStack()
            }
        )



    }


}