package com.flint.clearramwidget.core

import org.junit.Assert.assertEquals
import org.junit.Test

class WhitelistFilterTest {

    @Test
    fun `filterTargetPackages excludes self launcher shizuku system and user whitelist`() {
        val candidates = listOf(
            "com.flint.clearramwidget",
            "com.google.android.apps.nexuslauncher",
            "moe.shizuku.privileged.api",
            "com.android.systemui",
            "com.spotify.music",
            "com.whatsapp",
            "com.instagram.android",
            "com.instagram.android"
        )

        val result = WhitelistFilter.filterTargetPackages(
            candidatePackages = candidates,
            selfPackage = "com.flint.clearramwidget",
            launcherPackage = "com.google.android.apps.nexuslauncher",
            userWhitelist = setOf("com.spotify.music")
        )

        assertEquals(listOf("com.instagram.android", "com.whatsapp"), result)
    }
}
