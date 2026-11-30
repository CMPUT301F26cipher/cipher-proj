package com.example.cipherappproject.ui.conversation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
/*
--------------------------------------------------------------------------------------
Program Name: LoadingScreen.kt
Date Written: November 28, 2026
Author: Sofia Arturo Gomez
Purpose: Loading screen
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-29  Sofia      1.01     added skeleton
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

/**
 * Screen that display a circular progress indicator
 *
 * @param message the text that will be display in the screen while waiting
 *
 * @return Unit
 */

@Composable
fun LoadingScreen(
    message: String = "Loading..."
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            color = Color(0xFF416B96)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = message,
            color = Color(0xFF718096),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}