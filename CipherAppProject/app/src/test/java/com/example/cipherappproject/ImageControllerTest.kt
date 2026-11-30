package com.example.cipherappproject

/*
--------------------------------------------------------------------------------------
Program Name: ImageControllerTest.kt
Date Written: 2026-11-29
Author: Nethmini Mackenzy
Purpose: Unit tests for ImageController
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-29  Nethmini  1.01     Built
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

import com.example.cipherappproject.database.enums.CampsiteStatus
import com.example.cipherappproject.database.enums.ProfileStatus
import com.example.cipherappproject.database.models.Campsite
import com.example.cipherappproject.database.models.Profile
import com.example.cipherappproject.image.ImageController
import com.example.cipherappproject.image.ImageOwnerType
import com.example.cipherappproject.ui.campsite.CampsiteFormState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tests which images are shown, the admin image list, and which campsite image is saved.
 */
class ImageControllerTest {
    private val url = "https://res.cloudinary.com/demo/image/upload/a.jpg"

    /** Only uploaded images are shown, not blank or old local paths. */
    @Test
    fun onlyUrlsAreImages() {
        assertTrue(ImageController.isImageUrl(url))
        assertFalse(ImageController.isImageUrl(""))
        assertFalse(ImageController.isImageUrl("test/profile3.jpg"))
    }

    /** Images are shrunk while decoding but never below the maximum side. */
    @Test
    fun sampleSizeStaysAboveMaxSide() {
        assertEquals(1, ImageController.sampleSize(800, 600, 1600))
        assertEquals(1, ImageController.sampleSize(3000, 2000, 1600))
        assertEquals(2, ImageController.sampleSize(4000, 3000, 1600))
        assertEquals(4, ImageController.sampleSize(3000, 8000, 1600))
    }

    /** Profile and campsite images are listed by name, without items that have no image. */
    @Test
    fun uploadedImagesListsBothTypes() {
        val images = ImageController.uploadedImages(
            listOf(
                Profile(profileId = "p1", name = "zoe", imageProfilePath = url),
                Profile(profileId = "p2", name = "No Image"),
                Profile(profileId = "p3", name = "Old", imageProfilePath = "test/profile1.jpg")
            ),
            listOf(Campsite(campsiteId = "c1", campsiteName = "Alpine", imagePath = url))
        )
        assertEquals(listOf("c1", "p1"), images.map { it.ownerId })
        assertEquals(listOf(ImageOwnerType.CAMPSITE, ImageOwnerType.PROFILE), images.map { it.type })
    }

    /** Deleted profiles and campsites are still listed, marked as deleted. */
    @Test
    fun uploadedImagesMarksDeleted() {
        val images = ImageController.uploadedImages(
            listOf(Profile(profileId = "p1", name = "A", imageProfilePath = url, status = ProfileStatus.DELETED.name)),
            listOf(Campsite(campsiteId = "c1", campsiteName = "B", imagePath = url, status = CampsiteStatus.INACTIVE.name))
        )
        assertEquals(listOf(true, true), images.map { it.isDeleted })
    }

    /** An untouched form keeps the saved image, even if an admin removed it meanwhile. */
    @Test
    fun untouchedFormKeepsSavedImage() {
        val state = CampsiteFormState(Campsite(imagePath = url))
        assertEquals(url, state.imagePathToSave(url))
        assertEquals("", state.imagePathToSave(""))
    }

    /** Removing the image in the form clears it. */
    @Test
    fun removedImageIsCleared() {
        val state = CampsiteFormState(Campsite(imagePath = url))
        state.removeImage()
        assertEquals("", state.imagePathToSave(url))
    }
}
