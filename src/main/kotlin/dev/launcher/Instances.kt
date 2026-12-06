package dev.launcher

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.io.path.writeText

@Serializable
data class Instance(
    val id: String,
    val name: String,
    val versionId: String,
    val loader: String = "vanilla", // "vanilla" | "fabric"
    val loaderVersion: String? = null,
    var playSeconds: Long = 0,
)

object Instances {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val file: Path get() = Launcher.gameDir.resolve("instances.json")

    fun load(): MutableList<Instance> {
        if (!file.exists()) return mutableListOf()
        return runCatching {
            json.decodeFromString<List<Instance>>(file.readText()).toMutableList()
        }.getOrDefault(mutableListOf())
    }

    fun save(instances: List<Instance>) {
        Files.createDirectories(file.parent)
        file.writeText(json.encodeToString(instances))
    }

    /** Per-instance game directory (saves, options, mods, resourcepacks). */
    fun gameDir(inst: Instance): Path =
        Launcher.gameDir.resolve("instances").resolve(inst.id)

    fun ensureGameDir(inst: Instance): Path {
        val dir = gameDir(inst)
        Files.createDirectories(dir.resolve("mods"))
        Files.createDirectories(dir.resolve("resourcepacks"))
        Files.createDirectories(dir.resolve("shaderpacks"))
        Files.createDirectories(dir.resolve("saves"))
        return dir
    }

    fun slug(name: String): String =
        name.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-').ifBlank { "instance" }
}
