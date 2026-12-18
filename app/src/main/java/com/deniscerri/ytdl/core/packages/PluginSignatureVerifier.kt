package com.deniscerri.ytdl.core.packages

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import java.security.MessageDigest

/**
 * Plugin packages (python, ffmpeg, node...) are separate apps whose native binaries this app runs
 * with its own permissions and data. Any app can be installed under a plugin's package name, so a
 * plugin is only used when it is signed by this app's own key or by a trusted plugin publisher.
 */
object PluginSignatureVerifier {

    /**
     * SHA-256 digests of the certificates that sign the published plugin packages,
     * trusted in addition to the certificate that signs this app.
     */
    val TRUSTED_PUBLISHER_DIGESTS: Set<String> = setOf(
        "263645cb5272eb290759fe1f59149ae24df6ce171e9f6666eead981d3fc64c95"
    )

    /** Lowercase hex without separators, so "AB:CD" and "abcd" compare equal. */
    fun normalizeDigest(digest: String): String =
        digest.filter { it.isLetterOrDigit() }.lowercase()

    fun sha256Hex(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    /**
     * @param signerDigests the plugin's certificate digests: every signer when [multipleSigners],
     * otherwise the signing lineage of its single signer (older keys first, after key rotation)
     * @param trustedDigests digests allowed to sign plugins
     * @return true when every signer is trusted, or, for a single signer, when its lineage holds a trusted key
     */
    fun isTrusted(signerDigests: Collection<String>, multipleSigners: Boolean, trustedDigests: Collection<String>): Boolean {
        val signers = signerDigests.map(::normalizeDigest).filter { it.isNotEmpty() }
        if (signers.isEmpty()) return false
        val trusted = trustedDigests.map(::normalizeDigest).filter { it.isNotEmpty() }.toSet()
        return if (multipleSigners) signers.all { it in trusted } else signers.any { it in trusted }
    }

    /** Signer digests of an installed package and whether it has several signers, or null if it isn't installed. */
    @SuppressLint("PackageManagerGetSignatures")
    fun signerDigests(context: Context, packageName: String): Pair<List<String>, Boolean>? {
        val pm = context.packageManager
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val info = pm.getPackageInfo(packageName, PackageManager.GET_SIGNING_CERTIFICATES).signingInfo
                    ?: return null
                if (info.hasMultipleSigners()) {
                    info.apkContentsSigners.map { sha256Hex(it.toByteArray()) } to true
                } else {
                    info.signingCertificateHistory.map { sha256Hex(it.toByteArray()) } to false
                }
            } else {
                @Suppress("DEPRECATION")
                val signatures = pm.getPackageInfo(packageName, PackageManager.GET_SIGNATURES).signatures
                    ?: return null
                // before Android 9 there is no lineage, all listed signatures have to be trusted
                signatures.map { sha256Hex(it.toByteArray()) } to true
            }
        }.getOrNull()
    }

    /** The plugin's application info when it is installed and signed by a trusted key, null otherwise. */
    fun trustedApplicationInfo(context: Context, packageName: String): ApplicationInfo? {
        if (packageName.isBlank()) return null
        val appInfo = runCatching { context.packageManager.getApplicationInfo(packageName, 0) }.getOrNull()
            ?: return null
        val (pluginSigners, multiple) = signerDigests(context, packageName) ?: return null
        val ownSigners = signerDigests(context, context.packageName)?.first.orEmpty()
        return appInfo.takeIf { isTrusted(pluginSigners, multiple, TRUSTED_PUBLISHER_DIGESTS + ownSigners) }
    }
}
