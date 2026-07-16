package com.nunuchek.tradernet.domain.repository

import com.nunuchek.tradernet.domain.model.QuotesUpdate
import kotlinx.coroutines.flow.Flow

interface QuotesDataRepository {
    /**
     * При каждом обновлении любого тикера эмитит [QuotesUpdate.Snapshot] с полным текущим
     * снэпшотом по всем тикерам из [tickers] (частичные дельты с сервера уже смёржены в
     * снэпшоты, порядок элементов списка не гарантирован — упорядочивание строит вызывающая
     * сторона). При обрыве соединения (в т.ч. до первого успешного подключения) эмитит
     * [QuotesUpdate.Disconnected] — переподключение с backoff обрабатывается внутри реализации,
     * Flow при этом не завершается.
     */
    fun observeQuotes(tickers: List<String>): Flow<QuotesUpdate>
}
