package com.renatizzi.photovideomanager.domain.device

/**
 * T1 / V1.4 T08e: nuova connessione CIFS (L1) senza slot L0 esplicito.
 * Non creare un profilo PC autonomo.
 */
class MissingL0SlotException(
    message: String = com.renatizzi.photovideomanager.domain.setup.SetupMessageCatalog.MSG_PC_SLOT_01,
) : IllegalStateException(message)
