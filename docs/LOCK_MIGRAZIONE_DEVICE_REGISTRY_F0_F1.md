# LOCK — Migrazione Device Registry F0 + F1

**Stato:** approvato  
**Data:** 2026-11-29  
**Richiesta / test di riferimento:** feedback Renato 29/11/2026 (CIFS pagina bianca; wizard ripetuti punto debole; idea originale = censimento dispositivi una tantum). Piano `docs/reference/PVM_Piano_Migrazione_Censimento_Dispositivi_v1.pdf`.  
**Approvazione Renato:** 29/11/2026 — «Ok, procedi secondo piano»

**Blocco:** solo F0 + F1. Niente F2 (menu Acquisisci nuovo), niente F3 (Setup Catalogo), niente SMB interno, niente redesign wizard.

**Build prevista:** `0.16.106-preview`

---

## Tabella LOCK

| # | Osservazione (Renato) | Risultato atteso (misurabile) | Fuori scope |
|---|----------------------|-------------------------------|-------------|
| 1 | Il riconoscimento PC vs NAS è fragile e sparso (euristiche share/path); manca un motivo misurabile | (a) Esiste una policy unica di classificazione PC/NAS. (b) Ogni classificazione CIFS espone un `reason` stabile (codice enum). (c) Stessi casi LOCK 103: Pictures/`Users\…` → **PC Windows**; `MediaManager(sda1)` → **Disco di rete / NAS**. | Menu + Acquisisci nuovo; UI Dettaglio obbligatoria del reason |
| 2 | Manca un censimento dispositivi riusabile: CIFS viene riproposto come pagina vuota | (a) Esiste un **Device Registry** persistente (profili + `rootKey` CIFS). (b) Al salvataggio sede Catalogo PC/NAS si crea/aggiorna un profilo. (c) Al `registerSafFolder` CIFS si crea/aggiorna un profilo legato allo stesso `rootKey`. (d) Seconda cartella sulla stessa connessione CIFS **non** crea un secondo profilo. | Mini-wizard campi CIFS in Acquisisci (F2); Setup Catalogo che parte da device censito (F3); client SMB interno |
| 3 | La migrazione deve essere graduale e compatibile | (a) I binding legacy (`rememberPcDiskConnection`, share note) restano scritti come oggi. (b) Acquisisci apre e elenca sorgenti senza regressione crash. (c) Nessun cambio layout Acquisisci / CONFERMA. | Riclassifica massiva UI delle righe già sbagliate (F4); ANR refresh elenco (LOCK stabilità separato) |

## Note operative (agente)

- Piano: F0 = classifier + reason; F1 = DeviceRegistryStore passivo + hook `CatalogSeatStore.saveSeat` e `SourceRegistry.registerSafFolder`.
- Commit: `fix(LOCK-N): …` · Build `0.16.106-preview` solo dopo unit + assembleDebug.
- Guida test 1:1 su `#1` `#2` `#3`.

## Esito test (dopo prova)

| # | OK / KO | Nota breve di Renato |
|---|---------|----------------------|
| 1 | | |
| 2 | | |
| 3 | | |
