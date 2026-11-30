package com.example.cipherappproject.ui.conversation

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.text.style.TextOverflow
import com.example.cipherappproject.ui.components.EmptyState
import com.example.cipherappproject.ui.components.LoadingMessage
import com.example.cipherappproject.ui.components.Sparkle
import com.example.cipherappproject.ui.components.StarlitTextField
import com.example.cipherappproject.ui.components.StarlitTopBar
import com.example.cipherappproject.ui.components.starlitBorder
import com.example.cipherappproject.ui.theme.StarlitShapes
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.cipherappproject.R
import com.example.cipherappproject.database.enums.MessageStatus
import com.example.cipherappproject.database.exceptions.DataConversionException
import com.example.cipherappproject.database.exceptions.NotFoundException
import com.example.cipherappproject.database.exceptions.ValidationException
import com.example.cipherappproject.database.models.Conversation
import com.example.cipherappproject.database.models.Message
import com.example.cipherappproject.database.models.Profile
import com.example.cipherappproject.database.provider.RepositoryDatabase
import com.example.cipherappproject.ui.conversation.components.DisplayNetworkImage
import com.example.cipherappproject.ui.conversation.components.LoadingScreen
import com.example.cipherappproject.ui.conversation.preview.MessagingPreviewData

/*
--------------------------------------------------------------------------------------
Program Name: ConversationScreen.kt
Date Written: November 25, 2026
Author: Sofia Arturo Gomez
Purpose: Logic and UI for a single conversation
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-25  Sofia      1.01     added skeleton
2026-11-28  Sofia      1.02     improved UI design
2026-11-30  Sofia      1.03     added Images with database
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

/**
 * Display the UI for all conversations for the user
 *
 * @param currentUserId
 * @param currentUserProfile
 * @param conversationId
 * @param onBackClick
 */
@Composable
fun ConversationScreen(
    currentUserId: String,
    currentUserProfile: Profile?,
    conversationId: String,
    onBackClick: () -> Unit,
) {
    val messageRepository = RepositoryDatabase.messageRepository


    var conversation by remember { mutableStateOf<Conversation?>(null) }
    var errorMessage by remember { mutableStateOf("") }
    var otherProfile by remember { mutableStateOf<Profile?>(null) }
    var newMessage by remember { mutableStateOf("") }


    // get conversation object form conversation id
    LaunchedEffect(conversationId) { // makes a change everytime the conversation id change and not bc of the recomposition

        conversation = null
        otherProfile = null
        errorMessage = ""

        RepositoryDatabase.conversationRepository
            .getConversationById(conversationId) { result ->
                result.onSuccess { retrievedConversation ->
                    conversation = retrievedConversation

                    val otherUserId =
                        if (currentUserId == retrievedConversation.ownerId) {
                            retrievedConversation.userId
                        } else {
                            retrievedConversation.ownerId
                        }

                    otherProfile = RepositoryDatabase.profileRepository
                        .getProfileFromListById(otherUserId)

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

        LoadingScreen("Loading messages...")

    } else {

        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            // Header
            StarlitTopBar(
                title = otherProfile?.name ?: "Profile",
                windowInsets = WindowInsets(0, 0, 0, 0),
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Go back"
                        )
                    }
                },
                titleContent = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp),
                            contentAlignment = Alignment.Center

                ) {
                    DisplayNetworkImage(
                        imageUrl = otherProfile?.imageProfilePath
                            ?.takeIf { it.isNotBlank() }
                            ?.let {
                                RepositoryDatabase.imageRepository.getImageUrl(it)
                            },
                        contentDescription = "Other user's profile image",
                        modifier = Modifier.size(48.dp),
                        defaultImage = R.drawable.default_profile_icon,
                        shape = CircleShape
                    )
                    //DisplayImage(R.drawable.default_profile_icon, "Profile Image")
                }

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = otherProfile?.name ?: "Profile",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Sparkle()
                    }
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Message history
            if (!messageRepository.isMessagesLoaded.value){
                LoadingMessage("Data is loading....")
                Log.d("MessageTest", "Messages are loading")
            } else {

                val messagesConversation = messageRepository.getMessagesFromListByConversationIdSorted(conversationId)


                if (messagesConversation.isEmpty()) {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        EmptyState("Start the conversation!")
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f)
                    ) {
                        items(
                            items = messagesConversation,
                            key = { it.messageId }
                        ) { message ->
                            MessagesConversationRow(
                                message = message,
                                currentUserId = currentUserId
                            )
                        }
                    }
                }

            }

            // Message input
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            )
            {
                StarlitTextField(
                    value = newMessage,
                    onValueChange = { newMessage = it },
                    placeholder = {
                        Text("Type your message...")
                    },
                    shape = StarlitShapes.pill,
                    modifier = Modifier
                        .weight(1f)
                )

                IconButton(
                    onClick = {
                        val messageText = newMessage.trim()

                        if (messageText.isNotEmpty()){
                            messageRepository.addMessage(
                                conversationId = conversationId,
                                fromUserId = currentUserId,
                                message = messageText,
                                status = MessageStatus.SENT.name,
                            ) { result ->

                                result.onSuccess { messageId ->
                                    newMessage = ""
                                }

                                result.onFailure { exception ->
                                }

                            }
                        }
                    },
                    modifier = Modifier
                        .size(52.dp)
                        .background(
                            if (newMessage.isNotBlank()) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant,
                            StarlitShapes.pill
                        ),
                    enabled = newMessage.isNotBlank()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send message",
                        tint = if (newMessage.isNotBlank()) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurfaceVariant // color of the symbol!
                    )
                }
            }

        }
    }
}


/**
 * Row for one message in a conversation; aligns it to the right when the current user sent it.
 *
 * @param message the message to display
 * @param currentUserId id of the signed-in user, used to decide whether the message is theirs
 */
@Composable
fun MessagesConversationRow(
    message: Message,
    currentUserId: String
) {
    // boolean
    val isMyMessage = message.fromUserId == currentUserId

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement =
            if (isMyMessage) Arrangement.End else Arrangement.Start
    ) {
        MessageBubble(
            message = message,
            isMyMessage = isMyMessage
        )
    }
}

/**
 * Chat bubble showing a message's text and timestamp.
 *
 * @param message the message to display
 * @param isMyMessage true if the signed-in user sent it, which changes the bubble's color and alignment
 */
@Composable
fun MessageBubble(
    message: Message,
    isMyMessage: Boolean,
    tailEnd: Boolean = isMyMessage
) {
    val scheme = MaterialTheme.colorScheme
    val shape = if (tailEnd) StarlitShapes.bubbleMine else StarlitShapes.bubbleOther
    Box(
        modifier = Modifier
            .widthIn(max = 300.dp)
            .background(
                color = if (isMyMessage) scheme.primary else scheme.surfaceContainer,
                shape = shape
            )
            .then(if (isMyMessage) Modifier else Modifier.border(starlitBorder(), shape))
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = message.message,
            color = if (isMyMessage) scheme.onPrimary else scheme.onSurface
        )
    }
}
