# LOCK — Setup caso A, ciclo completo (post APK 160)

**Stato:** bozza — in attesa OK Renato  
**Data:** 2026-12-23  
**PDF (lettura tablet):** `docs/fase2-setup/LOCK_SETUP_CASO_A_CICLO.pdf` · `/opt/cursor/artifacts/LOCK_SETUP_CASO_A_CICLO.pdf`  
**Richiesta / test di riferimento:** 23/12/2026 — messaggi inventati, fasi inesistenti, controlli non implementati; ora solo caso A, ciclo intero  
**Approvazione Renato:** in attesa  
**Anteprima vincolante (dopo OK):** `PVM_Anteprima_Caso_A_Ciclo.pdf`  
**Proposta:** `PROPOSTA_CASO_A_CICLO_COMPLETO.md`

**Codice:** vietato finché Stato ≠ approvato.

**Scope:** solo caso **A** (Catalogo + Fonte su Questo dispositivo), ciclo A1→A7.  
**Fuori scope:** caso B; sede/Fonte PC, NAS, Cloud; multi-PC; T7/T8.

| # | Osservazione (Renato) | Risultato atteso (misurabile) | Fuori scope |
|---|----------------------|-------------------------------|-------------|
| 1 | Messaggi inventati | Ogni testo utente del ciclo A è etichetta PPTX slide 8 / slide 18–20 **oppure** ID Registro approvato. Zero frasi nuove in ViewModel/`strings` per questo ciclo. A1 usa MSG-IN-03 o MSG-ACQ-SETUP-01 + `Configura Catalogo`. A4 successo = MSG-SRC-01. Errori SAF = MSG-PC-B1-03 / MSG-SRC-FAIL-01 / MSG-F7-FINAL-KO-01. Vietato MSG-F4-01 come hint se il nome è valido. | Nuovi ID Registro; riscrittura MESSAGGI_UI legacy fuori ciclo A |
| 2 | Fasi inesistenti | Nel caso A l’utente vede solo A1–A7 dell’anteprima. Non compaiono: W1 «cartella creata automaticamente», F1–F6, Avvio S0, All-files, titoli `Riepilogo Setup` / `F7 — Fonti` se l’anteprima dice altro. F3/F6 solo salvataggio interno. | Redesign wizard PC/USB |
| 3 | Controlli non implementati | A2: hint stampa, descrizione slide 8, checklist 4 dispositivi, sede, due campi nome, Annulla·Conferma. A3: Attiva Catalogo → SAF, Indietro. A4: Scegli cartella, anteprima cartella, **Registra Fonte**. A5: Catalogo, sede, istanze, Fonti, incomplete, Esci A, Chiudi B, Completa ora se pending. A1: Configura Catalogo. | Caso B; NAS/Cloud funzionanti |
| 4 | Caso A deve rispettare l’intero ciclo | Da primo Acquisisci senza sede fino a Home con Catalogo definito e Acquisisci che elenca la Fonte registrata. Sede ≠ Fonte automatica. Nessuna acquisizione automatica. | Importa/Pulisci oltre il ritorno Home |
| 5 | Gate anti-riciclo | PDF pagine caso A approvato **prima** del codice; conformità pre-merge pagina×controllo×testo; niente APK se una riga è KO. | Implementare senza OK pagine |

## Note operative (agente)

- Prima del codice: OK esplicito su questa tabella + anteprima + D-A-CICLO (dopo Conferma → A3 diretto, sì/no).
- FIX: solo righe `#N`; commit `fix(LOCK-N): …`.
- PROVA: guida con gli stessi `#N`; APK solo a gate REGOLE §9.
- Chiusura: OK Renato per riga.

## Esito test (dopo prova)

| # | OK / KO | Nota breve di Renato |
|---|---------|----------------------|
| 1 | | |
| 2 | | |
| 3 | | |
| 4 | | |
| 5 | | |
