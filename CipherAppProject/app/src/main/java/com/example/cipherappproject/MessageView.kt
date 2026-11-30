package com.example.cipherappproject

/*
--------------------------------------------------------------------------------------
Program Name: MessageView.kt
Date Written: 2026-11-05
Author: Nethmini Mackenzy
Purpose: Placeholder messages screen
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-05  Nethmini  1.01     Built
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

/**
 * PLACEHOLDER, REPLACE THIS FILE
 */
@Composable
fun MessageView() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("messageView"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = "Messages", style = MaterialTheme.typography.headlineMedium)
        Text(text = "Messages from campsite owners will show here.")
    }
}
