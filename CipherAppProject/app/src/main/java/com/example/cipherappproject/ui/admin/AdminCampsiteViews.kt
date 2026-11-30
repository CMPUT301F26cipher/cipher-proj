package com.example.cipherappproject.ui.admin
/*
--------------------------------------------------------------------------------------
Program Name: AdminCampsiteViews.kt
Date Written: Nov 27 2026
Author: Madison
Purpose: Admin Campsite browsing and deletion. Lists campsite summary cards.
 Tapping one opens its details with an admin-only delete button for campsites that violate app policy.
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-27  Madison    1.01    Built
2026-11-29  Nethmini   1.02    List/Map switch
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.CircleShape
import com.example.cipherappproject.ui.components.EmptyState
import com.example.cipherappproject.ui.components.LoadingMessage
import com.example.cipherappproject.ui.components.StarlitDialog
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.cipherappproject.AdminDeletionController
import com.example.cipherappproject.CampsiteSummary
import com.example.cipherappproject.database.provider.RepositoryDatabase
import com.example.cipherappproject.ui.campsite.CampsiteDetailView
import com.example.cipherappproject.ui.map.CampsiteListMapToggle

/**
 * Confirmation shown before an admin deletes something for violating app policy.
 *
 * @param itemType "campsite" or "profile", used in the message
 * @param itemName the name shown in the title
 */
@Composable
fun PolicyDeleteDialog(
    itemType: String,
    itemName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    StarlitDialog(
        onDismissRequest = onDismiss,
        title = "Delete $itemName?",
        text = { Text("Do you wish to delete this $itemType due to violation of app policy?") },
        confirmText = "Confirm",
        onConfirm = onConfirm,
        confirmModifier = Modifier.testTag("confirmPolicyDelete"),
        dismissText = "Cancel",
        dismissModifier = Modifier.testTag("cancelPolicyDelete"),
        destructive = true,
        modifier = Modifier.testTag("policyDeleteDialog")
    )
}

/**
 * Lists every campsite that has not been deleted, sorted by name, or shows them on a map
 *
 * @param onCampsiteClick called with the tapped campsite's id
 */
@Composable
fun AdminCampsiteListView(onCampsiteClick: (String) -> Unit) {
    val campsiteRepository = RepositoryDatabase.campsiteRepository
    val isLoaded = campsiteRepository.isCampsitesLoaded.value
    val campsites = AdminDeletionController.visibleCampsites(campsiteRepository.campsites.value)
        .sortedBy { it.campsiteName.lowercase() }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            "Campsites",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(16.dp)
        )
        CampsiteListMapToggle(
            campsites = campsites,
            onCampsiteClick = { onCampsiteClick(it.campsiteId) },
            modifier = Modifier.weight(1f)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().testTag("adminCampsiteList"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when {
                    !isLoaded -> item { LoadingMessage("Loading campsites…") }
                    campsites.isEmpty() -> item { EmptyState("No campsites") }
                    else -> items(campsites, key = { it.campsiteId }) { campsite ->
                        CampsiteSummary(onClick = { onCampsiteClick(campsite.campsiteId) }, campsite = campsite)
                    }
                }
            }
        }
    }
}

/**
 * A campsite's details for the admin. same details as an owner/entrant, without the
 * lottery section, and the addition of a delete button in the top right corner.
 *
 * @param onDeleted called once the campsite is deleted. return to list
 */
@Composable
fun AdminCampsiteDetailView(campsiteId: String, onDeleted: () -> Unit) {
    val controller = remember { AdminDeletionController() }
    val campsite = RepositoryDatabase.campsiteRepository.getCampsiteFromListById(campsiteId)
    var confirming by remember { mutableStateOf(false) }
    var working by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    if (campsite == null) {
        Text("Campsite not found.", modifier = Modifier.padding(16.dp))
        return
    }

    Box(modifier = Modifier.fillMaxSize().testTag("adminCampsiteDetail")) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) {
            error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp))
            }
            // isOwner = false: no edit button. The lottery section is not part of this view.
            CampsiteDetailView(campsite = campsite, isOwner = false, onEditClick = {})
        }
        IconButton(
            onClick = { confirming = true },
            enabled = !working,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
                .background(MaterialTheme.colorScheme.errorContainer, CircleShape)
                .testTag("adminDeleteCampsite")
        ) {
            Icon(
                Icons.Default.Delete,
                contentDescription = "Delete campsite",
                tint = MaterialTheme.colorScheme.error
            )
        }
    }

    if (confirming) {
        PolicyDeleteDialog(
            itemType = "campsite",
            itemName = campsite.campsiteName,
            onConfirm = {
                confirming = false
                working = true
                controller.deleteCampsite(campsite) { result ->
                    working = false
                    result
                        .onSuccess { onDeleted() }
                        .onFailure { error = it.message ?: "Could not delete the campsite." }
                }
            },
            onDismiss = { confirming = false }
        )
    }
}
/**
Lines 27-31, 34, 49-80, 122, 139-151, 154-170:
This code was generated by Claude Opus 5.5 with the following prompt:
For all deletions of campsites and profiles,
when admin clicks the delete button I want a message to pop up asking for confirmation of deletion due to violation of app policy,
and upon clicking confirm then campsite is deleted. Add this to the existing code.
*/