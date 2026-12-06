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
data class Settings(
    var nickname: String = "",
    var ramMb: Int = 2048,
    var width: Int = 854,
    var height: Int = 480,
    var javaArgs: String = "",
    var envVars: String = "",

    // Display
    var theme: String = "dark",
    var syncTheme: Boolean = false,
    var advancedRendering: Boolean = true,

    // Features
    var syncFeatures: Boolean = false,
    var showWorldsTab: Boolean = true,
    var showFilesTab: Boolean = true,
    var showScreenshotsTab: Boolean = false,
    var showAllScreenshots: Boolean = true,
    var quickInstances: Boolean = false,

    // Behavior
    var syncBehavior: Boolean = false,
    var minimizeOnLaunch: Boolean = false,
    var refocusOnClose: Boolean = false,
    var hideRightSidebar: Boolean = false,
    var compactMode: Boolean = false,
    var showPlayTime: Boolean = true,

    // Account / privacy
    var language: String = "en-US",
    var telemetry: Boolean = true,
    var discordRichPresence: Boolean = true,

    // Instance defaults
    var java25Path: String = "",
    var java21Path: String = "",
    var java17Path: String = "",
    var fullscreen: Boolean = false,
    var preLaunchHook: String = "",
    var wrapperHook: String = "",
    var postExitHook: String = "",
    var syncGameOptions: Boolean = true,
    var syncMultiplayer: Boolean = true,
    var syncResourcePacks: Boolean = false,
    var syncCommandHistory: Boolean = true,
    var syncHotbars: Boolean = true,

    // System / resources
    var keepUnusedGiB: Int = 5,
    var maxDownloads: Int = 10,
    var maxWrites: Int = 10,
    var alwaysShowInspect: Boolean = false,

    // Misc
    var appDir: String = "",
    var adPersonalization: Boolean = true,
    var cookieConsent: Boolean = true,
)

object SettingsStore {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val lock = Any()
    private val file: Path get() = Launcher.gameDir.resolve("settings.json")
    @Volatile private var cached: Settings? = null

    /** Read once from disk and publish the snapshot for UI and runtime consumers. */
    fun load(): Settings = synchronized(lock) {
        val settings = readDisk()
        publish(settings)
        settings.copy()
    }

    /** A cheap in-memory copy for runtime code; does not touch disk. */
    fun snapshot(): Settings = synchronized(lock) {
        (cached ?: readDisk().also(::publish)).copy()
    }

    /** Apply and persist a single settings change as one atomic update. */
    fun update(block: Settings.() -> Unit): Settings = synchronized(lock) {
        val next = (cached ?: readDisk().also(::publish)).copy().apply(block).normalized()
        persist(next)
        publish(next)
        next.copy()
    }

    fun save(settings: Settings) = synchronized(lock) {
        val next = settings.copy().normalized()
        persist(next)
        publish(next)
    }

    private fun readDisk(): Settings {
        if (!file.exists()) return Settings().normalized()
        return runCatching { json.decodeFromString<Settings>(file.readText()).normalized() }
            .getOrDefault(Settings().normalized())
    }

    private fun persist(settings: Settings) {
        Files.createDirectories(file.parent)
        val temp = Files.createTempFile(file.parent, "settings-", ".tmp")
        try {
            Files.writeString(temp, json.encodeToString(settings))
            try {
                Files.move(temp, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE)
            } catch (_: java.nio.file.AtomicMoveNotSupportedException) {
                Files.move(temp, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING)
            }
        } finally {
            Files.deleteIfExists(temp)
        }
    }

    private fun publish(settings: Settings) {
        cached = settings.copy()
        NetLimits.configure(settings)
        Telemetry.setEnabled(settings.telemetry)
    }

    private fun Settings.normalized() = copy(
        ramMb = ramMb.coerceIn(512, 65253),
        width = width.coerceIn(320, 8192),
        height = height.coerceIn(240, 4320),
        theme = theme.takeIf { it in setOf("dark", "light", "oled", "system") } ?: "dark",
        maxDownloads = maxDownloads.coerceIn(1, 10),
        maxWrites = maxWrites.coerceIn(1, 50),
        keepUnusedGiB = keepUnusedGiB.coerceIn(0, 100),
    )

    fun exportTo(dest: Path) {
        Files.createDirectories(dest.parent)
        Files.writeString(dest, json.encodeToString(snapshot()))
    }

    fun importFrom(src: Path): Boolean {
        return runCatching {
            save(json.decodeFromString<Settings>(src.readText()))
            true
        }.getOrDefault(false)
    }
}
