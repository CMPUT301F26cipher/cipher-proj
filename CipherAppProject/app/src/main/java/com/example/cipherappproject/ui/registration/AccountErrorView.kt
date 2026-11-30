package com.example.cipherappproject.ui.registration

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/**
 * Screen shown when the account could not be created or loaded.
 *
 * @param modifier modifier applied to the screen
 */
@Composable
fun AccountErrorView(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Error retrieving device ID",
            color = Color.Red
        )
    }
}