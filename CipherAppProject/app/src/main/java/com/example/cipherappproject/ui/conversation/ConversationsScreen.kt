package com.example.cipherappproject.ui.conversation

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.cipherappproject.database.models.Conversation
import java.text.SimpleDateFormat
import java.util.Locale
import com.example.cipherappproject.R
import com.example.cipherappproject.database.models.Profile


@Composable
fun ConversationsScreen(
    currentUserId: String,
    currentUserProfile: Profile?,
    userConversations: List<Conversation>,
    conversationProfiles: Map<String, Profile?>,
    onConversationClick: (String) -> Unit,
    onBackClick: () -> Unit

) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),

    ) {
        Text("All Conversations")

        Button(onClick = onBackClick) {
            Text("Back")
        }

        if (userConversations.isEmpty()) {
            Text("No conversations yet")
        } else {

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                items(
                    items = userConversations,
                    key = { conversation -> conversation.conversationId }
                ) { conversation ->

                    val otherUserProfile = conversationProfiles[conversation.conversationId]

                    ConversationRow(
                        conversation = conversation,
                        otherUserProfile = otherUserProfile,
                        onClick = {
                            onConversationClick(conversation.conversationId)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ConversationRow(
    conversation: Conversation,
    otherUserProfile: Profile?,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.Black)
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {

        Box(
            modifier = Modifier
                .size(48.dp)
                .align(Alignment.CenterVertically),
            contentAlignment = Alignment.Center

        ) {
            //Text("C")
            DisplayImage(R.drawable.default_profile_icon, "Profile Image")
        }

        Column(
            modifier = Modifier.weight(1f)
        ) {
            otherUserProfile?.name?.let { Text(it) } ?: Text("Profile")
            Text(conversation.lastMessage)
        }

        val date = conversation.updatedAt.toDate()
        val formattedDate = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(date)
        Text(
            text = formattedDate,

        )


    }
}



@Composable
fun DisplayImage(pathImage: Int, imageDesc: String){ /*ChoiceImage(R.drawable.no, "no")*/
    Image(
        painter = painterResource(pathImage),
        contentDescription = imageDesc,
        modifier = Modifier.fillMaxSize()
    )
}



