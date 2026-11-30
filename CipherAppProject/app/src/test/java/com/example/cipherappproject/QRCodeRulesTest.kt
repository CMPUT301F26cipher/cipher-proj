package com.example.cipherappproject

/*
--------------------------------------------------------------------------------------
Program Name: QRCodeRulesTest.kt
Date Written: 2026-11-29
Author: Nethmini Mackenzy
Purpose: Unit tests for the QR code rules
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-29  Nethmini  1.01     Built
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

import com.example.cipherappproject.qrscanner.QRCodeExport
import com.example.cipherappproject.qrscanner.QRCodeScanner
import com.example.cipherappproject.qrscanner.QRScanResult
import com.example.cipherappproject.ui.qrcodes.scanMessage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Tests which QR codes can be a campsite, the messages after a scan, and the saved file's name.
 */
class QRCodeRulesTest {

    /** Firestore ids are accepted, with spaces around them removed. */
    @Test
    fun campsiteIdsAreAccepted() {
        assertEquals("1tboZkTDSQ7B1G6AwPPj", QRCodeScanner.campsiteIdFrom("1tboZkTDSQ7B1G6AwPPj"))
        assertEquals("test-1_a", QRCodeScanner.campsiteIdFrom(" test-1_a\n"))
    }

    /** Anything that isn't an id is rejected, most of these crash a Firestore lookup. */
    @Test
    fun otherQRCodesAreRejected() {
        listOf(
            "", "   ", "https://example.com", "https://example.com/menu", "a/b", "a/b/c", "/", "//",
            ".", "..", "__name__", "WIFI:S:net;;", "two words", "café", "a".repeat(129)
        ).forEach { assertNull("'$it' should be rejected", QRCodeScanner.campsiteIdFrom(it)) }
    }

    @Test
    fun everyResultExceptValidHasAMessage() {
        assertNull(scanMessage(QRScanResult.VALID))
        val messages = QRScanResult.entries.filter { it != QRScanResult.VALID }.map { scanMessage(it) }
        messages.forEach { assertNotNull(it) }
        assertEquals(messages.size, messages.toSet().size)
    }

    @Test
    fun fileNameIsSafe() {
        assertEquals("Pine_Lake_QR.png", QRCodeExport.fileName("Pine Lake"))
        assertEquals("a_b_c_QR.png", QRCodeExport.fileName(" ../a/b:c? "))
        assertEquals("campsite_QR.png", QRCodeExport.fileName("???"))
        assertEquals("campsite_QR.png", QRCodeExport.fileName(""))
        assertEquals("a".repeat(50) + "_QR.png", QRCodeExport.fileName("a".repeat(200)))
    }
}
