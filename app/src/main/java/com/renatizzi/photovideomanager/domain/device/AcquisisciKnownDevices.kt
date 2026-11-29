package com.renatizzi.photovideomanager.domain.device

/**
 * Scelta del profilo censito da usare in Acquisisci + (LOCK F2).
 * Pure Kotlin — unit-testabile senza Android.
 */
object AcquisisciKnownDevices {

    fun profilesOfKind(profiles: List<DeviceProfile>, kind: DeviceKind): List<DeviceProfile> =
        profiles
            .filter { it.kind == kind && !it.rootKey.isNullOrBlank() }
            .sortedByDescending { it.updatedAtEpochMs }

    /** Profilo più recente del kind, se presente. */
    fun primary(profiles: List<DeviceProfile>, kind: DeviceKind): DeviceProfile? =
        profilesOfKind(profiles, kind).firstOrNull()

    fun hasKnown(profiles: List<DeviceProfile>, kind: DeviceKind): Boolean =
        primary(profiles, kind) != null

    /**
     * LOCK 107 CIFS #3: esiste già una tree URI (profilo o sede Catalogo) →
     * si può riusare CIFS con «Scegli cartella» senza pagina vuota.
     */
    fun hasReusableCifsConnection(
        profiles: List<DeviceProfile>,
        seatTreeUri: String?,
    ): Boolean {
        if (profiles.any { !it.lastTreeUri.isNullOrBlank() }) return true
        return !seatTreeUri.isNullOrBlank()
    }
}
