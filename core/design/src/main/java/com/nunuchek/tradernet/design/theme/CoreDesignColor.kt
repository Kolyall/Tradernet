package com.nunuchek.tradernet.design.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

internal val Purple80 = Color(0xFFD0BCFF)
internal val PurpleGrey80 = Color(0xFFCCC2DC)
internal val Pink80 = Color(0xFFEFB8C8)

internal val Purple40 = Color(0xFF6650a4)
internal val PurpleGrey40 = Color(0xFF625b71)
internal val Pink40 = Color(0xFF7D5260)

/** Базовый зелёный — текст и фон бейджа/подсветки для положительных значений. */
internal val PositiveGreen = Color(0xFF1DAA5C)

/** Базовый красный — текст и фон бейджа/подсветки для отрицательных значений. */
internal val NegativeRed = Color(0xFFE0393E)

/** Цвет подзаголовка "биржа | название" на светлом фоне — гарантированно читаемый серый. */
internal val SubtitleLight = Color(0xFF5F6368)

/** Цвет подзаголовка "биржа | название" на тёмном фоне. */
internal val SubtitleDark = Color(0xFFB0B3B8)

internal val DarkColorScheme =
    darkColorScheme(
        primary = Purple80,
        secondary = PurpleGrey80,
        tertiary = Pink80,
        onSurfaceVariant = SubtitleDark,
    )

internal val LightColorScheme =
    lightColorScheme(
        primary = Purple40,
        secondary = PurpleGrey40,
        tertiary = Pink40,
        onSurfaceVariant = SubtitleLight,
    )
