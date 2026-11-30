# LOCK — Migrazione Device Registry F2 — Acquisisci da dispositivo

**Stato:** chiuso (prova campo OK → F3)  
**Data:** 2026-11-29  
**Richiesta / test di riferimento:** piano F2 (`PVM_Piano_Migrazione_Censimento_Dispositivi_v1`); continuità Renato «vai avanti fino a quando non ritieni che sia necessario fare un test al telefono» (29/11/2026).  
**Approvazione Renato:** 29/11/2026 — mandato a proseguire fino a UI misurabile su telefono

**Blocco:** solo F2 (Acquisisci `+` guidato da Device Registry). Niente F3 Setup Catalogo, niente SMB interno, niente redesign layout elenco/CONFERMA.

**Build prevista:** `0.16.107-preview`

---

## Tabella LOCK

| # | Osservazione (Renato) | Risultato atteso (misurabile) | Fuori scope |
|---|----------------------|-------------------------------|-------------|
| 1 | Dopo aver usato un PC/CIFS, la volta dopo si riparte da pagina CIFS vuota | (a) Se esiste un profilo **PC** nel Device Registry con `rootKey`, `+` → «Su un PC o notebook» mostra flusso **dispositivo noto**: azione primaria **Scegli cartella** (SAF, idealmente con URI iniziale della connessione). (b) Azione secondaria **Nuovo PC / Apri CIFS** resta disponibile. (c) Se non c’è profilo PC, resta il flusso nuovo (Apri CIFS + Scegli cartella) senza pretendere un device noto. | Mini-form host/user/password completo in-app (opzionale in seguito); F3 |
| 2 | Stesso dolore sul NAS: CIFS ripetuto | Stessa logica di `#1` per profili **NAS** su `+` → Disco di rete / NAS. | Client SMB; riclassifica etichette righe già sbagliate (F4) |
| 3 | Layout Acquisisci non deve cambiare | Elenco fonti, azioni in alto, CONFERMA invariati; cambiano solo i dialoghi di **Aggiungi**. Seconda cartella sulla stessa connessione non apre CIFS come passo obbligatorio se il device è già censito. | ANR refresh; rewrite Setup Catalogo |

## Note operative (agente)

- Estendere profilo con `lastTreeUri` (dual-write da seat / registerSafFolder) per `EXTRA_INITIAL_URI`.
- Commit: `fix(LOCK-N): …` · Build `0.16.107-preview` dopo unit + assembleDebug.
- Guida test 1:1 su `#1` `#2` `#3` — **qui serve prova telefono**.

## Esito test (dopo prova)

| # | OK / KO | Nota breve di Renato |
|---|---------|----------------------|
| 1 | OK | 30/11/2026 — Catalogo PC + CIFS riusabile; Acquisisci Online |
| 2 | OK | NAS `MediaManager(sda1)` etichetta corretta; Online |
| 3 | OK | Layout invariato; CONFERMA + Importa ok |
