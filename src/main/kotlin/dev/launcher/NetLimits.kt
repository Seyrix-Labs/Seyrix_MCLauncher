package dev.launcher

import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.atomic.AtomicInteger

/**
 * A coroutine-friendly concurrency gate. Limits are atomically replaced when
 * settings are saved, so queued work observes changes without restarting.
 */
class DynamicGate(private val limit: () -> Int) {
    private val mutex = Mutex()
    private var active = 0

    suspend fun <T> withPermit(block: suspend () -> T): T {
        while (true) {
            val acquired = mutex.withLock {
                if (active < limit().coerceAtLeast(1)) {
                    active++
                    true
                } else false
            }
            if (acquired) break
            delay(25)
        }
        try {
            return block()
        } finally {
            mutex.withLock { active-- }
        }
    }
}

object NetLimits {
    private val downloadLimit = AtomicInteger(10)
    private val writeLimit = AtomicInteger(10)
    val downloads = DynamicGate { downloadLimit.get() }
    val writes = DynamicGate { writeLimit.get() }

    /** Update active limits immediately; existing workers observe the change on their next gate check. */
    fun configure(settings: Settings) {
        downloadLimit.set(settings.maxDownloads.coerceIn(1, 10))
        writeLimit.set(settings.maxWrites.coerceIn(1, 50))
    }
}
