package com.example.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Material Design 3 Shapes scale tuned for warm, organic, tactile Fabulous-style surfaces.
 */
val FabulousShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

object FabulousCustomShapes {
    val Pill = CircleShape
    val HeroBanner = RoundedCornerShape(30.dp)
    val Card = RoundedCornerShape(26.dp)
    val CompactCard = RoundedCornerShape(20.dp)
    val Button = RoundedCornerShape(18.dp)
    val InputField = RoundedCornerShape(16.dp)
    val BottomSheetTop = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
}
