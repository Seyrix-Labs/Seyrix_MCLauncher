package dev.launcher

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.io.path.writeText

object Fabric {
    private const val META = "https://meta.fabricmc.net/v2"

    private val http = HttpClient(CIO) {
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
    }

    private val cacheJson = Json { ignoreUnknownKeys = true }
    private val hourMs = 60L * 60L * 1000L

    private fun cacheFile(key: String): Path =
        Launcher.gameDir.resolve("cache").resolve("fabric").resolve("$key.json")

    private fun readCache(key: String, ttlMs: Long): String? {
        val file = cacheFile(key)
        if (!file.exists()) return null
        val age = System.currentTimeMillis() - Files.getLastModifiedTime(file).toMillis()
        if (age < 0 || age >= ttlMs) return null
        return runCatching { file.readText() }.getOrNull()
    }

    private fun writeCache(key: String, text: String) {
        val file = cacheFile(key)
        Files.createDirectories(file.parent)
        file.writeText(text)
    }

    private fun cacheKey(vararg parts: String): String =
        parts.joinToString("-") { it.replace(Regex("[^A-Za-z0-9._-]"), "_") }

    @Serializable
    data class Profile(
        val id: String,
        val inheritsFrom: String? = null,
        val releaseChannel: String? = null,
        val mainClass: String? = null,
        val libraries: List<FabricLibrary> = emptyList(),
    )

    @Serializable
    data class FabricLibrary(
        val name: String,
        val url: String? = null,
        val sha1: String? = null,
        val size: Long? = null,
    )

    /** Latest stable loader version for a game version. */
    suspend fun latestLoader(gameVersion: String): String {
        val key = cacheKey("loader", gameVersion)
        readCache(key, 6 * hourMs)?.let { return it }
        val arr: JsonArray = http.get("$META/versions/loader/$gameVersion").body()
        val first = arr.firstOrNull() as? JsonObject ?: throw RuntimeException("No fabric loader for $gameVersion")
        val loaderObj = first["loader"] as? JsonObject
        val version = loaderObj?.get("version")?.jsonPrimitive?.content
            ?: first["version"]?.jsonPrimitive?.content
            ?: throw RuntimeException("Could not parse loader version")
        runCatching { writeCache(key, version) }
        return version
    }

    suspend fun profile(gameVersion: String, loaderVersion: String): Profile {
        val key = cacheKey("profile", gameVersion, loaderVersion)
        readCache(key, 7 * 24 * hourMs)?.let { text ->
            runCatching { return cacheJson.decodeFromString<Profile>(text) }
        }
        val profile: Profile = http.get("$META/versions/loader/$gameVersion/$loaderVersion/profile/json").body()
        runCatching { writeCache(key, cacheJson.encodeToString(profile)) }
        return profile
    }

    /** Convert fabric profile libraries into our Library model with downloadable artifacts. */
    fun toLibraries(profile: Profile): List<Library> = profile.libraries.mapNotNull { lib ->
        val parts = lib.name.split(":")
        if (parts.size < 3) return@mapNotNull null
        val group = parts[0].replace('.', '/')
        val artifact = parts[1]
        val version = parts[2]
        val classifier = parts.getOrNull(3)
        val suffix = if (classifier != null) "-$classifier" else ""
        val relPath = "$group/$artifact/$version/$artifact-$version$suffix.jar"
        val base = lib.url ?: "https://maven.fabricmc.net/"
        Library(
            name = lib.name,
            downloads = LibraryDownloads(
                artifact = Artifact(
                    path = relPath,
                    url = base + relPath,
                    sha1 = lib.sha1?.takeIf { it.isNotBlank() },
                    size = lib.size?.takeIf { it > 0 },
                )
            ),
        )
    }
}
