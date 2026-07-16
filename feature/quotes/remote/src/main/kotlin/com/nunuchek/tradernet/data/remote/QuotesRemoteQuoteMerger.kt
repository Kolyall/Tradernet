package com.nunuchek.tradernet.data.remote

import com.nunuchek.tradernet.data.remote.dto.QuotesRemoteQuoteDto

/**
 * "init":1 (или отсутствие сохранённого снэпшота) — полный снэпшот, берём целиком.
 * Иначе — частичная дельта, поэтому мёржим только присутствующие поля в предыдущий снэпшот.
 */
internal fun mergeSnapshot(
    previous: QuotesRemoteQuoteDto?,
    incoming: QuotesRemoteQuoteDto,
): QuotesRemoteQuoteDto {
    if (previous == null || incoming.init == 1) return incoming
    return previous.copy(
        ticker = incoming.ticker ?: previous.ticker,
        name = incoming.name ?: previous.name,
        exchange = incoming.exchange ?: previous.exchange,
        lastPrice = incoming.lastPrice ?: previous.lastPrice,
        changePoints = incoming.changePoints ?: previous.changePoints,
        changePercent = incoming.changePercent ?: previous.changePercent,
        minStep = incoming.minStep ?: previous.minStep,
        init = incoming.init ?: previous.init,
    )
}
