package com.shadowmonarch.launcher.data.minecraft

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject

data class MinecraftVersion(
    val id: String,
    val type: String,
    val metadataUrl: String,
    val releaseTime: String
)

class MinecraftVersionCatalog {
    suspend fun fetchVersions(): List<MinecraftVersion> = withContext(Dispatchers.IO) {
        val connection = URL(MANIFEST_URL).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = CONNECT_TIMEOUT_MILLIS
            connection.readTimeout = READ_TIMEOUT_MILLIS
            connection.requestMethod = "GET"

            val statusCode = connection.responseCode
            if (statusCode !in 200..299) {
                throw IOException("Mojang version catalog request failed (HTTP $statusCode).")
            }

            val manifest = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val versions = try {
                parseSupportedVersions(manifest)
            } catch (error: JSONException) {
                throw IOException("Mojang version catalog has an invalid format.", error)
            }
            if (versions.isEmpty()) {
                throw IOException("Mojang version catalog contained no release or snapshot versions.")
            }
            versions
        } finally {
            connection.disconnect()
        }
    }

    private fun parseSupportedVersions(manifest: String): List<MinecraftVersion> {
        val entries = JSONObject(manifest).getJSONArray("versions")
        val parsed = buildList {
            for (index in 0 until entries.length()) {
                val entry = entries.getJSONObject(index)
                add(
                    MinecraftVersion(
                        id = entry.getString("id"),
                        type = entry.getString("type"),
                        metadataUrl = entry.getString("url"),
                        releaseTime = entry.optString("releaseTime")
                    )
                )
            }
        }
        return supportedVersions(parsed)
    }

    private companion object {
        const val MANIFEST_URL = "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"
        const val CONNECT_TIMEOUT_MILLIS = 10_000
        const val READ_TIMEOUT_MILLIS = 15_000
    }
}

internal fun supportedVersions(versions: List<MinecraftVersion>): List<MinecraftVersion> =
    versions.filter { it.type == "release" || it.type == "snapshot" }
