package com.example.cipherappproject.ui.admin

/*
--------------------------------------------------------------------------------------
Program Name: AdminViews.kt
Date Written: Nov 27 2026
Author: Madison
Purpose: Screens for the admin nav-bar (Home | Profile).
Admins have no registration, their profile is added to Firestore by hand
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-26  Madison     1.01     Built
2026-11-29  Nethmini    1.02     Images row opens the admin images screen
2026-11-29  Nethmini    1.03     Ratings & Reviews row opens its screen
2026-11-29  Sofia       1.04     added messages to admin. Admin can view all messages but not modify them.
--------------------------------------------------------------------------------------
Future Enhancements
Messages admin screen
 */

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.cipherappproject.AppRoutes
import com.example.cipherappproject.NotificationView
import com.example.cipherappproject.SentNotificationView
import com.example.cipherappproject.UserRole
import com.example.cipherappproject.ui.conversation.navegation.ConversationRoutes

/**
 * The views an admin can switch to from the view they are in (US 03.11.01).
 */
fun adminSwitchTargets(currentRole: UserRole): List<UserRole> {
    return listOf(UserRole.ADMIN, UserRole.OWNER, UserRole.ENTRANT).filter { it != currentRole }
}

/** Button text for switching roles. */
fun adminSwitchLabel(role: UserRole): String {
    return when (role) {
        UserRole.ADMIN -> "Switch to Admin"
        UserRole.OWNER -> "Switch to Campsite Owner"
        UserRole.ENTRANT -> "Switch to Entrant"
    }
}

/**
 * Buttons that switch an admin to another view. Shown on the admin profile and, only for
 * admins, on the owner/entrant profile.
 *
 * @param currentRole the view the admin is in now
 * @param onSwitchTo called with the view to switch to
 */
@Composable
fun AdminSwitchViewButtons(currentRole: UserRole, onSwitchTo: (UserRole) -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        for (target in adminSwitchTargets(currentRole)) {
            OutlinedButton(
                onClick = { onSwitchTo(target) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .testTag("switchView:${target.name}")
            ) {
                Text(adminSwitchLabel(target))
            }
        }
    }
}

/**
 * One row on the admin Home tab.
 * @property route where the row goes, or null for rows that are not built yet
 */
data class AdminHomeRow(val label: String, val route: String?)

/** Admin Home rows. */
val adminHomeRows = listOf(
    AdminHomeRow("CAMPSITES", AppRoutes.ADMIN_CAMPSITES),
    AdminHomeRow("IMAGES", AppRoutes.ADMIN_IMAGES),
    AdminHomeRow("MESSAGES", ConversationRoutes.ADMIN_MESSAGES),
    AdminHomeRow("NOTIFICATIONS", AppRoutes.ADMIN_NOTIFICATION_LOG),
    AdminHomeRow("PROFILES", AppRoutes.ADMIN_PROFILES),
    AdminHomeRow("RATINGS & REVIEWS", AppRoutes.ADMIN_RATINGS)
)

/**
 * Admin Home tab: rows that open the corresponding admin's browse screens.
 *
 * @param onOpen called with the route of the tapped row
 */
@Composable
fun AdminHomeView(onOpen: (String) -> Unit = {}) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("adminHome"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        for (row in adminHomeRows) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    // rows without a route are buttons that do nothing yet (TODO)
                    .clickable { row.route?.let(onOpen) }
                    .testTag("adminHome:${row.label}")
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(row.label, style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}

/**
 * Admin Profile tab.
 *
 * @param onOpen called with the route of the tapped row
 * @param onSwitchTo called with the view (Campsite Owner or Entrant) to switch to
 */
@Composable
fun AdminProfileView(onOpen: (String) -> Unit, onSwitchTo: (UserRole) -> Unit = {}) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("adminProfile")
    ) {
        ListItem(
            headlineContent = { Text("Profile Settings") },
            trailingContent = {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
            },
            modifier = Modifier
                .clickable { onOpen(AppRoutes.ADMIN_PROFILE_SETTINGS) }
                .testTag("adminProfile:${AppRoutes.ADMIN_PROFILE_SETTINGS}")
        )
        HorizontalDivider()
        ListItem(
            headlineContent = { Text("Notifications") },
            trailingContent = {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
            },
            modifier = Modifier
                .clickable { onOpen(AppRoutes.ADMIN_NOTIFICATIONS) }
                .testTag("adminProfile:${AppRoutes.ADMIN_NOTIFICATIONS}")
        )
        HorizontalDivider()
        AdminSwitchViewButtons(currentRole = UserRole.ADMIN, onSwitchTo = onSwitchTo)
    }
}

/**
 * Every notification of the admin's profile, from any view.
 *
 * @param currentUserId the admin's profile id
 */
@Composable
fun AdminNotificationsView(currentUserId: String) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf("Received", "Sent")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("adminNotifications")
    ) {
        PrimaryTabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, label ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(label) },
                    modifier = Modifier.testTag("adminNotificationsTab:$label")
                )
            }
        }
        when (selectedTab) {
            0 -> NotificationView(currentUserId)
            else -> SentNotificationView(currentUserId)
        }
    }
}
