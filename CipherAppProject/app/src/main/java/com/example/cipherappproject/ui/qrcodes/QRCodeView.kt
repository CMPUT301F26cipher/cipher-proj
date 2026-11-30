package com.example.cipherappproject.ui.qrcodes

import com.example.cipherappproject.ui.components.StarlitButton
import com.example.cipherappproject.ui.components.StarlitSpinner
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.cipherappproject.qrscanner.PortraitCaptureActivity
import com.example.cipherappproject.qrscanner.QRCodeScanner
import com.example.cipherappproject.qrscanner.QRScanResult
import com.google.zxing.client.android.Intents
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
2026-11-29  Nethmini   1.02     Opens the campsite, messages, design from Figma
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

/*
 * Used OpenAI ChatGPT Think, for guidance on integrating the ZXing scanner with Jetpack Compose and
 * connecting scanned QR contents to the controller, 2026-11-28
 */

/** Message shown after a scan, null if the campsite opens instead. */
fun scanMessage(result: QRScanResult): String? = when (result) {
    QRScanResult.VALID -> null
    QRScanResult.INVALID -> "This is not a campsite QR code."
    QRScanResult.UNAVAILABLE -> "This campsite is no longer available."
    QRScanResult.FAILED -> "Could not look up the campsite. Check your internet connection and try again."
}

/**
 * Scan screen (US 01.12.01). Opens the camera and checks the scanned QR code.
 *
 * @param onCampsiteFound called with the campsite's id if the QR code is a campsite's
 */
@Composable
fun QRCodeView(onCampsiteFound: (String) -> Unit) {
    val controller = remember { QRCodeScanner() }
    val currentOnCampsiteFound by rememberUpdatedState(onCampsiteFound)
    var message by rememberSaveable { mutableStateOf<String?>(null) }
    var checking by remember { mutableStateOf(false) }

    // the lookup can finish after leaving the screen
    val screen = remember { object { var open = true } }
    DisposableEffect(Unit) {
        screen.open = true
        onDispose { screen.open = false }
    }

    val scannerLauncher = rememberLauncherForActivityResult(
        contract = ScanContract()
    ) { result ->
        val qrContent = result.contents
        if (qrContent != null) {
            checking = true
            message = null
            controller.validQR(qrContent) { scanResult ->
                checking = false
                val campsiteId = QRCodeScanner.campsiteIdFrom(qrContent)
                if (scanResult == QRScanResult.VALID && campsiteId != null) {
                    // nav to valid campsite
                    if (screen.open) currentOnCampsiteFound(campsiteId)
                } else {
                    message = scanMessage(scanResult)
                }
            }
        } else if (result.originalIntent?.hasExtra(Intents.Scan.MISSING_CAMERA_PERMISSION) == true) {
            message = "Camera access is needed to scan. You can allow it in your phone's settings."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("qrScanView"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(text = "Scan QR Code", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = "Scan a campsite's QR code to open its page.",
            textAlign = TextAlign.Center
        )

        ScanFrame()

        // camera button
        StarlitButton(
            enabled = !checking,
            onClick = {
                message = null

                // config scanner
                val options = ScanOptions().apply {
                    setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                    setPrompt("Scan QR")
                    setBeepEnabled(true)
                    setCaptureActivity(PortraitCaptureActivity::class.java)
                    setOrientationLocked(false) // set in the manifest
                    // own message is shown instead
                    addExtra(Intents.Scan.SHOW_MISSING_CAMERA_PERMISSION_DIALOG, false)
                }

                //launch scanner
                scannerLauncher.launch(options)
            },
            modifier = Modifier.fillMaxWidth().testTag("scanQRButton")
        ) {
            Icon(Icons.Default.QrCodeScanner, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Scan QR Code")
        }

        if (checking) {
            StarlitSpinner(modifier = Modifier.testTag("scanChecking"))
        }

        message?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("scanMessage")
            )
        }
    }
}

/** QR icon inside four corner lines. */
@Composable
private fun ScanFrame() {
    val color = MaterialTheme.colorScheme.primary

    Box(contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(240.dp)) {
            val length = 36.dp.toPx()
            for (x in listOf(0f, size.width)) {
                for (y in listOf(0f, size.height)) {
                    val inX = if (x == 0f) length else x - length
                    val inY = if (y == 0f) length else y - length
                    drawLine(color, Offset(x, y), Offset(inX, y), 3.dp.toPx(), StrokeCap.Round)
                    drawLine(color, Offset(x, y), Offset(x, inY), 3.dp.toPx(), StrokeCap.Round)
                }
            }
        }
        Icon(
            Icons.Default.QrCode2,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(180.dp)
        )
    }
}

/** Preview of [QRCodeView]. */
@Preview
@Composable
fun QRPreview() {
    QRCodeView(onCampsiteFound = {})
}
