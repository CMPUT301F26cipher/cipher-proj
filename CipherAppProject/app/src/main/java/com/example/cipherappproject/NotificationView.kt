package com.example.cipherappproject

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import com.example.cipherappproject.ui.components.EmptyState
import com.example.cipherappproject.ui.components.StarlitCard
import com.example.cipherappproject.ui.components.StarlitDialog
import com.example.cipherappproject.ui.components.StarlitTextButton
import com.example.cipherappproject.ui.components.StarlitTextField
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.cipherappproject.database.enums.NotificationEventType
import com.example.cipherappproject.database.models.Lottery
import com.example.cipherappproject.database.models.Notification
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.Timestamp
import java.text.DateFormat

/*
Used Anthropic claude opus 5.5 to plan, skeleton and complete the notification and CSV features, 2026-11-20 to 2026-11-21
 */

/**
 * Format a firestore timestamp for display
 */
private fun formatTime(time: Timestamp): String =
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(time.toDate())

private fun isLotteryWin(n: Notification): Boolean =
    n.eventType == NotificationEventType.LOTTERY.name &&
            n.fromUserId.isBlank() &&
            n.title == "You won the lottery!"

/**
 * Views for the notification inbox, the owner's Sent list and the
 * Send-to-waitlist dialog (US 01.03.01, 02.10.01, 02.10.02)
 *
 * @param cuurentUserId the signed-in owner's profile id
 *
 * Oustanding Issues: NA
 */
@Composable
fun NotificationView(
    currentUserId: String,
    onViewReservations: () -> Unit = {},
    onViewLotteries: () -> Unit = {}
) {
    val controller = remember { NotificationController() }
    val notifications = controller.getReceived(currentUserId)
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("notificationView"),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text(text = "Notifications", style = MaterialTheme.typography.headlineMedium) }
        if (notifications.isEmpty()) {
            item { EmptyState("No notifications yet.") }
        }
        items(notifications, key = { it.notificationId }) { n ->
            StarlitCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        controller.markAsRead(n)
                        // a reservation notification opens the entrant's reservations
                        if (n.eventType == NotificationEventType.RESERVATION.name) onViewReservations()
                        if (isLotteryWin(n)) onViewLotteries()
                    }
                    .testTag("notification_${n.notificationId}")
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            n.title,
                            style = if (n.isRead) MaterialTheme.typography.bodyLarge
                            else MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )
                        if (!n.isRead) {
                            Box(
                                Modifier
                                    .padding(top = 8.dp)
                                    .size(8.dp)
                                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                            )
                        }
                    }
                    Text(n.message, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        formatTime(n.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (n.eventType == NotificationEventType.RESERVATION.name) {
                        StarlitTextButton(
                            onClick = {
                                controller.markAsRead(n)
                                onViewReservations()
                            },
                            modifier = Modifier.testTag("viewReservations_${n.notificationId}")
                        ) { Text("View reservations") }
                    }
                }
            }
        }
    }
}
    /**
     * Owner's list of messages they have sent, with how many entrants got each one
     *
     * @param ownerId, the signed-in owner's profile id
     * */
    @Composable
    fun SentNotificationView(ownerId: String) {
        val controller = remember { NotificationController() }
        val sent = controller.getSentNotifications(ownerId)
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .testTag("sentNotificationView"),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(
                    text = "Sent Notifications",
                    style = MaterialTheme.typography.headlineMedium
                )
            }
            if (sent.isEmpty()) {
                item { EmptyState("You haven't sent any notifications.") }
            }
            items(sent) { group ->
                StarlitCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(
                            group.title, style = MaterialTheme.typography.titleMedium
                        )
                        Text(group.message)
                        Text(
                            "Sent to ${group.recipientCount} entrant(s) · ${formatTime(group.sentAt)}",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }

            }
        }
    }
        /**
         * Pop up where an owner writes a title and message to send to a lottery's waitlist
         *
         * @param lottery, the lottery whose entrants receive the messag
         * @param senderId, the owner sending it
         * @param onDismiss, close the dialog
         */
        @Composable
        fun SendNotificationDialog(lottery: Lottery, senderId: String, onDismiss: () -> Unit) {
            val controller = remember { NotificationController() }
            val context = LocalContext.current
            var title by remember { mutableStateOf("") }
            var message by remember { mutableStateOf("") }
            var error by remember { mutableStateOf<String?>(null) }

            StarlitDialog(
                onDismissRequest = onDismiss,
                title = "Notify waitlist",
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        StarlitTextField(
                            value = title, onValueChange = { title = it },
                            label = { Text("Title") }, singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("notifyTitle")
                        )
                        StarlitTextField(
                            value = message, onValueChange = { message = it },
                            label = { Text("Message") }, minLines = 3,
                            modifier = Modifier.fillMaxWidth().testTag("notifyMessage")
                        )
                        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    }
                },
                confirmText = "Send",
                onConfirm = {
                    error = controller.validateMessage(title, message)
                    if (error == null) {
                        val count =
                            controller.notifyWaitlist(lottery, title, message, senderId)
                        Toast.makeText(
                            context,
                            "Sent to $count entrant(s)",
                            Toast.LENGTH_SHORT
                        )
                            .show()
                        onDismiss()
                    }
                },
                confirmModifier = Modifier.testTag("notifySend"),
                dismissText = "Cancel"
            )
        }



