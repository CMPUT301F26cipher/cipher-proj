package com.example.cipherappproject.qrscanner

import android.graphics.Bitmap
import com.example.cipherappproject.database.enums.CampsiteStatus
import com.example.cipherappproject.database.exceptions.NotFoundException
import com.example.cipherappproject.database.provider.RepositoryDatabase
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.journeyapps.barcodescanner.BarcodeEncoder

/*
--------------------------------------------------------------------------------------
Program Name: QRCodeScanner.kt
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
2026-11-29  Nethmini   1.02     Scan results instead of true/false, ignores other QR codes
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

/*
 * Used OpenAI ChatGPT Think, for guidance on validating scanned campsite IDs through the campsite
 * repository and understanding QR code generation using the ZXing library, 2026-11-28
 */

/** What a scanned QR code turned out to be. */
enum class QRScanResult {
    /** an existing campsite */
    VALID,

    /** not one of the app's QR codes, or the campsite does not exist */
    INVALID,

    /** the campsite was deleted */
    UNAVAILABLE,

    /** the campsite could not be looked up, e.g. no internet */
    FAILED
}

/** Generates campsite QR codes and checks what a scanned code contains. */
class QRCodeScanner {
    companion object {
        private const val MAX_ID_LENGTH = 128
        private val ID_FORMAT = Regex("[A-Za-z0-9_-]+")

        /**
         * The campsite id in a QR code, or null if it can't be one (a website, wifi code, ...).
         * Firestore crashes on ids with slashes, so those must not be looked up.
         */
        fun campsiteIdFrom(qrContent: String): String? {
            val id = qrContent.trim()
            val reserved = id.startsWith("__") && id.endsWith("__")
            return id.takeIf { it.length <= MAX_ID_LENGTH && ID_FORMAT.matches(it) && !reserved }
        }
    }

    private val campsiteRepo get() = RepositoryDatabase.campsiteRepository

    /**
     * checks whether the qr contents matches an existing campsite id
     *
     * @param qrContent text in the scanned QR code
     * @param onResult called with what the QR code is
     */
    fun validQR(
        qrContent: String,
        onResult: (QRScanResult) -> Unit
    ) {
        val campsiteId = campsiteIdFrom(qrContent)
        if (campsiteId == null) {
            onResult(QRScanResult.INVALID)
            return
        }

        campsiteRepo.getCampsiteById(campsiteId) { result ->
            onResult(
                result.fold(
                    onSuccess = {
                        if (it.status == CampsiteStatus.INACTIVE.name) QRScanResult.UNAVAILABLE
                        else QRScanResult.VALID
                    },
                    onFailure = {
                        if (it is NotFoundException) QRScanResult.INVALID else QRScanResult.FAILED
                    }
                )
            )
        }
    }

    /**
     * generates a QR code using ZXing library
     *
     * @param campsiteID campsite firebase id
     * @param size width and height in pixels
     */
    fun generateQR(campsiteID: String, size: Int = 400): Bitmap {
        val bitMatrix = MultiFormatWriter().encode(
            campsiteID,
            BarcodeFormat.QR_CODE,
            size,
            size
        )

        return BarcodeEncoder().createBitmap(bitMatrix)
    }

}