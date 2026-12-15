package com.renatizzi.photovideomanager.domain.setup

/**
 * Copy UI Setup V1.5b — solo ID del Registro messaggi approvato (F2-R).
 * Nessun testo inventato fuori da questo catalogo.
 */
object SetupMessageCatalog {
    const val MSG_IN_01 = "Puoi riprendere la configurazione da dove l’avevi lasciata."
    const val MSG_IN_02 = "Per usare il Catalogo personale, configura prima dispositivi e sede."
    const val MSG_IN_03 = "Prima di acquisire foto e video, completa la configurazione del Catalogo."

    const val MSG_F1_01 = "Seleziona almeno un dispositivo."
    const val MSG_F1_02 = "Dai un nome a ogni dispositivo dello stesso tipo."
    const val MSG_F1_03 = "Puoi avere un solo dispositivo locale in elenco."
    const val MSG_F1_PC_ASK_01 =
        "Questo PC è già tra quelli censiti, oppure è un PC fisicamente distinto?"
    const val MSG_PC_SLOT_01 =
        "Associa questa connessione a un PC già censito, oppure indica che è un PC distinto."

    const val MSG_F2_01 = "Scegli su quale dispositivo tenere il Catalogo."
    const val MSG_CK1_FAIL_01 =
        "Non è stato possibile salvare. Controlla lo spazio sul dispositivo e riprova."
    const val MSG_F4_01 =
        "Nome Catalogo non valido: 3–20 caratteri, inizia con una lettera, solo lettere, numeri, _ e - (niente spazi)."
    const val MSG_F4_LABEL_01 = "Nome di questo telefono o tablet"
    const val MSG_F4_02 = "Indica un nome per questo telefono o tablet."
    const val MSG_F5_PWD_01 =
        "La password non si inserisce qui. La userai solo nell’app CIFS Documents Provider, se richiesta."
    const val MSG_CK2_FAIL_01 =
        "Non è stato possibile salvare i dati. Riprova prima di attivare il Catalogo."

    const val MSG_EXIT_A_01 =
        "Esci e riprendi successivamente. Salviamo lo stato: potrai continuare senza rifare le parti già completate."
    const val MSG_EXIT_B_01 =
        "Chiudi definitivamente il censimento? Le risorse non ancora configurate non saranno disponibili in Acquisisci. Catalogo, dispositivi e cartelle già configurati restano."
    const val MSG_EXIT_B_02 =
        "Chiudi definitivamente il censimento? La configurazione risulta completa."
    const val MSG_SUM_01 =
        "Catalogo creato non significa configurazione completa. In Acquisisci compaiono solo le Fonti già usabili."
    const val MSG_RESUME_01 =
        "Continuiamo dalle risorse ancora da configurare. Quelle già completate non vanno rifatte."
    const val MSG_CK_REVAL_01 =
        "Questa cartella non è più raggiungibile. Ripeti la scelta della cartella o verifica la connessione."

    const val MSG_LOC_01 =
        "Per creare la cartella del Catalogo su questo dispositivo serve l’accesso ai file. Tocca Consenti, attiva l’opzione, poi riprova."
    const val MSG_LOC_02 =
        "Catalogo su questo dispositivo attivo. Nessuna cartella Fonte locale selezionata: puoi aggiungerla quando vuoi."
    const val MSG_LOC_04 =
        "Non c’è abbastanza spazio o non è stato possibile creare la cartella del Catalogo. Libera spazio e riprova."

    const val MSG_SEATSRC_01 =
        "Stai usando la stessa cartella del Catalogo anche come Fonte. È consentito, ma i file del Catalogo e le foto da acquisire resteranno insieme."
    const val MSG_SEATSRC_BLOCK_01 =
        "Questa cartella è anche la sede del Catalogo. Non puoi toglierla dalle Fonti finché non cambi o rimuovi la sede del Catalogo."

    const val MSG_ACQ_FILTER_01 =
        "In Acquisisci compaiono solo le Fonti già usabili. Completa la configurazione per quelle ancora incomplete."
    const val MSG_ACQ_NOAUTO_01 =
        "Nessuna acquisizione parte in automatico a fine Setup."

    const val MSG_PC_B1_01 =
        "Connessione al PC non disponibile. Verifica rete e share, poi riprova."
    const val MSG_NAS_C2_BLOCKED =
        "Il NAS richiede una predisposizione esterna. Riprendi quando host e share sono pronti."
    const val MSG_CLD_01 =
        "Cloud non disponibile in questa versione. Scegli un altro dispositivo come sede."

    const val ACTION_INIZIA = "Inizia"
    const val ACTION_COMPLETA = "Completa configurazione"
    const val ACTION_CONFIGURA_CATALOGO = "Configura Catalogo"
    const val ACTION_PC_GIA_CENSITO = "PC già censito"
    const val ACTION_PC_DISTINTO = "PC distinto"
    const val ACTION_ANNULLA = "Annulla"
    const val ACTION_ESCI_A = "Esci e riprendi successivamente"
    const val ACTION_CHIUDI_B = "Chiudi definitivamente il censimento"
}
