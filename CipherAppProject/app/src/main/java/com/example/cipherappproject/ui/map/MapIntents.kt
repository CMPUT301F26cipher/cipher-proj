package com.example.cipherappproject.ui.map
/*
--------------------------------------------------------------------------------------
Program Name: MapIntents.kt
Date Written: 2026-11-29
Author: Nethmini
Purpose: Get directions button, opens the location in the user's map app.
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-29  Nethmini   1.01     Built
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */
import com.example.cipherappproject.ui.components.StarlitOutlinedButton
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import java.net.URLEncoder

/** geo: link for a point, labelled with the campsite's name. */
fun directionsUri(point: GeoPoint, label: String): String {
    val coordinates = "${point.latitude},${point.longitude}"
    // brackets would end the label early
    val cleanLabel = label.replace("(", "").replace(")", "")
    val query = URLEncoder.encode("$coordinates($cleanLabel)", "UTF-8").replace("+", "%20")
    return "geo:$coordinates?q=$query"
}

/** Opens a point in the user's map app, or shows a message if there is none. */
fun openDirections(context: Context, point: GeoPoint, label: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(directionsUri(point, label))))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "No map app found on this device.", Toast.LENGTH_LONG).show()
    }
}

/**
 * Opens the campsite's location in the user's map app.
 *
 * @param point the campsite's location
 * @param label the campsite's name, shown in the map app
 */
@Composable
fun DirectionsButton(point: GeoPoint, label: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    StarlitOutlinedButton(
        onClick = { openDirections(context, point, label) },
        modifier = modifier.testTag("getDirectionsButton")
    ) {
        Icon(
            Icons.Default.Directions,
            contentDescription = null,
            modifier = Modifier.size(ButtonDefaults.IconSize)
        )
        Spacer(Modifier.width(ButtonDefaults.IconSpacing))
        Text("Get directions")
    }
}
