package com.nunuchek.tradernet.feature.quotes.mapper

import com.nunuchek.tradernet.domain.logic.Quotir
import com.nunuchek.tradernet.domain.model.QuoteDomain
import com.nunuchek.tradernet.feature.quotes.BuildConfig
import com.nunuchek.tradernet.feature.quotes.QuotesPresentationFeatureState
import com.nunuchek.tradernet.feature.quotes.QuotesPresentationUiState
import com.nunuchek.tradernet.feature.quotes.component.QuotesPresentationFlashDirection
import kotlinx.collections.immutable.persistentMapOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class QuotesPresentationUiMapperTest {
    private val mapper = QuotesPresentationUiMapper()

    private fun quote(
        ticker: String = "SBER",
        lastPrice: String = "100",
        changePoints: String = "1",
        changePercent: String = "1.2",
    ) = QuoteDomain(
        ticker = ticker,
        name = "Sberbank",
        exchange = "MOEX",
        lastPrice = BigDecimal(lastPrice),
        changePoints = BigDecimal(changePoints),
        changePercent = BigDecimal(changePercent),
        minStep = BigDecimal("0.01"),
    )

    @Test
    fun `maps an error state to Error`() {
        val state = QuotesPresentationFeatureState(error = "boom")

        val uiState = mapper.map(state)

        assertEquals(QuotesPresentationUiState.Error("boom"), uiState)
    }

    @Test
    fun `maps an empty ticker list to Loading`() {
        val state = QuotesPresentationFeatureState()

        assertEquals(QuotesPresentationUiState.Loading, mapper.map(state))
    }

    @Test
    fun `skips tickers that have no quote yet`() {
        val state =
            QuotesPresentationFeatureState(
                tickers = listOf("SBER", "GAZP"),
                quotesByTicker =
                    persistentMapOf(
                        "SBER" to
                            QuotesPresentationFeatureState.TrackedQuote(
                                quote = quote(ticker = "SBER"),
                                direction = Quotir.Direction.NONE,
                            ),
                    ),
            )

        val content = mapper.map(state) as QuotesPresentationUiState.Content
        assertEquals(1, content.quotes.size)
        assertEquals("SBER", content.quotes.single().ticker)
    }

    @Test
    fun `formats price, change and percent text with sign`() {
        val state =
            singleQuoteState(
                quote(lastPrice = "100.005", changePoints = "1.005", changePercent = "1.005"),
            )

        val uiModel = (mapper.map(state) as QuotesPresentationUiState.Content).quotes.single()

        assertEquals("100.01", uiModel.priceText)
        assertEquals("+1.01", uiModel.changePointsText)
        assertEquals("+1.01%", uiModel.percentText)
        assertTrue(uiModel.isPositive)
    }

    @Test
    fun `does not add a plus sign for a non-positive change`() {
        val state = singleQuoteState(quote(changePoints = "-1", changePercent = "-1.5"))

        val uiModel = (mapper.map(state) as QuotesPresentationUiState.Content).quotes.single()

        assertEquals("-1.00", uiModel.changePointsText)
        assertEquals("-1.50%", uiModel.percentText)
        assertEquals(false, uiModel.isPositive)
    }

    @Test
    fun `treats zero change percent as positive`() {
        val state = singleQuoteState(quote(changePercent = "0"))

        val uiModel = (mapper.map(state) as QuotesPresentationUiState.Content).quotes.single()

        assertTrue(uiModel.isPositive)
    }

    @Test
    fun `builds the logo url from the lowercased ticker`() {
        val state = singleQuoteState(quote(ticker = "AAPL.US"))

        val uiModel = (mapper.map(state) as QuotesPresentationUiState.Content).quotes.single()

        assertEquals(BuildConfig.LOGO_BASE_URL + "aapl.us", uiModel.logoUrl)
    }

    @Test
    fun `maps domain direction to flash direction and carries revision as update token`() {
        val state =
            singleQuoteState(quote(), direction = Quotir.Direction.UP, revision = 3L)

        val uiModel = (mapper.map(state) as QuotesPresentationUiState.Content).quotes.single()

        assertEquals(QuotesPresentationFlashDirection.UP, uiModel.flashDirection)
        assertEquals(3L, uiModel.updateToken)
    }

    private fun singleQuoteState(
        quote: QuoteDomain,
        direction: Quotir.Direction = Quotir.Direction.NONE,
        revision: Long = 0L,
    ) = QuotesPresentationFeatureState(
        tickers = listOf(quote.ticker),
        quotesByTicker =
            persistentMapOf(
                quote.ticker to
                    QuotesPresentationFeatureState.TrackedQuote(
                        quote = quote,
                        direction = direction,
                        revision = revision,
                    ),
            ),
    )
}
