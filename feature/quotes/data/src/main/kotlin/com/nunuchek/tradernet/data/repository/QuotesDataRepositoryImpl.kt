package com.nunuchek.tradernet.data.repository

import com.nunuchek.tradernet.data.repository.remote.QuotesRemoteRepository
import com.nunuchek.tradernet.domain.model.QuotesUpdate
import com.nunuchek.tradernet.domain.repository.QuotesDataRepository
import kotlinx.coroutines.flow.Flow

internal class QuotesDataRepositoryImpl(
    private val quotesRemoteRepository: QuotesRemoteRepository,
) : QuotesDataRepository {
    override fun observeQuotes(tickers: List<String>): Flow<QuotesUpdate> = quotesRemoteRepository.observeQuotes(tickers)
}
