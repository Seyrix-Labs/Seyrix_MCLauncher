package dev.launcher

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import org.jetbrains.skia.Image
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.exists

/** Reactive in-memory skin selection; each player's uploaded PNG is persisted under the launcher skins folder. */
object SkinStateStore {
    var activeOwner: String by mutableStateOf("")
        private set
    var activeSkin: ImageBitmap? by mutableStateOf(null)
        private set

    fun fileFor(owner: String): Path = Launcher.gameDir.resolve("skins").resolve(
        "${owner.replace(Regex("[^A-Za-z0-9_]"), "_")}.png",
    )

    fun load(owner: String): ImageBitmap? = runCatching {
        val file = fileFor(owner)
        if (!file.exists()) return null
        decode(Files.readAllBytes(file))
    }.getOrNull()

    fun persist(owner: String, source: Path): ImageBitmap? = runCatching {
        val bytes = Files.readAllBytes(source)
        val decoded = decode(bytes) ?: return null
        Files.createDirectories(fileFor(owner).parent)
        Files.write(fileFor(owner), bytes)
        decoded
    }.getOrNull()

    fun publish(owner: String, skin: ImageBitmap?) {
        activeOwner = owner
        activeSkin = skin
    }

    private fun decode(bytes: ByteArray): ImageBitmap? = runCatching {
        Image.makeFromEncoded(bytes).use { image ->
            if (image.width != 64 || image.height !in setOf(32, 64)) return null
            image.toComposeImageBitmap()
        }
    }.getOrNull()
}
