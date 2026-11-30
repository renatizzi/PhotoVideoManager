# LOCK — Catalogo senza sottocartella MediaManager

**Stato:** chiuso (OK Renato 30/11/2026 — sede `C:\TEST` senza MediaManager)  
**Data:** 2026-11-30  
**Richiesta / test di riferimento:** chat Renato 30/11/2026 — eliminare `/MediaManager` dal formato Catalogo (confusione con gestione sede); motivo storico da verificare  
**Approvazione Renato:** 30/11/2026 — «Prima dell’analisi modifica il codice per eliminare MediaManager»  

**Motivo storico (verificato):** LOCK 102 #2 (28/11) aveva chiesto `<Nome>/Mediamanager` su root telefono/PC per allineare locale e PC ed evitare path `Documenti\…`. Il fascicolo H1 (`catalog_hub.json`) viveva in quella sottocartella. Il modello «un percorso» originale era `C:\NomeCatalogo` **senza** sottocartella servizio.

**Build prevista:** `0.16.109-preview`

**Blocco:** solo path/formato sede Catalogo (display + Attiva locale + hub in radice sede). Niente F3; niente redesign Acquisisci fonti oltre etichetta sede.

---

## Tabella LOCK

| # | Osservazione (Renato) | Risultato atteso (misurabile) | Fuori scope |
|---|----------------------|-------------------------------|-------------|
| 1 | Eliminare MediaManager dal formato Catalogo (confonde la gestione) | (a) Sede PC in UI: `C:\NomeCatalogo` **senza** `\MediaManager`. (b) Attiva «Questo dispositivo»: cartella `NomeCatalogo` su root (non `Nome/MediaManager`). (c) Fascicolo `catalog_hub.json` in **radice** sede; lettura legacy da `…/MediaManager/catalog_hub.json` se presente. | Migrazione automatica cartelle già create; rinominare share NAS `MediaManager(sda1)`; F3 |

## Note operative (agente)

- Commit: `fix(LOCK-1): …` · Build `0.16.109-preview` dopo unit + assembleDebug.
- Analisi Offline sorgente TEST (Catalogo vecchio come fonte con Catalogo nuovo TEST2) **dopo** questo FIX, come da Renato.

## Esito test (dopo prova)

| # | OK / KO | Nota breve di Renato |
|---|---------|----------------------|
| 1 | OK | Sede `PC Windows C:\TEST - Online`; CONFERMA/Importa ok |
