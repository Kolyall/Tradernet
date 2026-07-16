package com.nunuchek.tradernet.domain.usecase

import com.nunuchek.tradernet.domain.model.QuotesUpdate
import com.nunuchek.tradernet.domain.model.TrackedTickers
import com.nunuchek.tradernet.domain.repository.QuotesDataRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class QuotesObserveUseCase(
    private val repository: QuotesDataRepository,
) {
    data class Params(
        val tickers: List<String> = TrackedTickers.ALL,
    )

    data class QuotesObserveResult(
        val params: Params,
        val update: QuotesUpdate,
    )

    operator fun invoke(params: Params = Params()): Flow<QuotesObserveResult> =
        repository
            .observeQuotes(params.tickers)
            .map { update -> QuotesObserveResult(params, update) }
}
