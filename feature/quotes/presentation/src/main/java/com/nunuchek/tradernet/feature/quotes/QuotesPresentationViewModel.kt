package com.nunuchek.tradernet.feature.quotes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nunuchek.tradernet.domain.usecase.QuotesObserveUseCase
import com.nunuchek.tradernet.feature.quotes.mapper.QuotesPresentationUiMapper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import timber.log.Timber

internal class QuotesPresentationViewModel(
    private val quotesObserveUseCase: QuotesObserveUseCase,
    private val uiMapper: QuotesPresentationUiMapper,
) : ViewModel() {
    private val _state = MutableStateFlow(QuotesPresentationFeatureState())
    val state: StateFlow<QuotesPresentationUiState> =
        _state
            .map(uiMapper::map)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = uiMapper.map(_state.value),
            )

    init {
        quotesObserveUseCase()
            .onEach { observeResult -> _state.update { it.mergeWithNewQuotes(observeResult) } }
            .flowOn(Dispatchers.Default)
            .catch { error ->
                Timber.e(error, "Quotes stream failed")
                _state.update { it.copy(error = error.message ?: "Connection error") }
            }.launchIn(viewModelScope)
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
