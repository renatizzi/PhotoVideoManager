package com.renatizzi.photovideomanager.ui.hub

import com.renatizzi.photovideomanager.domain.hub.CatalogSeatKind

/**
 * Chrome UIX — Setup Catalogo USB-only (specifica Cursor REV4).
 * Nelle pagine di fase il titolo fase sostituisce il sottotitolo generico.
 */
object WizardStepChrome {
    data class Subtitle(
        val text: String,
        /** True = stile titolo fase (bold, corsivo, blu). */
        val isPhaseTitle: Boolean = false,
    )

    @Suppress("UNUSED_PARAMETER", "DEPRECATION")
    fun subtitle(
        step: WizardStep,
        kind: CatalogSeatKind,
        linkMode: PcLinkMode? = null,
        guidePhaseDone: List<Boolean> = emptyList(),
    ): Subtitle {
        val pc = WizardUiContract.PC_STEP_SUBTITLES
        check(WizardUiContract.STEP0_SUBTITLE_HAS_NO_NUMBER)
        check(!pc[0].first().isDigit()) {
            "Passo 0: sottotitolo senza numero"
        }
        UsbSetupCheckpointMessages.phaseTitleForSubtitle(step, guidePhaseDone)?.let {
            return Subtitle(it, isPhaseTitle = true)
        }
        return when (step) {
            WizardStep.S0_START -> Subtitle("Avvio procedura")
            WizardStep.P_IN -> Subtitle("Setup Catalogo personale")
            WizardStep.F1_INSTANCES -> Subtitle("F1 — Dispositivi")
            WizardStep.F1_PC_ASK -> Subtitle("F1 — PC già censito o distinto")
            WizardStep.F2_SEAT -> Subtitle("F2 — Sede del Catalogo")
            WizardStep.F3_CK1 -> Subtitle("Salvataggio pianificazione")
            WizardStep.F4_COMMON -> Subtitle("F4 — Dati comuni")
            WizardStep.F5_DETAILS -> Subtitle("F5 — Dettagli sede")
            WizardStep.F6_CK2 -> Subtitle("Salvataggio dati sede")
            WizardStep.F7_SOURCES -> Subtitle("F7 — Fonti")
            WizardStep.P_SUM -> Subtitle("Riepilogo Setup")
            WizardStep.INTRO -> Subtitle(pc[0])
            WizardStep.W1_CONFIRM -> Subtitle("Attivazione Catalogo su questo dispositivo")
            WizardStep.PC_SHARE_READY -> Subtitle(
                when (kind) {
                    CatalogSeatKind.NETWORK_NAS ->
                        "Configurazione del Catalogo su NAS/DISCO DI RETE"
                    else ->
                        "Configurazione del Catalogo su un PC / Notebook"
                },
            )
            WizardStep.DEVICE_KNOWN -> Subtitle(
                when (kind) {
                    CatalogSeatKind.NETWORK_NAS ->
                        "Catalogo su NAS già censito"
                    else ->
                        "Catalogo su PC già censito"
                },
            )
            WizardStep.PC_AVAILABILITY -> Subtitle(pc[1])
            WizardStep.PC_LINK_MODE -> Subtitle(pc[2])
            WizardStep.PC_GUIDE,
            WizardStep.PC_USB_PREPARE,
            WizardStep.PC_COPY_FILES,
            WizardStep.PC_RUN_SCRIPT,
            -> Subtitle(pc[3]) // fallback se guidePhaseDone assente
            WizardStep.PC_BT_DOWNLOAD_BUNDLE -> Subtitle(pc[3])
            WizardStep.W2_CIFS_INSTALL -> Subtitle(PcSetupGuideContent.cifs61Title(), isPhaseTitle = true)
            WizardStep.W2_CIFS,
            WizardStep.W2_PICK,
            WizardStep.W2_SUMMARY,
            WizardStep.W2_CIFS_BRIDGE,
            WizardStep.W2_CIFS_METHOD,
            WizardStep.W2_PREPARE,
            WizardStep.W2_HELP,
            WizardStep.W2_PASSWORD_HELP,
            -> Subtitle(PcSetupGuideContent.cifs62Title(), isPhaseTitle = true)
            WizardStep.W2_CHOICE,
            WizardStep.W2_ROUTINE_PARAMS,
            -> Subtitle(pc[1])
            WizardStep.W2_ROUTINE_READY,
            WizardStep.W2_SCRIPT_FIND,
            WizardStep.W2_SCRIPT_LAUNCH,
            WizardStep.W2_SCRIPT_RESULT,
            WizardStep.W2_ROUTINE_CONFIRM,
            -> Subtitle(pc[3])
            WizardStep.W3_GUIDE -> Subtitle("Catalogo su Cloud — guida")
            WizardStep.W4_GUIDE -> Subtitle("Catalogo su disco di rete / NAS — guida")
            WizardStep.DONE -> Subtitle("Riepilogo e conferma")
        }
    }

    /** Compat test/legacy: senza linkMode. */
    fun subtitle(step: WizardStep, kind: CatalogSeatKind): Subtitle =
        subtitle(step, kind, linkMode = null, guidePhaseDone = emptyList())
}
