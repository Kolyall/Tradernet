package com.nunuchek.tradernet.feature.quotes.model

import androidx.compose.runtime.Immutable
import com.nunuchek.tradernet.feature.quotes.component.QuotesPresentationFlashDirection

@Immutable
internal data class QuotesPresentationUiModel(
    val ticker: String,
    val logoUrl: String,
    val subtitle: String,
    val priceText: String,
    val changePointsText: String,
    val percentText: String,
    val isPositive: Boolean,
    val flashDirection: QuotesPresentationFlashDirection,
    // Ревизия конкретного тикера (см. QuotesPresentationFeatureState.TrackedQuote.revision) —
    // растёт только когда цена реально меняется (flashDirection != NONE), а не на каждый снэпшот
    // с сокета. Передаётся в QuoteRow как flashToken и служит ключом для LaunchedEffect: смена
    // значения перезапускает вспышку подсветки, даже если направление изменения повторяется.
    val updateToken: Long,
)
