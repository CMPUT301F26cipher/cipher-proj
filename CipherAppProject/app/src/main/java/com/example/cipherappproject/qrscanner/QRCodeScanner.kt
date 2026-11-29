package com.example.cipherappproject.qrscanner

import coil3.Bitmap
import com.example.cipherappproject.database.provider.RepositoryDatabase
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.journeyapps.barcodescanner.BarcodeEncoder

/*
--------------------------------------------------------------------------------------
Program Name: QRCodeView.kt
Date Written: November 28, 2026
Author: Shira Li
Purpose: For managing the logic behind QR codes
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
 * Used OpenAI ChatGPT Think, for guidance on validating scanned campsite IDs through the campsite
 * repository and understanding QR code generation using the ZXing library, 2026-11-28
 */

class QRCodeScanner {
    private val campsiteRepo get() = RepositoryDatabase.campsiteRepository

    /**
     * checks whether the qr contents matches an existing campsite id
     *
     * @param qrContent
     * @param onResult
     */
    fun validQR(
        qrContent: String,
        onResult: (Boolean) -> Unit
    ) {
        campsiteRepo.getCampsiteById(qrContent) { result ->
            result.onSuccess { onResult(true) }
                .onFailure { onResult(false) }
        }
    }

    /**
     * genereates a QR code using ZXing library
     *
     * @param campsiteID campsite firebase id
     */
    fun generateQR(campsiteID: String): Bitmap {
        val bitMatrix = MultiFormatWriter().encode(
            campsiteID,
            BarcodeFormat.QR_CODE,
            400,
            400
        )

        return BarcodeEncoder().createBitmap(bitMatrix)
    }

}