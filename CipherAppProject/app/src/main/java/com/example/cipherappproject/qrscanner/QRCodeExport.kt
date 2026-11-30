package com.example.cipherappproject.qrscanner

/*
--------------------------------------------------------------------------------------
Program Name: QRCodeExport.kt
Date Written: November 29, 2026
Author: Nethmini Mackenzy
Purpose: Makes the QR code image an owner can save or share for posters
US: 02.02.01
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-29  Nethmini   1.01     Built
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import android.text.TextPaint
import android.text.TextUtils
import androidx.core.content.FileProvider
import java.io.File
import java.io.IOException

/** Saves a campsite's QR code, with its name underneath, as an image on the device. */
object QRCodeExport {
    private const val QR_SIZE = 1000
    private const val NAME_HEIGHT = 140
    private const val FOLDER = "qr_codes"

    /** The campsite's QR code with its name underneath. */
    fun buildImage(campsiteId: String, campsiteName: String): Bitmap {
        val qr = QRCodeScanner().generateQR(campsiteId, QR_SIZE)
        val image = Bitmap.createBitmap(QR_SIZE, QR_SIZE + NAME_HEIGHT, Bitmap.Config.ARGB_8888)
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 56f
            textAlign = Paint.Align.CENTER
        }
        val name = TextUtils.ellipsize(campsiteName, paint, QR_SIZE * 0.9f, TextUtils.TruncateAt.END)
        Canvas(image).apply {
            drawColor(Color.WHITE)
            drawBitmap(qr, 0f, 0f, null)
            drawText(name.toString(), QR_SIZE / 2f, QR_SIZE + NAME_HEIGHT / 3f, paint)
        }
        return image
    }

    /** File name made from the campsite's name, e.g. "Pine Lake" becomes "Pine_Lake_QR.png". */
    fun fileName(campsiteName: String): String {
        val name = campsiteName.trim()
            .replace(Regex("[^\\p{L}\\p{N}]+"), "_")
            .trim('_')
            .take(50)
        return "${name.ifBlank { "campsite" }}_QR.png"
    }

    /** Writes the image as a PNG to the place the owner picked. */
    fun save(context: Context, uri: Uri, campsiteId: String, campsiteName: String) {
        val stream = context.contentResolver.openOutputStream(uri) ?: throw IOException("Cannot open $uri")
        stream.use { write(it, campsiteId, campsiteName) }
    }

    /** Intent that shares the image with another app. */
    fun shareIntent(context: Context, campsiteId: String, campsiteName: String): Intent {
        val folder = File(context.cacheDir, "$FOLDER/$campsiteId").apply { mkdirs() }
        val file = File(folder, fileName(campsiteName))
        file.outputStream().use { write(it, campsiteId, campsiteName) }

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        return Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            // needed for the share sheet's preview
            clipData = ClipData.newRawUri(null, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    /**
     * Writes the campsite's QR image to a stream as a PNG.
     *
     * @param stream where the image is written
     * @param campsiteId the ID the QR code holds
     * @param campsiteName the name printed under the code
     * @throws IOException if the image can't be written
     */
    private fun write(stream: java.io.OutputStream, campsiteId: String, campsiteName: String) {
        if (!buildImage(campsiteId, campsiteName).compress(Bitmap.CompressFormat.PNG, 100, stream)) {
            throw IOException("Could not write the QR code")
        }
    }
}
