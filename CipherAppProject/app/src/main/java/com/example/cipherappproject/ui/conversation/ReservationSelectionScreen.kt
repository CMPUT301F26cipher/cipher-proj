package com.example.cipherappproject.ui.conversation

import androidx.compose.foundation.border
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
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun ReservationSelectionScreen(
    conversationCampsiteAndReservations: List<Pair<Reservation, Campsite>>,
    onBackClick: () -> Unit,
    onReservationSelected: (Reservation, Campsite) -> Unit
) {
    var selectedReservation by remember { mutableStateOf<Pair<Reservation, Campsite>?>(null) }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Text("Select Reservation")
        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            items(
                items = conversationCampsiteAndReservations,
                key = { it.first.reservationId } // it.first is the Reservation and it.second is the Campsite.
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
                    Text(campsite.campsiteName)
                    Text(reservation.bookStartDate)
                    Text(reservation.bookEndDate)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        // Start conversation
                        selectedReservation = null
                        onReservationSelected(reservation, campsite)
                    }
                ) {
                    Text("Continue")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        selectedReservation = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun ConversationReservationsRow(
    reservation: Reservation,
    campsite: Campsite,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.Black)
            .clickable(onClick = onClick)
            .padding(8.dp),
    ) {

        Box(
            modifier = Modifier
                .size(48.dp)
                .align(Alignment.CenterVertically),
            contentAlignment = Alignment.Center

        ) {
            // NEED TO MODIFY WITH DATABASE AND URI
            DisplayImage(R.drawable.campsite_default, "Campsite Image")
        }

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(campsite.campsiteName)
            val reservationStartDate = reservation.bookStartDate
            val reservationEndDate = reservation.bookEndDate
            Text("$reservationStartDate - $reservationEndDate")
            Text("Tap to select")
        }
    }
}