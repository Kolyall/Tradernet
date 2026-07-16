package com.nunuchek.tradernet.data.remote.repository

import app.cash.turbine.test
import com.google.gson.Gson
import com.nunuchek.tradernet.domain.model.QuotesUpdate
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

@OptIn(ExperimentalCoroutinesApi::class)
class QuotesRemoteRepositoryImplTest {
    private val gson = Gson()
    private val client = mockk<OkHttpClient>()
    private val webSocket = mockk<WebSocket>(relaxed = true)
    private val response = mockk<Response>(relaxed = true)
    private val listeners = mutableListOf<WebSocketListener>()

    private fun newRepository(): QuotesRemoteRepositoryImpl {
        every { client.newWebSocket(any(), any()) } answers {
            listeners += secondArg<WebSocketListener>()
            webSocket
        }
        return QuotesRemoteRepositoryImpl(
            client = client,
            gson = gson,
            socketUrl = QuotesRemoteSocketUrl("wss://example.com/socket"),
        )
    }

    @Test
    fun `emits a snapshot when a quote frame arrives`() =
        runTest {
            val testScope = this
            val repository = newRepository()

            repository.observeQuotes(listOf("SBER")).test {
                testScope.runCurrent()
                listeners.single().onOpen(webSocket, response)
                listeners.single().onMessage(webSocket, """["q", {"c":"SBER","ltp":100,"init":1}]""")

                val snapshot = awaitItem() as QuotesUpdate.Snapshot
                assertEquals(1, snapshot.quotes.size)
                assertEquals("SBER", snapshot.quotes.single().ticker)

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `accumulates quotes for multiple tickers in one snapshot`() =
        runTest {
            val testScope = this
            val repository = newRepository()

            repository.observeQuotes(listOf("SBER", "GAZP")).test {
                testScope.runCurrent()
                val listener = listeners.single()
                listener.onMessage(webSocket, """["q", {"c":"SBER","ltp":100,"init":1}]""")
                val firstSnapshot = awaitItem() as QuotesUpdate.Snapshot
                assertEquals(setOf("SBER"), firstSnapshot.quotes.map { it.ticker }.toSet())

                listener.onMessage(webSocket, """["q", {"c":"GAZP","ltp":200,"init":1}]""")
                val secondSnapshot = awaitItem() as QuotesUpdate.Snapshot
                assertEquals(setOf("SBER", "GAZP"), secondSnapshot.quotes.map { it.ticker }.toSet())

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `merges a partial delta into the previously stored snapshot for the same ticker`() =
        runTest {
            val testScope = this
            val repository = newRepository()

            repository.observeQuotes(listOf("SBER")).test {
                testScope.runCurrent()
                val listener = listeners.single()
                listener.onMessage(webSocket, """["q", {"c":"SBER","name":"Sberbank","ltp":100,"init":1}]""")
                awaitItem()

                listener.onMessage(webSocket, """["q", {"c":"SBER","ltp":105,"init":0}]""")
                val snapshot = awaitItem() as QuotesUpdate.Snapshot
                val quote = snapshot.quotes.single()
                assertEquals("Sberbank", quote.name)
                assertEquals(BigDecimal("105"), quote.lastPrice)

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `emits Disconnected when the socket fails`() =
        runTest {
            val testScope = this
            val repository = newRepository()

            repository.observeQuotes(listOf("SBER")).test {
                testScope.runCurrent()
                listeners.single().onFailure(webSocket, RuntimeException("boom"), null)

                assertEquals(QuotesUpdate.Disconnected, awaitItem())

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `reconnects after a disconnect once the backoff delay elapses`() =
        runTest {
            val testScope = this
            val repository = newRepository()

            repository.observeQuotes(listOf("SBER")).test {
                testScope.runCurrent()
                assertEquals(1, listeners.size)

                listeners[0].onFailure(webSocket, RuntimeException("boom"), null)
                assertEquals(QuotesUpdate.Disconnected, awaitItem())

                testScope.advanceTimeBy(1_001)
                testScope.runCurrent()
                assertEquals(2, listeners.size)

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `closing the flow closes the active socket`() =
        runTest {
            val testScope = this
            val repository = newRepository()

            repository.observeQuotes(listOf("SBER")).test {
                testScope.runCurrent()
                cancelAndIgnoreRemainingEvents()
            }

            verify { webSocket.close(1000, "client closed") }
        }
}
