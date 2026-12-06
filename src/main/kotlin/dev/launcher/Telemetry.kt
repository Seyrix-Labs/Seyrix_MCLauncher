package dev.launcher

/** Consent gate shared by any optional telemetry integrations. */
object Telemetry {
    @Volatile
    var enabled: Boolean = true
        private set

    fun setEnabled(value: Boolean) {
        enabled = value
    }

    /** Sends an event only while consent is enabled; no telemetry endpoint is configured yet. */
    fun dispatch(event: String, sender: (String) -> Unit) {
        if (enabled) sender(event)
    }
}
