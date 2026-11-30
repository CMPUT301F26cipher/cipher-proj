package com.example.cipherappproject.ui.conversation.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil3.compose.AsyncImage
import com.example.cipherappproject.R

/*
--------------------------------------------------------------------------------------
Program Name: DisplayNetworkImage.kt
Date Written: November 29, 2026
Author: Sofia Arturo Gomez
Purpose: Display images for messages and conversations
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-29  Sofia      1.01     added skeleton
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

/**
 * Displays an image from a network URL using Coil.
 *
 * If the image URL is null, blank, or fails to load, a default drawable
 * is displayed instead. The image can also be customized with a specific
 * shape and modifier.
 *
 * @param imageUrl The URL of the image to display. Can be null or blank.
 * @param contentDescription Accessibility description of the image.
 * @param modifier Modifier applied to the image.
 * @param defaultImage Drawable resource used as the default image,
 *                     placeholder, or error image.
 * @param shape Shape used to clip the image (ex: CircleShape or RoundedCornerShape)
 */
@Composable
fun DisplayNetworkImage(
    imageUrl: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    defaultImage: Int = R.drawable.default_profile_icon,
    shape: Shape = RectangleShape
) {
    if (imageUrl.isNullOrBlank()) {
        Image(
            painter = painterResource(defaultImage),
            contentDescription = contentDescription,
            modifier = modifier.clip(shape),
            contentScale = ContentScale.Crop
        )
    } else {
        /*Learned and taken from OpenAI, ChatGPT, on 2026-11-29 on
        * "How can I get an image from cloudinary and then use a default one if something? "*/
        AsyncImage(
            model = imageUrl,
            contentDescription = contentDescription,
            modifier = modifier.clip(shape),
            contentScale = ContentScale.Crop,
            placeholder = painterResource(defaultImage),
            error = painterResource(defaultImage)
        )
    }
}