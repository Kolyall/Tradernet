package com.nunuchek.tradernet.feature.quotes.mapper

import com.nunuchek.tradernet.domain.logic.Quotir
import com.nunuchek.tradernet.domain.model.QuoteDomain
import com.nunuchek.tradernet.feature.quotes.BuildConfig
import com.nunuchek.tradernet.feature.quotes.QuotesPresentationFeatureState
import com.nunuchek.tradernet.feature.quotes.QuotesPresentationUiState
import com.nunuchek.tradernet.feature.quotes.component.QuotesPresentationFlashDirection
import com.nunuchek.tradernet.feature.quotes.model.QuotesPresentationUiModel
import kotlinx.collections.immutable.toImmutableList
import java.math.BigDecimal
import java.math.RoundingMode

internal class QuotesPresentationUiMapper {
    fun map(state: QuotesPresentationFeatureState): QuotesPresentationUiState {
        val error = state.error
        if (error != null) return QuotesPresentationUiState.Error(error)
        if (state.tickers.isEmpty()) return QuotesPresentationUiState.Loading

        val uiModels =
            state.tickers.mapNotNull { ticker ->
                state.quotesByTicker[ticker]?.let { tracked ->
                    toUiModel(
                        current = tracked.quote,
                        direction = tracked.direction,
                        revision = tracked.revision,
                    )
                }
            }
        return QuotesPresentationUiState.Content(uiModels.toImmutableList())
    }

    private fun toUiModel(
        current: QuoteDomain,
        direction: Quotir.Direction,
        revision: Long,
    ): QuotesPresentationUiModel {
        val isPositive = current.changePercent.signum() >= 0
        val roundedPrice = current.lastPriceRoundedToMinStep
        val roundedChangePoints = current.changePointsRoundedToMinStep

        val roundedPercent = current.changePercent.setScale(2, RoundingMode.HALF_UP)

        return QuotesPresentationUiModel(
            ticker = current.ticker,
            logoUrl = BuildConfig.LOGO_BASE_URL + current.ticker.lowercase(),
            subtitle = "${current.exchange} | ${current.name}",
            priceText = roundedPrice.toPlainString(),
            changePointsText = signedString(roundedChangePoints),
            percentText = "${signedString(roundedPercent)}%",
            isPositive = isPositive,
            flashDirection = direction.toFlashDirection(),
            updateToken = revision,
        )
    }

    private fun signedString(value: BigDecimal): String {
        val plain = value.toPlainString()
        return if (value.signum() > 0) "+$plain" else plain
    }

    private fun Quotir.Direction.toFlashDirection(): QuotesPresentationFlashDirection =
        when (this) {
            Quotir.Direction.UP -> QuotesPresentationFlashDirection.UP
            Quotir.Direction.DOWN -> QuotesPresentationFlashDirection.DOWN
            Quotir.Direction.NONE -> QuotesPresentationFlashDirection.NONE
        }
}
