package com.akumaki.pelican

import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import java.util.IllegalFormatException
import java.util.Locale
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Every translation of a string that the app formats with arguments has to accept the same arguments,
 * otherwise String.format throws at runtime in that language only.
 */
class TranslationFormatTest {
    private val resDir = listOf(File("src/main/res"), File("app/src/main/res")).first { it.isDirectory }
    private val specifier = Regex("""%(\d+\$)?[-#+ 0,(]*\d*(\.\d+)?([a-zA-Z%])""")

    /** name -> text, plurals as name#quantity */
    private fun read(file: File): Map<String, String> {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        val out = mutableMapOf<String, String>()
        val strings = doc.getElementsByTagName("string")
        for (i in 0 until strings.length) {
            val e = strings.item(i) as Element
            if (e.getAttribute("formatted") == "false") continue
            out[e.getAttribute("name")] = unescape(e.textContent)
        }
        val plurals = doc.getElementsByTagName("plurals")
        for (i in 0 until plurals.length) {
            val p = plurals.item(i) as Element
            val items = p.getElementsByTagName("item")
            for (j in 0 until items.length) {
                val item = items.item(j) as Element
                out[p.getAttribute("name") + "#" + item.getAttribute("quantity")] = unescape(item.textContent)
            }
        }
        return out
    }

    private fun unescape(text: String) = text.replace("\\'", "'").replace("\\\"", "\"").replace("\\n", "\n").replace("\\@", "@")

    private fun args(english: String): Array<Any>? {
        val conversions = specifier.findAll(english).map { it.groupValues[3] }.filter { it != "%" && it != "n" }.toList()
        if (conversions.isEmpty()) return null
        val positional = specifier.findAll(english).mapNotNull { it.groupValues[1].removeSuffix("$").toIntOrNull() }.maxOrNull() ?: 0
        val count = maxOf(conversions.size, positional)
        return Array(count) { i ->
            when (conversions.getOrElse(i) { conversions.last() }.lowercase()) {
                "d", "x", "o" -> 1
                "f", "e", "g" -> 1.5
                else -> "x"
            }
        }
    }

    @Test
    fun translatedFormatStringsAcceptTheEnglishArguments() {
        val english = read(File(resDir, "values/strings.xml"))
        val problems = mutableListOf<String>()
        resDir.listFiles { f -> f.isDirectory && f.name.startsWith("values-") }!!.sorted().forEach { dir ->
            val file = File(dir, "strings.xml")
            if (!file.exists()) return@forEach
            read(file).forEach { (name, text) ->
                val base = english[name] ?: english[name.substringBefore('#') + "#other"] ?: return@forEach
                val arguments = args(base) ?: return@forEach
                try {
                    String.format(Locale.ROOT, text, *arguments)
                } catch (e: IllegalFormatException) {
                    problems += "${dir.name}/$name: \"$text\" (${e.javaClass.simpleName})"
                }
            }
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    @Test
    fun noTranslationIsALink() {
        val problems = resDir.listFiles { f -> f.isDirectory && f.name.startsWith("values") }!!.flatMap { dir ->
            val file = File(dir, "strings.xml")
            if (!file.exists()) emptyList() else read(file).filterValues { it.trim().matches(Regex("https?://\\S+")) }.keys.map { "${dir.name}/$it" }
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }
}
