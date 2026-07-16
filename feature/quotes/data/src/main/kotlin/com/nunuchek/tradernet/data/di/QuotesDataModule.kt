package com.nunuchek.tradernet.data.di

import com.nunuchek.tradernet.data.repository.QuotesDataRepositoryImpl
import com.nunuchek.tradernet.domain.repository.QuotesDataRepository
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val quotesDataModule =
    module {
        singleOf(::QuotesDataRepositoryImpl) bind QuotesDataRepository::class
    }
