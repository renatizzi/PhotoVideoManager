package com.renatizzi.photovideomanager.domain.setup

/**
 * Serializzazione minimale del piano F1–F6 in stringa (prefs draft).
 * Formato: campi `key=value` separati da `\n`; istanze `inst|id|kind|label|profileId|status`.
 */
object SetupPlanCodec {
    fun encode(plan: SetupPlan): String {
        val lines = ArrayList<String>()
        lines.add("seat=${plan.seatInstanceId.orEmpty()}")
        lines.add("catalog=${escape(plan.catalogName)}")
        lines.add("device=${escape(plan.deviceLabel)}")
        lines.add("nasHost=${escape(plan.nasHost)}")
        lines.add("nasShare=${escape(plan.nasShare)}")
        lines.add("nasUser=${escape(plan.nasUser)}")
        lines.add("pcHost=${escape(plan.pcHostIp)}")
        lines.add("pcShare=${escape(plan.pcShareName)}")
        lines.add("pcUser=${escape(plan.pcUserName)}")
        lines.add("pcFolder=${escape(plan.pcFolderPath)}")
        lines.add("pcDiskInternal=${plan.pcDiskInternal}")
        lines.add("pcExt=${escape(plan.pcExternalDriveLetter)}")
        lines.add("branch=${escape(plan.seatBranch)}")
        lines.add("ck1=${plan.checkpoint1Saved}")
        lines.add("ck2=${plan.checkpoint2Saved}")
        lines.add("suspA=${plan.suspensionA}")
        lines.add("incomplete=${plan.incompleteSourceIds.joinToString(",") { escape(it) }}")
        for (i in plan.instances) {
            lines.add(
                "inst|${escape(i.id)}|${i.kind.name}|${escape(i.label)}|" +
                    "${escape(i.deviceProfileId.orEmpty())}|${i.status.name}",
            )
        }
        return lines.joinToString("\n")
    }

    fun decode(raw: String?): SetupPlan {
        if (raw.isNullOrBlank()) return SetupPlan()
        var seat: String? = null
        var catalog = "MyMedia"
        var device = ""
        var nasHost = ""
        var nasShare = ""
        var nasUser = ""
        var pcHost = ""
        var pcShare = ""
        var pcUser = ""
        var pcFolder = ""
        var pcDiskInternal = true
        var pcExt = "D"
        var branch = ""
        var ck1 = false
        var ck2 = false
        var suspA = false
        var incomplete = emptyList<String>()
        val instances = ArrayList<SetupPlanInstance>()
        for (line in raw.lineSequence()) {
            val t = line.trim()
            if (t.isEmpty()) continue
            when {
                t.startsWith("inst|") -> {
                    val p = t.split('|')
                    if (p.size >= 6) {
                        val kind = runCatching { SetupInstanceKind.valueOf(p[2]) }
                            .getOrDefault(SetupInstanceKind.PC)
                        val status = runCatching { SetupResourceStatus.valueOf(p[5]) }
                            .getOrDefault(SetupResourceStatus.PENDING)
                        instances.add(
                            SetupPlanInstance(
                                id = unescape(p[1]),
                                kind = kind,
                                label = unescape(p[3]),
                                deviceProfileId = unescape(p[4]).ifBlank { null },
                                status = status,
                            ),
                        )
                    }
                }
                t.startsWith("seat=") -> seat = t.removePrefix("seat=").ifBlank { null }
                t.startsWith("catalog=") -> catalog = unescape(t.removePrefix("catalog="))
                t.startsWith("device=") -> device = unescape(t.removePrefix("device="))
                t.startsWith("nasHost=") -> nasHost = unescape(t.removePrefix("nasHost="))
                t.startsWith("nasShare=") -> nasShare = unescape(t.removePrefix("nasShare="))
                t.startsWith("nasUser=") -> nasUser = unescape(t.removePrefix("nasUser="))
                t.startsWith("pcHost=") -> pcHost = unescape(t.removePrefix("pcHost="))
                t.startsWith("pcShare=") -> pcShare = unescape(t.removePrefix("pcShare="))
                t.startsWith("pcUser=") -> pcUser = unescape(t.removePrefix("pcUser="))
                t.startsWith("pcFolder=") -> pcFolder = unescape(t.removePrefix("pcFolder="))
                t.startsWith("pcDiskInternal=") ->
                    pcDiskInternal = t.removePrefix("pcDiskInternal=").toBooleanStrictOrNull() ?: true
                t.startsWith("pcExt=") -> pcExt = unescape(t.removePrefix("pcExt="))
                t.startsWith("branch=") -> branch = unescape(t.removePrefix("branch="))
                t.startsWith("ck1=") -> ck1 = t.removePrefix("ck1=").toBooleanStrictOrNull() ?: false
                t.startsWith("ck2=") -> ck2 = t.removePrefix("ck2=").toBooleanStrictOrNull() ?: false
                t.startsWith("suspA=") -> suspA = t.removePrefix("suspA=").toBooleanStrictOrNull() ?: false
                t.startsWith("incomplete=") -> {
                    val body = t.removePrefix("incomplete=")
                    incomplete = if (body.isBlank()) {
                        emptyList()
                    } else {
                        body.split(',').map { unescape(it) }.filter { it.isNotBlank() }
                    }
                }
            }
        }
        return SetupPlan(
            instances = instances,
            seatInstanceId = seat,
            catalogName = catalog,
            deviceLabel = device,
            nasHost = nasHost,
            nasShare = nasShare,
            nasUser = nasUser,
            pcHostIp = pcHost,
            pcShareName = pcShare,
            pcUserName = pcUser,
            pcFolderPath = pcFolder,
            pcDiskInternal = pcDiskInternal,
            pcExternalDriveLetter = pcExt,
            seatBranch = branch,
            checkpoint1Saved = ck1,
            checkpoint2Saved = ck2,
            suspensionA = suspA,
            incompleteSourceIds = incomplete,
        )
    }

    private fun escape(s: String): String =
        s.replace("\\", "\\\\").replace("\n", "\\n").replace("|", "\\|")

    private fun unescape(s: String): String =
        s.replace("\\|", "|").replace("\\n", "\n").replace("\\\\", "\\")
}
