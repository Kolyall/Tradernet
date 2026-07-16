package com.nunuchek.tradernet

import android.app.Application
import com.nunuchek.tradernet.data.di.quotesDataModule
import com.nunuchek.tradernet.data.remote.di.quotesRemoteModule
import com.nunuchek.tradernet.data.remote.repository.QUOTES_SOCKET_LOGGER_NAME
import com.nunuchek.tradernet.di.appConfigModule
import com.nunuchek.tradernet.feature.quotes.di.quotesPresentationFeatureModule
import com.nunuchek.tradernet.logging.AppLogcatLoggerBridge
import com.nunuchek.tradernet.logging.AppTimberInitializer
import com.nunuchek.tradernet.network.di.networkRemoteModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class AppTradernetApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppTimberInitializer(BuildConfig.DEBUG).install()
        AppLogcatLoggerBridge(QUOTES_SOCKET_LOGGER_NAME).install()

        startKoin {
            androidContext(this@AppTradernetApplication)
            modules(
                appConfigModule,
                quotesRemoteModule,
                networkRemoteModule,
                quotesDataModule,
                quotesPresentationFeatureModule,
            )
            // TODO: после добавления app/kotzilla.json убрать `kotzilla { enabled = false }`
            // из app/build.gradle.kts и раскомментировать (появится io.kotzilla.generated.monitoring):
            // if (BuildConfig.DEBUG) monitoring()
        }
    }
}
