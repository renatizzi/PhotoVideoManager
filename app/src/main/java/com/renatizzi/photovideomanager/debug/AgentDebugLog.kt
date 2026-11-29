package com.renatizzi.photovideomanager.debug

import java.io.File

/**
 * NDJSON debug logger for cloud-agent crash investigations.
 * Never throws (unit tests / missing paths must not abort hot paths).
 * Writes to /opt/cursor/logs/debug.log when present; mirrors to Logcat when available.
 */
internal object AgentDebugLog {
    private const val TAG = "PvmAgentDebug"
    private val paths = listOf(
        "/opt/cursor/logs/debug.log",
        "/data/data/com.renatizzi.photovideomanager/files/agent_debug.log",
    )

    fun log(
        hypothesisId: String,
        location: String,
        message: String,
        data: Map<String, Any?> = emptyMap(),
    ) {
        try {
            val dataJson = data.entries.joinToString(",", "{", "}") { (k, v) ->
                "\"${escape(k)}\":${jsonValue(v)}"
            }
            val line =
                "{" +
                    "\"hypothesisId\":\"${escape(hypothesisId)}\"," +
                    "\"location\":\"${escape(location)}\"," +
                    "\"message\":\"${escape(message)}\"," +
                    "\"timestamp\":${System.currentTimeMillis()}," +
                    "\"data\":$dataJson" +
                    "}"
            try {
                Class.forName("android.util.Log")
                    .getMethod("d", String::class.java, String::class.java)
                    .invoke(null, TAG, line)
            } catch (_: Throwable) {
            }
            for (path in paths) {
                try {
                    val f = File(path)
                    f.parentFile?.mkdirs()
                    f.appendText(line + "\n")
                    break
                } catch (_: Throwable) {
                }
            }
        } catch (_: Throwable) {
        }
    }

    private fun escape(s: String): String =
        s.replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")

    private fun jsonValue(v: Any?): String = when (v) {
        null -> "null"
        is Number, is Boolean -> v.toString()
        else -> "\"${escape(v.toString())}\""
    }
}
