package com.renatizzi.trovapc

object RetePc {
    private val IPV4 = Regex("""^(?:\d{1,3}\.){3}\d{1,3}$""")
    private val NOME = Regex("""^[A-Za-z0-9](?:[A-Za-z0-9\-]{0,61}[A-Za-z0-9])?$""")

    fun isIpv4(value: String): Boolean {
        val t = value.trim()
        if (!IPV4.matches(t)) return false
        return t.split('.').all { part ->
            val n = part.toIntOrNull() ?: return false
            n in 0..255
        }
    }

    fun manualeValido(value: String): Boolean {
        val t = value.trim()
        if (t.isEmpty()) return false
        if (isIpv4(t)) return t != "127.0.0.1" && !t.startsWith("169.254.")
        return NOME.matches(t)
    }

    fun hostDaPrefisso(ip: String, prefix: Int): List<String> {
        if (!isIpv4(ip) || prefix !in 24..30) return emptyList()
        val parti = ip.split('.').map { it.toInt() }
        val base = (parti[0] shl 24) or (parti[1] shl 16) or (parti[2] shl 8) or parti[3]
        val mask = if (prefix == 0) 0 else (-1 shl (32 - prefix))
        val rete = base and mask
        val broadcast = rete or mask.inv()
        val out = ArrayList<String>()
        var host = rete + 1
        while (host < broadcast) {
            if (host != base) {
                out += listOf(
                    (host ushr 24) and 255,
                    (host ushr 16) and 255,
                    (host ushr 8) and 255,
                    host and 255,
                ).joinToString(".")
            }
            host++
        }
        return out
    }
}
