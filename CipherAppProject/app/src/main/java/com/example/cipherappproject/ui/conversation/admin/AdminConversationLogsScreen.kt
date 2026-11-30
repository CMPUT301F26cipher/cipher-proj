package com.example.cipherappproject.ui.conversation.admin

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cipherappproject.R
import com.example.cipherappproject.database.enums.MessageStatus
import com.example.cipherappproject.database.exceptions.DataConversionException
import com.example.cipherappproject.database.exceptions.NotFoundException
import com.example.cipherappproject.database.exceptions.ValidationException
import com.example.cipherappproject.database.models.Conversation
import com.example.cipherappproject.database.models.Message
import com.example.cipherappproject.database.models.Profile
import com.example.cipherappproject.database.provider.RepositoryDatabase
import com.example.cipherappproject.ui.conversation.DisplayImage
import com.example.cipherappproject.ui.conversation.MessageBubble
import com.example.cipherappproject.ui.conversation.MessagesConversationRow
import com.example.cipherappproject.ui.conversation.components.DisplayNetworkImage
import com.example.cipherappproject.ui.conversation.components.LoadingScreen
import com.example.cipherappproject.ui.conversation.preview.MessagingPreviewData

/*
--------------------------------------------------------------------------------------
Program Name: AdminConversationLogScreen.kt
Date Written: November 29, 2026
Author: Sofia Arturo Gomez
Purpose: Logic and UI for conversations for admin
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-29  Sofia      1.01     added skeleton
2026-11-30  Sofia      1.02     added Images with database
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

/**
 * Read-only admin screen showing every message of one conversation.
 *
 * @param conversationId id of the conversation to display
 * @param onBackClick called when the back button is tapped
 */
@Composable
fun AdminConversationLogScreen(
    conversationId: String,
    onBackClick: () -> Unit
) {
    val messageRepository = RepositoryDatabase.messageRepository

    var conversation by remember { mutableStateOf<Conversation?>(null) }
    var ownerProfile by remember { mutableStateOf<Profile?>(null) }
    var entrantProfile by remember { mutableStateOf<Profile?>(null) }
    var errorMessage by remember { mutableStateOf("") }

    LaunchedEffect(conversationId) {

        conversation = null
        ownerProfile = null
        entrantProfile = null
        errorMessage = ""

        RepositoryDatabase.conversationRepository
            .getConversationById(conversationId) { result ->

                result.onSuccess { retrievedConversation ->

                    conversation = retrievedConversation

                    ownerProfile = RepositoryDatabase.profileRepository
                        .getProfileFromListById(retrievedConversation.ownerId)

                    entrantProfile = RepositoryDatabase.profileRepository
                        .getProfileFromListById(retrievedConversation.userId)
                }

                result.onFailure { exception ->
                    errorMessage = when (exception) {
                        is ValidationException -> "Invalid operation"
                        is NotFoundException -> "Conversation not found."
                        is DataConversionException -> "Failed to load conversation"
                        else -> "Something went wrong."
                    }
                }
            }
    }

    if (errorMessage.isNotEmpty()) {
        Text(errorMessage)

    } else if (conversation == null) {
        LoadingScreen("Loading conversation...")

    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFE3F2FD))
        ){
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFD9E8F7))
                    .clip(RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Go back"
                    )
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Owner
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            DisplayNetworkImage(
                                imageUrl = ownerProfile?.imageProfilePath
                                    ?.takeIf { it.isNotBlank() }
                                    ?.let { RepositoryDatabase.imageRepository.getImageUrl(it) },
                                contentDescription = "Owner profile",
                                modifier = Modifier.size(40.dp),
                                defaultImage = R.drawable.default_profile_icon,
                                shape = CircleShape
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = "Owner: ${ownerProfile?.name ?: "Unknown"}",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    // Entrant
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            DisplayNetworkImage(
                                imageUrl = entrantProfile?.imageProfilePath
                                    ?.takeIf { it.isNotBlank() }
                                    ?.let { RepositoryDatabase.imageRepository.getImageUrl(it) },
                                contentDescription = "Entrant profile",
                                modifier = Modifier.size(40.dp),
                                defaultImage = R.drawable.default_profile_icon,
                                shape = CircleShape
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = "Entrant: ${entrantProfile?.name ?: "Unknown"}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

            }

            Spacer(modifier = Modifier.height(12.dp))

            // Message history
            if (!messageRepository.isMessagesLoaded.value){
                Text("Data is loading....")
                Log.d("MessageTest", "Messages are loading")
            } else {

                val messagesConversation = messageRepository.getMessagesFromListByConversationIdSorted(conversationId)


                if (messagesConversation.isEmpty()) {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Start the conversation!",
                            fontSize = 18.sp,
                            fontStyle = FontStyle.Italic,
                            color = Color(0xFF718096),
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f)
                    ) {
                        items(
                            items = messagesConversation,
                            key = { it.messageId }
                        ) { message ->
                            AdminMessagesConversationRow(
                                message = message,
                                conversation?.ownerId ?: ""
                            )
                        }
                    }
                }

            }
        }


    }
}

/**
 * Row for one message in the admin conversation log, aligned by whether the owner sent it.
 *
 * @param message the message to display
 * @param ownerId profile id of the campsite owner in this conversation
 */
@Composable
fun AdminMessagesConversationRow(
    message: Message,
    ownerId: String
) {
    val isOwnerMessage = message.fromUserId == ownerId

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement =
            if (isOwnerMessage) Arrangement.Start else Arrangement.End
    ) {
        MessageBubble(
            message = message,
            isMyMessage = isOwnerMessage
        )
    }
}