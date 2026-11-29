package com.example.cipherappproject.ui.admin

/*
--------------------------------------------------------------------------------------
Program Name: AdminNotificationLogView.kt
Date Written: Nov 27 2026
Author: Madison
Purpose: Admin browsing notification log.  Log of every notification sent or received
by anyone in the app, newest first. Read-only.
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-27  Madison    1.01     Built
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.cipherappproject.database.models.Notification
import com.example.cipherappproject.database.models.Profile
import com.example.cipherappproject.database.provider.RepositoryDatabase
import java.text.DateFormat

data class NotificationLogEntry(
    val notification: Notification,
    val fromName: String,
    val toName: String
)

/**
 * All notifications, newest first, with names instead of profile ids.
 * A blank sender is a system notification.
 * An id with no matching profile shows as "Unknown profile".
 */
fun notificationLogEntries(notifications: List<Notification>, profiles: List<Profile>): List<NotificationLogEntry> {
    val names = profiles.associate { it.profileId to it.name.ifBlank { "Unnamed profile" } }
    fun nameOf(id: String) = if (id.isBlank()) "System" else names[id] ?: "Unknown profile"
    return notifications
        .sortedByDescending { it.createdAt }
        .map { NotificationLogEntry(it, nameOf(it.fromUserId), nameOf(it.toUserId)) }
}

/** Admin's log of every notification in the app. */
@Composable
fun AdminNotificationLogView() {
    val notificationRepository = RepositoryDatabase.notificationRepository
    val isLoaded = notificationRepository.isNotificationsLoaded.value
    val entries = notificationLogEntries(
        notificationRepository.notifications.value,
        RepositoryDatabase.profileRepository.profiles.value
    )
    val dateFormat = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("adminNotificationLog"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item { Text("Notification Log", style = MaterialTheme.typography.headlineMedium) }
        when {
            !isLoaded -> item { Text("Loading notifications…") }
            entries.isEmpty() -> item { Text("No notifications have been sent.") }
            else -> items(entries, key = { it.notification.notificationId }) { entry ->
                val n = entry.notification
                Card(modifier = Modifier.fillMaxWidth().testTag("notificationLog_${n.notificationId}")) {
                    Column(Modifier.padding(12.dp)) {
                        Text(n.title, style = MaterialTheme.typography.titleMedium)
                        Text(n.message, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "From ${entry.fromName} → To ${entry.toName}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            "${n.eventType.ifBlank { "OTHER" }} · ${if (n.isRead) "Read" else "Unread"} · " +
                                    dateFormat.format(n.createdAt.toDate()),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }
    }
}
