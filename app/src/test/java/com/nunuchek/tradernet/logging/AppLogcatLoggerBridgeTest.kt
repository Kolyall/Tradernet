package com.nunuchek.tradernet.logging

import android.util.Log
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog
import java.util.logging.Logger

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AppLogcatLoggerBridgeTest {
    @Test
    fun `forwards a severe record to Logcat as an error`() {
        val loggerName = "AppLogcatLoggerBridgeTest.severe"
        AppLogcatLoggerBridge(loggerName).install()

        Logger.getLogger(loggerName).severe("boom")

        val logItem = ShadowLog.getLogsForTag(loggerName).last()
        assertEquals(Log.ERROR, logItem.type)
        assertEquals("boom", logItem.msg)
    }

    @Test
    fun `forwards a warning record to Logcat as a warning`() {
        val loggerName = "AppLogcatLoggerBridgeTest.warning"
        AppLogcatLoggerBridge(loggerName).install()

        Logger.getLogger(loggerName).warning("careful")

        val logItem = ShadowLog.getLogsForTag(loggerName).last()
        assertEquals(Log.WARN, logItem.type)
    }

    @Test
    fun `forwards an info record to Logcat as info`() {
        val loggerName = "AppLogcatLoggerBridgeTest.info"
        AppLogcatLoggerBridge(loggerName).install()

        Logger.getLogger(loggerName).info("hello")

        val logItem = ShadowLog.getLogsForTag(loggerName).last()
        assertEquals(Log.INFO, logItem.type)
    }

    @Test
    fun `forwards a fine record to Logcat as debug`() {
        val loggerName = "AppLogcatLoggerBridgeTest.fine"
        AppLogcatLoggerBridge(loggerName).install()

        Logger.getLogger(loggerName).fine("detail")

        val logItem = ShadowLog.getLogsForTag(loggerName).last()
        assertEquals(Log.DEBUG, logItem.type)
    }

    @Test
    fun `installs a handler for every provided logger name`() {
        val firstLoggerName = "AppLogcatLoggerBridgeTest.first"
        val secondLoggerName = "AppLogcatLoggerBridgeTest.second"
        AppLogcatLoggerBridge(firstLoggerName, secondLoggerName).install()

        Logger.getLogger(firstLoggerName).info("one")
        Logger.getLogger(secondLoggerName).info("two")

        assertTrue(ShadowLog.getLogsForTag(firstLoggerName).isNotEmpty())
        assertTrue(ShadowLog.getLogsForTag(secondLoggerName).isNotEmpty())
    }
}
