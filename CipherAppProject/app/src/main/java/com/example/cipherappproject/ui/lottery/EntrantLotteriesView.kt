package com.example.cipherappproject.ui.lottery

/*
--------------------------------------------------------------------------------------
Program Name: EntrantLotteriesView.kt
Date Written: 2026-11-05
Author: Nethmini Mackenzy, Hye-Sung Lee
Purpose: List of the lotteries an entrant has joined
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-05  Nethmini  1.01     Built
2026-11-20  Hye-Sung  1.02     Updated
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

/*
 * Used Anthropic Claude Opus 5.5 to update this file to work with the new database API (commit 14d75c2), 2026-11-19
 */

import androidx.compose.ui.Alignment
import com.example.cipherappproject.ui.components.BadgeTone
import com.example.cipherappproject.ui.components.EmptyState
import com.example.cipherappproject.ui.components.StarlitCard
import com.example.cipherappproject.ui.components.StarlitDialog
import com.example.cipherappproject.ui.components.StarlitOutlinedButton
import com.example.cipherappproject.ui.components.StatusBadge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.cipherappproject.WaitlistController
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.cipherappproject.database.enums.LotteryEntryStatus
import com.example.cipherappproject.database.models.LotteryEntry
import com.example.cipherappproject.database.provider.RepositoryDatabase

/**
 * Entrant screen listing the lotteries they've joined.
 *
 * entrantId is the signed-in user's profile id (looked up by device in CampsiteApp).
 */
@Composable
fun EntrantLotteriesView(
    navController: NavController,
    entrantId: String
) {
    // Shared repository instances; their lists are Compose State, so this recomposes on change
    val entryRepository = RepositoryDatabase.lotteryEntryRepository
    val lotteryRepository = RepositoryDatabase.lotteryRepository
    val campsiteRepository = RepositoryDatabase.campsiteRepository

    if (!entryRepository.isLotteriesEntriesLoaded.value || !lotteryRepository.isLotteriesLoaded.value) {
        LoadingIndicator()
        return
    }
    val waitlistController = remember { WaitlistController() }
    var entryToRemove by remember { mutableStateOf<LotteryEntry?>(null) }
    var message by remember { mutableStateOf("") }
    val myEntries = entryRepository.getLotteryEntriesFromListByUserId(entrantId)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("entrantLotteriesView"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "My Lotteries", style = MaterialTheme.typography.headlineMedium)

        if (message.isNotEmpty()) Text(message, modifier = Modifier.testTag("leaveMessage"))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (myEntries.isEmpty()) {
                item { EmptyState("You haven't joined any lotteries yet.") }
            }
            items(myEntries) { entry ->
                val lottery = lotteryRepository.getLotteryFromListById(entry.lotteryId)
                val campsiteNames = lottery?.campsiteIds?.map { id ->
                    campsiteRepository.getCampsiteFromListById(id)?.campsiteName
                        ?: "Unknown campsite"
                } ?: emptyList()

                EntryRow(
                    entry = entry,
                    campsiteNames = campsiteNames,
                    dates = if (lottery != null) "${lottery.startDate} to ${lottery.endDate}" else "",
                    onClick = { navController.navigate(LotteryRoutes.result(entry.lotteryId)) },
                    onRemoveClick = { entryToRemove = entry }
                )
            }
        }
    }

    entryToRemove?.let { entry ->
        StarlitDialog(
            modifier = Modifier.testTag("leaveDialog"),
            onDismissRequest = { entryToRemove = null },
            title = "Leave waiting list?",
            text = { Text("You will be removed from this lottery's waiting list.") },
            destructive = true,
            confirmText = "Confirm",
            confirmModifier = Modifier.testTag("confirmLeave"),
            onConfirm = {
                entryToRemove = null
                waitlistController.leaveWaitlist(entry) { ok ->
                    message = if (ok) "You left the waiting list."
                    else "Couldn't leave the waiting list."
                }
            },
            dismissText = "Cancel"
        )
    }
}

/** One lottery in the entrant's list. */
@Composable
private fun EntryRow(
    entry: LotteryEntry,
    campsiteNames: List<String>,
    dates: String,
    onClick: () -> Unit,
    onRemoveClick: () -> Unit
) {
    StarlitCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = if (campsiteNames.isEmpty()) "Lottery" else campsiteNames.joinToString(", "),
                style = MaterialTheme.typography.titleLarge
            )
            if (dates.isNotEmpty()) {
                Text(
                    "Registration: $dates",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StatusBadge("Status: ${entryStatusText(entry.status)}", entryStatusTone(entry.status))
            // Leaving is only possible on the initial waiting list, before the draw
            if (entry.status == LotteryEntryStatus.REGISTERED.name) {
                StarlitOutlinedButton(
                    destructive = true,
                    onClick = onRemoveClick,
                    modifier = Modifier.align(Alignment.End).testTag("removeEntry_${entry.lotteryEntryId}")
                ) { Text("Remove") }
            }
        }
    }
}

/** Readable text for a lottery entry status. */
private fun entryStatusText(status: String): String {
    return when (status) {
        LotteryEntryStatus.REGISTERED.name -> "Waiting for the draw"
        LotteryEntryStatus.WINNER.name -> "You won! Tap to reserve"
        LotteryEntryStatus.NOT_SELECTED.name -> "Not selected"
        LotteryEntryStatus.ACCEPTED.name -> "Reserved"
        LotteryEntryStatus.DECLINED.name -> "Declined"
        LotteryEntryStatus.WITHDRAWN.name -> "Left the waiting list"
        else -> status
    }
}

private fun entryStatusTone(status: String): BadgeTone {
    return when (status) {
        LotteryEntryStatus.WINNER.name, LotteryEntryStatus.ACCEPTED.name -> BadgeTone.SUCCESS
        LotteryEntryStatus.REGISTERED.name -> BadgeTone.PENDING
        LotteryEntryStatus.DECLINED.name, LotteryEntryStatus.NOT_SELECTED.name -> BadgeTone.ERROR
        else -> BadgeTone.NEUTRAL
    }
}
