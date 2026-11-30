package com.example.cipherappproject.ui.admin

/*
--------------------------------------------------------------------------------------
Program Name: AdminRatingViews.kt
Date Written: November 29, 2026
Author: Nethmini Mackenzy
Purpose: Admin browses campsite ratings and reviews, and removes ones that violate app policy
US: 03.09.01, 03.10.01
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-29  Nethmini   1.01     Built
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

import androidx.compose.foundation.layout.PaddingValues
import com.example.cipherappproject.ui.components.EmptyState
import com.example.cipherappproject.ui.components.LoadingMessage
import com.example.cipherappproject.ui.components.StarlitCard
import com.example.cipherappproject.ui.theme.StarlitColors
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.cipherappproject.database.models.Campsite
import com.example.cipherappproject.database.models.Profile
import com.example.cipherappproject.database.models.Rating
import com.example.cipherappproject.database.provider.RepositoryDatabase
import com.example.cipherappproject.ratings.RatingController
import com.example.cipherappproject.ratings.RatingRules
import java.text.DateFormat

/** A rating with the names shown on its card. */
data class AdminRatingEntry(
    val rating: Rating,
    val campsiteName: String,
    val userName: String
)

/**
 * Ratings the admin can remove, newest first, with names instead of ids.
 * An id with no matching campsite or profile shows as "Unknown campsite" or "Unknown profile".
 */
fun adminRatingEntries(
    ratings: List<Rating>,
    campsites: List<Campsite>,
    profiles: List<Profile>
): List<AdminRatingEntry> {
    val campsiteNames = campsites.associate { it.campsiteId to it.campsiteName.ifBlank { "Unnamed campsite" } }
    val userNames = profiles.associate { it.profileId to it.name.ifBlank { "Unnamed profile" } }
    return RatingRules.removableRatings(ratings).map {
        AdminRatingEntry(
            rating = it,
            campsiteName = campsiteNames[it.campsiteId] ?: "Unknown campsite",
            userName = userNames[it.userId] ?: "Unknown profile"
        )
    }
}

/** Admin's list of every campsite rating, with delete on each card. */
@Composable
fun AdminRatingListView() {
    val controller = remember { RatingController() }
    val ratingRepository = RepositoryDatabase.ratingRepository
    var toRemove by remember { mutableStateOf<AdminRatingEntry?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val entries = adminRatingEntries(
        ratingRepository.ratings.value,
        RepositoryDatabase.campsiteRepository.campsites.value,
        RepositoryDatabase.profileRepository.profiles.value
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("adminRatingList"),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("Ratings & Reviews", style = MaterialTheme.typography.headlineMedium) }
        error?.let {
            item {
                Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.testTag("adminRatingError"))
            }
        }
        when {
            !ratingRepository.isRatingsLoaded.value -> item { LoadingMessage("Loading ratings…") }
            entries.isEmpty() -> item { EmptyState("No ratings") }
            else -> items(entries, key = { it.rating.ratingId }) { entry ->
                AdminRatingCard(entry = entry, onDelete = { toRemove = entry })
            }
        }
    }

    toRemove?.let { entry ->
        PolicyDeleteDialog(
            itemType = if (entry.rating.review.isBlank()) "rating" else "rating and its review",
            itemName = "${entry.userName}'s rating of ${entry.campsiteName}",
            onConfirm = {
                toRemove = null
                error = null
                controller.removeRating(entry.rating) { result ->
                    result.onFailure { error = it.message ?: "Could not remove the rating." }
                }
            },
            onDismiss = { toRemove = null }
        )
    }
}

/**
 * Card with a rating's campsite, stars, review and author, and a delete button.
 *
 * @param onDelete called when the delete button is tapped
 */
@Composable
fun AdminRatingCard(entry: AdminRatingEntry, onDelete: () -> Unit) {
    val rating = entry.rating
    val date = DateFormat.getDateInstance(DateFormat.MEDIUM).format(rating.createdAt.toDate())

    StarlitCard(modifier = Modifier.fillMaxWidth().testTag("adminRating_${rating.ratingId}")) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 12.dp, end = 48.dp)) {
                Text(entry.campsiteName, style = MaterialTheme.typography.titleMedium)
                Text(RatingRules.stars(rating.rating), color = StarlitColors.star)
                Text(
                    rating.review.ifBlank { "No written review" },
                    style = MaterialTheme.typography.bodyMedium
                )
                Text("${entry.userName} · $date", style = MaterialTheme.typography.labelMedium)
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .testTag("deleteRating_${rating.ratingId}")
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete rating",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
