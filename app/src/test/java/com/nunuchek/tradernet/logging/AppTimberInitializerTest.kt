package com.nunuchek.tradernet.logging

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import timber.log.Timber

class AppTimberInitializerTest {
    @After
    fun tearDown() {
        Timber.uprootAll()
    }

    @Test
    fun `plants a debug tree when debug is true`() {
        AppTimberInitializer(debug = true).install()

        assertEquals(1, Timber.treeCount)
    }

    @Test
    fun `does not plant a tree when debug is false`() {
        AppTimberInitializer(debug = false).install()

        assertEquals(0, Timber.treeCount)
    }
}
