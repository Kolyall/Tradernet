package com.nunuchek.tradernet.domain.usecase

import app.cash.turbine.test
import com.nunuchek.tradernet.domain.model.QuotesUpdate
import com.nunuchek.tradernet.domain.repository.QuotesDataRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

private class FakeQuotesDataRepository(
    private val update: QuotesUpdate,
) : QuotesDataRepository {
    var lastRequestedTickers: List<String>? = null

    override fun observeQuotes(tickers: List<String>): Flow<QuotesUpdate> {
        lastRequestedTickers = tickers
        return flowOf(update)
    }
}

class QuotesObserveUseCaseTest {
    @Test
    fun `invoke requests all tracked tickers by default`() =
        runTest {
            val repository = FakeQuotesDataRepository(QuotesUpdate.Disconnected)
            val useCase = QuotesObserveUseCase(repository)

            useCase().test {
                awaitItem()
                awaitComplete()
            }

            assertEquals(QuotesObserveUseCase.Params().tickers, repository.lastRequestedTickers)
        }

    @Test
    fun `invoke wraps repository update together with requested params`() =
        runTest {
            val update = QuotesUpdate.Disconnected
            val repository = FakeQuotesDataRepository(update)
            val useCase = QuotesObserveUseCase(repository)
            val params = QuotesObserveUseCase.Params(tickers = listOf("SBER", "GAZP"))

            useCase(params).test {
                val result = awaitItem()
                assertEquals(params, result.params)
                assertEquals(update, result.update)
                awaitComplete()
            }

            assertEquals(listOf("SBER", "GAZP"), repository.lastRequestedTickers)
        }
}
