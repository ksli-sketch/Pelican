package com.deniscerri.ytdl

import com.deniscerri.ytdl.database.Migrations
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Test

class MigrationsTest {
    private fun decode(json: String): List<String> = Gson().fromJson(json, Array<String>::class.java).toList()

    @Test
    fun pathWithQuotesBackslashesAndApostrophesRoundTrips() {
        val path = """/storage/emulated/0/Download/It's "a" \ test.mp4"""
        assertEquals(listOf(path), decode(Migrations.pathListJson(path)))
    }

    @Test
    fun missingPathDoesNotCrashAndKeepsOneEntry() {
        assertEquals(listOf(""), decode(Migrations.pathListJson(null)))
    }
}
