package com.renatizzi.photovideomanager.domain.setup

/**
 * Testi letterali del ciclo Setup caso A (PDF revisione 30/12/2026 + errori 24/12/2026
 * + dialogo Annulla approvato 30/12/2026). Nessuna frase fuori inventario.
 */
object SetupCasoACopy {
    const val PRINT_TEXT = "L'intera guida può essere stampata qui"
    const val PRINT_ACTION = "[stampa]"

    const val A_TITLE = "Setup prima acquisizione"
    const val A_SUBTITLE = "Censimento dei dispositivi e setup del Catalogo personale"
    const val A_DESCRIPTION =
        "Questa procedura ti consente di censire i dispositivi dove hai le tue foto / video e di configurare il Catalogo personale dove raccoglierle."
    const val A_DEVICES_FRAME = "Seleziona i dispositivi"
    const val A_DEVICES_SUB = "Dove hai le tue foto e i video?"
    const val DEVICE_LOCAL = "Questo dispositivo"
    const val DEVICE_PC = "PC Windows"
    const val DEVICE_NAS = "Disco di rete / NAS"
    const val DEVICE_CLOUD = "Cloud"
    const val A_SEAT_FRAME = "Seleziona il dispositivo"
    const val A_SEAT_SUB = "Dove vuoi tenere il Catalogo Personale?"
    const val A_CATALOG_NAME_SUB = "Come vuoi chiamare il Catalogo?"
    const val A_DEVICE_NAME_SUB = "Come vuoi chiamare Questo dispositivo?"
    const val A_CANCEL = "Annulla"
    const val A_CONFIRM = "Conferma"
    const val ERR_NO_DEVICE = "Seleziona almeno un dispositivo."
    const val ERR_NO_SEAT = "Scegli su quale dispositivo tenere il Catalogo."
    const val ERR_CATALOG_NAME =
        "Nome Catalogo non valido: 3–20 caratteri alfanumerici, inizia con una lettera, (no caratteri speciali o spazi)."
    const val ERR_DEVICE_NAME = "Assegna un nome al dispositivo dove hai installato l'app."

    const val B_TITLE = "Sede: Questo dispositivo"
    const val B_ACTIVATE = "Attiva Catalogo"
    const val B_BACK = "Indietro"
    const val ERR_AUTH = "Per accedere alla cartella devi concedere la relativa autorizzazione"
    const val ERR_NOT_WRITABLE =
        "La cartella selezionata non consente di salvare il Catalogo: scegline un'altra"
    const val ERR_VERIFY = "Al momento non è possibile verificare l’accesso. Riprova più tardi"

    const val C_TITLE = "Aggiungi Fonti di acquisizione"
    const val C_PICK = "Scegli cartella"
    const val C_SAVE = "Salva Fonte"
    const val C_ADDED = "Fonte di acquisizione aggiunta."
    const val C_ALREADY = "Questa cartella è già presente tra le Fonti di acquisizione."
    const val C_FAIL = "Non è stato possibile aggiungere la Fonte di acquisizione. Riprova."
    const val C_SAME_FOLDER =
        "Usa una cartella per il Catalogo diversa da quella della Fonte di acquisizione."
    const val C_PICK_ANOTHER = "Seleziona un'altra cartella"
    const val C_CATALOG_NO_SOURCE =
        "Catalogo attivo. Ora puoi iniziare l'acquisizione di foto e video. Vai su Acquisisci per aggiungere la prima fonte."

    const val D_TITLE = "Riepilogo"
    const val D_CREATED =
        "Il Catalogo è stato creato. In Acquisisci compaiono solo le Fonti di acquisizione già configurate."
    const val D_DONE = "Configurazione ultimata. Per acquisire foto e video clicca su Continua."
    const val D_CONTINUE = "Continua"
    const val D_MODIFY = "Modifica"
    const val D_CANCEL = "Annulla"
    const val D_CANCEL_TITLE = "Conferma annullamento?"
    const val D_CANCEL_BODY =
        "Se confermi, la configurazione sarà annullata e ripartirai dal primo Acquisisci."
    const val D_YES = "SÌ"
    const val D_NO = "NO"

    const val E_TITLE = "Acquisisci"
    const val E_SOURCES = "Fonti di acquisizione"
    const val E_CONFIRM = "CONFERMA"
    const val E_CANCEL = "Annulla"
    const val E_NO_SOURCES =
        "Fonti di acquisizione non fruibili. Aggiungine un’altra o completa la configurazione."

    const val F_TITLE = "Catalogo personale"
    const val ONLINE = "Online"
    const val OFFLINE = "Offline"

    const val GUIDE_ASSET = "setup_guide/Guida_Setup_Caso_A.pdf"

    fun catalogNameValid(name: String): Boolean {
        val n = name.trim()
        if (n.length !in 3..20) return false
        if (!n.first().isLetter()) return false
        return n.all { it.isLetterOrDigit() || it == '_' || it == '-' }
    }

    fun instanceLine(deviceLabel: String): String =
        "$DEVICE_LOCAL · ${deviceLabel.trim()}"

    fun catalogRow(catalogName: String): String =
        "Catalogo: ${catalogName.trim()}"

    fun catalogRowWithDevice(catalogName: String, deviceLabel: String): String =
        "Catalogo: ${catalogName.trim()} · ${deviceLabel.trim()}"

    fun seatRow(deviceLabel: String, online: Boolean): String =
        "Sede: $DEVICE_LOCAL · ${deviceLabel.trim()} — ${if (online) ONLINE else OFFLINE}"

    fun devicesRow(deviceLabel: String, online: Boolean): String =
        "Dispositivi: $DEVICE_LOCAL · ${deviceLabel.trim()} — ${if (online) ONLINE else OFFLINE}"

    fun sourcesRow(folder: String, deviceLabel: String, online: Boolean): String =
        "Fonti di acquisizione: ${folder.trim()} · ${deviceLabel.trim()} — ${if (online) ONLINE else OFFLINE}"

    fun sourceAcquireRow(deviceLabel: String, path: String, online: Boolean): String =
        "${deviceLabel.trim()} · ${path.trim()} · ${if (online) ONLINE else OFFLINE}"

    fun homeDevicePath(deviceLabel: String, path: String): String =
        "$DEVICE_LOCAL · ${deviceLabel.trim()} · ${path.trim()}"
}
