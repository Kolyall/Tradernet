package com.nunuchek.tradernet.data.remote

import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonParser
import com.nunuchek.tradernet.data.remote.dto.QuotesRemoteQuoteDto

internal sealed interface QuotesRemoteParsedFrame {
    data class QuoteFrame(
        val dto: QuotesRemoteQuoteDto,
    ) : QuotesRemoteParsedFrame

    data object Ignored : QuotesRemoteParsedFrame
}

/**
 * Разбирает сырой текстовый кадр сокета. Кадры позиционно разнородны
 * (["userData", {...}] или ["q", {...}, "wstm=..."]), поэтому парсим вручную через
 * JsonArray, а не через единый Gson TypeAdapter на весь массив.
 */
internal class QuotesRemoteFrameParser(
    private val gson: Gson,
) {
    fun parse(text: String): QuotesRemoteParsedFrame {
        val root =
            runCatching { JsonParser.parseString(text).asJsonArray }.getOrNull()
                ?: return QuotesRemoteParsedFrame.Ignored
        if (root.size() < 2) return QuotesRemoteParsedFrame.Ignored

        val eventElement = root[0]
        val event = if (eventElement.isJsonPrimitive) eventElement.asString else null
        if (event != "q") return QuotesRemoteParsedFrame.Ignored

        return runCatching {
            root[1].toObject<QuotesRemoteQuoteDto>(gson)
        }.getOrNull()?.let {
            QuotesRemoteParsedFrame.QuoteFrame(it)
        } ?: QuotesRemoteParsedFrame.Ignored
    }
}

private inline fun <reified T> JsonElement.toObject(gson: Gson): T? = gson.fromJson(this, T::class.java)
