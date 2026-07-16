package com.nunuchek.tradernet.data.remote

import com.google.gson.Gson
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener

private const val SUBSCRIBE_EVENT = "quotes"

/** Одна попытка WebSocket-соединения: подписывается на тикеры и коллбэчит кадры/разрыв. */
internal class QuotesRemoteSocketSession(
    private val client: OkHttpClient,
    private val gson: Gson,
    private val socketUrl: String,
    private val tickers: List<String>,
    private val onFrame: (QuotesRemoteParsedFrame.QuoteFrame) -> Unit,
    private val onDisconnected: (Throwable?) -> Unit,
) {
    private val parser = QuotesRemoteFrameParser(gson)
    private var webSocket: WebSocket? = null

    fun connect() {
        val request = Request.Builder().url(socketUrl).build()
        webSocket =
            client.newWebSocket(
                request = request,
                listener =
                    object : WebSocketListener() {
                        override fun onOpen(
                            webSocket: WebSocket,
                            response: Response,
                        ) {
                            webSocket.send(gson.toJson(listOf(SUBSCRIBE_EVENT, tickers)))
                        }

                        override fun onMessage(
                            webSocket: WebSocket,
                            text: String,
                        ) {
                            when (val parsedFrame = parser.parse(text)) {
                                QuotesRemoteParsedFrame.Ignored -> {
                                    // nothing
                                }

                                is QuotesRemoteParsedFrame.QuoteFrame -> {
                                    onFrame(parsedFrame)
                                }
                            }
                        }

                        override fun onFailure(
                            webSocket: WebSocket,
                            t: Throwable,
                            response: Response?,
                        ) {
                            onDisconnected(t)
                        }

                        override fun onClosed(
                            webSocket: WebSocket,
                            code: Int,
                            reason: String,
                        ) {
                            onDisconnected(null)
                        }
                    },
            )
    }

    fun close() {
        webSocket?.close(1000, "client closed")
        webSocket = null
    }
}
