package com.deniscerri.ytdl

import com.deniscerri.ytdl.core.packages.PackageBase
import com.deniscerri.ytdl.util.UpdateUtil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateSourceTest {
    @Test
    fun appUpdatesNeedTheGithubBuildAndAnHttpsFeed() {
        assertFalse(UpdateUtil.isAppUpdateSupported("github", ""))
        assertFalse(UpdateUtil.isAppUpdateSupported("github", "http://example.com/releases"))
        assertFalse(UpdateUtil.isAppUpdateSupported("fdroid", "https://api.github.com/repos/o/r/releases"))
        assertTrue(UpdateUtil.isAppUpdateSupported("github", "https://api.github.com/repos/o/r/releases"))
    }

    @Test
    fun defaultBuildHasNoReleaseFeed() {
        assertEquals(BuildConfig.APP_RELEASES_URL, UpdateUtil.RELEASES_URL)
        assertEquals(UpdateUtil.isAppUpdateSupported(BuildConfig.FLAVOR, BuildConfig.APP_RELEASES_URL), UpdateUtil.isAppUpdateSupported())
    }

    @Test
    fun downloadPercentHandlesUnknownOrZeroSizes() {
        assertEquals(0, PackageBase.downloadPercent(500, -1))
        assertEquals(0, PackageBase.downloadPercent(500, 0))
        assertEquals(50, PackageBase.downloadPercent(50, 100))
        assertEquals(100, PackageBase.downloadPercent(150, 100))
    }
}
