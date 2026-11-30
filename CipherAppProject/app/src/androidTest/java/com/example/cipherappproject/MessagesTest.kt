package com.example.cipherappproject

import com.example.cipherappproject.ui.conversation.ConversationsScreen
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.cipherappproject.database.models.Campsite
import com.example.cipherappproject.database.models.Conversation
import com.example.cipherappproject.database.models.Profile
import com.example.cipherappproject.database.models.Reservation
import com.example.cipherappproject.ui.conversation.admin.AdminConversationLogScreen
import com.example.cipherappproject.ui.conversation.entrant.ReservationSelectionScreenEntrant
import com.example.cipherappproject.ui.conversation.owner.ReservationSelectionScreenOwner
import junit.framework.TestCase.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/*
--------------------------------------------------------------------------------------
Program Name: MessagesTest.kt
Date Written: November 29, 2026
Author: Sofia Arturo Gomez
Purpose: Testing for messages and conversations
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-29  Sofia      1.01     added skeleton
2026-11-30  Sofia      1.02     added more testing specially for admin
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

class MessagesTest {

    /*Taken and learn from OpenAI, ChatGPT on 2026-11-29, with the subject of: "How to make test cases without affecting the app?
    " */

    @RunWith(AndroidJUnit4::class)
    class ConversationsScreenTest {

        @get:Rule
        val composeTestRule = createComposeRule() // This creates a Compose testing environment --> small, isolated Compose screen specifically for testing --> do not use actual app or require a real user account.

        // ----------------------------------- Testing data -----------------------------------
        // do not involed firebase
        /*Taken and learn from OpenAI, ChatGPT on 2026-11-29,
        with the subject of: "Can you create testing data so that I can simply call the functions direclty? I can do that for testing?" */
        private val testEntrantId = "entrant123"
        private val testOwnerId = "owner123"

        private val testCampsite = Campsite(
            campsiteId = "campsite01",
            ownerId = testOwnerId,
            campsiteName = "Test Campsite"
        )

        private val testReservation = Reservation(
            reservationId = "reservation01",
            userId = testEntrantId,
            campsiteId = testCampsite.campsiteId,
            bookStartDate = "2026-12-01",
            bookEndDate = "2026-12-03"
        )

        private val testConversation = Conversation(
            conversationId = "conversation01",
            campsiteId = testCampsite.campsiteId,
            reservationId = testReservation.reservationId,
            ownerId = testOwnerId,
            userId = testEntrantId,
            lastMessage = "Hello!",
            status = "OPEN"
        )

        private val testOwnerProfile = Profile(
            profileId = testOwnerId,
            name = "Test Owner",
            role = listOf("OWNER")
        )

        private val testEntrantProfile = Profile(
            profileId = testEntrantId,
            name = "Test Entrant",
            role = listOf("ENTRANT")
        )

        private val testAdminConversation = Conversation(
            conversationId = "conversation01",
            campsiteId = testCampsite.campsiteId,
            reservationId = testReservation.reservationId,
            ownerId = testOwnerId,
            userId = testEntrantId,
            lastMessage = "Hello!",
            status = "OPEN"
        )

        private val testConversationProfiles =
            mapOf(
                testAdminConversation.conversationId to
                        Pair(testOwnerProfile, testEntrantProfile)
            )


        @Test
        fun conversationsScreen_displaysEmptyMessage() {

            composeTestRule.setContent {
                ConversationsScreen(
                    currentUserId = "entrant123",
                    currentUserProfile = null,
                    userConversations = emptyList(),
                    conversationProfiles = emptyMap(),
                    onConversationClick = {},
                    onBackClick = {},
                    onCreateConversationClick = {}
                )
            }

            composeTestRule
                .onNodeWithText(
                    "No conversations yet.\nStart a conversation!"
                )
                .assertIsDisplayed()
        }


        @Test
        fun entrant_canSeeAvailableReservation() {

            composeTestRule.setContent {
                ReservationSelectionScreenEntrant(
                    conversationCampsiteAndReservations = listOf(
                        testReservation to testCampsite
                    ),
                    onBackClick = {},
                    onReservationSelected = { _, _ -> }
                )
            }

            composeTestRule
                .onNodeWithText("Test Campsite")
                .assertIsDisplayed()
        }


        @Test
        fun entrant_canSeeExistingConversation() {

            composeTestRule.setContent {
                ConversationsScreen(
                    currentUserId = testEntrantId,
                    currentUserProfile = null,
                    userConversations = listOf(testConversation),
                    conversationProfiles = mapOf(
                        testConversation.conversationId to testOwnerProfile
                    ),
                    onConversationClick = {},
                    onBackClick = {},
                    onCreateConversationClick = {}
                )
            }

            composeTestRule
                .onNodeWithText("Test Owner")
                .assertIsDisplayed()

            composeTestRule
                .onNodeWithText("Hello!")
                .assertIsDisplayed()
        }




        @Test
        fun entrant_canOpenNewConversationScreen() {

            var buttonClicked = false

            composeTestRule.setContent {
                ConversationsScreen(
                    currentUserId = "entrant123",
                    currentUserProfile = null,
                    userConversations = emptyList(),
                    conversationProfiles = emptyMap(),
                    onConversationClick = {},
                    onBackClick = {},
                    onCreateConversationClick = {
                        buttonClicked = true
                    }
                )
            }

            composeTestRule
                .onNodeWithContentDescription("Start conversation")
                .performClick()

            assert(buttonClicked)
        }


        @Test
        fun entrant_withNoAvailableReservations_seesEmptyMessage() {

            composeTestRule.setContent {
                ReservationSelectionScreenEntrant(
                    conversationCampsiteAndReservations = emptyList(),
                    onBackClick = {},
                    onReservationSelected = { _, _ -> }
                )
            }

            composeTestRule
                .onNodeWithText("No available reservations")
                .assertIsDisplayed()
        }





        @Test
        fun owner_canSeeAvailableReservation() {
            composeTestRule.setContent {
                ReservationSelectionScreenOwner(
                    conversationCampsiteReservationsAndProfiles = listOf(
                        Triple(
                            testReservation,
                            testCampsite,
                            testEntrantProfile
                        )
                    ),
                    onBackClick = {},
                    onReservationSelected = { _, _ -> }
                )
            }

            composeTestRule
                .onNodeWithText("Test Entrant")
                .assertIsDisplayed()

            composeTestRule
                .onNodeWithText("Test Campsite")
                .assertIsDisplayed()
        }


        @Test
        fun owner_seesEmptyStateWhenNoReservationsAvailable() {
            composeTestRule.setContent {
                ReservationSelectionScreenOwner(
                    conversationCampsiteReservationsAndProfiles = emptyList(),
                    onBackClick = {},
                    onReservationSelected = { _, _ -> }
                )
            }

            composeTestRule
                .onNodeWithText("No available conversations")
                .assertIsDisplayed()
        }


        @Test
        fun owner_canSelectEntrantToStartConversation() {
            var selectedReservation: Reservation? = null
            var selectedCampsite: Campsite? = null

            composeTestRule.setContent {
                ReservationSelectionScreenOwner(
                    conversationCampsiteReservationsAndProfiles = listOf(
                        Triple(
                            testReservation,
                            testCampsite,
                            testEntrantProfile
                        )
                    ),
                    onBackClick = {},
                    onReservationSelected = { reservation, campsite ->
                        selectedReservation = reservation
                        selectedCampsite = campsite
                    }
                )
            }

            composeTestRule
                .onNodeWithText("Test Entrant")
                .performClick()

            composeTestRule
                .onNodeWithText("Start a conversation?")
                .assertIsDisplayed()

            composeTestRule
                .onNodeWithText("Continue")
                .performClick()

            assert(selectedReservation == testReservation)
            assert(selectedCampsite == testCampsite)
        }


        @Test
        fun admin_seesEmptyStateWhenNoConversationsExist() {
            composeTestRule.setContent {
                AdminConversationLogScreen(
                    userConversations = emptyList(),
                    conversationProfiles = emptyMap(),
                    onConversationClick = {},
                    onBackClick = {}
                )
            }

            composeTestRule
                .onNodeWithText("No conversations found.")
                .assertIsDisplayed()
        }


        @Test
        fun admin_canSelectConversation() {
            var selectedConversationId: String? = null

            composeTestRule.setContent {
                AdminConversationLogScreen(
                    userConversations = listOf(testAdminConversation),
                    conversationProfiles = testConversationProfiles,
                    onConversationClick = { conversationId ->
                        selectedConversationId = conversationId
                    },
                    onBackClick = {}
                )
            }

            composeTestRule
                .onNodeWithText("Owner: Test Owner")
                .performClick()

            assertEquals(
                testAdminConversation.conversationId,
                selectedConversationId
            )
        }


    }
}