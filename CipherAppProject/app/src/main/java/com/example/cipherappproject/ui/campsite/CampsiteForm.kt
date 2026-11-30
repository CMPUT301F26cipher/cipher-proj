package com.example.cipherappproject.ui.campsite
/*
--------------------------------------------------------------------------------------
Program Name: CampsiteForm.kt
Date Written: 2026-11-20
Author: Madison Levy
Purpose: The campsite form shared by the register and edit screens. CampsiteFormState holds the typed text
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-20  Madison    1.01     Built
2026-11-21  Nethmini   1.02     Rules and policies fields (US 02.11.01)
2026-11-29  Nethmini   1.03     Image is picked from the device
2026-11-29  Nethmini   1.04     Pick the location on a map, find it by name
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */
import com.example.cipherappproject.ui.components.StarlitOutlinedButton
import com.example.cipherappproject.ui.components.StarlitTextField
import android.content.Context
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.cipherappproject.image.ImageController
import com.example.cipherappproject.database.models.Campsite
import com.example.cipherappproject.ui.map.GeoPoint
import com.example.cipherappproject.ui.map.GeoUtils
import com.example.cipherappproject.ui.map.LocationPicker
import com.example.cipherappproject.ui.map.findPlace
import kotlinx.coroutines.launch
import java.io.IOException
import com.example.cipherappproject.ui.image.CampsiteImageField
import java.time.LocalDate

/**
 * Checked campsite values from the form, ready to save.
 *
 * @property mapLocation in the database format: [latitude, longitude, location name]
 */
data class CampsiteInput(
    val campsiteName: String,
    val mapLocation: List<String>,
    val description: String,
    val amenities: List<String>,
    val maxGuests: Int,
    val pricePerNight: Double,
    val imagePath: String,
    val tags: List<String>,
    val rules: List<String> = emptyList(),
    val policies: List<String> = emptyList(),
) {
    companion object {
        /**
         * Checks the text the owner typed and builds a CampsiteInput.
         * Amenities and tags are comma separated. Rules and policies are optional, one per line
         * (they can contain commas). Image path is optional.
         *
         * @throws IllegalArgumentException with a message to show the owner if any input is invalid
         */
        fun fromText(
            campsiteName: String,
            locationName: String,
            latitude: String,
            longitude: String,
            description: String,
            amenities: String,
            maxGuests: String,
            pricePerNight: String,
            imagePath: String,
            tags: String,
            rules: String = "",
            policies: String = "",
        ): CampsiteInput {
            if (campsiteName.isBlank()) {
                throw IllegalArgumentException("Campsite name cannot be empty.")
            }
            if (locationName.isBlank()) {
                throw IllegalArgumentException("Location name cannot be empty.")
            }
            val lat = latitude.trim().toDoubleOrNull()?.takeIf { it in -90.0..90.0 }
                ?: throw IllegalArgumentException("Latitude must be a number from -90 to 90.")
            val lng = longitude.trim().toDoubleOrNull()?.takeIf { it in -180.0..180.0 }
                ?: throw IllegalArgumentException("Longitude must be a number from -180 to 180.")
            val guests = maxGuests.trim().toIntOrNull()?.takeIf { it > 0 }
                ?: throw IllegalArgumentException("Maximum guests must be a whole number above 0.")
            val price = pricePerNight.trim().toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 }
                ?: throw IllegalArgumentException("Price per night must be a number, 0 or more.")

            return CampsiteInput(
                campsiteName = campsiteName.trim(),
                mapLocation = listOf(lat.toString(), lng.toString(), locationName.trim()),
                description = description.trim(),
                amenities = splitCommaList(amenities),
                maxGuests = guests,
                pricePerNight = price,
                imagePath = imagePath.trim(),
                tags = splitCommaList(tags),
                rules = splitLines(rules),
                policies = splitLines(policies),
            )
        }

        /** One entry per non-blank line. */
        fun splitLines(text: String): List<String> {
            return text.lines().map { it.trim() }.filter { it.isNotEmpty() }
        }
        private fun splitCommaList(text: String): List<String> {
            return text.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        }
    }
}

/**
 * The dates entrants can book a campsite, both days included (US 02.01.02).
 * Dates are yyyy-MM-dd, the format the availability database uses.
 */
data class BookingPeriod(val startDate: String, val endDate: String) {
    companion object {
        /**
         * Checks the typed dates and builds a BookingPeriod.
         *
         * @throws IllegalArgumentException with a message to show the owner if the period is invalid
         */
        fun fromText(start: String, end: String, today: LocalDate = LocalDate.now()): BookingPeriod {
            val startDate = runCatching { LocalDate.parse(start.trim()) }.getOrNull()
                ?: throw IllegalArgumentException("Booking period start must be a date like 2026-12-01.")
            val endDate = runCatching { LocalDate.parse(end.trim()) }.getOrNull()
                ?: throw IllegalArgumentException("Booking period end must be a date like 2026-12-31.")
            if (endDate.isBefore(startDate)) {
                throw IllegalArgumentException("Booking period can't end before it starts.")
            }
            if (endDate.isBefore(today)) {
                throw IllegalArgumentException("Booking period can't be entirely in the past.")
            }
            return BookingPeriod(startDate.toString(), endDate.toString())
        }
    }
}

/**
 * The text in each box of the campsite form. Starts empty, or filled in from campsite
 * when editing.
 */
class CampsiteFormState(campsite: Campsite? = null) {
    var campsiteName by mutableStateOf(campsite?.campsiteName ?: "")
    var locationName by mutableStateOf(campsite?.mapLocation?.getOrNull(2) ?: "")
    var latitude by mutableStateOf(campsite?.mapLocation?.getOrNull(0) ?: "")
    var longitude by mutableStateOf(campsite?.mapLocation?.getOrNull(1) ?: "")
    var description by mutableStateOf(campsite?.description ?: "")
    var amenities by mutableStateOf(campsite?.amenities?.joinToString(", ") ?: "")
    var maxGuests by mutableStateOf(campsite?.maxGuests?.toString() ?: "")
    var pricePerNight by mutableStateOf(campsite?.pricePerNight?.toString() ?: "")
    var imagePath by mutableStateOf(campsite?.imagePath ?: "")
    // picked image, uploaded when the form is saved
    var pickedImage by mutableStateOf<Uri?>(null)
    var imageChanged by mutableStateOf(false)
    var tags by mutableStateOf(campsite?.tags?.joinToString(", ") ?: "")
    var rules by mutableStateOf(campsite?.rules?.joinToString("\n") ?: "")
    var policies by mutableStateOf(campsite?.policies?.joinToString("\n") ?: "")

    // booking period is only asked for when registering a campsite
    var bookingStart by mutableStateOf("")
    var bookingEnd by mutableStateOf("")

    /** The typed coordinates, or null if they are blank or invalid. */
    fun point(): GeoPoint? = GeoUtils.parse(latitude, longitude)

    /**
     * Fills the latitude and longitude fields from a point picked on the map.
     *
     * @param point the picked location
     */
    fun setPoint(point: GeoPoint) {
        latitude = GeoUtils.coordinateText(point.latitude)
        longitude = GeoUtils.coordinateText(point.longitude)
    }

    /**
     * Remembers a newly picked image to upload when the form is saved.
     *
     * @param uri the picked image
     */
    fun pickImage(uri: Uri) {
        pickedImage = uri
        imageChanged = true
    }

    /** Removes the campsite's image; the removal is applied when the form is saved. */
    fun removeImage() {
        pickedImage = null
        imagePath = ""
        imageChanged = true
    }

    /**
     * Uploads the picked image, if there is one, and keeps its URL in imagePath.
     * A retry after a failed save doesn't upload it again.
     */
    fun uploadPickedImage(controller: ImageController, context: Context, onResult: (Result<Unit>) -> Unit) {
        val uri = pickedImage
        if (uri == null) {
            onResult(Result.success(Unit))
            return
        }
        controller.uploadImage(context, uri) { result ->
            result.onSuccess {
                imagePath = it
                pickedImage = null
            }
            onResult(result.map { })
        }
    }

    /** Image to save: the saved one unless the owner changed it, so one an admin removed meanwhile stays removed. */
    fun imagePathToSave(savedPath: String): String = if (imageChanged) imagePath else savedPath

    /** @return the booking period entered on the form */
    fun toBookingPeriod(): BookingPeriod = BookingPeriod.fromText(bookingStart, bookingEnd)

    /** @return the form's text fields converted into a validated [CampsiteInput] */
    fun toInput(): CampsiteInput {
        return CampsiteInput.fromText(
            campsiteName, locationName, latitude, longitude, description,
            amenities, maxGuests, pricePerNight, imagePath, tags, rules, policies
        )
    }
}

/** Keeps one CampsiteFormState for the screen. if different campsite is passed, starts over. */
@Composable
fun rememberCampsiteFormState(campsite: Campsite? = null): CampsiteFormState {
    return remember(campsite?.campsiteId) { CampsiteFormState(campsite) }
}

/**
 * The campsite form's input boxes.
 * @param state the text in each box
 * @param enabled false while saving, so the owner can't type
 * @param onMapTouch called with true while the map is touched, so the page can stop scrolling
 */
@Composable
fun CampsiteFormFields(
    state: CampsiteFormState,
    enabled: Boolean = true,
    onMapTouch: (Boolean) -> Unit = {},
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        FormField("Campsite Name", state.campsiteName, { state.campsiteName = it }, enabled, "campsiteNameField")
        FormField("Location Name (e.g. Jasper, AB)", state.locationName, { state.locationName = it }, enabled, "campsiteLocationField")
        FindOnMapButton(locationName = state.locationName, onFound = { state.setPoint(it) }, enabled = enabled)
        Text("Move the map to put the pin on the campsite")
        LocationPicker(
            point = state.point(),
            onPointPicked = { state.setPoint(it) },
            onTouch = onMapTouch,
            enabled = enabled
        )
        FormField("Latitude", state.latitude, { state.latitude = it }, enabled, "campsiteLatitudeField", KeyboardType.Decimal)
        FormField("Longitude", state.longitude, { state.longitude = it }, enabled, "campsiteLongitudeField", KeyboardType.Decimal)
        FormField("Description", state.description, { state.description = it }, enabled, "campsiteDescriptionField", singleLine = false)
        FormField("Amenities (comma separated)", state.amenities, { state.amenities = it }, enabled, "campsiteAmenitiesField")
        FormField("Maximum Guests", state.maxGuests, { state.maxGuests = it }, enabled, "campsiteMaxGuestsField", KeyboardType.Number)
        FormField("Price Per Night", state.pricePerNight, { state.pricePerNight = it }, enabled, "campsitePriceField", KeyboardType.Decimal)
        CampsiteImageField(
            imagePath = state.imagePath,
            pickedImage = state.pickedImage,
            onPicked = { state.pickImage(it) },
            onRemove = { state.removeImage() },
            enabled = enabled
        )
        FormField("Tags (comma separated)", state.tags, { state.tags = it }, enabled, "campsiteTagsField")
        // entrants must confirm these before reserving (US 02.11.01)
        FormField("Rules (one per line)", state.rules, { state.rules = it }, enabled, "campsiteRulesField", singleLine = false)
        FormField("Policies, e.g. refunds (one per line)", state.policies, { state.policies = it }, enabled, "campsitePoliciesField", singleLine = false)
    }
}

/**
 * Looks up the typed location name and passes its location up, or shows a message.
 *
 * @param locationName the name to look up
 * @param onFound called with the location
 * @param findPlace looks up a name, null if not found
 */
@Composable
fun FindOnMapButton(
    locationName: String,
    onFound: (GeoPoint) -> Unit,
    enabled: Boolean = true,
    findPlace: suspend (String) -> GeoPoint? = placeFinder(),
) {
    val scope = rememberCoroutineScope()
    var isSearching by remember { mutableStateOf(false) }
    // cleared when the name changes
    var message by remember(locationName) { mutableStateOf("") }

    Column {
        StarlitOutlinedButton(
            onClick = {
                isSearching = true
                message = ""
                scope.launch {
                    try {
                        val point = findPlace(locationName.trim())
                        if (point != null) onFound(point) else message = "Location not found"
                    } catch (e: IOException) {
                        message = "Could not search for the location. Check your internet connection."
                    } finally {
                        isSearching = false
                    }
                }
            },
            enabled = enabled && !isSearching && locationName.isNotBlank(),
            modifier = Modifier.testTag("findOnMapButton")
        ) {
            Text(if (isSearching) "Searching..." else "Find on map")
        }
        if (message.isNotEmpty()) {
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.testTag("findOnMapError")
            )
        }
    }
}

/** Looks places up with the device's geocoder. */
@Composable
private fun placeFinder(): suspend (String) -> GeoPoint? {
    val context = LocalContext.current
    return { findPlace(context, it) }
}

/**
 * The booking period boxes: the dates entrants can book. Shown when registering a campsite.
 */
@Composable
fun BookingPeriodFields(
    state: CampsiteFormState,
    enabled: Boolean = true,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Booking period: the dates entrants can book (both days included)")
        FormField("Booking period start (yyyy-MM-dd)", state.bookingStart, { state.bookingStart = it }, enabled, "campsiteBookingStartField")
        FormField("Booking period end (yyyy-MM-dd)", state.bookingEnd, { state.bookingEnd = it }, enabled, "campsiteBookingEndField")
    }
}

/**
 *  labeled text box in the campsite form.
 */
@Composable
private fun FormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean,
    testTag: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
) {
    StarlitTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        enabled = enabled,
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 3,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    )
}
