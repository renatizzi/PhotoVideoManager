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
}
