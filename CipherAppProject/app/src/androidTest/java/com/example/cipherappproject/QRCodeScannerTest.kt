package com.example.cipherappproject

import com.example.cipherappproject.database.provider.RepositoryDatabase
import com.example.cipherappproject.qrscanner.QRCodeScanner
import junit.framework.TestCase
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertNotNull
import junit.framework.TestCase.assertTrue
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

class QRCodeScannerTest {

    /* Used OpenAI ChatGPT Think to help understand the strcuture of DatabaseUnitTest.kt and adapted
    it's callback-awaiting approach and format,2026-11-29
     */

    private val controller = QRCodeScanner()

    @Test
    fun generateQRCodeReturnsABitmap() {
        // Arrange

        val campsiteID = "1tboZkTDSQ7B1G6AwPPj"

        // Act
        val result = controller.generateQR(campsiteID)

        // Assert
        assertNotNull("generated QR code returns a bitmap",result)
    }

    @Test
    fun validQRReturnsTrueForExistingCampsite() {
        val campsiteID = "1tboZkTDSQ7B1G6AwPPj"

        val result = awaitCallback<Boolean> { callback ->
            controller.validQR(campsiteID, callback)
        }

        assertTrue("valid campsite results in valid qr code", result)
    }

    @Test
    fun invalidQRReturnsFalseForNonExistingCampsite() {
        val nonExistingCampsiteID = "spongebobsquarepants"
        val result = awaitCallback<Boolean> { callback ->
            controller.validQR(nonExistingCampsiteID, callback)
        }

        assertFalse("invalid campsite results in invalid qr code", result)
    }

    @Test
    fun invalidQRReturnsFalseForEmptyString() {
        val nonExistingCampsiteID = ""
        val result = awaitCallback<Boolean> { callback ->
            controller.validQR(nonExistingCampsiteID, callback)
        }

        assertFalse("empty string results in invalid qr code", result)
    }

    /* taken from DatabaseUnitTest and adapted */
    private fun <T> awaitCallback(
        register: ((T) -> Unit) -> Unit
    ): T {

        // start with count 1 and the test wait until it reaches 0
        val latch = CountDownLatch(1)

        // get the object or id of result --> T is a generic type
        val result = AtomicReference<T>()


        // register takes the callback
        register { value ->
            result.set(value) // store whatever  firebase returns
            latch.countDown() // decreases from 1 to 0
        }

        // wait until either: 1. countDown = 0 or 2. pass 100 seconds
        check(latch.await(100, TimeUnit.SECONDS)) {
            "Firebase callback timed out"
        }

        // get and return the value of result
        return result.get()
    }

}