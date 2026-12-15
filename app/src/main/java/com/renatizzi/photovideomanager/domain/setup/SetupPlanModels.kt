package com.renatizzi.photovideomanager.domain.setup

/**
 * Pianificazione F1–F6 (bozza). Materializzazione L0 avviene in F1/PC-ASK;
 * sede/Fonti solo dopo F7.
 */
enum class SetupInstanceKind {
    LOCAL,
    PC,
    NAS,
    CLOUD,
}

enum class SetupResourceStatus {
    PENDING,
    DONE,
    FAILED,
    BLOCKED_EXTERNAL,
    UNREACHABLE,
}

data class SetupPlanInstance(
    val id: String,
    val kind: SetupInstanceKind,
    val label: String,
    /** L0 DeviceProfile.id se già materializzato. */
    val deviceProfileId: String? = null,
    val status: SetupResourceStatus = SetupResourceStatus.PENDING,
)

data class SetupPlan(
    val instances: List<SetupPlanInstance> = emptyList(),
    val seatInstanceId: String? = null,
    val catalogName: String = "MyMedia",
    val deviceLabel: String = "",
    /** Dettagli F5 (no password). */
    val nasHost: String = "",
    val nasShare: String = "",
    val nasUser: String = "",
    val pcHostIp: String = "",
    val pcShareName: String = "",
    val pcUserName: String = "",
    val pcFolderPath: String = "",
    val pcDiskInternal: Boolean = true,
    val pcExternalDriveLetter: String = "D",
    /** Ramo F7 sede scelto dopo F6 (B1/B2/B3/C1/C2/LOC/CLD). */
    val seatBranch: String = "",
    val checkpoint1Saved: Boolean = false,
    val checkpoint2Saved: Boolean = false,
    /** Sospensione A attiva (bozza ripresa). */
    val suspensionA: Boolean = false,
    /** Fonti incomplete da non mostrare in Acquisisci (T15). */
    val incompleteSourceIds: List<String> = emptyList(),
) {
    fun seatInstance(): SetupPlanInstance? =
        seatInstanceId?.let { id -> instances.firstOrNull { it.id == id } }

    fun pcInstances(): List<SetupPlanInstance> =
        instances.filter { it.kind == SetupInstanceKind.PC }
}
