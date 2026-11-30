package com.example.cipherappproject

/*
--------------------------------------------------------------------------------------
Program Name: ImageFlowTest.kt
Date Written: 2026-11-29
Author: Nethmini Mackenzy
Purpose: UI tests for the image features
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-29  Nethmini  1.01     Built
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.cipherappproject.database.enums.ProfileRole
import com.example.cipherappproject.database.models.Campsite
import com.example.cipherappproject.database.models.Profile
import com.example.cipherappproject.database.provider.RepositoryDatabase
import com.example.cipherappproject.ui.admin.AdminImageListView
import com.example.cipherappproject.ui.campsite.EditCampsiteView
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI tests for images (US 01.08.02, 02.01.02, 03.03.01, 03.06.01). Seeds image URLs instead of
 * uploading, so nothing is added to Cloudinary.
 */
@RunWith(AndroidJUnit4::class)
class ImageFlowTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var seeder: AdminTestSeeder
    private lateinit var profile: Profile
    private lateinit var campsite: Campsite
    private val url = "https://example.com/image.jpg"

    private val profiles = RepositoryDatabase.profileRepository
    private val campsites = RepositoryDatabase.campsiteRepository

    @Before
    fun setUp() {
        seeder = AdminTestSeeder(composeRule)
        profile = seeder.profile("0000 Image ${seeder.token}", ProfileRole.ENTRANT, imagePath = url)
        campsite = seeder.campsite("0000 Image ${seeder.token}", imagePath = url)
    }

    @After
    fun cleanUp() = seeder.cleanUp()

    private fun profileImage() = profiles.getProfileFromListById(profile.profileId)?.imageProfilePath
    private fun campsiteImage() = campsites.getCampsiteFromListById(campsite.campsiteId)?.imagePath

    private fun scrollToImage(id: String) =
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("adminImage_$id"))

    /** A profile without an image can only add one. */
    @Test
    fun settings_withoutImage_hasNoRemove() {
        val plain = seeder.profile("Plain ${seeder.token}", ProfileRole.ENTRANT)
        composeRule.setContent { ProfileSettingsView(plain.profileId) }
        composeRule.onNodeWithText("Add photo").assertExists()
        composeRule.onNodeWithTag("removeProfileImage").assertDoesNotExist()
    }

    /** Removing the profile image asks first and only clears the image. */
    @Test
    fun settings_removeImage() {
        composeRule.setContent { ProfileSettingsView(profile.profileId) }
        composeRule.onNodeWithText("Change photo").assertExists()
        composeRule.onNodeWithTag("removeProfileImage").performClick()
        composeRule.onNodeWithTag("confirmRemoveProfileImage").performClick()

        composeRule.waitUntil(15_000) { profileImage() == "" }
        assertEquals(profile.name, profiles.getProfileFromListById(profile.profileId)?.name)
        composeRule.onNodeWithText("Add photo").assertExists()
    }

    /** Saving other campsite details keeps the image. */
    @Test
    fun editCampsite_keepsImage() {
        var saved = false
        composeRule.setContent {
            EditCampsiteView(campsite.campsiteId, campsite.ownerId, onSaveSuccess = { saved = true })
        }
        composeRule.onNodeWithTag("saveCampsiteButton").performScrollTo().performClick()
        composeRule.waitUntil(15_000) { saved }
        assertEquals(url, campsiteImage())
    }

    /** An owner can remove the campsite's image. */
    @Test
    fun editCampsite_removeImage() {
        composeRule.setContent { EditCampsiteView(campsite.campsiteId, campsite.ownerId, onSaveSuccess = {}) }
        composeRule.onNodeWithTag("removeCampsiteImage").performScrollTo().performClick()
        composeRule.onNodeWithText("Add image").assertExists()
        composeRule.onNodeWithTag("saveCampsiteButton").performScrollTo().performClick()
        composeRule.waitUntil(15_000) { campsiteImage() == "" }
    }

    /** The admin sees both images and the filters narrow them. */
    @Test
    fun admin_browsesAndFilters() {
        composeRule.setContent { AdminImageListView() }
        scrollToImage(profile.profileId)
        scrollToImage(campsite.campsiteId)
        composeRule.onNodeWithTag("adminImageFilter:PROFILE").performClick()
        scrollToImage(profile.profileId)
        composeRule.onNodeWithTag("adminImage_${campsite.campsiteId}").assertDoesNotExist()
        composeRule.onNodeWithTag("adminImageFilter:CAMPSITE").performClick()
        scrollToImage(campsite.campsiteId)
        composeRule.onNodeWithTag("adminImage_${profile.profileId}").assertDoesNotExist()
    }

    /** Cancelling keeps the image, confirming removes it. */
    @Test
    fun admin_removesProfileImage() {
        composeRule.setContent { AdminImageListView() }
        scrollToImage(profile.profileId)
        composeRule.onNodeWithTag("removeImage_${profile.profileId}").performClick()
        composeRule.onNodeWithTag("cancelPolicyDelete").performClick()
        assertEquals(url, profileImage())

        composeRule.onNodeWithTag("removeImage_${profile.profileId}").performClick()
        composeRule.onNodeWithTag("confirmPolicyDelete").performClick()
        composeRule.waitUntil(15_000) { profileImage() == "" }
        composeRule.onNodeWithTag("adminImage_${profile.profileId}").assertDoesNotExist()
    }

    /** The admin removes a campsite's image, the campsite stays. */
    @Test
    fun admin_removesCampsiteImage() {
        composeRule.setContent { AdminImageListView() }
        scrollToImage(campsite.campsiteId)
        composeRule.onNodeWithTag("removeImage_${campsite.campsiteId}").performClick()
        composeRule.onNodeWithTag("confirmPolicyDelete").performClick()
        composeRule.waitUntil(15_000) { campsiteImage() == "" }
        assertEquals(campsite.status, campsites.getCampsiteFromListById(campsite.campsiteId)?.status)
    }
}
