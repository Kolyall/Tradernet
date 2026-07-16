package com.nunuchek.tradernet.feature.quotes

import app.cash.turbine.test
import com.nunuchek.tradernet.domain.model.QuoteDomain
import com.nunuchek.tradernet.domain.model.QuotesUpdate
import com.nunuchek.tradernet.domain.repository.QuotesDataRepository
import com.nunuchek.tradernet.domain.usecase.QuotesObserveUseCase
import com.nunuchek.tradernet.feature.quotes.mapper.QuotesPresentationUiMapper
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal

private class FakeQuotesDataRepository : QuotesDataRepository {
    val channel = Channel<QuotesUpdate>(Channel.UNLIMITED)

    override fun observeQuotes(tickers: List<String>): Flow<QuotesUpdate> = channel.receiveAsFlow()
}

private class ThrowingQuotesDataRepository(
    private val error: Throwable,
) : QuotesDataRepository {
    override fun observeQuotes(tickers: List<String>): Flow<QuotesUpdate> = flow { throw error }
}

class QuotesPresentationViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun sberQuote() =
        QuoteDomain(
            ticker = "SBER",
            name = "Sberbank",
            exchange = "MOEX",
            lastPrice = BigDecimal("100"),
            changePoints = BigDecimal("1"),
            changePercent = BigDecimal("1"),
            minStep = BigDecimal("0.01"),
        )

    @Test
    fun `initial state is Loading`() =
        runTest {
            val viewModel =
                QuotesPresentationViewModel(
                    QuotesObserveUseCase(FakeQuotesDataRepository()),
                    QuotesPresentationUiMapper(),
                )

            viewModel.state.test {
                assertEquals(QuotesPresentationUiState.Loading, awaitItem())
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `emits Content once the use case delivers a snapshot`() =
        runTest {
            val repository = FakeQuotesDataRepository()
            val viewModel =
                QuotesPresentationViewModel(QuotesObserveUseCase(repository), QuotesPresentationUiMapper())

            viewModel.state.test {
                assertEquals(QuotesPresentationUiState.Loading, awaitItem())

                repository.channel.trySend(QuotesUpdate.Snapshot(listOf(sberQuote())))

                val content = awaitItem() as QuotesPresentationUiState.Content
                assertEquals(1, content.quotes.size)
                assertEquals("SBER", content.quotes.single().ticker)

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `emits Error when the quotes stream fails`() =
        runTest {
            val repository = ThrowingQuotesDataRepository(RuntimeException("network down"))
            val viewModel =
                QuotesPresentationViewModel(QuotesObserveUseCase(repository), QuotesPresentationUiMapper())

            viewModel.state.test {
                assertEquals(QuotesPresentationUiState.Loading, awaitItem())

                val error = awaitItem() as QuotesPresentationUiState.Error
                assertEquals("network down", error.message)

                cancelAndIgnoreRemainingEvents()
            }
        }
}
