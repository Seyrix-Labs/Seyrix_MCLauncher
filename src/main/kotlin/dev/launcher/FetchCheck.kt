package dev.launcher

import kotlinx.coroutines.runBlocking

fun main() = runBlocking {
    try {
        val m = Mojang.fetchManifest()
        println("OK latest=${m.latest.release} versions=${m.versions.size}")
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
