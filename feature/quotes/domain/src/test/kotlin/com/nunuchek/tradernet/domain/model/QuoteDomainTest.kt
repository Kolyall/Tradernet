package com.nunuchek.tradernet.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class QuoteDomainTest {
    private fun quote(
        lastPrice: String,
        changePoints: String,
        minStep: String,
    ) = QuoteDomain(
        ticker = "SBER",
        name = "Sberbank",
        exchange = "MOEX",
        lastPrice = BigDecimal(lastPrice),
        changePoints = BigDecimal(changePoints),
        changePercent = BigDecimal.ZERO,
        minStep = BigDecimal(minStep),
    )

    @Test
    fun `lastPriceRoundedToMinStep rounds to step precision`() {
        val quote = quote(lastPrice = "123.456", changePoints = "0", minStep = "0.01")
        assertEquals(BigDecimal("123.46"), quote.lastPriceRoundedToMinStep)
    }

    @Test
    fun `changePointsRoundedToMinStep rounds to step precision`() {
        val quote = quote(lastPrice = "0", changePoints = "1.005", minStep = "0.01")
        assertEquals(BigDecimal("1.01"), quote.changePointsRoundedToMinStep)
    }

    @Test
    fun `rounding respects whole-number step`() {
        val quote = quote(lastPrice = "150.5", changePoints = "0", minStep = "1")
        assertEquals(BigDecimal("151"), quote.lastPriceRoundedToMinStep)
    }
}
