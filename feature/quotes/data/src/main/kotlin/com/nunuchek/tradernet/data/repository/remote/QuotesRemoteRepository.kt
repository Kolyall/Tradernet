package com.nunuchek.tradernet.data.repository.remote

import com.nunuchek.tradernet.domain.model.QuotesUpdate
import kotlinx.coroutines.flow.Flow

interface QuotesRemoteRepository {
    fun observeQuotes(tickers: List<String>): Flow<QuotesUpdate>
}
