package dev.launcher

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.io.RandomAccessFile

/**
 * Minimal Discord Rich Presence client over the local Discord IPC socket
 * (\\?\pipe\discord-ipc-N). Connects when the setting is enabled and pushes
 * the current launcher activity; disconnects immediately when disabled.
 *
 * Requires a Discord application client id stored in
 * <gameDir>/discord-rpc.txt — without it the toggle is a no-op.
 */
object DiscordRpc {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val IPC_MAGIC = 0xE0E1F2E3.toInt()
    private const val OP_HANDSHAKE = 0
    private const val OP_FRAME = 1
    private const val CMD_SET_ACTIVITY = 1

    @Volatile private var running = false
    @Volatile private var connected = false
    @Volatile private var activePipe: RandomAccessFile? = null
    @Volatile private var details = "In the launcher"
    @Volatile private var state = "Seyrix MC Launcher"

    /** (Re)start presence with [details]. Called on toggle and on game events. */
    fun update(details: String, state: String = "Seyrix MC Launcher") {
        this.details = details
        this.state = state
        val s = SettingsStore.snapshot()
        val cid = clientId()
        if (!s.discordRichPresence || cid == null) { stop(); return }
        if (!running) {
            running = true
            scope.launch { loop(cid) }
        }
    }

    fun stop() {
        running = false
        connected = false
        runCatching { activePipe?.close() }
        activePipe = null
    }

    private fun clientId(): String? = runCatching {
        java.nio.file.Files.readString(Launcher.gameDir.resolve("discord-rpc.txt")).trim()
    }.getOrNull()?.takeIf { it.isNotBlank() }

    private suspend fun loop(cid: String) {
        var backoff = 1000L
        while (running) {
            val ok = runCatching { session(cid) }.getOrDefault(false)
            connected = ok
            if (ok) delay(1000) else delay(backoff.coerceAtMost(30_000))
            if (!ok) backoff = (backoff * 2).coerceAtMost(30_000)
        }
        connected = false
    }

    /** One IPC session: handshake, then push activity until the pipe dies. */
    private suspend fun session(cid: String): Boolean {
        for (i in 0 until 10) {
            val raf = runCatching { RandomAccessFile("\\\\?\\pipe\\discord-ipc-$i", "rw") }.getOrNull()
            if (raf != null) {
                activePipe = raf
                val input = DataInputStream(object : InputStream() {
                    override fun read(): Int = raf.read()
                    override fun read(b: ByteArray, off: Int, len: Int): Int = raf.read(b, off, len)
                })
                val output = DataOutputStream(object : OutputStream() {
                    override fun write(b: Int) = raf.write(b)
                    override fun write(b: ByteArray, off: Int, len: Int) = raf.write(b, off, len)
                })
                val established = runCatching {
                    val hs = """{"v":1,"client_id":"$cid"}""".toByteArray()
                    writeFrame(output, OP_HANDSHAKE, hs)
                    // read handshake response
                    val op = input.readInt(); val len = input.readInt(); val evt = input.readInt()
                    input.skipBytes(len)
                    if (op == OP_FRAME && evt == 1) {
                        pushActivity(output)
                        // keep alive; Discord drops the pipe when it wants us gone
                        while (running) {
                            delay(15_000)
                            if (!running) break
                            pushActivity(output)
                        }
                        true
                    } else {
                        false
                    }
                }.getOrDefault(false)
                if (activePipe === raf) activePipe = null
                runCatching { raf.close() }
                if (established) return true
            }
            delay(300)
        }
        return false
    }

    private fun pushActivity(out: DataOutputStream) {
        runCatching {
            val start = System.currentTimeMillis()
            val payload = """
                {"cmd":$CMD_SET_ACTIVITY,"args":{"pid":${ProcessHandle.current().pid()},
                 "activity":{"name":"Seyrix MC Launcher","type":0,
                 "details":"${escape(details)}","state":"${escape(state)}",
                 "timestamps":{"start":$start}}},"nonce":"${System.nanoTime()}"}
            """.trimIndent().toByteArray()
            writeFrame(out, OP_FRAME, payload)
        }
    }

    private fun escape(s: String) = s.replace("\\", "\\\\").replace("\"", "\\\"")

    private fun writeFrame(out: DataOutputStream, op: Int, payload: ByteArray) {
        out.writeInt(IPC_MAGIC)
        out.writeInt(op)
        out.writeInt(payload.size)
        out.write(payload)
        out.flush()
    }
}
