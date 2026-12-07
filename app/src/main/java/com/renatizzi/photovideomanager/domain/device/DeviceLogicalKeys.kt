package com.renatizzi.photovideomanager.domain.device

/**
 * Identità logica dispositivo/disco (LOCK censimento #8 / anti-sorpresa H1–H2).
 * Indipendente da IP e da UUID CIFS.
 */
object DeviceLogicalKeys {

    fun pcDisk(shareOrPcName: String, diskLetter: String): String {
        val share = shareOrPcName.trim().lowercase().ifBlank { "pc" }
        val letter = diskLetter.trim().uppercase().take(1).ifBlank { "C" }
        return "pc:$share:$letter"
    }

    fun nas(shareOrName: String): String =
        "nas:${shareOrName.trim().lowercase().ifBlank { "nas" }}"

    fun tablet(displayName: String): String =
        "tablet:${displayName.trim().lowercase().ifBlank { "tablet" }}"

    fun cloud(label: String): String =
        "cloud:${label.trim().lowercase().ifBlank { "drive" }}"

    fun diskLetterFromWindowsPath(path: String): String? {
        val m = Regex("""^([A-Za-z]):""").find(path.trim()) ?: return null
        return m.groupValues[1].uppercase()
    }
}
