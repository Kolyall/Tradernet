package com.nunuchek.tradernet.logging

import timber.log.Timber

/** Подключает Timber-дерево для вывода в Logcat только в debug-сборках. */
class AppTimberInitializer(
    private val debug: Boolean,
) {
    fun install() {
        if (debug) {
            Timber.plant(Timber.DebugTree())
        }
    }
}
