package com.example.cipherappproject.ui.image

/*
--------------------------------------------------------------------------------------
Program Name: ProfileImageEditor.kt
Date Written: November 29, 2026
Author: Nethmini Mackenzy
Purpose: Add, update or remove the profile image, shown in Profile Settings
US: 01.08.02
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-29  Nethmini   1.01     Built
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

import com.example.cipherappproject.ui.components.StarlitDialog
import com.example.cipherappproject.ui.components.StarlitOutlinedButton
import com.example.cipherappproject.ui.components.StarlitSpinner
import com.example.cipherappproject.ui.components.StarlitTextButton
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.cipherappproject.image.ImageController
import com.example.cipherappproject.database.models.Profile

/**
 * The profile's image with add/change and remove buttons. Changes are saved right away.
 *
 * @param profile the signed-in user's profile
 */
@Composable
fun ProfileImageEditor(profile: Profile) {
    val context = LocalContext.current
    val controller = remember { ImageController() }
    var working by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var confirmingRemove by remember { mutableStateOf(false) }
    val hasImage = ImageController.isImageUrl(profile.imageProfilePath)

    val openPicker = rememberImagePicker { uri ->
        working = true
        error = null
        controller.changeProfileImage(context, profile.profileId, uri) { result ->
            working = false
            result.onFailure { error = it.message ?: "Could not save your image." }
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 16.dp).testTag("profileImageEditor"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(contentAlignment = Alignment.Center) {
            ProfileImage(profile.imageProfilePath, size = 96.dp)
            if (working) StarlitSpinner(modifier = Modifier.testTag("profileImageProgress"))
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            StarlitOutlinedButton(
                onClick = openPicker,
                enabled = !working,
                modifier = Modifier.testTag("changeProfileImage")
            ) {
                Text(if (hasImage) "Change photo" else "Add photo")
            }
            if (hasImage) {
                StarlitTextButton(
                    destructive = true,
                    onClick = { confirmingRemove = true },
                    enabled = !working,
                    modifier = Modifier.testTag("removeProfileImage")
                ) {
                    Text("Remove photo")
                }
            }
        }
    }
    error?.let {
        Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.testTag("profileImageError"))
    }

    if (confirmingRemove) {
        StarlitDialog(
            onDismissRequest = { confirmingRemove = false },
            title = "Remove your photo?",
            destructive = true,
            confirmText = "Remove",
            onConfirm = {
                confirmingRemove = false
                working = true
                error = null
                controller.removeProfileImage(profile.profileId) { result ->
                    working = false
                    result.onFailure { error = it.message ?: "Could not remove your image." }
                }
            },
            confirmModifier = Modifier.testTag("confirmRemoveProfileImage"),
            dismissText = "Cancel"
        )
    }
}
