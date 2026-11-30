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
2026-11-29  Nethmini   1.02     Added the owner's section with save and share
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

import com.example.cipherappproject.ui.components.StarlitOutlinedButton
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.cipherappproject.qrscanner.QRCodeExport
import com.example.cipherappproject.qrscanner.QRCodeScanner

/*
 * Used OpenAI ChatGPT Think, to understand how QR codes encode campsite IDs and how the generated
 * QR code can be used to identify a campsite, 2026-11-28
 */

/**
 * Shows the QR code for a campsite.
 *
 * @param campsiteID the ID of the campsite the QR code links to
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
        modifier = Modifier.size(200.dp).testTag("campsiteQRCode")
    )
}

/**
 * The campsite's QR code for its owner (US 02.02.01), with buttons to save or share it.
 *
 * @param campsiteId id of the campsite the QR code opens
 * @param campsiteName shown under the QR code in the saved image
 */
@Composable
fun CampsiteQRSection(
    campsiteId: String,
    campsiteName: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val fileName = QRCodeExport.fileName(campsiteName)

    val saveLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("image/png")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult // cancelled
        try {
            QRCodeExport.save(context, uri, campsiteId, campsiteName)
            Toast.makeText(context, "Saved $fileName", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Could not save the QR code", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = modifier.fillMaxWidth().testTag("campsiteQRSection"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            "QR code",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            "Entrants can scan this code to open your campsite and join its lotteries.",
            modifier = Modifier.fillMaxWidth()
        )
        QRCodeGenerator(campsiteId)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StarlitOutlinedButton(
                onClick = { saveLauncher.launch(fileName) },
                modifier = Modifier.testTag("saveQRButton")
            ) { Text("Save") }
            StarlitOutlinedButton(
                onClick = {
                    try {
                        val share = QRCodeExport.shareIntent(context, campsiteId, campsiteName)
                        context.startActivity(Intent.createChooser(share, "Share QR code"))
                    } catch (e: Exception) {
                        Toast.makeText(context, "Could not share the QR code", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.testTag("shareQRButton")
            ) { Text("Share") }
        }
    }
}

/** Preview of [QRCodeGenerator]. */
@Preview
@Composable
fun QRGeneratorPreview() {
    QRCodeGenerator("1tboZkTDSQ7B1G6AwPPj")
}