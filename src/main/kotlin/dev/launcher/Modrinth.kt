package dev.launcher

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.net.URI
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import kotlin.io.path.exists
import kotlin.io.path.name

object Modrinth {
    private const val API = "https://api.modrinth.com/v2"

    val http = HttpClient(CIO) {
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
    }

    @Serializable
    data class SearchResult(val hits: List<Hit> = emptyList(), val total_hits: Int = 0)

    @Serializable
    data class Hit(
        val project_id: String,
        val title: String,
        val description: String = "",
        val downloads: Int = 0,
        val follows: Int = 0,
        val icon_url: String? = null,
        val project_type: String = "mod",
        val categories: List<String> = emptyList(),
        val display_categories: List<String> = emptyList(),
        val date_updated: String = "",
    )

    @Serializable
    data class ProjectVersion(
        val id: String,
        val name: String,
        val game_versions: List<String> = emptyList(),
        val loaders: List<String> = emptyList(),
        val files: List<VersionFile> = emptyList(),
        val date_published: String = "",
    )

    @Serializable
    data class VersionFile(
        val url: String,
        val filename: String,
        val primary: Boolean = false,
        val size: Long = 0,
    )

    @Serializable
    data class Project(
        val id: String,
        val title: String,
        val description: String = "",
        val body: String = "",
        val icon_url: String? = null,
        val downloads: Int = 0,
        val follows: Int = 0,
        val categories: List<String> = emptyList(),
    )

    suspend fun project(id: String): Project = http.get("$API/project/$id").body()

    suspend fun fetchBytes(url: String): ByteArray = http.get(url).body()

    suspend fun search(
        query: String,
        projectType: String,
        gameVersion: String?,
        loader: String?,
        sort: String = "relevance",
        limit: Int = 30,
        offset: Int = 0,
    ): SearchResult {
        val facets = buildList {
            add(listOf("project_type:$projectType"))
            if (gameVersion != null) add(listOf("versions:$gameVersion"))
            if (loader != null) add(listOf("categories:$loader"))
        }
        return http.get("$API/search") {
            parameter("limit", limit)
            parameter("offset", offset)
            parameter("index", sort)
            if (query.isNotBlank()) parameter("query", query)
            parameter("facets", json.encodeToString(facets))
        }.body()
    }

    /** All versions of a project compatible with a game version (and optionally loader). */
    suspend fun versions(projectId: String, gameVersion: String?, loader: String?): List<ProjectVersion> {
        val params = buildList {
            if (gameVersion != null) add("\"$gameVersion\"")
        }
        return http.get("$API/project/$projectId/version") {
            if (gameVersion != null) parameter("game_versions", "[${params.joinToString(",")}]")
            if (loader != null) parameter("loaders", "[\"$loader\"]")
        }.body()
    }

    suspend fun downloadFile(file: VersionFile, dest: Path) {
        if (dest.exists() && Files.size(dest) == file.size) return
        NetLimits.downloads.withPermit {
            Files.createDirectories(dest.parent)
            val tmp = dest.resolveSibling(dest.name + ".part")
            val conn = URI(file.url).toURL().openConnection()
            conn.connectTimeout = 30_000
            conn.readTimeout = 120_000
            conn.getInputStream().use { ins ->
                NetLimits.writes.withPermit {
                    Files.copy(ins, tmp, StandardCopyOption.REPLACE_EXISTING)
                }
            }
            Files.move(tmp, dest, StandardCopyOption.REPLACE_EXISTING)
        }
    }
}
