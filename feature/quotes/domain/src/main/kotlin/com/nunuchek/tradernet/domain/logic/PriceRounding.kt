package com.nunuchek.tradernet.domain.logic

import java.math.BigDecimal
import java.math.RoundingMode

private val FALLBACK_MIN_STEP = BigDecimal("0.01")

/** Количество знаков после запятой, соответствующее шагу цены (0.01 -> 2, 1 -> 0, 10 -> 0). */
fun decimalsForStep(minStep: BigDecimal): Int {
    val step = if (minStep.signum() > 0) minStep else FALLBACK_MIN_STEP
    return step.stripTrailingZeros().scale().coerceAtLeast(0)
}

/** Округляет значение до количества знаков, определяемого шагом цены бумаги. */
fun roundToStep(
    value: BigDecimal,
    minStep: BigDecimal,
): BigDecimal = value.setScale(decimalsForStep(minStep), RoundingMode.HALF_UP)
