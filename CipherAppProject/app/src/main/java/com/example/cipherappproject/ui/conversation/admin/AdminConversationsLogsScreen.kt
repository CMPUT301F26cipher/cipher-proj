package com.example.cipherappproject.ui.conversation.admin

import androidx.compose.ui.layout.ContentScale
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import com.example.cipherappproject.ui.components.EmptyState
import com.example.cipherappproject.ui.components.StarlitCard
import com.example.cipherappproject.ui.components.StarlitTopBar
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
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
import com.example.cipherappproject.database.repositories.ImageRepository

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
 * Admin screen listing every conversation in the app.
 *
 * @param userConversations all conversations to list
 * @param conversationProfiles map of conversation id to its (owner, entrant) profiles
 * @param onConversationClick called with the conversation id when a row is tapped
 */
@Composable
fun AdminConversationLogScreen(
    userConversations: List<Conversation>,
    conversationProfiles: Map<String, Pair<Profile?, Profile?>>,
    onConversationClick: (String) -> Unit,
    onBackClick: () -> Unit
) {
    Scaffold(contentWindowInsets = WindowInsets(0, 0, 0, 0)) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Header
            StarlitTopBar(
                title = "Message Logs",
                windowInsets = WindowInsets(0, 0, 0, 0),
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Go back"
                        )
                    }
                }
            )




            if (userConversations.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyState("No conversations found.")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = userConversations,
                        key = { it.conversationId }
                    ) { conversation ->

                        val profiles = conversationProfiles[conversation.conversationId]

                        AdminConversationRow(
                            conversation = conversation,
                            ownerProfile = profiles?.first,
                            entrantProfile = profiles?.second,
                            onClick = {
                                onConversationClick(conversation.conversationId)
                            }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Row summarizing one conversation for admins, showing both participants.
 *
 * @param conversation the conversation to summarize
 * @param ownerProfile profile of the owner, or null if not loaded
 * @param entrantProfile profile of the entrant, or null if not loaded
 */
@Composable
fun AdminConversationRow(
    conversation: Conversation,
    ownerProfile: Profile?,
    entrantProfile: Profile?,
    onClick: () -> Unit
) {
    val date = conversation.updatedAt.toDate()
    val formattedDate = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(date)

    StarlitCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

        Box(
            modifier = Modifier.size(56.dp),
            contentAlignment = Alignment.Center
        ) {
            // Owner profile picture (behind)
            DisplayNetworkImage(
                imageUrl = ownerProfile?.imageProfilePath
                    ?.takeIf { it.isNotBlank() }
                    ?.let { RepositoryDatabase.imageRepository.getImageUrl(it) },
                contentDescription = "Owner Profile Image",
                modifier = Modifier
                    .size(38.dp)
                    .align(Alignment.TopStart),
                defaultImage = R.drawable.default_profile_icon,
                shape = CircleShape
            )

            // Entrant profile picture (in front)
            DisplayNetworkImage(
                imageUrl = entrantProfile?.imageProfilePath
                    ?.takeIf { it.isNotBlank() }
                    ?.let { RepositoryDatabase.imageRepository.getImageUrl(it) },
                contentDescription = "Entrant Profile Image",
                modifier = Modifier
                    .size(38.dp)
                    .align(Alignment.BottomEnd)
                    .border(2.dp, Color.White, CircleShape),
                defaultImage = R.drawable.default_profile_icon,
                shape = CircleShape
            )
        }
            Box(
                modifier = Modifier.size(52.dp),
                contentAlignment = Alignment.Center
            ) {
                DisplayImage(
                    R.drawable.default_profile_icon,
                    "Conversation"
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Owner: ${ownerProfile?.name ?: "Unknown"}",
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "Entrant: ${entrantProfile?.name ?: "Unknown"}",
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = conversation.lastMessage.ifBlank {
                        "Start a conversation!"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = formattedDate,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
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
    if (pathImage == R.drawable.default_profile_icon) {
        Icon(
            Icons.Default.AccountCircle,
            contentDescription = imageDesc,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.fillMaxSize()
        )
    } else {
        Image(
            painter = painterResource(pathImage),
            contentDescription = imageDesc,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().clip(MaterialTheme.shapes.small)
        )
    }
}
