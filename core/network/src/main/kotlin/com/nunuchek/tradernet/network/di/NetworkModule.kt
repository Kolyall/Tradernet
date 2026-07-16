package com.nunuchek.tradernet.network.di

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import org.koin.dsl.module
import java.util.concurrent.TimeUnit

val networkRemoteModule =
    module {
        single<Gson> { GsonBuilder().create() }
        single<OkHttpClient> {
            OkHttpClient
                .Builder()
                .pingInterval(20, TimeUnit.SECONDS)
                .build()
        }
    }
