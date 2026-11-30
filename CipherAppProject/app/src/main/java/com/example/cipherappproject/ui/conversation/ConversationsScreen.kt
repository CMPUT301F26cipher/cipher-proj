package com.example.cipherappproject.ui.conversation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.cipherappproject.database.models.Conversation
import java.text.SimpleDateFormat
import java.util.Locale
import com.example.cipherappproject.R
import com.example.cipherappproject.database.models.Profile
import com.example.cipherappproject.database.models.Reservation
import com.example.cipherappproject.database.provider.RepositoryDatabase
import com.example.cipherappproject.ui.conversation.components.DisplayNetworkImage

/*
--------------------------------------------------------------------------------------
Program Name: ConversationsScreen.kt
Date Written: November 25, 2026
Author: Sofia Arturo Gomez
Purpose: Logic and UI for conversations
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
 * @param userConversations
 * @param conversationProfiles
 * @param onConversationClick
 * @param onBackClick
 * @param onCreateConversationClick
 */

@Composable
fun ConversationsScreen(
    currentUserId: String,
    currentUserProfile: Profile?,
    userConversations: List<Conversation>,
    conversationProfiles: Map<String, Profile?>,
    onConversationClick: (String) -> Unit,
    onBackClick: () -> Unit,
    onCreateConversationClick: () -> Unit,
) {

    Scaffold(

        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreateConversationClick,
                containerColor = Color(0xFF416B96),
                contentColor = Color.White
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Start conversation"
                )
            }

        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFEEF4FA))
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Go back"
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "Messages",
                    style = MaterialTheme.typography.headlineSmall
                )
            }

            if (userConversations.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No conversations yet.\nStart a conversation!",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                }

            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = userConversations,
                        key = { it.conversationId }
                    ) { conversation ->

                        val otherUserProfile = conversationProfiles[conversation.conversationId]

                        ConversationRow(
                            conversation = conversation,
                            otherUserProfile = otherUserProfile,
                            onClick = {
                                onConversationClick(
                                    conversation.conversationId
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}



/**
 * Row summarizing a single conversation with the other user's name and picture.
 *
 * @param conversation the conversation to summarize
 * @param otherUserProfile profile of the other participant, or null if not loaded
 * @param onClick called when the row is tapped
 */
@Composable
fun ConversationRow(
    conversation: Conversation,
    otherUserProfile: Profile?,
    onClick: () -> Unit
) {
    val date = conversation.updatedAt.toDate()
    val formattedDate = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(date)


    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(12.dp),

        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier.size(52.dp),
            contentAlignment = Alignment.Center

        ) {
            DisplayNetworkImage(
                imageUrl = otherUserProfile?.imageProfilePath
                    ?.takeIf { it.isNotBlank() }
                    ?.let {
                        RepositoryDatabase.imageRepository.getImageUrl(it)
                    },
                contentDescription = "Other user's profile image",
                modifier = Modifier.size(52.dp),
                defaultImage = R.drawable.default_profile_icon,
                shape = CircleShape
            )
            //DisplayImage(R.drawable.default_profile_icon, "Profile Image")
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {

            //otherUserProfile?.name?.let { Text(it) } ?: Text("Profile")
            Text(
                text = otherUserProfile?.name ?: "Profile",
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )


            //Text(conversation.lastMessage)
            Text(
                text = conversation.lastMessage.ifBlank {
                    "Start a conversation!"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }


        //Text(text = formattedDate)
        // Date
        Text(
            text = formattedDate,
            style = MaterialTheme.typography.labelSmall,
            color = Color.Gray
        )
    }
}



/**
 * Displays a drawable resource image.
 *
 * @param pathImage drawable resource id
 * @param imageDesc content description for accessibility
 */
@Composable
fun DisplayImage(pathImage: Int, imageDesc: String){ /*ChoiceImage(R.drawable.no, "no")*/
    Image(
        painter = painterResource(pathImage),
        contentDescription = imageDesc,
        modifier = Modifier.fillMaxSize()
    )
}



