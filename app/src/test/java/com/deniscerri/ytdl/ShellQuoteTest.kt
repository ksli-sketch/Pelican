package com.deniscerri.ytdl

import com.deniscerri.ytdl.ui.more.terminal.ShellQuote
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class ShellQuoteTest {
    @Test
    fun wrapsPlainTextInSingleQuotes() {
        assertEquals("'https://example.com/watch?v=1&t=2'", ShellQuote.quote("https://example.com/watch?v=1&t=2"))
    }

    @Test
    fun newlinesCannotRunASecondCommand() {
        val quoted = ShellQuote.quote("https://a.b\"\nrm -rf ~\n")
        assertFalse(quoted.contains('\n'))
        assertFalse(quoted.contains('\r'))
        assertEquals("'https://a.b\"rm -rf ~'", quoted)
    }

    @Test
    fun commandSubstitutionStaysLiteral() {
        // inside single quotes the shell expands nothing
        assertEquals("'\$(id) `id` \${HOME}'", ShellQuote.quote("\$(id) `id` \${HOME}"))
    }

    @Test
    fun singleQuotesAreClosedEscapedAndReopened() {
        assertEquals("'it'\\''s'", ShellQuote.quote("it's"))
    }

    @Test
    fun controlCharactersAreDroppedAndTabsBecomeSpaces() {
        assertEquals("a[2Jb c", ShellQuote.stripControlChars("a\u001b[2Jb\u0003\tc\u007f\u0085"))
    }
}
