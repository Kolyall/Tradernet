package com.nunuchek.tradernet.design.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Семантические цвета котировок (рост/падение), не входящие в стандартную Material3
 * ColorScheme. Доступны через [MaterialTheme.extendedColors] внутри TradernetTheme.
 */
@Immutable
data class TradernetExtendedColors(
    val positiveText: Color,
    val negativeText: Color,
    val positiveBadgeBackground: Color,
    val negativeBadgeBackground: Color,
    val flashPositive: Color,
    val flashNegative: Color,
)

internal val LightExtendedColors =
    TradernetExtendedColors(
        positiveText = PositiveGreen,
        negativeText = NegativeRed,
        positiveBadgeBackground = PositiveGreen,
        negativeBadgeBackground = NegativeRed,
        flashPositive = PositiveGreen,
        flashNegative = NegativeRed,
    )

internal val DarkExtendedColors = LightExtendedColors

internal val LocalTradernetExtendedColors = staticCompositionLocalOf { LightExtendedColors }

val MaterialTheme.extendedColors: TradernetExtendedColors
    @Composable
    @ReadOnlyComposable
    get() = LocalTradernetExtendedColors.current
