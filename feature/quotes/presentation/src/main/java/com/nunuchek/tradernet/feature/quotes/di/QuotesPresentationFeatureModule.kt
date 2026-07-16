package com.nunuchek.tradernet.feature.quotes.di

import com.nunuchek.tradernet.domain.usecase.QuotesObserveUseCase
import com.nunuchek.tradernet.feature.quotes.QuotesPresentationViewModel
import com.nunuchek.tradernet.feature.quotes.mapper.QuotesPresentationUiMapper
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val quotesPresentationFeatureModule =
    module {
        factoryOf(::QuotesPresentationUiMapper)
        factoryOf(::QuotesObserveUseCase)
        viewModelOf(::QuotesPresentationViewModel)
    }
