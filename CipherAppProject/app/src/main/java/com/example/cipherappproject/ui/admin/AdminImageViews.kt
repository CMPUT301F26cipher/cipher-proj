package com.example.cipherappproject.ui.admin

/*
--------------------------------------------------------------------------------------
Program Name: AdminImageViews.kt
Date Written: November 29, 2026
Author: Nethmini Mackenzy
Purpose: Admin browse and remove uploaded profile and campsite images
US: 03.03.01, 03.06.01
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-29  Nethmini   1.01     Built
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

import com.example.cipherappproject.ui.components.EmptyState
import com.example.cipherappproject.ui.components.LoadingMessage
import com.example.cipherappproject.ui.components.StarlitCard
import com.example.cipherappproject.ui.components.StarlitChip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.cipherappproject.image.AdminImage
import com.example.cipherappproject.image.ImageController
import com.example.cipherappproject.image.ImageOwnerType
import com.example.cipherappproject.database.provider.RepositoryDatabase
import com.example.cipherappproject.ui.image.ImageOrIcon

/** Grid of every uploaded image, with remove on each card. */
@Composable
fun AdminImageListView() {
    val controller = remember { ImageController() }
    val profileRepository = RepositoryDatabase.profileRepository
    val campsiteRepository = RepositoryDatabase.campsiteRepository
    val isLoaded = profileRepository.isProfilesLoaded.value && campsiteRepository.isCampsitesLoaded.value
    // null shows both types
    var filter by rememberSaveable { mutableStateOf<ImageOwnerType?>(null) }
    var toRemove by remember { mutableStateOf<AdminImage?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val images = ImageController.uploadedImages(profileRepository.profiles.value, campsiteRepository.campsites.value)
        .filter { filter == null || it.type == filter }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp).testTag("adminImageList")) {
        Text(
            "Images",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(vertical = 12.dp)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (option in listOf(null) + ImageOwnerType.entries) {
                StarlitChip(
                    selected = filter == option,
                    onClick = { filter = option },
                    label = { Text(option?.let { "${it.label}s" } ?: "All") },
                    modifier = Modifier.testTag("adminImageFilter:${option?.name ?: "ALL"}")
                )
            }
        }
        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.testTag("adminImageError"))
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            when {
                !isLoaded -> item(span = { GridItemSpan(maxLineSpan) }) { LoadingMessage("Loading images…") }
                images.isEmpty() -> item(span = { GridItemSpan(maxLineSpan) }) { EmptyState("No uploaded images.") }
                else -> items(images, key = { "${it.type}_${it.ownerId}" }) { image ->
                    AdminImageCard(image, onRemove = { toRemove = image })
                }
            }
        }
    }

    toRemove?.let { image ->
        PolicyDeleteDialog(
            itemType = "image",
            itemName = "image of ${image.name}",
            onConfirm = {
                toRemove = null
                error = null
                controller.removeImage(image) { result ->
                    result.onFailure { error = it.message ?: "Could not remove the image." }
                }
            },
            onDismiss = { toRemove = null }
        )
    }
}

/**
 * One uploaded image with who it belongs to.
 *
 * @param onRemove called when the delete icon is tapped
 */
@Composable
fun AdminImageCard(image: AdminImage, onRemove: () -> Unit) {
    StarlitCard(modifier = Modifier.fillMaxWidth().testTag("adminImage_${image.ownerId}")) {
        Column {
            Box(modifier = Modifier.fillMaxWidth().aspectRatio(1f)) {
                ImageOrIcon(
                    model = image.url,
                    icon = Icons.Default.Image,
                    contentDescription = "Image of ${image.name}",
                    modifier = Modifier.fillMaxSize()
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                    Text(
                        image.name,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        image.type.label + if (image.isDeleted) " (deleted)" else "",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.testTag("removeImage_${image.ownerId}")
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Remove image",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
