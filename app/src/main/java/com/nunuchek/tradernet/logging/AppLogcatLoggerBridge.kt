package com.nunuchek.tradernet.logging

import android.util.Log
import java.util.logging.Handler
import java.util.logging.Level
import java.util.logging.LogRecord
import java.util.logging.Logger

/**
 * java.util.logging сам по себе не выводит записи в Logcat — подписывает каждый именованный
 * логгер из [loggerNames] на Handler, пробрасывающий его LogRecord'ы в android.util.Log.
 */
class AppLogcatLoggerBridge(
    private vararg val loggerNames: String,
) {
    fun install() {
        for (loggerName in loggerNames) {
            val logger = Logger.getLogger(loggerName)
            logger.level = Level.ALL
            logger.useParentHandlers = false
            logger.addHandler(
                object : Handler() {
                    override fun publish(record: LogRecord) {
                        if (!isLoggable(record)) return
                        Log.println(record.level.toAndroidPriority(), record.loggerName, record.message)
                    }

                    override fun flush() = Unit

                    override fun close() = Unit
                },
            )
        }
    }

    private fun Level.toAndroidPriority(): Int =
        when {
            intValue() >= Level.SEVERE.intValue() -> Log.ERROR
            intValue() >= Level.WARNING.intValue() -> Log.WARN
            intValue() >= Level.INFO.intValue() -> Log.INFO
            else -> Log.DEBUG
        }
}
