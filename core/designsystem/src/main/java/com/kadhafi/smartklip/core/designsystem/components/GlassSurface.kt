package com.kadhafi.smartklip.core.designsystem.components

import android.content.Context
import android.os.Build
import android.os.PowerManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.kadhafi.smartklip.core.designsystem.theme.LocalReduceGlassEffect
import com.kadhafi.smartklip.core.designsystem.theme.SmartKlipShapes
import com.kadhafi.smartklip.core.designsystem.theme.SmartKlipTheme
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

/**
 * Translucent glass container that uses Haze real-time blur on Android 12+ and
 * falls back to a lightweight frosted surface on older devices or Power Save mode.
 */
@Composable
fun SmartKlipGlassSurface(
    hazeState: HazeState,
    modifier: Modifier = Modifier,
    shape: Shape = SmartKlipShapes.Pill,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = SmartKlipTheme.colors
    val reduceGlass = LocalReduceGlassEffect.current
    val context = LocalContext.current
    val useRealBlur =
        remember(reduceGlass, context) {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                !reduceGlass &&
                !isPowerSaveEnabled(context)
        }

    val surfaceModifier =
        if (useRealBlur) {
            modifier
                .clip(shape)
                .hazeEffect(
                    state = hazeState,
                    style =
                        HazeStyle(
                            backgroundColor = colors.glassTint,
                            tint = HazeTint(colors.glassTint),
                            blurRadius = 20.dp,
                            noiseFactor = 0f,
                        ),
                )
                .border(width = 0.8.dp, color = colors.glassBorder, shape = shape)
        } else {
            modifier
                .clip(shape)
                .background(colors.glassTint.copy(alpha = 0.94f), shape)
                .border(width = 0.8.dp, color = colors.hairlineBorder, shape = shape)
        }

    Box(
        modifier = surfaceModifier,
        content = content,
    )
}

private fun isPowerSaveEnabled(context: Context): Boolean {
    val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
    return powerManager?.isPowerSaveMode == true
}
