package com.nunuchek.tradernet.domain.logic

import java.math.BigDecimal

/**
 * Определяет направление изменения значения для подсветки строки котировки
 * (зелёным при росте, красным при падении).
 */
object Quotir {
    enum class Direction { UP, DOWN, NONE }

    fun directionOf(
        previousValue: BigDecimal?,
        currentValue: BigDecimal,
    ): Direction =
        when {
            previousValue == null -> Direction.NONE
            currentValue > previousValue -> Direction.UP
            currentValue < previousValue -> Direction.DOWN
            else -> Direction.NONE
        }
}
