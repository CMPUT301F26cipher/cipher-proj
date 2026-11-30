package com.example.cipherappproject.ui.conversation.navegation

/*
--------------------------------------------------------------------------------------
Program Name: ConversationRoutes.kt
Date Written: November 29, 2026
Author: Sofia Arturo Gomez
Purpose: Manage navegation for conversation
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
 * Navigation route names and route builders for the messaging screens.
 */
object ConversationRoutes {

    const val RESERVATION_SELECTION = "messages/reservations"

    const val CONVERSATION = "messages/conversation/{conversationId}"

    /**
     * Builds the route for one conversation.
     *
     * @param conversationId id of the conversation
     * @return the route string
     */
    fun conversation(conversationId: String): String {
        return "messages/conversation/$conversationId"
    }

    const val ADMIN_MESSAGES = "admin/messages"

    const val ADMIN_CONVERSATION = "admin/messages/conversation/{conversationId}"

    /**
     * Builds the admin route for one conversation's log.
     *
     * @param conversationId id of the conversation
     * @return the route string
     */
    fun adminConversation(conversationId: String): String {
        return "admin/messages/conversation/$conversationId"
    }
}