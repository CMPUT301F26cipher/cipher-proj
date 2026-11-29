package com.example.cipherappproject.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

/*
--------------------------------------------------------------------------------------
Program Name: QRCodeView.kt
Date Written: November 28, 2026
Author: Shira Li
Purpose: For displaying QR Code Scanner view
US:
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-28  Shira      1.01     Added Skeleton Code
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

@Composable
fun QRCodeView() {
    // stores QR decoded text
    var scanned by remember { mutableStateOf("") }
    val scannerLauncher = rememberLauncherForActivityResult(
        contract = ScanContract()
    ) { result ->
        scanned = result.contents ?: "Scan cancelled"
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(1f))

        // camera button
        Button(
            onClick = {
                // config scanner
                val options = ScanOptions().apply {
                    setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                    setPrompt("Scan QR")
                    setBeepEnabled(true)
                    setOrientationLocked(true)
                }

                //launch scanner
                scannerLauncher.launch(options)
            }
        ) {
            Text("Scan QR")
        }

        Spacer(modifier = Modifier.height(24.dp))

    }

}

@Preview
@Composable
fun QRPreview() {
    QRCodeView()
}