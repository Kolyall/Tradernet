package com.nunuchek.tradernet.data.remote.mapper

import com.nunuchek.tradernet.data.remote.dto.QuotesRemoteQuoteDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal

class QuotesRemoteQuoteDtoToDomainMapperTest {
    @Test
    fun `returns null when ticker is missing`() {
        val dto = QuotesRemoteQuoteDto(ticker = null, lastPrice = BigDecimal("100"))

        assertNull(dto.toDomain())
    }

    @Test
    fun `maps all present fields`() {
        val dto =
            QuotesRemoteQuoteDto(
                ticker = "SBER",
                name = "Sberbank",
                exchange = "MOEX",
                lastPrice = BigDecimal("100"),
                changePoints = BigDecimal("1.5"),
                changePercent = BigDecimal("1.2"),
                minStep = BigDecimal("0.01"),
            )

        val domain = dto.toDomain()

        assertEquals("SBER", domain?.ticker)
        assertEquals("Sberbank", domain?.name)
        assertEquals("MOEX", domain?.exchange)
        assertEquals(BigDecimal("100"), domain?.lastPrice)
        assertEquals(BigDecimal("1.5"), domain?.changePoints)
        assertEquals(BigDecimal("1.2"), domain?.changePercent)
        assertEquals(BigDecimal("0.01"), domain?.minStep)
    }

    @Test
    fun `defaults name to ticker when missing`() {
        val dto = QuotesRemoteQuoteDto(ticker = "SBER", name = null)

        assertEquals("SBER", dto.toDomain()?.name)
    }

    @Test
    fun `defaults exchange to empty string when missing`() {
        val dto = QuotesRemoteQuoteDto(ticker = "SBER", exchange = null)

        assertEquals("", dto.toDomain()?.exchange)
    }

    @Test
    fun `defaults numeric fields to zero when missing`() {
        val dto = QuotesRemoteQuoteDto(ticker = "SBER")

        val domain = dto.toDomain()

        assertEquals(BigDecimal.ZERO, domain?.lastPrice)
        assertEquals(BigDecimal.ZERO, domain?.changePoints)
        assertEquals(BigDecimal.ZERO, domain?.changePercent)
    }

    @Test
    fun `defaults minStep to 0_01 when missing`() {
        val dto = QuotesRemoteQuoteDto(ticker = "SBER", minStep = null)

        assertEquals(BigDecimal("0.01"), dto.toDomain()?.minStep)
    }

    @Test
    fun `defaults minStep to 0_01 when non-positive`() {
        val dto = QuotesRemoteQuoteDto(ticker = "SBER", minStep = BigDecimal.ZERO)

        assertEquals(BigDecimal("0.01"), dto.toDomain()?.minStep)
    }

    @Test
    fun `keeps a positive minStep as is`() {
        val dto = QuotesRemoteQuoteDto(ticker = "SBER", minStep = BigDecimal("0.5"))

        assertEquals(BigDecimal("0.5"), dto.toDomain()?.minStep)
    }
}
