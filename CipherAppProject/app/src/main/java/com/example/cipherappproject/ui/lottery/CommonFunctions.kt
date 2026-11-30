package com.example.cipherappproject.ui.lottery

/*
--------------------------------------------------------------------------------------
Program Name: CommonFunctions.kt
Date Written: 2026-11-04
Author: Nethmini Mackenzy
Purpose: Message and loading components shared by the lottery screens
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-04  Nethmini  1.01     Built
2026-11-19  Nethmini  1.02     Updated
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

import com.example.cipherappproject.ui.components.EmptyState
import com.example.cipherappproject.ui.components.StarlitSpinner
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/** A single message centred on the screen, for empty, error and info states. */
@Composable
fun CenteredMessage(text: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        EmptyState(text)
    }
}

/** A spinner centred on the screen while data loads. */
@Composable
fun LoadingIndicator() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        StarlitSpinner()
    }
}
