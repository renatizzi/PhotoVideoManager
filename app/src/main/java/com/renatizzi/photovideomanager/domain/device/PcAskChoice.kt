package com.renatizzi.photovideomanager.domain.device

/**
 * Esito dialogo P-F1-PC-ASK / MSG-F1-PC-ASK-01 (T1).
 * Nessun riconoscimento automatico: solo scelta utente.
 */
enum class PcAskChoice {
    /** Associa allo slot L0 esistente scelto dall’utente. */
    EXISTING_SLOT,

    /** PC fisicamente distinto → nuovo slot L0. */
    DISTINCT_PC,

    /** Annulla: nessuno slot creato. */
    CANCEL,
}
