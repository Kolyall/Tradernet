package com.nunuchek.tradernet.data.remote

import com.google.gson.Gson
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.junit.Assert.assertEquals
import org.junit.Test

class QuotesRemoteSocketSessionTest {
    private val gson = Gson()
    private val client = mockk<OkHttpClient>()
    private val webSocket = mockk<WebSocket>(relaxed = true)
    private val response = mockk<Response>(relaxed = true)
    private val listenerSlot = slot<WebSocketListener>()

    private fun newSession(
        tickers: List<String> = listOf("SBER", "GAZP"),
        onFrame: (QuotesRemoteParsedFrame.QuoteFrame) -> Unit = {},
        onDisconnected: (Throwable?) -> Unit = {},
    ): QuotesRemoteSocketSession {
        every { client.newWebSocket(any(), capture(listenerSlot)) } returns webSocket
        return QuotesRemoteSocketSession(
            client = client,
            gson = gson,
            socketUrl = "wss://example.com/socket",
            tickers = tickers,
            onFrame = onFrame,
            onDisconnected = onDisconnected,
        )
    }

    @Test
    fun `connect opens a websocket to the given url`() {
        val session = newSession()

        session.connect()

        val requestSlot = slot<Request>()
        verify { client.newWebSocket(capture(requestSlot), any()) }
        // OkHttp нормализует ws/wss в http/https внутри HttpUrl.
        assertEquals("https://example.com/socket", requestSlot.captured.url.toString())
    }

    @Test
    fun `sends a subscribe frame with tickers on open`() {
        val tickers = listOf("SBER", "GAZP")
        val session = newSession(tickers = tickers)
        session.connect()

        listenerSlot.captured.onOpen(webSocket, response)

        verify { webSocket.send(gson.toJson(listOf("quotes", tickers))) }
    }

    @Test
    fun `forwards parsed quote frames to onFrame`() {
        var received: QuotesRemoteParsedFrame.QuoteFrame? = null
        val session = newSession(onFrame = { received = it })
        session.connect()

        listenerSlot.captured.onMessage(webSocket, """["q", {"c":"SBER","ltp":100}]""")

        assertEquals("SBER", received?.dto?.ticker)
    }

    @Test
    fun `does not call onFrame for ignored messages`() {
        var callCount = 0
        val session = newSession(onFrame = { callCount++ })
        session.connect()

        listenerSlot.captured.onMessage(webSocket, """["userData", {}]""")

        assertEquals(0, callCount)
    }

    @Test
    fun `calls onDisconnected with the error on failure`() {
        var receivedError: Throwable? = null
        val session = newSession(onDisconnected = { receivedError = it })
        session.connect()

        val error = RuntimeException("boom")
        listenerSlot.captured.onFailure(webSocket, error, null)

        assertEquals(error, receivedError)
    }

    @Test
    fun `calls onDisconnected with null on graceful close`() {
        var called = false
        var receivedError: Throwable? = RuntimeException("should be overwritten")
        val session =
            newSession(
                onDisconnected = {
                    called = true
                    receivedError = it
                },
            )
        session.connect()

        listenerSlot.captured.onClosed(webSocket, 1000, "bye")

        assertEquals(true, called)
        assertEquals(null, receivedError)
    }

    @Test
    fun `close closes the underlying websocket`() {
        val session = newSession()
        session.connect()

        session.close()

        verify { webSocket.close(1000, "client closed") }
    }
}
