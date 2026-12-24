package com.reitut.supereartrainer

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp

/** Makes everything, dialogs included, bigger when the window has room to spare. A high resolution at 100% Windows scaling would leave it tiny. */
@Composable
fun FitToWindow(content: @Composable () -> Unit) = BoxWithConstraints {
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density * windowScale(maxWidth, maxHeight), density.fontScale), content)
}

internal fun windowScale(width: Dp, height: Dp) = minOf(width / 1200.dp, height / 850.dp).coerceAtLeast(1f)

/** Room for the full-width layouts. Inside [FitToWindow], where a big window measures at least 1200 x 850. */
fun isLarge(width: Dp, height: Dp) = width >= 1100.dp && height >= 780.dp
