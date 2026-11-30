package com.example.cipherappproject.ui.lottery

/*
--------------------------------------------------------------------------------------
Program Name: LotteryWinView.kt
Date Written: 2026-11-04
Author: Nethmini Mackenzy, Hye-Sung Lee, Justin Ham
Purpose: Winner screens: choosing dates, accepting rules, reserving and declining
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

import androidx.compose.foundation.background
import androidx.compose.material3.DatePickerDefaults
import com.example.cipherappproject.ui.components.Sparkle
import com.example.cipherappproject.ui.components.StarlitButton
import com.example.cipherappproject.ui.components.StarlitCard
import com.example.cipherappproject.ui.components.StarlitChip
import com.example.cipherappproject.ui.components.StarlitDialog
import com.example.cipherappproject.ui.components.StarlitOutlinedButton
import com.example.cipherappproject.ui.components.StarlitSpinner
import com.example.cipherappproject.ui.components.StarlitTextButton
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.cipherappproject.DateUtils
import com.example.cipherappproject.LotteryBookingController
import com.example.cipherappproject.database.models.Lottery
import com.example.cipherappproject.database.models.LotteryEntry
import com.example.cipherappproject.database.provider.RepositoryDatabase

/**
 * Screens for a lottery winner: rules acceptance, campsite tabs, choosing
 * nights and booking (US 01.04.01, 01.04.02, 01.04.03).
 *
 * Available dates come from the shared availability + reservation lists (Compose State),
 * so this redraws by itself once they have loaded or changed.
 */
@Composable
fun LotteryWinScreen(
    controller: LotteryBookingController,
    lottery: Lottery,
    entry: LotteryEntry
) {
    val choices = controller.getCampsiteChoices(lottery)

    // Copies of the controller's state, so Compose redraws when they change
    var selectedCampsiteId by remember { mutableStateOf(choices.firstOrNull()) }
    var selectedDates by remember { mutableStateOf(setOf<String>()) }
    var message by remember { mutableStateOf<String?>(null) }
    // True while a reserve/decline write is in flight, so repeat taps can't send it twice
    var isWorking by remember { mutableStateOf(false) }

    // Make sure the controller knows about the initially shown campsite
    LaunchedEffect(selectedCampsiteId) {
        selectedCampsiteId?.let { controller.selectCampsite(lottery, it) }
    }

    // null while availability is loading; read here so Compose tracks the repositories' State
    val availableDates = selectedCampsiteId?.let { controller.getAvailableDates(it) }

    // (id, display name) pairs; names fill in once the campsites have loaded
    val campsiteChoices = choices.map { id ->
        val name = RepositoryDatabase.campsiteRepository.getCampsiteFromListById(id)?.campsiteName
        Pair(id, name ?: "Campsite")
    }

    // rules and policies of the campsite being reserved, shown before the entrant confirms
    val selectedCampsite = selectedCampsiteId?.let {
        RepositoryDatabase.campsiteRepository.getCampsiteFromListById(it)
    }

    LotteryWinView(
        campsiteChoices = campsiteChoices,
        campsiteRules = selectedCampsite?.rules ?: emptyList(),
        campsitePolicies = selectedCampsite?.policies ?: emptyList(),
        selectedCampsiteId = selectedCampsiteId,
        onCampsiteSelected = { campsiteId ->
            if (campsiteId != selectedCampsiteId) {
                controller.selectCampsite(lottery, campsiteId)
                selectedDates = emptySet()
                message = null
                selectedCampsiteId = campsiteId
            }
        },
        availableDates = availableDates,
        selectedDates = selectedDates,
        onRangeSelected = { start, end ->
            message = if (start == null) {
                controller.clearSelectedDates()
                null
            } else {
                controller.selectRange(start, end)
            }
            selectedDates = controller.getSelectedDates()
        },
        message = message,
        isWorking = isWorking,
        onReserve = {
            if (isWorking) return@LotteryWinView
            isWorking = true
            message = null
            controller.reserve(lottery, entry) { reserveResult ->
                // On success the entry becomes ACCEPTED and LotteryResultScreen switches screens
                reserveResult.onFailure {
                    isWorking = false
                    message = it.message ?: "Could not reserve. Check your connection and try again."
                }
            }
        },
        onDecline = {
            if (isWorking) return@LotteryWinView
            isWorking = true
            message = null
            controller.declineOffer(entry) { declineResult ->
                // On success the entry becomes DECLINED and LotteryResultScreen switches screens
                declineResult.onFailure {
                    isWorking = false
                    message = "Could not decline. Check your connection and try again."
                }
            }
        }
    )
}


/**
 * Draws the winner screen.
 *
 * @param campsiteChoices (campsite ID, campsite name) pairs
 * @param availableDates "yyyy-MM-dd" dates, earliest first; null while loading
 * @param selectedDates "yyyy-MM-dd" dates of the chosen stay
 * @param onRangeSelected called with the picked first and last day ("yyyy-MM-dd"); the last
 *   day is null while only the first has been tapped, and both are null when cleared
 */
@Composable
fun LotteryWinView(
    campsiteChoices: List<Pair<String, String>>,
    selectedCampsiteId: String?,
    onCampsiteSelected: (String) -> Unit,
    availableDates: List<String>?,
    selectedDates: Set<String>,
    onRangeSelected: (String?, String?) -> Unit,
    message: String?,
    onReserve: () -> Unit,
    onDecline: () -> Unit,
    isWorking: Boolean = false,
    campsiteRules: List<String> = emptyList(),
    campsitePolicies: List<String> = emptyList()
) {
    var showDeclineDialog by remember { mutableStateOf(false) }
    // true while the entrant is reading the rules and policies, before the reservation is confirmed
    var showRules by remember { mutableStateOf(false) }

    if (showRules) {
        BackHandler { if (!isWorking) showRules = false }
        RulesAcceptanceView(
            rules = campsiteRules,
            policies = campsitePolicies,
            isWorking = isWorking,
            message = message,
            onConfirm = onReserve,
            onBack = { showRules = false }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.tertiary, MaterialTheme.shapes.medium)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Sparkle(size = 32.dp, color = MaterialTheme.colorScheme.onTertiary)
            Column {
                Text(
                    text = "You won the lottery!",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onTertiary
                )
                Text(
                    "Pick the first and last night of your stay, or decline if no dates work for you.",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onTertiary
                )
            }
        }

        // Only shown when the lottery covers more than one campsite (US 01.04.02)
        if (campsiteChoices.size > 1) {
            LotteryCampsiteTabs(
                campsiteChoices = campsiteChoices,
                selectedCampsiteId = selectedCampsiteId,
                onCampsiteSelected = onCampsiteSelected
            )
        }

        // Takes the leftover space so the buttons stay at the bottom
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when {
                availableDates == null -> StarlitSpinner(Modifier.align(Alignment.Center))
                availableDates.isEmpty() -> Text("There are no dates left to book for this campsite.")
                // New calendar per campsite / availability change, so old picks don't carry over
                else -> key(selectedCampsiteId, availableDates) {
                    StarlitCard(modifier = Modifier.fillMaxSize()) {
                        AvailabilityCalendar(
                            availableDates = availableDates,
                            onRangeSelected = onRangeSelected
                        )
                    }
                }
            }
        }

        StaySummary(selectedDates)
        if (message != null) {
            Text(text = message, color = MaterialTheme.colorScheme.error)
        }

        StarlitButton(
            onClick = { showRules = true },
            enabled = selectedDates.isNotEmpty() && !isWorking,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reserveButton")
        ) {
            Text("Reserve")
        }
        StarlitTextButton(
            destructive = true,
            onClick = { showDeclineDialog = true },
            enabled = !isWorking,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("declineButton")
        ) {
            Text("Decline")
        }
    }

    if (showDeclineDialog) {
        StarlitDialog(
            onDismissRequest = { showDeclineDialog = false },
            title = "Decline this offer?",
            text = { Text("Your spot will be offered to someone else. This can't be undone.") },
            destructive = true,
            confirmText = "Decline",
            onConfirm = {
                showDeclineDialog = false
                onDecline()
            },
            confirmModifier = Modifier.testTag("confirmDeclineButton"),
            dismissText = "Keep offer"
        )
    }
}

/**
 * Shows the campsite's rules and policies. The entrant must tick the box at the bottom, saying
 * they have read and understood them, before the reservation can be confirmed.
 */
@Composable
fun RulesAcceptanceView(
    rules: List<String>,
    policies: List<String>,
    isWorking: Boolean,
    message: String?,
    onConfirm: () -> Unit,
    onBack: () -> Unit
) {
    var accepted by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("rulesAcceptanceView"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // the text scrolls; the checkbox and buttons stay at the bottom of the page
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Campsite rules and policies", style = MaterialTheme.typography.headlineMedium)
            Text("Rules", style = MaterialTheme.typography.titleMedium)
            if (rules.isEmpty()) Text("This campsite has no listed rules.")
            rules.forEach { Text("• $it") }
            Text("Policies", style = MaterialTheme.typography.titleMedium)
            if (policies.isEmpty()) Text("This campsite has no listed policies.")
            policies.forEach { Text("• $it") }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = accepted,
                onCheckedChange = { accepted = it },
                enabled = !isWorking,
                modifier = Modifier.testTag("rulesCheckbox")
            )
            Text("I have read and understand all the campsite rules and policies.")
        }
        if (message != null) {
            Text(text = message, color = MaterialTheme.colorScheme.error)
        }
        StarlitButton(
            onClick = onConfirm,
            enabled = accepted && !isWorking,
            modifier = Modifier.fillMaxWidth().testTag("confirmReservationButton")
        ) {
            Text(if (isWorking) "Reserving..." else "Confirm reservation")
        }
        StarlitOutlinedButton(
            onClick = onBack,
            enabled = !isWorking,
            modifier = Modifier.fillMaxWidth().testTag("rulesBackButton")
        ) {
            Text("Back")
        }
    }
}

/**
 * Calendar of the campsite's bookable dates (US 01.04.01). Dates that can't be booked are
 * greyed out and can't be tapped; the entrant taps a first and a last night.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AvailabilityCalendar(
    availableDates: List<String>,
    onRangeSelected: (String?, String?) -> Unit
) {
    val available = remember(availableDates) {
        availableDates.mapNotNull { DateUtils.parse(it) }.toSet()
    }
    val firstDate = available.min()
    val lastDate = available.max()

    val state = rememberDateRangePickerState(
        initialDisplayedMonthMillis = DateUtils.toUtcMillis(firstDate),
        yearRange = firstDate.year..lastDate.year,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                DateUtils.fromUtcMillis(utcTimeMillis) in available

            override fun isSelectableYear(year: Int): Boolean =
                year in firstDate.year..lastDate.year
        }
    )

    // Report each change of the picked range to the controller
    LaunchedEffect(state.selectedStartDateMillis, state.selectedEndDateMillis) {
        val start = state.selectedStartDateMillis?.let { DateUtils.fromUtcMillis(it).toString() }
        val end = state.selectedEndDateMillis?.let { DateUtils.fromUtcMillis(it).toString() }
        onRangeSelected(start, end)
    }

    DateRangePicker(
        state = state,
        title = null,
        headline = null,
        showModeToggle = false,
        colors = DatePickerDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            selectedDayContainerColor = MaterialTheme.colorScheme.primary,
            selectedDayContentColor = MaterialTheme.colorScheme.onPrimary,
            dayInSelectionRangeContainerColor = MaterialTheme.colorScheme.primaryContainer,
            dayInSelectionRangeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            todayDateBorderColor = MaterialTheme.colorScheme.secondary,
        ),
        modifier = Modifier
            .fillMaxSize()
            .testTag("availableDatesCalendar")
    )
}

/** "Sat, May 1, 2027 to Mon, May 3, 2027 (3 nights)", or nothing if no dates are picked. */
@Composable
private fun StaySummary(selectedDates: Set<String>) {
    if (selectedDates.isEmpty()) return
    val sorted = selectedDates.sorted()
    val first = DateUtils.parse(sorted.first())?.let { DateUtils.display(it) } ?: sorted.first()
    val last = DateUtils.parse(sorted.last())?.let { DateUtils.display(it) } ?: sorted.last()
    val nights = if (sorted.size == 1) "1 night" else "${sorted.size} nights"
    Text(
        text = if (sorted.size == 1) "$first ($nights)" else "$first to $last ($nights)",
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.shapes.small)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("staySummary")
    )
}

/*
    Displays a horizontally scrollable campsite choices for multiple
    campsite lottery and reports the selected campsite ID
 */

/**
 * Row of tabs for switching between the campsites of a lottery. Hidden if there is only one.
 *
 * @param campsiteChoices pairs of campsite ID and campsite name
 * @param selectedCampsiteId the ID of the selected campsite
 * @param onCampsiteSelected called with the ID of the tapped campsite
 */
@Composable
fun LotteryCampsiteTabs(
    campsiteChoices: List<Pair<String, String>>,
    selectedCampsiteId: String?,
    onCampsiteSelected: (String) -> Unit
) {
    if (campsiteChoices.size <= 1) return

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        campsiteChoices.forEach { (id, name) ->
            StarlitChip(
                selected = id == selectedCampsiteId,
                onClick = { onCampsiteSelected(id) },
                label = { Text(name) },
                modifier = Modifier.testTag("campsiteChoice_$id")
            )
        }
    }
}
