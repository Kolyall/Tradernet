package com.nunuchek.tradernet.data.remote

import com.nunuchek.tradernet.data.remote.dto.QuotesRemoteQuoteDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import java.math.BigDecimal

class QuotesRemoteQuoteMergerTest {
    @Test
    fun `returns incoming as is when there is no previous snapshot`() {
        val incoming = QuotesRemoteQuoteDto(ticker = "SBER", lastPrice = BigDecimal("100"))

        val merged = mergeSnapshot(previous = null, incoming = incoming)

        assertSame(incoming, merged)
    }

    @Test
    fun `returns incoming as is when it is a full snapshot`() {
        val previous =
            QuotesRemoteQuoteDto(ticker = "SBER", name = "Sberbank", lastPrice = BigDecimal("100"))
        val incoming = QuotesRemoteQuoteDto(ticker = "SBER", lastPrice = BigDecimal("101"), init = 1)

        val merged = mergeSnapshot(previous, incoming)

        assertSame(incoming, merged)
    }

    @Test
    fun `merges only the fields present in a partial delta`() {
        val previous =
            QuotesRemoteQuoteDto(
                ticker = "SBER",
                name = "Sberbank",
                exchange = "MOEX",
                lastPrice = BigDecimal("100"),
                changePoints = BigDecimal("1"),
                changePercent = BigDecimal("1.5"),
                minStep = BigDecimal("0.01"),
                init = 1,
            )
        val delta = QuotesRemoteQuoteDto(lastPrice = BigDecimal("102"), init = 0)

        val merged = mergeSnapshot(previous, delta)

        assertEquals("SBER", merged.ticker)
        assertEquals("Sberbank", merged.name)
        assertEquals("MOEX", merged.exchange)
        assertEquals(BigDecimal("102"), merged.lastPrice)
        assertEquals(BigDecimal("1"), merged.changePoints)
        assertEquals(BigDecimal("1.5"), merged.changePercent)
        assertEquals(BigDecimal("0.01"), merged.minStep)
        assertEquals(0, merged.init)
    }

    @Test
    fun `keeps previous ticker when delta omits it`() {
        val previous = QuotesRemoteQuoteDto(ticker = "SBER", init = 1)
        val delta = QuotesRemoteQuoteDto(changePercent = BigDecimal("2"), init = 0)

        val merged = mergeSnapshot(previous, delta)

        assertEquals("SBER", merged.ticker)
        assertEquals(BigDecimal("2"), merged.changePercent)
    }
}
