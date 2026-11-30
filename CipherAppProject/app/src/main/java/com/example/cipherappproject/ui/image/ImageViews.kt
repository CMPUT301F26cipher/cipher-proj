package com.example.cipherappproject.ui.image

/*
--------------------------------------------------------------------------------------
Program Name: ImageViews.kt
Date Written: November 29, 2026
Author: Nethmini Mackenzy
Purpose: Shared image components: profile and campsite images, image picker and image field
US: 01.08.02, 02.01.02
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-29  Nethmini   1.01     Built
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.cipherappproject.ui.components.CampsiteScene
import com.example.cipherappproject.ui.components.StarlitOutlinedButton
import com.example.cipherappproject.ui.components.StarlitTextButton
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.cipherappproject.image.ImageController

/**
 * Shows an image, or an icon if there is none or it can't be loaded.
 *
 * @param model image URL or picked Uri, null if there is no image
 */
@Composable
fun ImageOrIcon(
    model: Any?,
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.secondary
) {
    var failed by remember(model) { mutableStateOf(false) }
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        if (model == null || failed) {
            Icon(
                icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            AsyncImage(
                model = model,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                onError = { failed = true },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

/**
 * Round profile image.
 *
 * @param imagePath the profile's imageProfilePath
 */
@Composable
fun ProfileImage(
    imagePath: String,
    size: Dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = "Profile picture"
) {
    ImageOrIcon(
        model = imagePath.takeIf { ImageController.isImageUrl(it) },
        icon = Icons.Default.AccountCircle,
        contentDescription = contentDescription,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
    )
}

/**
 * Wide campsite image for cards and details. Nothing is shown if the campsite has no image.
 *
 * @param imagePath the campsite's imagePath
 */
@Composable
fun CampsiteBanner(
    imagePath: String,
    modifier: Modifier = Modifier,
    height: Dp = 180.dp,
    showPlaceholder: Boolean = true
) {
    if (!ImageController.isImageUrl(imagePath)) {
        if (showPlaceholder) CampsiteScene(modifier.fillMaxWidth().height(height * 0.55f))
        return
    }
    ImageOrIcon(
        model = imagePath,
        icon = Icons.Default.Image,
        contentDescription = "Campsite image",
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .testTag("campsiteImage")
    )
}

/**
 * Small square campsite image for rows.
 */
@Composable
fun CampsiteThumbnail(imagePath: String, modifier: Modifier = Modifier, size: Dp = 56.dp) {
    if (!ImageController.isImageUrl(imagePath)) {
        CampsiteScene(
            modifier
                .size(size)
                .clip(MaterialTheme.shapes.small)
                .testTag("campsiteThumbnail")
                .semantics { contentDescription = "Campsite image" }
        )
        return
    }
    ImageOrIcon(
        model = imagePath.takeIf { ImageController.isImageUrl(it) },
        icon = Icons.Default.Image,
        contentDescription = "Campsite image",
        modifier = modifier
            .size(size)
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .testTag("campsiteThumbnail")
    )
}

/**
 * Opens the device's photo picker.
 *
 * @param onPicked called with the picked image, not called if the user cancels
 * @return function that opens the picker
 */
@Composable
fun rememberImagePicker(onPicked: (Uri) -> Unit): () -> Unit {
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let(onPicked)
    }
    return { launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
}

/**
 * Campsite form's optional image: preview with add/change and remove buttons (US 02.01.02).
 *
 * @param imagePath saved image URL
 * @param pickedImage image picked but not uploaded yet, shown instead of the saved one
 */
@Composable
fun CampsiteImageField(
    imagePath: String,
    pickedImage: Uri?,
    onPicked: (Uri) -> Unit,
    onRemove: () -> Unit,
    enabled: Boolean
) {
    val openPicker = rememberImagePicker(onPicked)
    val model: Any? = pickedImage ?: imagePath.takeIf { ImageController.isImageUrl(it) }

    Column(modifier = Modifier.fillMaxWidth().testTag("campsiteImageField")) {
        Text("Image (optional)")
        if (model != null) {
            ImageOrIcon(
                model = model,
                icon = Icons.Default.Image,
                contentDescription = "Campsite image",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .testTag("campsiteImagePreview")
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StarlitOutlinedButton(
                onClick = openPicker,
                enabled = enabled,
                modifier = Modifier.testTag("pickCampsiteImage")
            ) {
                Text(if (model == null) "Add image" else "Change image")
            }
            if (model != null) {
                StarlitTextButton(
                    destructive = true,
                    onClick = onRemove,
                    enabled = enabled,
                    modifier = Modifier.testTag("removeCampsiteImage")
                ) {
                    Text("Remove")
                }
            }
        }
    }
}
