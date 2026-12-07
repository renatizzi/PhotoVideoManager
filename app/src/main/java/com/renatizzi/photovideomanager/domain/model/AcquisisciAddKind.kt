package com.renatizzi.photovideomanager.domain.model

/**
 * Intento scelto in Acquisisci → + (TABELLA 5 dispositivi).
 * Serve a etichettare la sorgente con i criteri del dispositivo scelto,
 * indipendentemente dalla sede Catalogo corrente.
 */
enum class AcquisisciAddKind {
    THIS_DEVICE,
    PC_WINDOWS,
    NETWORK_NAS,
    CLOUD_DRIVE,
    /** Cartella di incontro Tablet (profilo TABLET). */
    TABLET,
    UNKNOWN,
}
