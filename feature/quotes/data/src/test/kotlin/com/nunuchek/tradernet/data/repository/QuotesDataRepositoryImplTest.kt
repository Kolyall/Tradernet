package com.nunuchek.tradernet.data.repository

import app.cash.turbine.test
import com.nunuchek.tradernet.data.repository.remote.QuotesRemoteRepository
import com.nunuchek.tradernet.domain.model.QuoteDomain
import com.nunuchek.tradernet.domain.model.QuotesUpdate
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class QuotesDataRepositoryImplTest {
    @Test
    fun `observeQuotes delegates to remote repository with same tickers`() =
        runTest {
            val tickers = listOf("SBER", "GAZP")
            val update =
                QuotesUpdate.Snapshot(
                    quotes =
                        listOf(
                            QuoteDomain(
                                ticker = "SBER",
                                name = "Sberbank",
                                exchange = "MOEX",
                                lastPrice = BigDecimal("100"),
                                changePoints = BigDecimal.ZERO,
                                changePercent = BigDecimal.ZERO,
                                minStep = BigDecimal("0.01"),
                            ),
                        ),
                )
            val remoteRepository =
                mockk<QuotesRemoteRepository> {
                    every { observeQuotes(tickers) } returns flowOf(update)
                }
            val repository = QuotesDataRepositoryImpl(remoteRepository)

            repository.observeQuotes(tickers).test {
                assertEquals(update, awaitItem())
                awaitComplete()
            }

            verify(exactly = 1) { remoteRepository.observeQuotes(tickers) }
        }
}
