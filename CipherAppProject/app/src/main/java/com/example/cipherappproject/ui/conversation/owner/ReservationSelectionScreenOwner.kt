package com.example.cipherappproject.ui.conversation.owner

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import com.example.cipherappproject.ui.components.EmptyState
import com.example.cipherappproject.ui.components.StarlitCard
import com.example.cipherappproject.ui.components.StarlitDialog
import com.example.cipherappproject.ui.components.StarlitTopBar
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.cipherappproject.R
import com.example.cipherappproject.database.models.Campsite
import com.example.cipherappproject.database.models.Reservation
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.ui.text.style.TextOverflow
import com.example.cipherappproject.database.models.Profile
import com.example.cipherappproject.ui.conversation.DisplayImage


/*
--------------------------------------------------------------------------------------
Program Name: ReservationSelectionScreenEntrant.kt
Date Written: November 29, 2026
Author: Sofia Arturo Gomez
Purpose: Logic and UI for conversations
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-29  Sofia      1.01     skeleton
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */


/**
 * Display UI when the owner creates a new conversation in relation with reservation and entrants and campsites
 *
 * @param conversationCampsiteReservationsAndProfiles
 * @param onBackClick
 * @param onReservationSelected
 */

@Composable
fun ReservationSelectionScreenOwner(
    conversationCampsiteReservationsAndProfiles:
    List<Triple<Reservation, Campsite, Profile?>>,
    onBackClick: () -> Unit,
    onReservationSelected: (Reservation, Campsite) -> Unit
) {
    var selectedReservation by remember {
        mutableStateOf<Triple<Reservation, Campsite, Profile?>?>(null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {

        // Header
        StarlitTopBar(
            title = "New Conversation",
            windowInsets = WindowInsets(0, 0, 0, 0),
            navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Go back"
                    )
                }
            },
            titleContent = {
                Column {
                    Text(
                        text = "New Conversation",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text(
                        text = "Select an entrant to start a conversation",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        )

        // Reservation list or empty state
        if (conversationCampsiteReservationsAndProfiles.isEmpty()) {

            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                EmptyState(
                    title = "No available conversations",
                    message = "There are no reservations available to start a new conversation with."
                )
            }

        } else {

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = conversationCampsiteReservationsAndProfiles,
                    key = { it.first.reservationId }
                ) { (reservation, campsite, entrantProfile) ->

                    ConversationReservationsRowOwner(
                        reservation = reservation,
                        campsite = campsite,
                        entrantProfile = entrantProfile,
                        onClick = {
                            selectedReservation = Triple(
                                reservation,
                                campsite,
                                entrantProfile
                            )
                        }
                    )
                }
            }
        }
    }

    // Confirmation dialog
    selectedReservation?.let { (reservation, campsite, entrantProfile) ->

        StarlitDialog(
            onDismissRequest = {
                selectedReservation = null
            },
            title = "Start a conversation?",
            text = {
                Column {
                    Text("You are about to start a conversation with:")

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = entrantProfile?.name ?: "Unknown entrant",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = campsite.campsiteName,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = "${reservation.bookStartDate} - ${reservation.bookEndDate}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmText = "Continue",
            onConfirm = {
                selectedReservation = null
                onReservationSelected(reservation, campsite)
            },
            dismissText = "Cancel"
        )
    }
}



/**
 * Row for one reservation in the owner's reservation list, showing the campsite and the entrant.
 *
 * @param reservation the reservation to show
 * @param campsite the reserved campsite
 * @param entrantProfile profile of the entrant who booked, or null if not loaded
 * @param onClick called when the row is tapped
 */
@Composable
fun ConversationReservationsRowOwner(
    reservation: Reservation,
    campsite: Campsite,
    entrantProfile: Profile?,
    onClick: () -> Unit
){
    StarlitCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Campsite image
            Box(
                modifier = Modifier.size(72.dp),
                contentAlignment = Alignment.Center
            ) {
                DisplayImage(
                    R.drawable.default_profile_icon,
                    "Campsite Image"
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Reservation information
            Column(
                modifier = Modifier.weight(1f)
            ) {
                // Entrant information
                Text(
                    text = entrantProfile?.name ?: "Unknown entrant",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Campsite information
                Text(
                    text = campsite.campsiteName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Reservation dates
                Text(
                    text = "${reservation.bookStartDate} - ${reservation.bookEndDate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Select reservation",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
