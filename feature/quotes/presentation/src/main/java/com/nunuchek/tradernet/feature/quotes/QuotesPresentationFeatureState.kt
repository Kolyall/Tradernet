package com.nunuchek.tradernet.feature.quotes

import com.nunuchek.tradernet.domain.logic.Quotir
import com.nunuchek.tradernet.domain.model.QuoteDomain
import com.nunuchek.tradernet.domain.model.QuotesUpdate
import com.nunuchek.tradernet.domain.usecase.QuotesObserveUseCase.QuotesObserveResult
import kotlinx.collections.immutable.PersistentMap
import kotlinx.collections.immutable.persistentMapOf

internal data class QuotesPresentationFeatureState(
    val tickers: List<String> = emptyList(),
    val quotesByTicker: PersistentMap<String, TrackedQuote> = persistentMapOf(),
    val error: String? = null,
) {
    fun mergeWithNewQuotes(observeResult: QuotesObserveResult): QuotesPresentationFeatureState =
        when (val update = observeResult.update) {
            is QuotesUpdate.Snapshot -> mergeSnapshot(observeResult.params.tickers, update.quotes)
            QuotesUpdate.Disconnected -> onDisconnected()
        }

    private fun mergeSnapshot(
        newTickers: List<String>,
        newQuotes: List<QuoteDomain>,
    ): QuotesPresentationFeatureState {
        val updatedQuotesByTicker =
            newQuotes.fold(quotesByTicker) { acc, newQuote ->
                val previousTracked = acc[newQuote.ticker]
                val direction =
                    Quotir.directionOf(
                        previousValue = previousTracked?.quote?.lastPrice,
                        currentValue = newQuote.lastPrice,
                    )
                // revision растёт только при реальном изменении цены (direction != NONE), чтобы
                // flashToken строки оставался стабильным между "пустыми" снэпшотами (когда меняется
                // другой тикер) и не обрывал уже идущую анимацию подсветки досрочно.
                val revision =
                    if (direction == Quotir.Direction.NONE) {
                        previousTracked?.revision ?: 0L
                    } else {
                        (previousTracked?.revision ?: 0L) + 1
                    }
                acc.put(
                    newQuote.ticker,
                    TrackedQuote(
                        quote = newQuote,
                        direction = direction,
                        revision = revision,
                    ),
                )
            }
        return copy(
            tickers = newTickers,
            quotesByTicker = updatedQuotesByTicker,
            error = null,
        )
    }

    /**
     * Пока не было ни одного успешного снэпшота — считаем это отсутствием интернета.
     * Если данные уже были, молча ждём переподключения (оно и так идёт с backoff внутри репозитория).
     */
    private fun onDisconnected(): QuotesPresentationFeatureState {
        if (tickers.isNotEmpty()) return this
        return copy(error = NO_INTERNET_MESSAGE)
    }

    data class TrackedQuote(
        val quote: QuoteDomain,
        val direction: Quotir.Direction,
        val revision: Long = 0L,
    )

    private companion object {
        const val NO_INTERNET_MESSAGE = "Нет подключения к интернету"
    }
}
