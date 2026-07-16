package com.nunuchek.tradernet.feature.quotes

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nunuchek.tradernet.feature.quotes.component.QuotesPresentationQuoteRow
import org.koin.androidx.compose.koinViewModel

@Composable
fun QuotesPresentationScreen(modifier: Modifier = Modifier) {
    val viewModel: QuotesPresentationViewModel = koinViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()

    when (val current = state) {
        is QuotesPresentationUiState.Loading -> {
            QuotesPresentationLoading(modifier = modifier)
        }

        is QuotesPresentationUiState.Error -> {
            QuotesPresentationError(modifier = modifier, current = current)
        }

        is QuotesPresentationUiState.Content -> {
            QuotesPresentationContent(modifier = modifier, current = current)
        }
    }
}

@Composable
private fun QuotesPresentationContent(
    modifier: Modifier,
    current: QuotesPresentationUiState.Content,
) {
    LazyColumn(modifier = modifier.fillMaxSize()) {
        items(items = current.quotes, key = { it.ticker }) { model ->
            QuotesPresentationQuoteRow(
                logoUrl = model.logoUrl,
                ticker = model.ticker,
                subtitle = model.subtitle,
                priceText = model.priceText,
                changePointsText = model.changePointsText,
                percentText = model.percentText,
                isPositive = model.isPositive,
                flashDirection = model.flashDirection,
                flashToken = model.updateToken,
            )
        }
    }
}

@Composable
private fun QuotesPresentationError(
    modifier: Modifier,
    current: QuotesPresentationUiState.Error,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(current.message)
    }
}

@Composable
private fun QuotesPresentationLoading(modifier: Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}
