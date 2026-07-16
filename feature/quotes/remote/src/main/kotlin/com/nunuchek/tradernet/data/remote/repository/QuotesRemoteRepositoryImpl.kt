package com.nunuchek.tradernet.data.remote.repository

import com.google.gson.Gson
import com.nunuchek.tradernet.data.remote.QuotesRemoteSocketSession
import com.nunuchek.tradernet.data.remote.dto.QuotesRemoteQuoteDto
import com.nunuchek.tradernet.data.remote.mapper.toDomain
import com.nunuchek.tradernet.data.remote.mergeSnapshot
import com.nunuchek.tradernet.data.repository.remote.QuotesRemoteRepository
import com.nunuchek.tradernet.domain.model.QuotesUpdate
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.channels.trySendBlocking
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import java.util.logging.Logger
import kotlin.math.min
import kotlin.math.pow
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

private const val BASE_RECONNECT_DELAY_MS = 1_000L
private const val MAX_RECONNECT_DELAY_MS = 30_000L

/** Имя java.util.logging.Logger сокета котировок — на него подписывается AppTradernetApplication. */
const val QUOTES_SOCKET_LOGGER_NAME = "QuotesSocket"

@JvmInline
value class QuotesRemoteSocketUrl(
    val value: String,
)

internal class QuotesRemoteRepositoryImpl(
    private val client: OkHttpClient,
    private val gson: Gson,
    private val socketUrl: QuotesRemoteSocketUrl,
) : QuotesRemoteRepository {
    private val logger: Logger = Logger.getLogger(QUOTES_SOCKET_LOGGER_NAME)

    override fun observeQuotes(tickers: List<String>): Flow<QuotesUpdate> =
        callbackFlow {
            val store = mutableMapOf<String, QuotesRemoteQuoteDto>()
            var session: QuotesRemoteSocketSession? = null
            var reconnectAttempt = 0

            fun scheduleConnect(delay: Duration) {
                launch {
                    if (delay > Duration.ZERO) {
                        delay(delay)
                    }
                    logger.info("Connecting to Tradernet socket (attempt=$reconnectAttempt)")
                    session =
                        QuotesRemoteSocketSession(
                            client = client,
                            gson = gson,
                            socketUrl = socketUrl.value,
                            tickers = tickers,
                            onFrame = { frame ->
                                val ticker = frame.dto.ticker
                                if (ticker != null) {
                                    reconnectAttempt = 0
                                    val merged = mergeSnapshot(store[ticker], frame.dto)
                                    store[ticker] = merged
                                    logger.info("onFrame (store.size=${store.values.size})")

                                    trySendBlocking(QuotesUpdate.Snapshot(store.values.mapNotNull { it.toDomain() }))
                                }
                            },
                            onDisconnected = { error ->
                                logger.warning("Tradernet socket disconnected: ${error?.message}")
                                val nextDelay =
                                    min(
                                        MAX_RECONNECT_DELAY_MS,
                                        (BASE_RECONNECT_DELAY_MS * 2.0.pow(reconnectAttempt)).toLong(),
                                    )
                                reconnectAttempt++
                                scheduleConnect(nextDelay.milliseconds)
                                trySend(QuotesUpdate.Disconnected)
                            },
                        ).also { it.connect() }
                }
            }

            scheduleConnect(Duration.ZERO)

            awaitClose {
                session?.close()
            }
        }
}
