package com.example.cipherappproject.ui.conversation.owner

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
                    text = "Select an entrant to start a conversation",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF718096)
                )
            }
        }

        // Reservation list or empty state
        if (conversationCampsiteReservationsAndProfiles.isEmpty()) {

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
                        text = "No available conversations",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF24364B)
                    )

                    Text(
                        text = "There are no reservations available to start a new conversation with.",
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

        AlertDialog(
            onDismissRequest = {
                selectedReservation = null
            },
            title = {
                Text("Start a conversation?")
            },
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
                        color = Color(0xFF718096)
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
                color = Color(0xFF24364B),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Campsite information
            Text(
                text = campsite.campsiteName,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF416B96),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Reservation dates
            Text(
                text = "${reservation.bookStartDate} - ${reservation.bookEndDate}",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF718096)
            )
        }

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = "Select reservation",
            tint = Color(0xFF718096)
        )
    }
}
