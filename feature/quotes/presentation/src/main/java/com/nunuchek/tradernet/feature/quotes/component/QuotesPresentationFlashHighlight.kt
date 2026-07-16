package com.nunuchek.tradernet.feature.quotes.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.delay
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/**
 * Кратковременно возвращает цвет [upColor]/[downColor] в зависимости от [direction], затем гаснет
 * до прозрачного, и перезапускает подсветку при каждом изменении [token] (например, ревизия
 * конкретного тикера), даже если направление повторяется.
 *
 * Реализовано через прямую установку [Color] в состояние и `delay()`, а не через покадровую
 * анимацию (`Animatable.animateTo`/`animateColorAsState`): при очень частой рекомпозиции строк
 * (сокет обновляет весь список на каждый входящий кадр) покадровая анимация на этом экране
 * не успевала отрисоваться ни разу — подсветка либо не показывалась вовсе, либо срывалась до
 * первого кадра. Прямая установка состояния не зависит от кадрового таймера и применяется сразу.
 */
@Composable
internal fun rememberFlashHighlightColor(
    direction: QuotesPresentationFlashDirection,
    token: Any,
    upColor: Color,
    downColor: Color,
    durationMs: Duration = 500.milliseconds,
): Color {
    var color by remember { mutableStateOf(Color.Transparent) }
    LaunchedEffect(token) {
        val target =
            when (direction) {
                QuotesPresentationFlashDirection.UP -> upColor
                QuotesPresentationFlashDirection.DOWN -> downColor
                QuotesPresentationFlashDirection.NONE -> null
            }
        if (target != null) {
            color = target.copy(alpha = 0.35f)
            delay(durationMs)
            color = Color.Transparent
        }
    }
    return color
}
