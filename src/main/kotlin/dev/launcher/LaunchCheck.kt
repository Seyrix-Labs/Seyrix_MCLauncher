package dev.launcher

import kotlinx.coroutines.runBlocking
import java.io.BufferedReader
import java.io.InputStreamReader

fun main() = runBlocking {
    val version = System.getenv("MC_VERSION") ?: "26.3"
    val name = System.getenv("MC_NAME") ?: "TestPlayer"
    try {
        val prepared = Launcher.prepare(version) { println("[prep] $it") }
        val cmd = Launcher.buildCommand(prepared, Launcher.OfflineAuth(name))
        println("=== COMMAND ===")
        cmd.forEachIndexed { i, a -> println("$i: $a") }
        println("=== LAUNCH ===")
        val p = Launcher.launch(prepared, Launcher.OfflineAuth(name))
        BufferedReader(InputStreamReader(p.inputStream)).useLines { lines ->
            lines.forEach { println(it) }
        }
        println("exit=${p.waitFor()}")
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
