package com.shadowmonarch.launcher.data.minecraft

import org.junit.Assert.assertEquals
import org.junit.Test

class MinecraftVersionCatalogTest {
    @Test
    fun supportedVersionsKeepsReleasesAndSnapshotsInManifestOrder() {
        val versions = listOf(
            MinecraftVersion("1.21.4", "release", "https://example.test/1.21.4.json", "2024-12-03T00:00:00+00:00"),
            MinecraftVersion("24w14a", "snapshot", "https://example.test/24w14a.json", "2024-04-03T00:00:00+00:00"),
            MinecraftVersion("b1.7.3", "old_beta", "https://example.test/b1.7.3.json", "2011-07-08T00:00:00+00:00")
        )

        assertEquals(
            listOf("1.21.4", "24w14a"),
            supportedVersions(versions).map { it.id }
        )
    }
}
