package com.example.cipherappproject.ui.qrcodes

/*
--------------------------------------------------------------------------------------
Program Name: QRCodeGenerator.kt
Date Written: November 29, 2026
Author: Shira Li
Purpose: For displaying generated QR Code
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

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.cipherappproject.qrscanner.QRCodeScanner

/*
 * Used OpenAI ChatGPT Think, to understand how QR codes encode campsite IDs and how the generated
 * QR code can be used to identify a campsite, 2026-11-28
 */

@Composable
fun QRCodeGenerator(campsiteID: String) {
    val controller = remember { QRCodeScanner() }

    val qrBitmap = remember(campsiteID) {
        controller.generateQR(campsiteID)
    }

    Image(
        bitmap = qrBitmap.asImageBitmap(),
        contentDescription = "Campsite QR",
        modifier = Modifier.size(200.dp)
    )
}

@Preview
@Composable
fun QRGeneratorPreview() {
    QRCodeGenerator("1tboZkTDSQ7B1G6AwPPj")
}