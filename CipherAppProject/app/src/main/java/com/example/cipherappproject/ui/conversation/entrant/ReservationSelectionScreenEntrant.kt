package com.example.cipherappproject.ui.conversation.entrant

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
import com.example.cipherappproject.ui.conversation.DisplayImage


/*
--------------------------------------------------------------------------------------
Program Name: ReservationSelectionScreenEntrant.kt
Date Written: November 27, 2026
Author: Sofia Arturo Gomez
Purpose: Logic and UI for conversations entrant
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-25  Sofia      1.01     added skeleton
2026-11-29  Sofia      1.02     improved UI design
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */


/**
 * Display UI when the entrant creates a new conversation in relation with reservation
 *
 * @param conversationCampsiteAndReservations
 * @param onBackClick
 * @param onReservationSelected
 */

@Composable
fun ReservationSelectionScreenEntrant(
    conversationCampsiteAndReservations: List<Pair<Reservation, Campsite>>,
    onBackClick: () -> Unit,
    onReservationSelected: (Reservation, Campsite) -> Unit
) {
    var selectedReservation by remember {
        mutableStateOf<Pair<Reservation, Campsite>?>(null)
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
                        text = "Select a reservation to message its owner",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        )

        // Reservation list or empty state
        if (conversationCampsiteAndReservations.isEmpty()) {

            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                EmptyState(
                    title = "No available reservations",
                    message = "You don't have any reservations available to start a new conversation with."
                )
            }

        } else {

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = conversationCampsiteAndReservations,
                    key = { it.first.reservationId }
                ) { (reservation, campsite) ->

                    ConversationReservationsRow(
                        reservation = reservation,
                        campsite = campsite,
                        onClick = {
                            selectedReservation = reservation to campsite
                        }
                    )
                }
            }
        }
    }

    // Confirmation dialog
    selectedReservation?.let { (reservation, campsite) ->

        StarlitDialog(
            onDismissRequest = {
                selectedReservation = null
            },
            title = "Start a conversation?",
            text = {
                Column {
                    Text(
                        text = "You are about to start a conversation with the owner of:"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = campsite.campsiteName,
                        style = MaterialTheme.typography.titleMedium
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
 * Row for one of the entrant's reservations, showing the campsite and stay details.
 *
 * @param reservation the reservation to show
 * @param campsite the reserved campsite
 * @param onClick called when the row is tapped
 */
@Composable
fun ConversationReservationsRow(
    reservation: Reservation,
    campsite: Campsite,
    onClick: () -> Unit
) {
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
                    R.drawable.campsite_default,
                    "Campsite Image"
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Reservation information
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = campsite.campsiteName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "${reservation.bookStartDate} - ${reservation.bookEndDate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Reservation",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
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
