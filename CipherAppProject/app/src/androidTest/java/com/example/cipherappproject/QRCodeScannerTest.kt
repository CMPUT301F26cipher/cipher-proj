package com.example.cipherappproject

import android.graphics.Bitmap
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.cipherappproject.database.enums.CampsiteStatus
import com.example.cipherappproject.qrscanner.QRCodeExport
import com.example.cipherappproject.qrscanner.QRCodeScanner
import com.example.cipherappproject.qrscanner.QRScanResult
import com.google.android.gms.tasks.Tasks
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.google.zxing.BinaryBitmap
import com.google.zxing.MultiFormatReader
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

/** The text in a QR code image. */
fun decodeQR(image: Bitmap): String {
    val pixels = IntArray(image.width * image.height)
    image.getPixels(pixels, 0, image.width, 0, 0, image.width, image.height)
    val source = RGBLuminanceSource(image.width, image.height, pixels)
    return MultiFormatReader().decode(BinaryBitmap(HybridBinarizer(source))).text
}

class QRCodeScannerTest {

    /* Used OpenAI ChatGPT Think to help understand the strcuture of DatabaseUnitTest.kt and adapted
    it's callback-awaiting approach and format,2026-11-29
     */

    @get:Rule
    val composeRule = createComposeRule()

    private val controller = QRCodeScanner()
    private lateinit var seeder: AdminTestSeeder

    @Before
    fun setUp() {
        seeder = AdminTestSeeder(composeRule)
    }

    @After
    fun cleanUp() = seeder.cleanUp()

    private fun scan(content: String): QRScanResult = awaitCallback { callback ->
        controller.validQR(content, callback)
    }

    @Test
    fun generateQRCodeReturnsABitmapOfTheCampsiteId() {
        // Arrange
        val campsiteID = "1tboZkTDSQ7B1G6AwPPj"

        // Act
        val result = controller.generateQR(campsiteID)

        // Assert
        assertEquals("generated QR code scans as the campsite id", campsiteID, decodeQR(result))
    }

    @Test
    fun eachCampsiteHasADifferentQRCode() {
        assertFalse(controller.generateQR("campsiteA").sameAs(controller.generateQR("campsiteB")))
        assertTrue(controller.generateQR("campsiteA").sameAs(controller.generateQR("campsiteA")))
    }

    @Test
    fun generateQRCodeUsesTheGivenSize() {
        val result = controller.generateQR("campsiteA", 1000)
        assertEquals(1000, result.width)
        assertEquals(1000, result.height)
    }

    @Test
    fun existingCampsiteIsValid() {
        val campsite = seeder.campsite("QR ${seeder.token}")
        assertEquals(QRScanResult.VALID, scan(campsite.campsiteId))
    }

    @Test
    fun deletedCampsiteIsUnavailable() {
        val campsite = seeder.campsite("QR ${seeder.token}", status = CampsiteStatus.INACTIVE)
        assertEquals(QRScanResult.UNAVAILABLE, scan(campsite.campsiteId))
    }

    @Test
    fun nonExistingCampsiteIsInvalid() {
        assertEquals(QRScanResult.INVALID, scan("spongebobsquarepants"))
    }

    @Test
    fun emptyStringIsInvalid() {
        assertEquals(QRScanResult.INVALID, scan(""))
    }

    /** These used to crash the app. */
    @Test
    fun otherQRCodesAreInvalid() {
        listOf("https://example.com", "a/b", "a/b/c", "..", "__x__", "WIFI:S:net;;").forEach {
            assertEquals(it, QRScanResult.INVALID, scan(it))
        }
    }

    @Test
    fun noInternetIsNotInvalid() {
        val db = Firebase.firestore
        Tasks.await(db.disableNetwork(), 15, TimeUnit.SECONDS)
        try {
            assertEquals(QRScanResult.FAILED, scan(seeder.newId()))
        } finally {
            Tasks.await(db.enableNetwork(), 15, TimeUnit.SECONDS)
        }
    }

    @Test
    fun savedImageScansAsTheCampsite() {
        val longName = "A very long campsite name ".repeat(10)
        listOf("Pine Lake", "", longName).forEach {
            assertEquals("campsiteA", decodeQR(QRCodeExport.buildImage("campsiteA", it)))
        }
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