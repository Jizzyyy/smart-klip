package com.kadhafi.smartklip.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/**
 * Consistent iOS-inspired corner radii used across Smart Klip.
 */
object SmartKlipShapes {
    val Card = RoundedCornerShape(22.dp)
    val CardInnerMedia = RoundedCornerShape(16.dp)
    val Pill = RoundedCornerShape(999.dp)
    val Sheet = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
}
