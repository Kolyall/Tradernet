package com.nunuchek.tradernet.data.remote

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuotesRemoteFrameParserTest {
    private val parser = QuotesRemoteFrameParser(Gson())

    @Test
    fun `parses a valid quote frame`() {
        val frame = parser.parse("""["q", {"c":"SBER","ltp":123.45,"init":1}]""")

        val quoteFrame = frame as? QuotesRemoteParsedFrame.QuoteFrame
        assertTrue(quoteFrame != null)
        assertEquals("SBER", quoteFrame?.dto?.ticker)
    }

    @Test
    fun `ignores frames with an event other than q`() {
        val frame = parser.parse("""["userData", {"foo":"bar"}]""")

        assertEquals(QuotesRemoteParsedFrame.Ignored, frame)
    }

    @Test
    fun `ignores frames that are not a json array`() {
        val frame = parser.parse("""{"c":"SBER"}""")

        assertEquals(QuotesRemoteParsedFrame.Ignored, frame)
    }

    @Test
    fun `ignores frames with fewer than two elements`() {
        val frame = parser.parse("""["q"]""")

        assertEquals(QuotesRemoteParsedFrame.Ignored, frame)
    }

    @Test
    fun `ignores malformed json`() {
        val frame = parser.parse("not json at all")

        assertEquals(QuotesRemoteParsedFrame.Ignored, frame)
    }

    @Test
    fun `ignores frames whose event element is not a primitive`() {
        val frame = parser.parse("""[["q"], {"c":"SBER"}]""")

        assertEquals(QuotesRemoteParsedFrame.Ignored, frame)
    }

    @Test
    fun `ignores frames whose payload cannot be parsed as a dto`() {
        val frame = parser.parse("""["q", "not-an-object"]""")

        assertEquals(QuotesRemoteParsedFrame.Ignored, frame)
    }
}
