package com.nunuchek.tradernet.data.remote.mapper

import com.nunuchek.tradernet.data.remote.dto.QuotesRemoteQuoteDto
import com.nunuchek.tradernet.domain.model.QuoteDomain
import java.math.BigDecimal

private val DEFAULT_MIN_STEP = BigDecimal("0.01")

internal fun QuotesRemoteQuoteDto.toDomain(): QuoteDomain? {
    val tickerValue = ticker ?: return null
    return QuoteDomain(
        ticker = tickerValue,
        name = name ?: tickerValue,
        exchange = exchange.orEmpty(),
        lastPrice = lastPrice ?: BigDecimal.ZERO,
        changePoints = changePoints ?: BigDecimal.ZERO,
        changePercent = changePercent ?: BigDecimal.ZERO,
        minStep = minStep?.takeIf { it.signum() > 0 } ?: DEFAULT_MIN_STEP,
    )
}
