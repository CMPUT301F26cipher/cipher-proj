package com.example.cipherappproject.ui.lottery

/*
--------------------------------------------------------------------------------------
Program Name: EditLotteryView.kt
Date Written: 2026-11-04
Author: Nethmini Mackenzy, Justin Ham
Purpose: Owner screen for editing a lottery
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-04  Nethmini  1.01     Built
2026-11-29  Nethmini  1.02     Updated
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

/*
 * Used Anthropic Claude Opus 5.5 to update this file to work with the new database API (commit 14d75c2), 2026-11-19
 */

import com.example.cipherappproject.popFrom
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavController
import com.example.cipherappproject.LotteryController
import com.example.cipherappproject.LotteryFormInput
import com.example.cipherappproject.database.models.Lottery
import com.example.cipherappproject.database.provider.RepositoryDatabase

/**
 * Owner screen for updating an existing lottery listing (US 02.04.06).
 * Both the main owner and any co-owner can open it (US 02.04.08).
 * Co-owners can be added or removed here, but not removed by themselves.
 *
 * ownerId is the signed-in user's profile id (looked up by device in CampsiteApp).
 */

/* Used Anthropic CLaude Opus 5.5 to imlement owner waitlist notifications and co-owners suppoert, 2026-11-24
 */
@Composable
fun EditLotteryView(
    navController: NavController,
    ownerId: String,
    lotteryId: String
) {
    val entry = remember { navController.currentBackStackEntry }
    val controller = remember { LotteryController() }

    var original by remember { mutableStateOf<Lottery?>(null) }
    var input by remember { mutableStateOf(LotteryFormInput()) }

    // The lottery's original owner. A co-owner may be the one editing,
    // so campsites and ownership checks are based on the main owner, not the current user.
    val mainOwnerId = original?.ownerId ?: ownerId
    val campsites = controller.campsitesForOwners(mainOwnerId, input.coOwnerIds)
    val coOwners = input.coOwnerIds.mapNotNull { RepositoryDatabase.profileRepository.getProfileFromListById(it) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var loadFailed by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    LaunchedEffect(lotteryId) {
        controller.loadLottery(lotteryId) { loadResult ->
            loadResult
                .onSuccess { lottery ->
                    original = lottery
                    input = controller.toFormInput(lottery)
                }
                .onFailure { loadFailed = true }
        }
    }

    val lottery = original
    when {
        loadFailed -> CenteredMessage("Could not load this lottery.")
        lottery == null -> LoadingIndicator()
        ownerId != lottery.ownerId && ownerId !in lottery.coOwnerIds ->
            CenteredMessage("You can only edit lotteries you own or co-own.")
        !controller.canEdit(lottery) ->
            CenteredMessage("This lottery has already been drawn and can no longer be edited.")
        else -> LotteryForm(
            title = "Edit Lottery",
            campsites = campsites,
            input = input,
            onInputChange = { input = it },
            coOwners = coOwners,
            onAddCoOwner = { email ->
                controller.addCoOwner(input, email, mainOwnerId)
                    .onSuccess { input = it; errorMessage = null }
                    .onFailure { errorMessage = it.message }
            },
            onRemoveCoOwner = { id ->
                if (id == ownerId) errorMessage = "You can't remove yourself as a co-owner"
                else input = controller.removeCoOwner(input, id)
            },
            errorMessage = errorMessage,
            saveLabel = "Save Changes",
            isSaving = isSaving,
            onSave = {
                if (isSaving) return@LotteryForm
                isSaving = true
                errorMessage = null
                val validationError = controller.updateLottery(lottery, input) { updateResult ->
                    updateResult
                        .onSuccess { entry?.let { navController.popFrom(it) } }
                        .onFailure {
                            isSaving = false
                            errorMessage = it.message ?: "Could not save changes. Please try again."
                        }
                }
                // A validation error means nothing was sent, so allow another try
                if (validationError != null) {
                    errorMessage = validationError
                    isSaving = false
                }
            }
        )
    }
}