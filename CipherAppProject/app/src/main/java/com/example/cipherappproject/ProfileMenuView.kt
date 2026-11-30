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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
            .testTag("profileMenu")
    ) {
        // Header: picture, name, role
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProfileImage(imagePath, size = 72.dp)
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = userName.ifBlank { "User Name" },
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.testTag("profileMenuName")
                )
                Text(
                    text = if (role == UserRole.ENTRANT) "Entrant" else "Campsite Owner",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        HorizontalDivider()

        for (item in profileMenuItemsFor(role)) {
            ListItem(
                headlineContent = { Text(item.label) },
                trailingContent = {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                },
                modifier = Modifier
                    .clickable { onOpen(item.route) }
                    .testTag("profileMenu:${item.route}")
            )
            HorizontalDivider()
        }

        // Admin only: switch back to admin or to the other view
        onSwitchView?.let { AdminSwitchViewButtons(currentRole = role, onSwitchTo = it) }

        // Opens Profile Settings, where the profile can be deleted after confirming.
        // Hidden for admins (they get onSwitchView), who can't delete their profile.
        if (onSwitchView == null) {
        TextButton(
            onClick = { onOpen(AppRoutes.PROFILE_SETTINGS) },
            modifier = Modifier
                .padding(8.dp)
                .testTag("deleteProfileButton")
        ) {
            Text("Delete Profile", color = MaterialTheme.colorScheme.error)
        }
        }
    }
}
