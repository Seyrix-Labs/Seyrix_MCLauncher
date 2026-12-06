package dev.launcher

import java.net.URI
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.util.zip.ZipFile
import kotlin.io.path.exists
import kotlin.io.path.name

object JavaRuntimes {
    private val osId: String = when {
        System.getProperty("os.name").lowercase().contains("win") -> "windows"
        System.getProperty("os.name").lowercase().contains("mac") -> "mac"
        else -> "linux"
    }
    private val archId: String = when (System.getProperty("os.arch").lowercase()) {
        "amd64", "x86_64" -> "x64"
        "aarch64" -> "aarch64"
        else -> "x64"
    }

    private fun platform(): String = when (osId) {
        "windows" -> "windows/$archId"
        "mac" -> "mac/$archId"
        else -> "linux/$archId"
    }

    private fun exeName(): String = if (osId == "windows") "java.exe" else "java"

    /** Returns path to java executable able to run [majorVersion]. */
    fun javaFor(majorVersion: Int): Path {
        // User-configured Java installations from Settings take priority
        val st = SettingsStore.snapshot()
        val custom = listOf(
            25 to st.java25Path,
            21 to st.java21Path,
            17 to st.java17Path,
        ).filter { it.second.isNotBlank() }
            .minByOrNull { kotlin.math.abs(it.first - majorVersion) }
            ?.takeIf { java.io.File(it.second).exists() }
        if (custom != null) return Path.of(custom.second)

        val current = Runtime.version().feature()
        if (current >= majorVersion) {
            return Path.of(System.getProperty("java.home"), "bin", exeName())
        }
        val dir = Launcher.gameDir.resolve("jre").resolve(majorVersion.toString())
        val marker = dir.resolve(".done")
        if (!marker.exists()) {
            downloadAndExtract(majorVersion, dir)
            Files.writeString(marker, "ok")
        }
        return findJava(dir)
            ?: throw RuntimeException("Could not locate java binary under $dir")
    }

    /** Downloads and returns a managed runtime for the requested Java version. */
    fun install(majorVersion: Int): Path {
        require(majorVersion in setOf(17, 21, 25)) { "Unsupported Java version: $majorVersion" }
        val dir = Launcher.gameDir.resolve("jre").resolve(majorVersion.toString())
        val java = findJava(dir)
        if (java != null) return java
        downloadAndExtract(majorVersion, dir)
        Files.writeString(dir.resolve(".done"), "ok")
        return findJava(dir) ?: throw RuntimeException("Could not locate Java $majorVersion under $dir")
    }

    private fun findJava(root: Path): Path? {
        Files.walk(root).use { stream ->
            return stream
                .filter { it.fileName.toString() == exeName() && it.parent.fileName.toString() == "bin" }
                .findFirst()
                .orElse(null)
        }
    }

    private fun downloadAndExtract(major: Int, dest: Path) {
        Files.createDirectories(dest)
        val url = "https://api.adoptium.net/v3/binary/latest/$major/ga/${platform()}/jre/hotspot/normal/eclipse"
        val zip = dest.resolve("jre.zip")
        val conn = URI(url).toURL().openConnection()
        conn.connectTimeout = 30_000
        conn.readTimeout = 120_000
        conn.getInputStream().use { ins -> Files.copy(ins, zip, StandardCopyOption.REPLACE_EXISTING) }
        ZipFile(zip.toFile()).use { z ->
            z.entries().asSequence().forEach { e ->
                if (e.isDirectory) return@forEach
                val out = dest.resolve(e.name)
                if (!out.normalize().startsWith(dest.normalize())) return@forEach
                Files.createDirectories(out.parent)
                z.getInputStream(e).use { ins -> Files.copy(ins, out, StandardCopyOption.REPLACE_EXISTING) }
            }
        }
        Files.deleteIfExists(zip)
    }
}
