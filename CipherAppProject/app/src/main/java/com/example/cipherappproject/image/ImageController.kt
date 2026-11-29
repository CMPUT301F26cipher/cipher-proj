package com.example.cipherappproject.image

/*
--------------------------------------------------------------------------------------
Program Name: ImageController
Date Written: November 5, 2026
Author: Shira Li
Purpose: Handles the app's image uploading logic
US:
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-25  Shira      1.01     Added Skeleton Code
2026-11-27  Shira      1.02     Added
2026-11-28  Shira      1.02     Added exceptions
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

import android.net.Uri
import com.example.cipherappproject.database.models.UploadedImage
import com.example.cipherappproject.database.provider.RepositoryDatabase
import com.example.cipherappproject.database.repositories.ImageRepository

class ImageController{
    private val imageRepo get() = RepositoryDatabase.imageRepository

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
        imageRepo.uploadImage(imageUri, result)
    }

    fun getImageUri(publicID: String): String {
        return imageRepo.getImageUrl(publicID)
    }
}