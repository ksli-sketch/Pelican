package com.deniscerri.ytdl.ui.more.terminal

/**
 * Turns untrusted text (a shared link, a picked path) into a single literal shell word
 * before it is typed into a terminal session.
 */
object ShellQuote {

    /**
     * Drops control characters. Written to a terminal, a newline or carriage return presses
     * Enter, and ESC or other control codes can drive the line editor. Tabs become spaces.
     */
    fun stripControlChars(text: String): String = buildString(text.length) {
        for (c in text) {
            when {
                c == '\t' -> append(' ')
                c.code < 0x20 || c.code == 0x7f || c.code in 0x80..0x9f -> Unit
                else -> append(c)
            }
        }
    }

    /**
     * Single-quotes text for POSIX shells (sh, mksh, bash), so it reaches the command as one
     * argument with no variable expansion, command substitution or globbing.
     */
    fun quote(text: String): String =
        "'" + stripControlChars(text).replace("'", "'\\''") + "'"
}
