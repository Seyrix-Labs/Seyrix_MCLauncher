package dev.launcher

import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import kotlin.io.path.exists
import kotlin.io.path.isDirectory

/**
 * Live file syncing between instance game directories.
 * A shared "profile" copy lives in <gameDir>/shared and is pushed into each
 * instance before launch and pulled back after exit, for every enabled toggle.
 */
object InstanceSync {
    private val sharedDir: Path get() = Launcher.gameDir.resolve("shared")

    private data class SyncFile(val rel: String, val isDir: Boolean = false)

    private fun enabledFiles(s: Settings): List<SyncFile> = buildList {
        if (s.syncGameOptions) add(SyncFile("options.txt"))
        if (s.syncMultiplayer) add(SyncFile("servers.dat"))
        if (s.syncResourcePacks) add(SyncFile("resourcepacks", isDir = true))
        if (s.syncCommandHistory) add(SyncFile("command_history.txt"))
        if (s.syncHotbars) add(SyncFile("hotbar.nbt"))
    }

    /** Push shared → instance before the game starts, and instance → shared first
     *  if the shared copy doesn't exist yet (first run seeds the shared copy). */
    fun beforeLaunch(inst: Instance, s: Settings = SettingsStore.snapshot()) {
        val dir = Instances.gameDir(inst)
        if (!dir.exists()) return
        for (f in enabledFiles(s)) syncFile(f, sharedDir, dir, pullIfMissing = true)
    }

    /** Pull instance → shared after the game exits so changes persist. */
    fun afterExit(inst: Instance, s: Settings = SettingsStore.snapshot()) {
        val dir = Instances.gameDir(inst)
        if (!dir.exists()) return
        for (f in enabledFiles(s)) syncFile(f, dir, sharedDir, pullIfMissing = false)
    }

    /** Full two-way pass across all instances — run when sync toggles change. */
    fun syncAll(s: Settings = SettingsStore.snapshot()) {
        val instances = Instances.load()
        if (instances.isEmpty()) return
        // seed shared from first instance that has each file, then push to all
        for (f in enabledFiles(s)) {
            val src = instances
                .map { Instances.gameDir(it).resolve(f.rel) }
                .firstOrNull { if (f.isDir) it.isDirectory() else it.exists() }
                ?: continue
            copyInto(src, sharedDir.resolve(f.rel), f.isDir)
            instances.forEach { inst ->
                val dst = Instances.gameDir(inst).resolve(f.rel)
                if (dst != src) copyInto(sharedDir.resolve(f.rel), dst, f.isDir)
            }
        }
    }

    private fun syncFile(f: SyncFile, from: Path, to: Path, pullIfMissing: Boolean) {
        val src = from.resolve(f.rel)
        val dst = to.resolve(f.rel)
        val srcOk = if (f.isDir) src.isDirectory() else src.exists()
        val dstOk = if (f.isDir) dst.isDirectory() else dst.exists()
        if (srcOk && !dstOk) {
            copyInto(src, dst, f.isDir)
        } else if (!srcOk && dstOk && pullIfMissing) {
            copyInto(dst, src, f.isDir)
        } else if (srcOk && dstOk && !f.isDir) {
            // file exists in both: newest wins
            if (Files.getLastModifiedTime(src).toMillis() > Files.getLastModifiedTime(dst).toMillis()) {
                copyInto(src, dst, f.isDir)
            } else {
                copyInto(dst, src, f.isDir)
            }
        }
    }

    private fun copyInto(src: Path, dst: Path, isDir: Boolean) {
        runCatching {
            if (isDir) {
                Files.walk(src).use { stream ->
                    stream.forEach { p ->
                        val rel = src.relativize(p)
                        val target = dst.resolve(rel)
                        if (Files.isDirectory(p)) Files.createDirectories(target)
                        else {
                            Files.createDirectories(target.parent)
                            Files.copy(p, target, StandardCopyOption.REPLACE_EXISTING)
                        }
                    }
                }
            } else {
                Files.createDirectories(dst.parent)
                Files.copy(src, dst, StandardCopyOption.REPLACE_EXISTING)
            }
        }
    }
}
