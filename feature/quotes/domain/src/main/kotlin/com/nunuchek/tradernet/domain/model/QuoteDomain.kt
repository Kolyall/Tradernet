package com.nunuchek.tradernet.domain.model

import com.nunuchek.tradernet.domain.logic.roundToStep
import java.math.BigDecimal

data class QuoteDomain(
    val ticker: String,
    val name: String,
    val exchange: String,
    val lastPrice: BigDecimal,
    val changePoints: BigDecimal,
    val changePercent: BigDecimal,
    val minStep: BigDecimal,
) {
    val changePointsRoundedToMinStep get() = roundToStep(changePoints, minStep)
    val lastPriceRoundedToMinStep get() = roundToStep(lastPrice, minStep)
}
