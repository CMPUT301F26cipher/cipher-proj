package com.example.cipherappproject.ui.conversation.entrant

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.cipherappproject.R
import com.example.cipherappproject.database.models.Campsite
import com.example.cipherappproject.database.models.Reservation
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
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
            .background(Color(0xFFEEF4FA))
    ) {

        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFD9E8F7))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Go back",
                    tint = Color(0xFF24364B)
                )
            }

            Column {
                Text(
                    text = "New Conversation",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFF24364B)
                )

                Text(
                    text = "Select a reservation to message its owner",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF718096)
                )
            }
        }

        // Reservation list or empty state
        if (conversationCampsiteAndReservations.isEmpty()) {

            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = Color(0xFF416B96),
                        modifier = Modifier.size(48.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "No available reservations",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF24364B)
                    )

                    Text(
                        text = "You don't have any reservations available to start a new conversation with.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF718096),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(
                            horizontal = 32.dp,
                            vertical = 8.dp
                        )
                    )
                }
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

        AlertDialog(
            onDismissRequest = {
                selectedReservation = null
            },
            title = {
                Text("Start a conversation?")
            },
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
                        color = Color(0xFF718096)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedReservation = null
                        onReservationSelected(reservation, campsite)
                    }
                ) {
                    Text(
                        text = "Continue",
                        color = Color(0xFF416B96)
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        selectedReservation = null
                    }
                ) {
                    Text(
                        text = "Cancel",
                        color = Color(0xFF718096)
                    )
                }
            },
            shape = RoundedCornerShape(20.dp),
            containerColor = Color.White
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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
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
                color = Color(0xFF24364B),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${reservation.bookStartDate} - ${reservation.bookEndDate}",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF718096)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Reservation",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF416B96)
            )
        }

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = "Select reservation",
            tint = Color(0xFF718096)
        )
    }
}
