package com.akumaki.pelican

import com.akumaki.pelican.core.packages.PluginSignatureVerifier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PluginSignatureVerifierTest {
    private val trusted = "263645cb5272eb290759fe1f59149ae24df6ce171e9f6666eead981d3fc64c95"
    private val other = "aa".repeat(32)

    @Test
    fun sha256IsLowercaseHex() {
        assertEquals(
            "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
            PluginSignatureVerifier.sha256Hex(ByteArray(0))
        )
    }

    @Test
    fun digestsCompareWithoutColonsOrCase() {
        val colons = trusted.uppercase().chunked(2).joinToString(":")
        assertTrue(PluginSignatureVerifier.isTrusted(listOf(colons), false, listOf(trusted)))
    }

    @Test
    fun unknownSignerIsRejected() {
        assertFalse(PluginSignatureVerifier.isTrusted(listOf(other), false, PluginSignatureVerifier.TRUSTED_PUBLISHER_DIGESTS))
    }

    @Test
    fun publisherKeyIsTrusted() {
        assertTrue(PluginSignatureVerifier.isTrusted(listOf(trusted), false, PluginSignatureVerifier.TRUSTED_PUBLISHER_DIGESTS))
    }

    @Test
    fun rotatedSingleSignerIsTrustedThroughItsLineage() {
        assertTrue(PluginSignatureVerifier.isTrusted(listOf(trusted, other), false, listOf(trusted)))
    }

    @Test
    fun everySignerMustBeTrustedWhenThereAreSeveral() {
        assertFalse(PluginSignatureVerifier.isTrusted(listOf(trusted, other), true, listOf(trusted)))
        assertTrue(PluginSignatureVerifier.isTrusted(listOf(trusted, other), true, listOf(trusted, other)))
    }

    @Test
    fun missingSignaturesAreRejected() {
        assertFalse(PluginSignatureVerifier.isTrusted(emptyList(), false, listOf(trusted)))
        assertFalse(PluginSignatureVerifier.isTrusted(listOf(""), true, listOf("")))
    }
}
