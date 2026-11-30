package com.example.cipherappproject.ui.lottery

/*
--------------------------------------------------------------------------------------
Program Name: CreateLotteryView.kt
Date Written: 2026-11-04
Author: Nethmini Mackenzy, Justin Ham
Purpose: Owner screen for creating a lottery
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
import android.R.id.input
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavController
import com.example.cipherappproject.LotteryController
import com.example.cipherappproject.LotteryFormInput
import com.example.cipherappproject.database.provider.RepositoryDatabase

/**
 * Owner screen for creating a lottery over one or more campsites (US 02.04.01, 02.04.02).
 * Owners can add co-owners by email; the co-owners' campsites then appear
 * in the checklist and can be included (US 02.04.08).
 *
 * ownerId is the signed-in user's profile id (looked up by device in CampsiteApp).
 */

/* Used Anthropic CLaude Opus 5.5 to imlement owner waitlist notifications and co-owners suppoert, 2026-11-24
 */
@Composable
fun CreateLotteryView(
    navController: NavController,
    ownerId: String
) {
    val entry = remember { navController.currentBackStackEntry }
    val controller = remember { LotteryController() }
    // Shared repository; its list is Compose State, so this recomposes once Firestore has loaded
    var input by remember { mutableStateOf(LotteryFormInput()) }

    // Campsites from the owner and every co-owner. These recompute whenever a co-owner is added or removed.
    // Co-owner profiles, so the form can show their names.
    val campsites = controller.campsitesForOwners(ownerId, input.coOwnerIds)
    val coOwners = input.coOwnerIds.mapNotNull { RepositoryDatabase.profileRepository.getProfileFromListById(it) }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    // Blocks repeat taps while a save is in flight, so one tap = one lottery
    var isSaving by remember { mutableStateOf(false) }

    LotteryForm(
        title = "Create Lottery",
        campsites = campsites,
        input = input,
        onInputChange = { input = it },
        coOwners = coOwners,
        onAddCoOwner = { email ->
            controller.addCoOwner(input, email, ownerId)
                .onSuccess { input = it; errorMessage = null}
                .onFailure { errorMessage = it.message}
        },
        onRemoveCoOwner = { input = controller.removeCoOwner(input, it)},
        errorMessage = errorMessage,
        saveLabel = "Publish Lottery",
        isSaving = isSaving,
        onSave = {
            if (isSaving) return@LotteryForm
            isSaving = true
            errorMessage = null
            // The callback can run before this returns (e.g. ownership check), so only
            // overwrite errorMessage when there is a validation error
            val validationError = controller.createFromForm(ownerId, input) { saveResult ->
                saveResult
                    .onSuccess { entry?.let { navController.popFrom(it) } }
                    .onFailure {
                        isSaving = false
                        errorMessage = it.message ?: "Could not save lottery. Please try again."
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