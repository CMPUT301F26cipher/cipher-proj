package com.example.cipherappproject
/*
--------------------------------------------------------------------------------------
Program Name: CampsiteSummary.kt
Date Written: Nov 2 2026
Author: Bailey Parrish
Purpose: Campsite summary is clickable and shows up in the search results, showing a campsite's name, rating, price,
location and max guests. Clicking it opens that campsite's details.
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-02  Bailey      1.01     Built
2026-11-18  Madison     1.02     made it run
2026-11-20  Madison     1.03     shows the campsite's average rating
2026-11-29  Nethmini    1.04     shows the campsite's image
2026-11-29  Nethmini    1.05     distance from the entrant
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */
import com.example.cipherappproject.ui.components.BadgeTone
import com.example.cipherappproject.ui.components.RatingLine
import com.example.cipherappproject.ui.components.StarlitCard
import com.example.cipherappproject.ui.components.StatusBadge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.cipherappproject.database.enums.RatingStatus
import com.example.cipherappproject.database.models.Campsite
import com.example.cipherappproject.database.models.Rating
import com.example.cipherappproject.database.provider.RepositoryDatabase
import com.example.cipherappproject.ui.map.GeoUtils
import com.example.cipherappproject.ui.image.CampsiteBanner
import java.util.Locale

/**
 * Average of the visible (ACTIVE) ratings, or null when there are none.
 * Hidden and removed ratings are not counted.
 */
fun averageRating(ratings: List<Rating>): Double? {
    val visible = ratings.filter { it.status == RatingStatus.ACTIVE.name }
    return if (visible.isEmpty()) null else visible.map { it.rating }.average()
}

/** Text for the rating line on a campsite card, e.g. "★ 4.5 (3)" or "No ratings yet". */
fun ratingText(ratings: List<Rating>): String {
    val average = averageRating(ratings) ?: return "No ratings yet"
    val count = ratings.count { it.status == RatingStatus.ACTIVE.name }
    return String.format(Locale.CANADA, "★ %.1f (%d)", average, count)
}

/**
 * Displays a summary of a campsite. Clicking it opens the campsite's details.
 *
 * @param onClick called when the card is tapped
 * @param campsite the campsite on the card
 * @param distanceKm distance from the entrant, or null to hide it
 */
@Composable
fun CampsiteSummary(
    onClick: () -> Unit,
    campsite: Campsite,
    distanceKm: Double? = null,
    showPlaceholder: Boolean = true,
){
    val locationName = campsite.mapLocation.getOrNull(2).orEmpty()
    val ratingText = ratingText(
        RepositoryDatabase.ratingRepository.getRatingsFromListByCampsiteId(campsite.campsiteId)
    )
    val priceText = String.format(Locale.CANADA, "$%.2f / night", campsite.pricePerNight)

    StarlitCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("campsiteSummary")
    ) {
        CampsiteBanner(campsite.imagePath, height = 140.dp, showPlaceholder = showPlaceholder)
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = campsite.campsiteName,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = priceText,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            RatingLine(ratingText, modifier = Modifier.testTag("campsiteRating"))
            if (distanceKm != null) {
                Text(
                    text = GeoUtils.distanceText(distanceKm),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("campsiteDistance")
                )
            }
            Text(
                text = locationName,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            StatusBadge("Max Guests: ${campsite.maxGuests}", BadgeTone.NEUTRAL)
        }
    }
}