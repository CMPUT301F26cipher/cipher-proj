package com.example.cipherappproject.image

/*
--------------------------------------------------------------------------------------
Program Name: ImageController
Date Written: November 5, 2026
Author: Shira Li
Purpose: Handles the app's image uploading, saving and removing logic
US: 01.08.02, 02.01.02, 03.03.01, 03.06.01
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-25  Shira      1.01     Added Skeleton Code
2026-11-27  Shira      1.02     Added
2026-11-28  Shira      1.02     Added exceptions
2026-11-29  Nethmini   1.03     Added image integration code
--------------------------------------------------------------------------------------
Future Enhancements
Delete the file from Cloudinary when an image is removed (needs the API secret, so a server)
 */

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.cloudinary.android.MediaManager
import com.example.cipherappproject.database.enums.CampsiteStatus
import com.example.cipherappproject.database.enums.ProfileStatus
import com.example.cipherappproject.database.exceptions.ImageUploadException
import com.example.cipherappproject.database.exceptions.NotFoundException
import com.example.cipherappproject.database.models.Campsite
import com.example.cipherappproject.database.models.Profile
import com.example.cipherappproject.database.models.UploadedImage
import com.example.cipherappproject.database.provider.RepositoryDatabase
import java.io.File
import java.io.IOException
import java.util.UUID

/** What an uploaded image belongs to. */
enum class ImageOwnerType(val label: String) {
    PROFILE("Profile"),
    CAMPSITE("Campsite")
}

/**
 * An image shown on the admin Images screen.
 *
 * @property ownerId the profile id or campsite id the image belongs to
 * @property name the profile's or campsite's name
 * @property isDeleted true if the profile or campsite was already deleted
 */
data class AdminImage(
    val type: ImageOwnerType,
    val ownerId: String,
    val name: String,
    val url: String,
    val isDeleted: Boolean = false
)

/**
 * Uploads images to Cloudinary and saves their URL on profiles and campsites.
 * Removing an image clears the saved URL, the file itself stays in Cloudinary.
 */
class ImageController {
    companion object {
        private const val TAG = "ImageController"

        /** longest side of an uploaded image, in pixels */
        const val MAX_SIDE = 1600
        private const val JPEG_QUALITY = 85
        private const val UPLOAD_TIMEOUT_MS = 60_000L

        /** True for uploaded images. Blank and old local paths are not shown. */
        fun isImageUrl(path: String): Boolean = path.startsWith("https://")

        /** How much to shrink an image while decoding, always a power of 2 and never below [maxSide]. */
        fun sampleSize(width: Int, height: Int, maxSide: Int = MAX_SIDE): Int {
            var sample = 1
            while (maxOf(width, height) / (sample * 2) >= maxSide) sample *= 2
            return sample
        }

        /**
         * Every uploaded image, sorted by name. Includes deleted profiles and campsites, since
         * their images can still show up in past reservations and reviews.
         */
        fun uploadedImages(profiles: List<Profile>, campsites: List<Campsite>): List<AdminImage> {
            val profileImages = profiles.map {
                AdminImage(
                    ImageOwnerType.PROFILE, it.profileId, it.name.ifBlank { "Unnamed profile" },
                    it.imageProfilePath, it.status == ProfileStatus.DELETED.name
                )
            }
            val campsiteImages = campsites.map {
                AdminImage(
                    ImageOwnerType.CAMPSITE, it.campsiteId, it.campsiteName.ifBlank { "Unnamed campsite" },
                    it.imagePath, it.status == CampsiteStatus.INACTIVE.name
                )
            }
            return (profileImages + campsiteImages)
                .filter { isImageUrl(it.url) }
                .sortedBy { it.name.lowercase() }
        }
    }

    private val imageRepository get() = RepositoryDatabase.imageRepository
    private val profileRepository get() = RepositoryDatabase.profileRepository
    private val campsiteRepository get() = RepositoryDatabase.campsiteRepository
    private val mainHandler by lazy { Handler(Looper.getMainLooper()) }

    /**
     * uploads a single image to Cloudiary
     *
     * @ imageUri
     * @ result
     */
    fun uploadImage(
        imageUri: Uri,
        result: (Result<UploadedImage>) -> Unit
    ) {
        imageRepository.uploadImage(imageUri, result)
    }

    /**
     * @param publicID the image's public ID
     * @return the URL the image can be loaded from
     */
    fun getImageUri(publicID: String): String {
        return imageRepository.getImageUrl(publicID)
    }

    /**
     * Shrinks the picked image to a JPEG and uploads it.
     *
     * @param uri image picked from the device
     * @param onResult called on the main thread with the image's URL
     */
    fun uploadImage(context: Context, uri: Uri, onResult: (Result<String>) -> Unit) {
        val appContext = context.applicationContext
        imageRepository.initialize(appContext)

        Thread {
            val prepared = runCatching { prepareImage(appContext, uri) }
            mainHandler.post {
                prepared
                    .onSuccess { file -> uploadFile(file, onResult) }
                    .onFailure {
                        Log.e(TAG, "Could not read image", it)
                        onResult(Result.failure(ImageUploadException("This image could not be read. Try another one.")))
                    }
            }
        }.start()
    }

    /**
     * Uploads a file and deletes it afterwards, reporting once whether it uploaded in time.
     *
     * @param file the image file to upload
     * @param onResult called with the image's public ID, or the failure
     */
    private fun uploadFile(file: File, onResult: (Result<String>) -> Unit) {
        var finished = false

        fun finish(result: Result<String>) {
            if (finished) return
            finished = true
            mainHandler.removeCallbacksAndMessages(file)
            file.delete()
            onResult(result)
        }

        // offline uploads are rescheduled without a callback, so give up here
        mainHandler.postAtTime({
            if (!finished) {
                MediaManager.get().cancelAllRequests()
                finish(Result.failure(ImageUploadException("The upload took too long. Check your internet connection.")))
            }
        }, file, android.os.SystemClock.uptimeMillis() + UPLOAD_TIMEOUT_MS)

        uploadImage(Uri.fromFile(file)) { result ->
            result
                .onSuccess {
                    // useful for cleaning up cloudinary
                    Log.d(TAG, "Uploaded ${it.publicId}")
                    finish(Result.success(it.imageUrl))
                }
                .onFailure {
                    Log.e(TAG, "Upload failed", it)
                    finish(Result.failure(it))
                }
        }
    }

    /** Re-encoding also drops photo metadata, e.g. the GPS location. */
    private fun prepareImage(context: Context, uri: Uri): File {
        val resolver = context.contentResolver
        fun open() = resolver.openInputStream(uri) ?: throw IOException("Cannot open $uri")

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        open().use { BitmapFactory.decodeStream(it, null, bounds) }

        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight)
        }
        val decoded = open().use { BitmapFactory.decodeStream(it, null, options) }
            ?: throw IOException("Cannot decode $uri")
        val orientation = open().use {
            ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        }

        val scale = minOf(1f, MAX_SIDE.toFloat() / maxOf(decoded.width, decoded.height))
        val matrix = Matrix().apply {
            postScale(scale, scale)
            when (orientation) {
                ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> postScale(-1f, 1f)
                ExifInterface.ORIENTATION_ROTATE_180 -> postRotate(180f)
                ExifInterface.ORIENTATION_FLIP_VERTICAL -> postScale(1f, -1f)
                ExifInterface.ORIENTATION_TRANSPOSE -> { postRotate(90f); postScale(-1f, 1f) }
                ExifInterface.ORIENTATION_ROTATE_90 -> postRotate(90f)
                ExifInterface.ORIENTATION_TRANSVERSE -> { postRotate(270f); postScale(-1f, 1f) }
                ExifInterface.ORIENTATION_ROTATE_270 -> postRotate(270f)
            }
        }
        val turned = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
        // jpeg has no transparency, use a white background
        val flat = Bitmap.createBitmap(turned.width, turned.height, Bitmap.Config.ARGB_8888)
        android.graphics.Canvas(flat).apply {
            drawColor(android.graphics.Color.WHITE)
            drawBitmap(turned, 0f, 0f, null)
        }

        val file = File(context.cacheDir, "upload_${UUID.randomUUID()}.jpg")
        file.outputStream().use { flat.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, it) }
        return file
    }

    /**
     * Uploads an image and saves it as the profile's image (US 01.08.02).
     */
    fun changeProfileImage(context: Context, profileId: String, uri: Uri, onResult: (Result<Unit>) -> Unit) {
        uploadImage(context, uri) { result ->
            result
                .onSuccess { url -> saveProfileImage(profileId, url, onResult) }
                .onFailure { onResult(Result.failure(it)) }
        }
    }

    /** Removes the profile's image (US 01.08.02). */
    fun removeProfileImage(profileId: String, onResult: (Result<Unit>) -> Unit) =
        saveProfileImage(profileId, "", onResult)

    /**
     * Saves an uploaded image's URL as a profile's picture.
     *
     * @param profileId the ID of the profile to update
     * @param url the uploaded image's URL
     * @param onResult called with success, or the failure
     */
    private fun saveProfileImage(profileId: String, url: String, onResult: (Result<Unit>) -> Unit) {
        // newest version, so other changes made during the upload are kept
        val profile = profileRepository.getProfileFromListById(profileId)
        if (profile == null) {
            onResult(Result.failure(NotFoundException("Profile does not exist.")))
            return
        }
        profileRepository.updateProfile(profile.copy(imageProfilePath = url), onResult)
    }

    /**
     * Admin removes an uploaded image (US 03.03.01). Does nothing if it was replaced in the meantime.
     */
    fun removeImage(image: AdminImage, onResult: (Result<Unit>) -> Unit) {
        val changed = Result.failure<Unit>(NotFoundException("This image was already changed or removed."))
        when (image.type) {
            ImageOwnerType.PROFILE -> {
                val profile = profileRepository.getProfileFromListById(image.ownerId)
                if (profile?.imageProfilePath != image.url) onResult(changed)
                else profileRepository.updateProfile(profile.copy(imageProfilePath = ""), onResult)
            }
            ImageOwnerType.CAMPSITE -> {
                val campsite = campsiteRepository.getCampsiteFromListById(image.ownerId)
                if (campsite?.imagePath != image.url) onResult(changed)
                else campsiteRepository.updateCampsite(campsite.copy(imagePath = ""), onResult)
            }
        }
    }
}
