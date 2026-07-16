package com.nunuchek.tradernet.di

import com.nunuchek.tradernet.BuildConfig
import com.nunuchek.tradernet.data.remote.repository.QuotesRemoteSocketUrl
import org.koin.dsl.module

val appConfigModule =
    module {
        single<QuotesRemoteSocketUrl> { QuotesRemoteSocketUrl(BuildConfig.SOCKET_URL) }
    }
