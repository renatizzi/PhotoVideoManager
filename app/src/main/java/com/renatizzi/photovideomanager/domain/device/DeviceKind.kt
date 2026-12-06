package com.renatizzi.photovideomanager.domain.device

/**
 * Tipologia dispositivo nel Device Registry (F0/F1).
 * Distinta da [com.renatizzi.photovideomanager.domain.catalog.CatalogSeatKind]:
 * qui classifichiamo il *dispositivo fisico/logico*, non la sede catalogo.
 */
enum class DeviceKind {
    PHONE,
    /** Tablet / altro mobile come sorgente (cartella di incontro). */
    TABLET,
    PC_WINDOWS,
    NAS,
    USB_DRIVE,
    UNKNOWN,
}
