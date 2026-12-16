package com.renatizzi.photovideomanager.domain.setup

/**
 * Copy UI Setup V1.5b — solo ID del Registro messaggi **APPROVATO** (F2-R).
 * Testi letterali dal Registro; nessuna invenzione.
 */
object SetupMessageCatalog {
    // --- T2 / T6 P-IN ---
    const val MSG_IN_01 = "Puoi riprendere la configurazione da dove l’avevi lasciata."
    const val MSG_IN_02 = "Per usare il Catalogo personale, configura prima dispositivi e sede."
    const val MSG_IN_03 = "Prima di acquisire foto e video, completa la configurazione del Catalogo."
    const val MSG_IN_04 =
        "Il Catalogo ha già una sede. Puoi aggiungere Fonti da Acquisisci, oppure modificare la configurazione con attenzione."

    const val MSG_RESUME_01 =
        "Continuiamo dalle risorse ancora da configurare. Quelle già completate non vanno rifatte."
    const val MSG_CK_REVAL_01 =
        "Questa cartella non è più raggiungibile. Ripeti la scelta della cartella o verifica la connessione."
    const val MSG_CK_REVAL_02 =
        "La sede del Catalogo non consente più di salvare. Verifica la connessione o scegli di nuovo la cartella."

    // --- T1 / T2 F1 ---
    const val MSG_F1_01 = "Seleziona almeno un dispositivo."
    const val MSG_F1_02 = "Dai un nome a ogni dispositivo dello stesso tipo."
    const val MSG_F1_03 = "Puoi avere un solo dispositivo locale in elenco."
    const val MSG_F1_PC_ASK_01 =
        "Questo PC è già tra quelli censiti, oppure è un PC fisicamente distinto?"
    const val MSG_PC_SLOT_01 =
        "Associa questa connessione a un PC già censito, oppure indica che è un PC distinto."

    // --- T2 F2–F6 ---
    const val MSG_F2_01 = "Scegli su quale dispositivo tenere il Catalogo."
    const val MSG_CK1_FAIL_01 =
        "Non è stato possibile salvare. Controlla lo spazio sul dispositivo e riprova."
    const val MSG_F4_01 =
        "Nome Catalogo non valido: 3–20 caratteri, inizia con una lettera, solo lettere, numeri, _ e - (niente spazi)."
    const val MSG_F4_LABEL_01 = "Nome di questo telefono o tablet"
    const val MSG_F4_02 = "Indica un nome per questo telefono o tablet."
    const val MSG_F5_PWD_01 =
        "La password non si inserisce qui. La userai solo nell’app CIFS Documents Provider, se richiesta."
    const val MSG_F5_01 = "Completa i campi richiesti prima di continuare."
    const val MSG_CK2_FAIL_01 =
        "Non è stato possibile salvare i dati. Riprova prima di attivare il Catalogo."

    // --- T6 exit ---
    const val MSG_EXIT_A_01 =
        "Esci e riprendi successivamente. Salviamo lo stato: potrai continuare senza rifare le parti già completate."
    const val MSG_EXIT_B_01 =
        "Chiudi definitivamente il censimento? Le risorse non ancora configurate non saranno disponibili in Acquisisci. Catalogo, dispositivi e cartelle già configurati restano."
    const val MSG_EXIT_B_02 =
        "Chiudi definitivamente il censimento? La configurazione risulta completa."
    const val MSG_SUM_01 =
        "Catalogo creato non significa configurazione completa. In Acquisisci compaiono solo le Fonti già usabili."

    // --- T3 Locale ---
    const val MSG_LOC_01 =
        "Per creare la cartella del Catalogo su questo dispositivo serve l’accesso ai file. Tocca Consenti, attiva l’opzione, poi riprova."
    const val MSG_LOC_02 =
        "Catalogo su questo dispositivo attivo. Nessuna cartella Fonte locale selezionata: puoi aggiungerla quando vuoi."
    const val MSG_LOC_03 = "Archivio"
    const val MSG_LOC_04 =
        "Non c’è abbastanza spazio o non è stato possibile creare la cartella del Catalogo. Libera spazio e riprova."

    // --- T5 sede=Fonte ---
    const val MSG_SEATSRC_01 =
        "Stai usando la stessa cartella del Catalogo anche come Fonte. È consentito, ma i file del Catalogo e le foto da acquisire resteranno insieme."
    const val MSG_SEATSRC_BLOCK_01 =
        "Questa cartella è anche la sede del Catalogo. Non puoi toglierla dalle Fonti finché non cambi o rimuovi la sede del Catalogo."

    // --- T3/T4 PC ---
    const val MSG_PC_B1_01 =
        "Il PC non è raggiungibile in questo momento. Accendi il PC, controlla la rete Wi‑Fi, poi riprova. Non serve rifare la predisposizione Windows."
    const val MSG_PC_B1_02 =
        "La cartella è raggiungibile ma non consente di salvare il Catalogo. Scegli una cartella con permesso di scrittura."
    const val MSG_PC_B1_03 =
        "Non è stata scelta una cartella con accesso consentito. Riprova e concedi l’autorizzazione."
    const val MSG_PC_B2_01 =
        "Se la condivisione sul PC è già pronta, apri CIFS Documents Provider, verifica la connessione, poi scegli la cartella del Catalogo."
    const val MSG_PC_B2_02 =
        "Nel provider CIFS la connessione deve risultare attiva (verifica riuscita) prima di scegliere la cartella. Vedere una voce nell’elenco non basta."
    const val MSG_PC_B2_03 =
        "La cartella è raggiungibile ma non consente di salvare il Catalogo. Scegli una cartella con permesso di scrittura."
    // MSG-PC-B3-REUSE: nessun testo nuovo (policy riuso USB already in production).

    // --- T4 NAS ---
    const val MSG_NAS_C2_01 =
        "Prima configura la condivisione sul NAS con l’app o il pannello del produttore (attiva SMB, crea la cartella condivisa, utente e permessi). Poi torna qui."
    const val MSG_NAS_CHECK_01 =
        "Nel provider CIFS la connessione deve risultare attiva (verifica riuscita) prima di scegliere la cartella in MediaManager. Vedere una voce nell’elenco non basta."
    const val MSG_NAS_D1_01 =
        "Indica indirizzo, cartella condivisa e utente. La password va solo nel provider CIFS."
    const val MSG_NAS_D1_02 =
        "La cartella sul NAS è raggiungibile in lettura ma non consente di salvare il Catalogo. Controlla i permessi di scrittura e riprova."
    const val MSG_NAS_D1_03 =
        "Non è stata scelta una cartella sul NAS. Riprova e concedi l’autorizzazione."

    // --- T5 Fonti / Acquisisci ---
    const val MSG_SRC_01 = "Fonte aggiunta."
    const val MSG_SRC_02 = "Questa cartella è già tra le Fonti."
    const val MSG_SRC_03 = "Seleziona almeno una Fonte da acquisire."
    const val MSG_SRC_PERM_01 =
        "Questa Fonte non è più leggibile. Ripeti l’autorizzazione o togli la Fonte se non serve più."
    const val MSG_SRC_FAIL_01 = "Non è stato possibile aggiungere la Fonte. Riprova."
    const val MSG_ACQ_SETUP_01 =
        "Prima configura il Catalogo, poi potrai acquisire dalle Fonti."
    const val MSG_ACQ_EMPTY_01 =
        "Non ci sono Fonti usabili. Aggiungi una cartella oppure completa la configurazione."
    // MSG-ACQ-FILTER-01: policy (nessun badge obbligatorio) — nessun testo UI inventato.
    const val MSG_ACQ_NOAUTO_01 =
        "Nessuna foto o video viene acquisito automaticamente. Quando vuoi, apri Acquisisci e scegli le Fonti."
    const val MSG_F7_FINAL_KO_01 =
        "Non è stato possibile verificare l’accesso. Non dichiarare la configurazione completata: riprova o esci e riprendi successivamente."

    // Azioni (dal Registro)
    const val ACTION_INIZIA = "Inizia"
    const val ACTION_COMPLETA = "Completa configurazione"
    const val ACTION_CONFIGURA_CATALOGO = "Configura Catalogo"
    const val ACTION_PC_GIA_CENSITO = "PC già censito"
    const val ACTION_PC_DISTINTO = "PC distinto"
    const val ACTION_ANNULLA = "Annulla"
    const val ACTION_ESCI_A = "Esci e riprendi successivamente"
    const val ACTION_CHIUDI_B = "Chiudi definitivamente il censimento"
}
