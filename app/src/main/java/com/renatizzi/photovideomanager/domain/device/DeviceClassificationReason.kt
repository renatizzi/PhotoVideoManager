package com.renatizzi.photovideomanager.domain.device

/**
 * Motivi stabili della classificazione PC/NAS/altro (LOCK F0 #1b).
 * I valori sono contratti di test: non rinominare senza aggiornare LOCK e unit test.
 */
enum class DeviceClassificationReason {
    /** Cartella tipica utente Windows (Pictures, Desktop, Documents, Downloads, Videos, Music). */
    WINDOWS_USER_FOLDER,

    /** Path con segmento Users\… tipico di disco PC Windows. */
    WINDOWS_USERS_PATH,

    /** Nome volume / authority con pattern MediaManager(sdXN) = NAS/share di rete. */
    NAS_VOLUME_PATTERN,

    /** Authority o nome share con hint nas/synology/qnap/trueNas/… */
    NAS_AUTHORITY_HINT,

    /** Authority o path con hint pc-/desktop-/laptop-/win-. */
    PC_AUTHORITY_HINT,

    /** Sede Catalogo salvata esplicitamente come PC. */
    CATALOG_SEAT_PC,

    /** Sede Catalogo salvata esplicitamente come NAS. */
    CATALOG_SEAT_NAS,

    /** Binding prefs legacy rememberPcDiskConnection. */
    LEGACY_PC_DISK_BINDING,

    /** Tree URI content:// non classificato ulteriormente. */
    SAF_TREE_GENERIC,

    /** Tablet dichiarato dall’utente (cartella di incontro). */
    TABLET_MEETING_FOLDER,

    /** Nessun segnale utile. */
    UNKNOWN,
}
