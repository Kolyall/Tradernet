package com.nunuchek.tradernet.feature.quotes

import com.nunuchek.tradernet.domain.logic.Quotir
import com.nunuchek.tradernet.domain.model.QuoteDomain
import com.nunuchek.tradernet.domain.model.QuotesUpdate
import com.nunuchek.tradernet.domain.usecase.QuotesObserveUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test
import java.math.BigDecimal

class QuotesPresentationFeatureStateTest {
    private fun quote(
        ticker: String,
        lastPrice: String,
    ) = QuoteDomain(
        ticker = ticker,
        name = ticker,
        exchange = "MOEX",
        lastPrice = BigDecimal(lastPrice),
        changePoints = BigDecimal.ZERO,
        changePercent = BigDecimal.ZERO,
        minStep = BigDecimal("0.01"),
    )

    private fun result(
        update: QuotesUpdate,
        tickers: List<String> = listOf("SBER"),
    ) = QuotesObserveUseCase.QuotesObserveResult(
        params = QuotesObserveUseCase.Params(tickers),
        update = update,
    )

    @Test
    fun `first snapshot populates tickers and quotes with NONE direction`() {
        val state = QuotesPresentationFeatureState()

        val updated =
            state.mergeWithNewQuotes(result(QuotesUpdate.Snapshot(listOf(quote("SBER", "100")))))

        assertEquals(listOf("SBER"), updated.tickers)
        val tracked = updated.quotesByTicker["SBER"]
        assertEquals(Quotir.Direction.NONE, tracked?.direction)
        assertEquals(0L, tracked?.revision)
        assertNull(updated.error)
    }

    @Test
    fun `price increase marks direction UP and increments revision`() {
        val initial =
            QuotesPresentationFeatureState()
                .mergeWithNewQuotes(result(QuotesUpdate.Snapshot(listOf(quote("SBER", "100")))))

        val updated =
            initial.mergeWithNewQuotes(result(QuotesUpdate.Snapshot(listOf(quote("SBER", "101")))))

        val tracked = updated.quotesByTicker["SBER"]
        assertEquals(Quotir.Direction.UP, tracked?.direction)
        assertEquals(1L, tracked?.revision)
    }

    @Test
    fun `price decrease marks direction DOWN and increments revision`() {
        val initial =
            QuotesPresentationFeatureState()
                .mergeWithNewQuotes(result(QuotesUpdate.Snapshot(listOf(quote("SBER", "100")))))

        val updated =
            initial.mergeWithNewQuotes(result(QuotesUpdate.Snapshot(listOf(quote("SBER", "99")))))

        val tracked = updated.quotesByTicker["SBER"]
        assertEquals(Quotir.Direction.DOWN, tracked?.direction)
        assertEquals(1L, tracked?.revision)
    }

    @Test
    fun `unchanged price keeps direction NONE and does not bump revision`() {
        val afterFirstMove =
            QuotesPresentationFeatureState()
                .mergeWithNewQuotes(result(QuotesUpdate.Snapshot(listOf(quote("SBER", "100")))))
                .mergeWithNewQuotes(result(QuotesUpdate.Snapshot(listOf(quote("SBER", "101")))))

        val updated =
            afterFirstMove.mergeWithNewQuotes(result(QuotesUpdate.Snapshot(listOf(quote("SBER", "101")))))

        val tracked = updated.quotesByTicker["SBER"]
        assertEquals(Quotir.Direction.NONE, tracked?.direction)
        assertEquals(1L, tracked?.revision)
    }

    @Test
    fun `snapshot clears a previous error`() {
        val state = QuotesPresentationFeatureState(tickers = listOf("SBER"), error = "boom")

        val updated =
            state.mergeWithNewQuotes(result(QuotesUpdate.Snapshot(listOf(quote("SBER", "100")))))

        assertNull(updated.error)
    }

    @Test
    fun `disconnect before any data sets the no-internet error`() {
        val state = QuotesPresentationFeatureState()

        val updated = state.mergeWithNewQuotes(result(QuotesUpdate.Disconnected))

        assertEquals("Нет подключения к интернету", updated.error)
    }

    @Test
    fun `disconnect after data was already received is silently ignored`() {
        val state = QuotesPresentationFeatureState(tickers = listOf("SBER"))

        val updated = state.mergeWithNewQuotes(result(QuotesUpdate.Disconnected))

        assertSame(state, updated)
    }
}
