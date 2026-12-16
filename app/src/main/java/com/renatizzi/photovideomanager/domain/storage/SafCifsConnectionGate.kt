package com.renatizzi.photovideomanager.domain.storage

import com.renatizzi.photovideomanager.domain.model.Availability
import com.renatizzi.photovideomanager.domain.setup.SetupMessageCatalog

/**
 * Gate CIFS→SAF (punto 3): distingue prima connessione, configurata OK,
 * CIFS non raggiungibile (grant ancora presente), grant SAF revocato.
 */
enum class SafCifsGateDecision {
    /** Nessun URI: primo collegamento — SAF consentito. */
    ALLOW_FIRST_CONNECTION,

    /** URI + AVAILABLE: SAF consentito. */
    ALLOW_CONFIGURED_OK,

    /** URI + permesso persistente + non AVAILABLE: blocca SAF; CTA provider CIFS. */
    BLOCK_UNREACHABLE,

    /** URI memorizzato ma grant revocato: SAF consentito per ri-autorizzazione. */
    ALLOW_REAUTH_GRANT_REVOKED,
}

object SafCifsConnectionGate {

    fun decide(
        persistedTreeUri: String?,
        hasPersistablePermission: Boolean,
        availability: Availability?,
    ): SafCifsGateDecision {
        if (persistedTreeUri.isNullOrBlank()) {
            return SafCifsGateDecision.ALLOW_FIRST_CONNECTION
        }
        if (!hasPersistablePermission) {
            return SafCifsGateDecision.ALLOW_REAUTH_GRANT_REVOKED
        }
        return when (availability) {
            Availability.AVAILABLE -> SafCifsGateDecision.ALLOW_CONFIGURED_OK
            else -> SafCifsGateDecision.BLOCK_UNREACHABLE
        }
    }

    fun allowsSafPicker(decision: SafCifsGateDecision): Boolean =
        decision != SafCifsGateDecision.BLOCK_UNREACHABLE

    /** Messaggio Registro per lo stato (null se nessun messaggio obbligatorio). */
    fun messageId(decision: SafCifsGateDecision, isNas: Boolean): String? =
        when (decision) {
            SafCifsGateDecision.BLOCK_UNREACHABLE ->
                if (isNas) SetupMessageCatalog.MSG_NAS_CHECK_01
                else SetupMessageCatalog.MSG_PC_B1_01
            SafCifsGateDecision.ALLOW_REAUTH_GRANT_REVOKED ->
                if (isNas) SetupMessageCatalog.MSG_NAS_D1_03
                else SetupMessageCatalog.MSG_PC_B1_03
            else -> null
        }
}
