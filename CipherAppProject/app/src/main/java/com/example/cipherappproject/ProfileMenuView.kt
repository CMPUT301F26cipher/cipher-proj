package com.example.cipherappproject

/*
--------------------------------------------------------------------------------------
Program Name: ProfileMenuView.kt
Date Written: 2026-11-05
Author: Nethmini Mackenzy
Purpose: Profile tab menu with rows for each role
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-05  Nethmini  1.01     Built
2026-11-29  Nethmini  1.02     Updated
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.outlined.Cabin
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.StarOutline
import com.example.cipherappproject.ui.components.MenuRow
import com.example.cipherappproject.ui.components.StarlitCard
import com.example.cipherappproject.ui.components.StarlitTextButton
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.cipherappproject.ui.admin.AdminSwitchViewButtons
import com.example.cipherappproject.ui.image.ProfileImage


/*
--------------------------------------------------------------------------------------
Program Name: ProfileMenuView.kt
Date Written: October 12, 2026
Author: NA
Purpose: Provide Menu UI
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-29  Sofia      1.01     added messages to profile
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

/** One row in the profile menu. */
data class ProfileMenuItem(
    val label: String,
    val route: String
)

/** Menu rows for each role. */
fun profileMenuItemsFor(role: UserRole): List<ProfileMenuItem> {
    return when (role) {
        UserRole.ENTRANT -> listOf(
            ProfileMenuItem("Profile Settings", AppRoutes.PROFILE_SETTINGS),
            ProfileMenuItem("Campsites Available", AppRoutes.SEARCH),
            ProfileMenuItem("My Reservations", AppRoutes.ENTRANT_RESERVATIONS),
            ProfileMenuItem("My Lotteries", AppRoutes.ENTRANT_LOTTERIES),
            ProfileMenuItem("Notifications", AppRoutes.ENTRANT_NOTIFICATIONS),
            ProfileMenuItem("Scan QR Code", AppRoutes.SCAN_QR),
            ProfileMenuItem("Messages and Updates", AppRoutes.MESSAGES),
            ProfileMenuItem("Policy and Guidelines", AppRoutes.POLICY)
        )
        UserRole.OWNER -> listOf(
            ProfileMenuItem("Profile Settings", AppRoutes.PROFILE_SETTINGS),
            ProfileMenuItem("My Campsites", AppRoutes.OWNER_CAMPSITES),
            ProfileMenuItem("My Lotteries", AppRoutes.OWNER_LOTTERIES),
            ProfileMenuItem("Reservations", AppRoutes.OWNER_RESERVATIONS),
            ProfileMenuItem("Sent Notifications", AppRoutes.OWNER_NOTIFICATIONS),
            ProfileMenuItem("Messages", AppRoutes.MESSAGES),
            ProfileMenuItem("Policy and Guidelines", AppRoutes.POLICY)
        )
        // Admin has its own profile screen (AdminProfileView), so this menu is not used for admin
        UserRole.ADMIN -> emptyList()
    }
}

/**
 * Profile tab
 *
 * @param role decides which rows are shown
 * @param onOpen called with the route of the tapped row
 * @param onSwitchView admins only: called with the view to switch to. Null for everyone else, which hides the switch buttons
 * @param userName the profile's name for the header
 * @param imagePath the profile's image for the header
 */
@Composable
fun ProfileMenuView(
    role: UserRole,
    onOpen: (String) -> Unit,
    onSwitchView: ((UserRole) -> Unit)? = null,
    userName: String = "",
    imagePath: String = ""
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("profileMenu"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header: picture, name, role
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.medium)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProfileImage(imagePath, size = 72.dp)
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = userName.ifBlank { "User Name" },
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("profileMenuName")
                )
                Text(
                    text = if (role == UserRole.ENTRANT) "Entrant" else "Campsite Owner",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        StarlitCard(modifier = Modifier.fillMaxWidth()) {
            profileMenuItemsFor(role).forEachIndexed { index, item ->
                if (index > 0) HorizontalDivider()
                MenuRow(
                    label = item.label,
                    icon = menuIcon(item.route),
                    modifier = Modifier
                        .clickable { onOpen(item.route) }
                        .testTag("profileMenu:${item.route}")
                )
            }
        }

        // Admin only: switch back to admin or to the other view
        onSwitchView?.let { AdminSwitchViewButtons(currentRole = role, onSwitchTo = it) }

        // Opens Profile Settings, where the profile can be deleted after confirming.
        // Hidden for admins (they get onSwitchView), who can't delete their profile.
        if (onSwitchView == null) {
        StarlitTextButton(
            destructive = true,
            onClick = { onOpen(AppRoutes.PROFILE_SETTINGS) },
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .testTag("deleteProfileButton")
        ) {
            Text("Delete Profile")
        }
        }
    }
}

private fun menuIcon(route: String): ImageVector = when (route) {
    AppRoutes.PROFILE_SETTINGS -> Icons.Outlined.Person
    AppRoutes.SEARCH, AppRoutes.OWNER_CAMPSITES -> Icons.Outlined.Cabin
    AppRoutes.ENTRANT_RESERVATIONS, AppRoutes.OWNER_RESERVATIONS -> Icons.Outlined.CalendarToday
    AppRoutes.ENTRANT_LOTTERIES, AppRoutes.OWNER_LOTTERIES -> Icons.Outlined.StarOutline
    AppRoutes.ENTRANT_NOTIFICATIONS, AppRoutes.OWNER_NOTIFICATIONS -> Icons.Outlined.Notifications
    AppRoutes.SCAN_QR -> Icons.Outlined.QrCodeScanner
    AppRoutes.MESSAGES -> Icons.Outlined.Email
    else -> Icons.Outlined.Description
}
