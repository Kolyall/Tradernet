package com.nunuchek.tradernet.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class PriceRoundingTest {
    @Test
    fun `decimalsForStep returns 2 for 0_01 step`() {
        assertEquals(2, decimalsForStep(BigDecimal("0.01")))
    }

    @Test
    fun `decimalsForStep returns 0 for integer step`() {
        assertEquals(0, decimalsForStep(BigDecimal("1")))
        assertEquals(0, decimalsForStep(BigDecimal("10")))
    }

    @Test
    fun `decimalsForStep returns 1 for 0_1 step`() {
        assertEquals(1, decimalsForStep(BigDecimal("0.1")))
    }

    @Test
    fun `decimalsForStep falls back to 2 for zero step`() {
        assertEquals(2, decimalsForStep(BigDecimal.ZERO))
    }

    @Test
    fun `decimalsForStep falls back to 2 for negative step`() {
        assertEquals(2, decimalsForStep(BigDecimal("-0.5")))
    }

    @Test
    fun `roundToStep rounds half up to step precision`() {
        val rounded = roundToStep(BigDecimal("1.005"), BigDecimal("0.01"))
        assertEquals(BigDecimal("1.01"), rounded)
    }

    @Test
    fun `roundToStep rounds to integer when step is whole`() {
        val rounded = roundToStep(BigDecimal("1.5"), BigDecimal("1"))
        assertEquals(BigDecimal("2"), rounded)
    }

    @Test
    fun `roundToStep preserves sign for negative values`() {
        val rounded = roundToStep(BigDecimal("-1.005"), BigDecimal("0.01"))
        assertEquals(BigDecimal("-1.01"), rounded)
    }

    @Test
    fun `roundToStep uses fallback precision when step is invalid`() {
        val rounded = roundToStep(BigDecimal("1.239"), BigDecimal.ZERO)
        assertEquals(BigDecimal("1.24"), rounded)
    }
}
