package com.example.cipherappproject.ui.lottery

/*
--------------------------------------------------------------------------------------
Program Name: LotteryForm.kt
Date Written: 2026-11-04
Author: Nethmini Mackenzy, Justin Ham
Purpose: Form shared by the create and edit lottery screens
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-04  Nethmini  1.01     Built
2026-11-28  Justin  1.02     Updated
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

/*
 * Used Anthropic Claude Opus 5.5 to update this file to work with the new database API (commit 14d75c2), 2026-11-19
 * Used Anthropic CLaude Opus 5.5 to imlement owner waitlist notifications and co-owners suppoert, 2026-11-24
 */

import com.example.cipherappproject.ui.components.StarlitButton
import com.example.cipherappproject.ui.components.StarlitTextButton
import com.example.cipherappproject.ui.components.StarlitTextField
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.cipherappproject.LotteryFormInput
import com.example.cipherappproject.database.models.Campsite
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.cipherappproject.database.models.Profile

/**
 * The lottery form shared by CreateLotteryView and EditLotteryView.
 * @param coOwners profiles of the co-owners added so far, shown with a Remove button
 * @param onAddCoOwner called with the typed email when Add is tapped
 * @param onRemoveCoOwner called with the co-owner's profile id when Remove is tapped
 * NOTE: dates are typed as yyyy-MM-dd; a Material3 DatePicker could replace this.
 */
@Composable
fun LotteryForm(
    title: String,
    campsites: List<Campsite>,
    input: LotteryFormInput,
    onInputChange: (LotteryFormInput) -> Unit,
    coOwners: List<Profile> = emptyList(),
    onAddCoOwner: (String) -> Unit = {},
    onRemoveCoOwner: (String) -> Unit = {},
    errorMessage: String?,
    saveLabel: String,
    onSave: () -> Unit,
    isSaving: Boolean = false
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = title, style = MaterialTheme.typography.headlineMedium)
        // Co-owners (US 02.04.08): other owners whose campsites can be included in this lottery.
        // Their names are shown, or their email if they have no name set.

        Text(text = "Co-owners", style = MaterialTheme.typography.titleMedium)
        var coOwnerEmail by remember { mutableStateOf("") }
        Row(verticalAlignment = Alignment.CenterVertically) {
            StarlitTextField(
                value = coOwnerEmail,
                onValueChange = { coOwnerEmail = it },
                label = { Text("Co-owner email") },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("coOwnerEmail")
            )
            StarlitTextButton(
                onClick = { onAddCoOwner(coOwnerEmail); coOwnerEmail = "" },
                modifier = Modifier.testTag("addCoOwnerButton")
            ) { Text("Add") }
        }
        for (coOwner in coOwners) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(coOwner.name.ifBlank { coOwner.email }, modifier = Modifier.weight(1f))
                StarlitTextButton(onClick = { onRemoveCoOwner(coOwner.profileId) }) { Text("Remove") }
            }
        }
        // Campsites (one or more)
        Text(text = "Campsites in this lottery", style = MaterialTheme.typography.titleMedium)
        if (campsites.isEmpty()) {
            Text("No campsites registered yet.")
        }
        for (campsite in campsites) {
            val isChecked = campsite.campsiteId in input.campsiteIds
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val newIds =
                            if (isChecked) input.campsiteIds - campsite.campsiteId
                            else input.campsiteIds + campsite.campsiteId
                        onInputChange(input.copy(campsiteIds = newIds))
                    }
                    .testTag("campsiteOption_${campsite.campsiteId}")
            ) {
                // The whole row handles the click, so the checkbox itself doesn't need to
                Checkbox(checked = isChecked, onCheckedChange = null)
                Text(text = campsite.campsiteName, modifier = Modifier.padding(start = 8.dp))
            }
        }

        // Registration period
        Text(text = "Registration period", style = MaterialTheme.typography.titleMedium)
        LotteryTextField(
            label = "Opens (yyyy-MM-dd)",
            value = input.registrationStart,
            tag = "registrationStart",
            onValueChange = { onInputChange(input.copy(registrationStart = it)) }
        )
        LotteryTextField(
            label = "Closes / draw day (yyyy-MM-dd)",
            value = input.registrationEnd,
            tag = "registrationEnd",
            onValueChange = { onInputChange(input.copy(registrationEnd = it)) }
        )

        // Winners and capacity
        Text(text = "Draw settings", style = MaterialTheme.typography.titleMedium)
        LotteryTextField(
            label = "Number of winners",
            value = input.numWinners,
            tag = "numWinners",
            isNumber = true,
            onValueChange = { onInputChange(input.copy(numWinners = it)) }
        )
        LotteryTextField(
            label = "Waitlist capacity (empty = unlimited)",
            value = input.capacity,
            tag = "capacity",
            isNumber = true,
            onValueChange = { onInputChange(input.copy(capacity = it)) }
        )

        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.testTag("lotteryFormError")
            )
        }

        StarlitButton(
            onClick = onSave,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("saveLotteryButton"),
            enabled = !isSaving,
        ) {
            Text(saveLabel)
        }
    }
}

/** One labelled text box in the lottery form. */
@Composable
private fun LotteryTextField(
    label: String,
    value: String,
    tag: String,
    onValueChange: (String) -> Unit,
    isNumber: Boolean = false
) {
    StarlitTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (isNumber) KeyboardType.Number else KeyboardType.Text
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
    )
}
