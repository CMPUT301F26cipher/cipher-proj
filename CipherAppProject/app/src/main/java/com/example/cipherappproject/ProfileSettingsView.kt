package com.example.cipherappproject

import com.example.cipherappproject.ui.components.StarlitButton
import com.example.cipherappproject.ui.components.StarlitCard
import com.example.cipherappproject.ui.components.StarlitDialog
import com.example.cipherappproject.ui.components.StarlitTextButton
import com.example.cipherappproject.ui.components.StarlitTextField
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import android.widget.Toast
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import com.example.cipherappproject.database.provider.RepositoryDatabase
import com.example.cipherappproject.ui.image.ProfileImageEditor
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/**
 * Checks edited profile details, same rule as registration that name, email and phone can't be blank.
 *
 * @return an error message, or null if the details can be saved
 */

/*
Used Anthropic claude opus 5.5 to plan, skeleton and complete the notification and CSV features, 2026-11-20 to 2026-11-21
 */
fun validateProfileEdits(name: String, email: String, phone: String): String? {
    return when {
        name.isBlank() -> "Name cannot be empty."
        email.isBlank() -> "Email cannot be empty."
        phone.isBlank() -> "Phone number cannot be empty."
        else -> null
    }
}

/**
 * Shows the profile settings screen. Also has a switch that turns notifications
 * on or off (US 01.10.01). The choice is saved onto the profile's notificationsEnabled field.
 *
 * @param currentUserId the signed-in user's profile id
 * Name, email and phone number can be edited and saved. Ids, role, status and join date can't.
 * Entrants and owners can also delete their own profile, admins can't.
 *
 * @param, currentUserId the signed-in user's profile id
 * @param canDelete shows the Delete profile button (false for admins)
 */
@Composable
fun ProfileSettingsView(currentUserId: String, canDelete: Boolean = true) {
    val profileRepository = RepositoryDatabase.profileRepository
    val context = LocalContext.current
    val profile = profileRepository.getProfileFromListById(currentUserId)
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).testTag("profileSettingsView")
    ) {
        Text("Profile Settings", style = MaterialTheme.typography.headlineMedium)

        if (profile == null) {
            Text("Loading profile...")
            return@Column
        }

        // add, update or remove the profile image (US 01.08.02)
        ProfileImageEditor(profile)

        // Edit profile: fields start from the saved profile
        var name by remember(profile.profileId) { mutableStateOf(profile.name) }
        var email by remember(profile.profileId) { mutableStateOf(profile.email) }
        var phone by remember(profile.profileId) { mutableStateOf(profile.phoneNumber) }
        var editError by remember { mutableStateOf<String?>(null) }
        var saving by remember { mutableStateOf(false) }
        val changed = name.trim() != profile.name || email.trim() != profile.email ||
                phone.trim() != profile.phoneNumber

        Text(
            "Edit profile",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(top = 24.dp)
        )
        StarlitTextField(
            value = name,
            onValueChange = { name = it; editError = null },
            label = { Text("Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("editProfileName")
        )
        StarlitTextField(
            value = email,
            onValueChange = { email = it; editError = null },
            label = { Text("Email") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp).testTag("editProfileEmail")
        )
        StarlitTextField(
            value = phone,
            onValueChange = { phone = it; editError = null },
            label = { Text("Phone number") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp).testTag("editProfilePhone")
        )
        editError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        StarlitButton(
            onClick = {
                editError = validateProfileEdits(name, email, phone)
                if (editError == null) {
                    saving = true
                    profileRepository.updateProfile(
                        profile.copy(name = name.trim(), email = email.trim(), phoneNumber = phone.trim())
                    ) { result ->
                        saving = false
                        val message = if (result.isSuccess) "Profile saved" else "Could not save profile"
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    }
                }
            },
            enabled = changed && !saving,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp).testTag("saveProfileButton")
        ) {
            Text("Save changes")
        }

        StarlitCard(modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Notifications", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))

                Switch(
                    checked = profile.notificationsEnabled,
                    onCheckedChange = {enabled ->
                        profileRepository.updateProfile(profile.copy(notificationsEnabled = enabled)) { result ->
                            result.onFailure {
                                Toast.makeText(context, "Could not save setting", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    modifier = Modifier.testTag("notificationsSwitch")
                )
            }
        }

        // Delete own profile (entrants and owners only)
        if (canDelete) {
            var confirmingDelete by remember { mutableStateOf(false) }
            var deleteError by remember { mutableStateOf<String?>(null) }
            val deletionController = remember { AdminDeletionController() }

            deleteError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            StarlitTextButton(
                destructive = true,
                onClick = { confirmingDelete = true },
                modifier = Modifier
                    .padding(top = 8.dp)
                    .align(Alignment.CenterHorizontally)
                    .testTag("deleteOwnProfileButton")
            ) {
                Text("Delete profile")
            }

            if (confirmingDelete) {
                StarlitDialog(
                    onDismissRequest = { confirmingDelete = false },
                    title = "Delete your profile?",
                    text = { Text("This cancels your upcoming reservations and lottery spots and can't be undone.") },
                    destructive = true,
                    confirmText = "Delete",
                    onConfirm = {
                        confirmingDelete = false
                        deletionController.deleteProfile(profile) { result ->
                            result.onFailure { deleteError = it.message ?: "Could not delete your profile." }
                        }
                    },
                    confirmModifier = Modifier.testTag("confirmDeleteOwnProfile"),
                    dismissText = "Cancel"
                )
            }
        }
    }
}