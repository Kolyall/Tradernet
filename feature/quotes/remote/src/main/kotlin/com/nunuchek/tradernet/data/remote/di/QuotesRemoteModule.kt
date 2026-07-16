package com.nunuchek.tradernet.data.remote.di

import com.nunuchek.tradernet.data.remote.repository.QuotesRemoteRepositoryImpl
import com.nunuchek.tradernet.data.repository.remote.QuotesRemoteRepository
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.module

val quotesRemoteModule =
    module {
        factoryOf(::QuotesRemoteRepositoryImpl) bind QuotesRemoteRepository::class
    }
