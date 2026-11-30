package com.example.cipherappproject.ui.admin

/*
--------------------------------------------------------------------------------------
Program Name: AdminProfileViews.kt
Date Written: Nov 27 2026
Author: Madison
Purpose: Admin browse and delete profiles. Entrant and campsite owners filtered by buttons at the top.
 Admin can browse profile summary cards and delete from same browsing screen.
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-27  Madison     1.01     Built
2026-11-29  Nethmini    1.02     Shows the profile image
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

import com.example.cipherappproject.ui.components.SegmentedTabs
import com.example.cipherappproject.ui.components.EmptyState
import com.example.cipherappproject.ui.components.LoadingMessage
import com.example.cipherappproject.ui.components.StarlitCard
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.cipherappproject.AdminDeletionController
import com.example.cipherappproject.database.enums.ProfileRole
import com.example.cipherappproject.database.models.Profile
import com.example.cipherappproject.database.provider.RepositoryDatabase
import com.example.cipherappproject.ui.image.ProfileImage
import java.text.DateFormat

/** The two lists on the admin Profiles screen. */
enum class AdminProfileTab(val label: String, val role: ProfileRole) {
    ENTRANT("Entrant", ProfileRole.ENTRANT),
    OWNER("Campsite Owner", ProfileRole.OWNER)
}

/**
 * Profiles shown under that tab, alphabetically.
 */
fun adminProfileList(profiles: List<Profile>, tab: AdminProfileTab): List<Profile> {
    return AdminDeletionController.visibleProfiles(profiles)
        .filter { tab.role.name in it.role && ProfileRole.ADMIN.name !in it.role }
        .sortedBy { it.name.lowercase() }
}

/**
 * Tabs for entrant/owner
 */
@Composable
fun AdminProfileTabSelector(selected: AdminProfileTab, onSelected: (AdminProfileTab) -> Unit) {
    SegmentedTabs(
        options = AdminProfileTab.entries.toList(),
        selected = selected,
        onSelected = onSelected,
        label = { it.label },
        modifier = Modifier.padding(horizontal = 16.dp),
        optionModifier = { Modifier.testTag("adminProfileTab:${it.name}") }
    )
}

/** Admin's list of entrant or campsite owner profiles, with delete on each card. */
@Composable
fun AdminProfileListView() {
    val controller = remember { AdminDeletionController() }
    val profileRepository = RepositoryDatabase.profileRepository
    var selectedTab by rememberSaveable { mutableStateOf(AdminProfileTab.ENTRANT) }
    var toDelete by remember { mutableStateOf<Profile?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val profiles = adminProfileList(profileRepository.profiles.value, selectedTab)

    Column(modifier = Modifier.fillMaxSize().testTag("adminProfileList")) {
        Spacer(modifier = Modifier.height(8.dp))
        AdminProfileTabSelector(selectedTab, onSelected = { selectedTab = it })
        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp))
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }
            when {
                !profileRepository.isProfilesLoaded.value -> item { LoadingMessage("Loading profiles…") }
                profiles.isEmpty() -> item { EmptyState("No ${selectedTab.label.lowercase()} profiles.") }
                else -> items(profiles, key = { it.profileId }) { profile ->
                    ProfileSummary(profile = profile, onDelete = { toDelete = profile })
                }
            }
        }
    }

    toDelete?.let { profile ->
        PolicyDeleteDialog(
            itemType = "profile",
            itemName = profile.name.ifBlank { "this profile" },
            onConfirm = {
                toDelete = null
                controller.deleteProfile(profile) { result ->
                    result.onFailure { error = it.message ?: "Could not delete the profile." }
                }
            },
            onDismiss = { toDelete = null }
        )
    }
}

/**
 * card with all of a profile's information and a delete button.
 *
 * @param onDelete called when the x is tapped
 */

@Composable
fun ProfileSummary(profile: Profile, onDelete: () -> Unit) {
    val joined = DateFormat.getDateInstance(DateFormat.MEDIUM).format(profile.createdAt.toDate())

    StarlitCard(modifier = Modifier.fillMaxWidth().testTag("profileSummary_${profile.profileId}")) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 12.dp, end = 48.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ProfileImage(profile.imageProfilePath, size = 48.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(profile.name.ifBlank { "Unnamed profile" }, style = MaterialTheme.typography.titleMedium)
                }


                Row {
                    Text("Phone Number: ", style = MaterialTheme.typography.titleSmall)
                    Text(profile.phoneNumber, style = MaterialTheme.typography.bodyMedium)
                }

                Row {
                    Text("Email Address: ", style = MaterialTheme.typography.titleSmall)
                    Text(profile.email, style = MaterialTheme.typography.bodyMedium)
                }

                Row {
                    Text("Role: ", style = MaterialTheme.typography.titleSmall)
                    Text(profile.role.joinToString(", "), style = MaterialTheme.typography.bodyMedium)
                }

                Row {
                    Text("Status: ", style = MaterialTheme.typography.titleSmall)
                    Text(profile.status, style = MaterialTheme.typography.bodyMedium)
                }

                Row {
                    Text("Notifications: ", style = MaterialTheme.typography.titleSmall)
                    Text(if (profile.notificationsEnabled) "On" else "Off", style = MaterialTheme.typography.bodyMedium)
                }

                Row {
                    Text("Joined: ", style = MaterialTheme.typography.titleSmall)
                    Text(joined, style = MaterialTheme.typography.bodyMedium)
                }

                Row {
                    Text("ID: ", style = MaterialTheme.typography.titleSmall)
                    Text(profile.profileId, style = MaterialTheme.typography.bodyMedium)
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .testTag("deleteProfile_${profile.profileId}")
            ) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Delete profile",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}