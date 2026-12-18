package com.deniscerri.ytdl

import com.deniscerri.ytdl.database.enums.DownloadType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DownloadTypeTest {
    @Test
    fun parsesDocumentedIntentValuesIgnoringCase() {
        assertEquals(DownloadType.audio, DownloadType.fromName("audio"))
        assertEquals(DownloadType.video, DownloadType.fromName("VIDEO"))
        assertEquals(DownloadType.command, DownloadType.fromName(" Command "))
    }

    @Test
    fun unknownOrMissingValuesAreNullInsteadOfThrowing() {
        assertNull(DownloadType.fromName(null))
        assertNull(DownloadType.fromName(""))
        assertNull(DownloadType.fromName("mp3"))
    }
}
