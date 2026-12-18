package com.akumaki.pelican

import com.akumaki.pelican.core.ZipUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** Package archives are unpacked with commons-compress, upgraded for its known vulnerabilities. */
class ZipUtilsTest {
    @get:Rule
    val temp = TemporaryFolder()

    private fun zip(vararg entries: Pair<String, String>): File {
        val file = temp.newFile("test.zip")
        ZipOutputStream(file.outputStream()).use { out ->
            entries.forEach { (name, text) ->
                out.putNextEntry(ZipEntry(name))
                out.write(text.toByteArray())
                out.closeEntry()
            }
        }
        return file
    }

    @Test
    fun extractsFilesAndFolders() {
        val target = temp.newFolder("out")
        ZipUtils.unzip(zip("bin/tool" to "x", "readme.txt" to "hello"), target)
        assertEquals("x", File(target, "bin/tool").readText())
        assertEquals("hello", File(target, "readme.txt").readText())
    }

    @Test
    fun extractsFromAStream() {
        val target = temp.newFolder("stream")
        zip("a/b.txt" to "c").inputStream().use { ZipUtils.unzip(it, target) }
        assertEquals("c", File(target, "a/b.txt").readText())
    }

    @Test
    fun entriesOutsideTheTargetAreRejected() {
        val target = temp.newFolder("safe")
        val archive = zip("../evil.txt" to "nope")
        assertThrows(IllegalAccessException::class.java) { ZipUtils.unzip(archive, target) }
        assertFalse(File(target.parentFile, "evil.txt").exists())
    }
}
