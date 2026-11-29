package com.example.cipherappproject.ui.qrcodes

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.cipherappproject.qrscanner.QRCodeScanner
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

/*
--------------------------------------------------------------------------------------
Program Name: QRCodeView.kt
Date Written: November 28, 2026
Author: Shira Li
Purpose: For displaying QR Code Scanner view
[US 01.12.01] As an entrant, I want to view campsite details by scanning the
promotional QR code
[US 02.02.01] As a campsite owner, I want the system to generate a unique QR code that
links to the campsite details.
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-28  Shira      1.01     Added Skeleton Code
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

/*
 * Used OpenAI ChatGPT Think, for guidance on integrating the ZXing scanner with Jetpack Compose and
 * connecting scanned QR contents to the controller, 2026-11-28
 */
@Composable
fun QRCodeView() {
    val controller = remember { QRCodeScanner() }

    val scannerLauncher = rememberLauncherForActivityResult(
        contract = ScanContract()
    ) { result ->
        result.contents?.let { qrContent ->
            controller.validQR(qrContent) { isValid ->
                if (isValid) {
                    //nav to valid campsite
                } else {
                    //display invalid campsite QR code
                    //Text("Not a valid campsite QR")
                }
            }
        }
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