package com.example.cipherappproject.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val Shapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

object StarlitShapes {
    val button = RoundedCornerShape(10.dp)
    val pill = CircleShape
    val bubbleMine = RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp)
    val bubbleOther = RoundedCornerShape(18.dp, 18.dp, 18.dp, 4.dp)
}
