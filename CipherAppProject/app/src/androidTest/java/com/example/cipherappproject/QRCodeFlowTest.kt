package com.example.cipherappproject

/*
--------------------------------------------------------------------------------------
Program Name: QRCodeFlowTest.kt
Date Written: 2026-11-29
Author: Nethmini Mackenzy
Purpose: UI tests for the QR code features
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-29  Nethmini  1.01     Built
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.core.app.ActivityOptionsCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.cipherappproject.database.enums.CampsiteStatus
import com.example.cipherappproject.database.enums.ProfileRole
import com.example.cipherappproject.database.provider.RepositoryDatabase
import com.example.cipherappproject.qrscanner.PortraitCaptureActivity
import com.example.cipherappproject.qrscanner.QRCodeExport
import com.example.cipherappproject.qrscanner.QRScanResult
import com.example.cipherappproject.ui.campsite.CampsiteDetailView
import com.example.cipherappproject.ui.campsite.EntrantCampsiteView
import com.example.cipherappproject.ui.campsite.OwnerCampsiteView
import com.example.cipherappproject.ui.qrcodes.QRCodeView
import com.example.cipherappproject.ui.qrcodes.scanMessage
import com.google.android.gms.tasks.Tasks
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.google.zxing.client.android.Intents
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * UI tests for scanning a campsite's QR code (US 01.12.01) and the owner's QR code (US 02.02.01).
 * The camera is replaced by a fake scanner that returns what each test asks for.
 */
@RunWith(AndroidJUnit4::class)
class QRCodeFlowTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private lateinit var seeder: AdminTestSeeder
    private var found: String? = null

    /** what the fake scanner or file picker returns */
    private var resultCode = Activity.RESULT_OK
    private var resultIntent: Intent? = null
    private var launched: Intent? = null

    private val registryOwner = object : ActivityResultRegistryOwner {
        override val activityResultRegistry = object : ActivityResultRegistry() {
            override fun <I, O> onLaunch(
                requestCode: Int, contract: ActivityResultContract<I, O>, input: I, options: ActivityOptionsCompat?
            ) {
                launched = contract.createIntent(context, input)
                dispatchResult(requestCode, resultCode, resultIntent)
            }
        }
    }

    @Before
    fun setUp() {
        seeder = AdminTestSeeder(composeRule)
    }

    @After
    fun cleanUp() = seeder.cleanUp()

    private fun show(content: @Composable () -> Unit) = composeRule.setContent {
        CompositionLocalProvider(LocalActivityResultRegistryOwner provides registryOwner) { content() }
    }

    private fun showScanner() = show { QRCodeView(onCampsiteFound = { found = it }) }

    private fun scan(content: String) {
        resultCode = Activity.RESULT_OK
        resultIntent = Intent().putExtra(Intents.Scan.RESULT, content)
        composeRule.onNodeWithTag("scanQRButton").performClick()
    }

    private fun assertMessage(result: QRScanResult) {
        composeRule.waitUntil(15_000) {
            composeRule.onAllNodesWithTag("scanMessage").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("scanMessage").assertTextEquals(scanMessage(result)!!)
        composeRule.onNodeWithTag("scanQRButton").assertIsEnabled()
        assertNull(found)
    }

    // ---------- scanning (01.12.01) ----------

    @Test
    fun scan_usesThePortraitScanner() {
        showScanner()
        scan("https://example.com")
        assertEquals(PortraitCaptureActivity::class.java.name, launched?.component?.className)
    }

    @Test
    fun scan_campsiteQR_reportsTheCampsite() {
        val campsite = seeder.campsite("QR ${seeder.token}")
        showScanner()
        scan(campsite.campsiteId)
        composeRule.waitUntil(15_000) { found == campsite.campsiteId }
        composeRule.onNodeWithTag("scanMessage").assertDoesNotExist()
    }

    @Test
    fun scan_websiteQR_showsInvalid() {
        showScanner()
        scan("https://example.com/menu")
        assertMessage(QRScanResult.INVALID)
    }

    @Test
    fun scan_unknownCampsite_showsInvalid() {
        showScanner()
        scan(seeder.newId())
        assertMessage(QRScanResult.INVALID)
    }

    @Test
    fun scan_deletedCampsite_showsUnavailable() {
        val campsite = seeder.campsite("QR ${seeder.token}", status = CampsiteStatus.INACTIVE)
        showScanner()
        scan(campsite.campsiteId)
        assertMessage(QRScanResult.UNAVAILABLE)
    }

    @Test
    fun scan_cancelled_showsNothing() {
        showScanner()
        resultCode = Activity.RESULT_CANCELED
        composeRule.onNodeWithTag("scanQRButton").performClick()
        composeRule.onNodeWithTag("scanMessage").assertDoesNotExist()
        assertNull(found)
    }

    @Test
    fun scan_withoutCameraPermission_showsMessage() {
        showScanner()
        resultCode = Activity.RESULT_CANCELED
        resultIntent = Intent().putExtra(Intents.Scan.MISSING_CAMERA_PERMISSION, true)
        composeRule.onNodeWithTag("scanQRButton").performClick()
        composeRule.onNodeWithTag("scanMessage").assertIsDisplayed()
        // the scanner's own dialog blames the camera
        assertEquals(false, launched?.getBooleanExtra(Intents.Scan.SHOW_MISSING_CAMERA_PERMISSION_DIALOG, true))
    }

    @Test
    fun scan_again_replacesTheMessage() {
        val campsite = seeder.campsite("QR ${seeder.token}")
        showScanner()
        scan("https://example.com")
        assertMessage(QRScanResult.INVALID)
        scan(campsite.campsiteId)
        composeRule.waitUntil(15_000) { found == campsite.campsiteId }
        composeRule.onNodeWithTag("scanMessage").assertDoesNotExist()
    }

    @Test
    fun scan_leavingTheScreen_doesNotOpenTheCampsite() {
        val campsite = seeder.campsite("QR ${seeder.token}")
        var open by mutableStateOf(true)
        show { if (open) QRCodeView(onCampsiteFound = { found = it }) }
        // leave before the lookup finishes
        composeRule.mainClock.autoAdvance = false
        scan(campsite.campsiteId)
        composeRule.runOnUiThread { open = false }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()
        Thread.sleep(3_000)
        assertNull(found)
    }

    /** Scan, see the campsite, join its lottery. Same routes as CampsiteApp. */
    @Test
    fun scan_thenJoinTheWaitlist() {
        val entrant = seeder.profile("Entrant ${seeder.token}", ProfileRole.ENTRANT)
        val campsite = seeder.campsite("QR ${seeder.token}")
        val lottery = seeder.lottery("test-owner", listOf(campsite.campsiteId))
        show {
            val nav = rememberNavController()
            NavHost(nav, startDestination = AppRoutes.SCAN_QR) {
                composable(AppRoutes.SCAN_QR) {
                    QRCodeView(onCampsiteFound = {
                        nav.navigate(AppRoutes.campsite(it)) { launchSingleTop = true }
                    })
                }
                composable(AppRoutes.CAMPSITE) { entry ->
                    EntrantCampsiteView(entry.arguments?.getString("campsiteId") ?: "", entrant.profileId)
                }
            }
        }
        scan(campsite.campsiteId)
        composeRule.waitUntil(15_000) {
            composeRule.onAllNodesWithTag("joinWaitlistButton").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("joinWaitlistButton").performScrollTo().performClick()

        val entries = RepositoryDatabase.lotteryEntryRepository
        composeRule.waitUntil(15_000) {
            entries.getLotteryEntryFromListByLotteryIdAndUserId(lottery.lotteryId, entrant.profileId) != null
        }
        val entry = entries.getLotteryEntryFromListByLotteryIdAndUserId(lottery.lotteryId, entrant.profileId)!!
        Tasks.await(
            Firebase.firestore.collection("lotteries").document(lottery.lotteryId)
                .collection("entries").document(entry.lotteryEntryId).delete(),
            15, TimeUnit.SECONDS
        )
    }

    @Test
    fun deletedCampsite_isNotShownToEntrants() {
        val campsite = seeder.campsite("QR ${seeder.token}", status = CampsiteStatus.INACTIVE)
        show { EntrantCampsiteView(campsite.campsiteId, "test-entrant") }
        composeRule.onNodeWithTag("entrantCampsiteView").assertDoesNotExist()
    }

    // ---------- owner's QR code (02.02.01) ----------

    @Test
    fun owner_seesQRCodeWithSaveAndShare() {
        val campsite = seeder.campsite("QR ${seeder.token}", ownerId = "test-owner")
        show { OwnerCampsiteView(campsite.campsiteId, "test-owner", onEditClick = {}) }
        listOf("campsiteQRCode", "saveQRButton", "shareQRButton").forEach {
            composeRule.onNodeWithTag(it).performScrollTo().assertIsDisplayed()
        }
    }

    @Test
    fun entrant_doesNotSeeTheQRCode() {
        val campsite = seeder.campsite("QR ${seeder.token}")
        show { CampsiteDetailView(campsite = campsite, isOwner = false, onEditClick = {}) }
        composeRule.onNodeWithTag("campsiteQRSection").assertDoesNotExist()
    }

    @Test
    fun save_writesAScannableImage() {
        val campsite = seeder.campsite("QR ${seeder.token}", ownerId = "test-owner")
        val file = File(context.cacheDir, "test_qr.png")
        resultIntent = Intent().setData(Uri.fromFile(file))
        show { OwnerCampsiteView(campsite.campsiteId, "test-owner", onEditClick = {}) }

        composeRule.onNodeWithTag("saveQRButton").performScrollTo().performClick()
        composeRule.waitForIdle()

        assertEquals("QR_${seeder.token}_QR.png", launched?.getStringExtra(Intent.EXTRA_TITLE))
        assertEquals(campsite.campsiteId, decodeQR(BitmapFactory.decodeFile(file.path)))
        file.delete()
    }

    @Test
    fun save_cancelled_doesNothing() {
        val campsite = seeder.campsite("QR ${seeder.token}", ownerId = "test-owner")
        resultCode = Activity.RESULT_CANCELED
        show { OwnerCampsiteView(campsite.campsiteId, "test-owner", onEditClick = {}) }
        composeRule.onNodeWithTag("saveQRButton").performScrollTo().performClick()
        composeRule.onNodeWithTag("campsiteQRCode").assertExists()
    }

    @Test
    fun share_givesAScannableImage() {
        val intent = QRCodeExport.shareIntent(context, "campsiteA", "Pine Lake")
        val uri = intent.clipData!!.getItemAt(0).uri

        assertEquals(Intent.ACTION_SEND, intent.action)
        assertEquals("image/png", intent.type)
        assertEquals("content", uri.scheme)
        assertTrue(intent.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
        val image = context.contentResolver.openInputStream(uri)!!.use { BitmapFactory.decodeStream(it) }
        assertEquals("campsiteA", decodeQR(image))
    }
}
