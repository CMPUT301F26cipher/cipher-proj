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

import androidx.compose.ui.graphics.vector.ImageVector
import com.example.cipherappproject.ui.components.SegmentedTabs
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.outlined.Cabin
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.StarOutline
import com.example.cipherappproject.ui.components.IconTile
import com.example.cipherappproject.ui.components.MenuRow
import com.example.cipherappproject.ui.components.StarlitCard
import com.example.cipherappproject.ui.components.StarlitOutlinedButton
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (target in adminSwitchTargets(currentRole)) {
            StarlitOutlinedButton(
                onClick = { onSwitchTo(target) },
                modifier = Modifier
                    .fillMaxWidth()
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
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("adminHome"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        for (pair in adminHomeRows.chunked(2)) {
            Row(
                modifier = Modifier.height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                for (row in pair) {
                    StarlitCard(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            // rows without a route are buttons that do nothing yet (TODO)
                            .clickable { row.route?.let(onOpen) }
                            .testTag("adminHome:${row.label}")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp).heightIn(min = 116.dp),
                            verticalArrangement = Arrangement.spacedBy(24.dp)
                        ) {
                            IconTile(adminHomeIcon(row.route), size = 52.dp)
                            Text(row.label, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
        }
    }
}

private fun adminHomeIcon(route: String?): ImageVector = when (route) {
    AppRoutes.ADMIN_CAMPSITES -> Icons.Outlined.Cabin
    AppRoutes.ADMIN_IMAGES -> Icons.Outlined.Image
    ConversationRoutes.ADMIN_MESSAGES -> Icons.Outlined.Email
    AppRoutes.ADMIN_NOTIFICATION_LOG -> Icons.Outlined.Notifications
    AppRoutes.ADMIN_PROFILES -> Icons.Outlined.Person
    else -> Icons.Outlined.StarOutline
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
            .padding(16.dp)
            .testTag("adminProfile"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StarlitCard(modifier = Modifier.fillMaxWidth()) {
            MenuRow(
                label = "Profile Settings",
                icon = Icons.Outlined.Person,
                modifier = Modifier
                    .clickable { onOpen(AppRoutes.ADMIN_PROFILE_SETTINGS) }
                    .testTag("adminProfile:${AppRoutes.ADMIN_PROFILE_SETTINGS}")
            )
            HorizontalDivider()
            MenuRow(
                label = "Notifications",
                icon = Icons.Outlined.Notifications,
                modifier = Modifier
                    .clickable { onOpen(AppRoutes.ADMIN_NOTIFICATIONS) }
                    .testTag("adminProfile:${AppRoutes.ADMIN_NOTIFICATIONS}")
            )
        }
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
        SegmentedTabs(
            options = tabs.indices.toList(),
            selected = selectedTab,
            onSelected = { selectedTab = it },
            label = { tabs[it] },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            optionModifier = { Modifier.testTag("adminNotificationsTab:${tabs[it]}") }
        )
        when (selectedTab) {
            0 -> NotificationView(currentUserId)
            else -> SentNotificationView(currentUserId)
        }
    }
}
