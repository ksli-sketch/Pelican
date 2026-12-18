package com.akumaki.pelican

import com.akumaki.pelican.core.models.YTDLRequest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class YTDLRequestTest {
    @Test
    fun normalUrlsAreUnchanged() {
        val command = YTDLRequest("https://example.com/v").addOption("-f", "best").buildCommand()
        assertEquals(listOf("-f", "best", "https://example.com/v"), command)
    }

    @Test
    fun urlThatLooksLikeAnOptionComesAfterEndOfOptions() {
        val command = YTDLRequest("--exec=touch /sdcard/x").addOption("--newline").buildCommand()
        assertEquals(listOf("--newline", "--", "--exec=touch /sdcard/x"), command)
    }

    @Test
    fun customCommandsStayBeforeTheSeparator() {
        val command = YTDLRequest(listOf("https://a.b", "-o")).addCommands(listOf("--no-playlist")).buildCommand()
        assertEquals(listOf("--no-playlist", "--", "https://a.b", "-o"), command)
    }

    @Test
    fun noSeparatorWithoutUrls() {
        assertFalse(YTDLRequest(emptyList()).addOption("--version").buildCommand().contains("--"))
    }
}
