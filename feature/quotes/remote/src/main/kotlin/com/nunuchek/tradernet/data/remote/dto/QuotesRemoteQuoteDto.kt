package com.nunuchek.tradernet.data.remote.dto

import com.google.gson.annotations.SerializedName
import java.math.BigDecimal

/**
 * Все поля nullable намеренно: "q"-кадр с "init":0 содержит только изменившиеся поля,
 * отсутствие поля в JSON должно означать "значение не изменилось", а не 0/пусто.
 */
internal data class QuotesRemoteQuoteDto(
    @SerializedName("c") val ticker: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("ltr") val exchange: String? = null,
    @SerializedName("ltp") val lastPrice: BigDecimal? = null,
    @SerializedName("chg") val changePoints: BigDecimal? = null,
    @SerializedName("pcp") val changePercent: BigDecimal? = null,
    @SerializedName("min_step") val minStep: BigDecimal? = null,
    @SerializedName("init") val init: Int? = null,
)
