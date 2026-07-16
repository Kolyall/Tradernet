package com.nunuchek.tradernet.feature.quotes

import androidx.compose.runtime.Immutable
import com.nunuchek.tradernet.feature.quotes.model.QuotesPresentationUiModel
import kotlinx.collections.immutable.ImmutableList

@Immutable
internal sealed interface QuotesPresentationUiState {
    data object Loading : QuotesPresentationUiState

    data class Content(
        val quotes: ImmutableList<QuotesPresentationUiModel>,
    ) : QuotesPresentationUiState

    data class Error(
        val message: String,
    ) : QuotesPresentationUiState
}
