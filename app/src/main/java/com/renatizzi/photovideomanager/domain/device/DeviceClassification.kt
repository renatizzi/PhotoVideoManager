package com.renatizzi.photovideomanager.domain.device

/**
 * Esito della policy unica di classificazione (LOCK F0 #1).
 * [reason] è un codice stabile per test e log; non è testo UI.
 */
data class DeviceClassification(
    val kind: DeviceKind,
    val reason: DeviceClassificationReason,
)
