package com.nunuchek.tradernet.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class QuotirTest {
    @Test
    fun `direction is NONE when previous value is null`() {
        val direction = Quotir.directionOf(previousValue = null, currentValue = BigDecimal("10"))
        assertEquals(Quotir.Direction.NONE, direction)
    }

    @Test
    fun `direction is UP when current is greater than previous`() {
        val direction =
            Quotir.directionOf(previousValue = BigDecimal("10"), currentValue = BigDecimal("10.01"))
        assertEquals(Quotir.Direction.UP, direction)
    }

    @Test
    fun `direction is DOWN when current is less than previous`() {
        val direction =
            Quotir.directionOf(previousValue = BigDecimal("10"), currentValue = BigDecimal("9.99"))
        assertEquals(Quotir.Direction.DOWN, direction)
    }

    @Test
    fun `direction is NONE when value did not change`() {
        val direction =
            Quotir.directionOf(previousValue = BigDecimal("10.00"), currentValue = BigDecimal("10.0"))
        assertEquals(Quotir.Direction.NONE, direction)
    }
}
