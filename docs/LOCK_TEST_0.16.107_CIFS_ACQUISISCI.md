# LOCK — Test 0.16.107 CIFS Acquisisci (etichetta / refresh / messaggio)

**Stato:** chiuso (OK sul campo con 0.16.109; NAS etichetta + Online)  
**Data:** 2026-11-29  
**Richiesta / test di riferimento:** prova Renato 29/11/2026 ~20:14 Europe/Rome — app `0.16.107-preview` vc148; Catalogo **Test** sede `PC Windows C:\Test\MediaManager`; dopo disinstallazione + rimozione cartella CIFS + nuova creazione Catalogo con CIFS (TEST su PC). Screenshot Acquisisci: 4 cartelle collegate (Drive, Pictures PC, `MediaManager(sda1)`, S25).  
**Approvazione Renato:** 29/11/2026 — OK (chat)  
**Build FIX:** `0.16.108-preview` — guida `docs/GUIDA_TEST_0.16.108_CIFS_ACQUISISCI.md`  


**Screenshot:** allegato chat (Acquisisci — riga 3 «PC Windows `\MediaManager(sda1)`»).

**Contesto:** primo tentativo con cartella CIFS da build obsolete = fallito; secondo tentativo (app reinstallata, CIFS nuova) = tre punti sotto.  
LOCK F2 (`docs/LOCK_MIGRAZIONE_DEVICE_REGISTRY_F2.md`) resta il riferimento per i dialoghi `+`; questo LOCK raccoglie i KO della prova telefono 0.16.107.

**Blocco:** solo fix `#N`. Niente F3 Setup, niente SMB interno, niente redesign layout elenco/CONFERMA oltre a quanto serve per `#2`/`#3`.

---

## Tabella LOCK

| # | Osservazione (Renato) | Risultato atteso (misurabile) | Fuori scope |
|---|----------------------|-------------------------------|-------------|
| 1 | Etichetta smb sostituita da PC e cartella non corretta (doveva essere `test3_SDA1`) | (a) La riga della connessione CIFS `test3_SDA1` / volume `MediaManager(sda1)` **non** ha etichetta **PC Windows**. Etichetta = **Disco di rete / NAS** (termine prodotto; Renato ha scritto «smb» per la vecchia etichetta rete). (b) Path/cartella mostrata include **`test3_SDA1`** (non solo `\MediaManager(sda1)` al posto del nome connessione). (c) La sede Catalogo `PC Windows C:\Test\MediaManager` e la riga Pictures `C:\Users\…\Pictures\test1` restano **PC Windows**. | Riclassifica massiva altre fonti; Domain/DFS; client SMB in-app |
| 2 | Occorre aggiornare per poter vedere il dispositivo aggiunto | Dopo `+` / scelta cartella CIFS e ritorno in Acquisisci, la nuova riga compare in elenco **senza** dover toccare il pulsante Aggiorna (refresh). | ANR storici già chiusi in 0.16.105 se non riprodotti; redesign azioni in alto |
| 3 | Nessun messaggio per l’uso della cartella CIFS già creata | Se la connessione CIFS esiste già (creata in CIFS Documents Provider / già usata), il flusso `+` (PC o NAS) mostra un **messaggio/dialogo chiaro** che si può riusare quella connessione (primaria **Scegli cartella**; secondaria Apri/Nuovo CIFS come da F2) — non si riparte da pagina CIFS vuota senza avviso. | Mini-form host/password in-app; F3 Setup da device |

## Note operative (agente)

- Causa #1 (da verificare in codice, allineata LOCK S25 / F0): binding disco PC / sede Catalogo CIFS etichetta come PC anche il volume NAS `MediaManager(sda1)`; path UI espone lo share invece del nome connessione `test3_SDA1`.
- Causa #2 (da verificare): dopo `registerSafFolder` l’elenco non si aggiorna finché non parte `listSources` da refresh manuale.
- Causa #3 (da verificare vs F2): profilo registry assente/non match → niente dialogo «già censito» / messaggio riuso CIFS.
- Prima del codice: Stato deve diventare `approvato`. Poi commit `fix(LOCK-N): …` e build successiva solo a gate verdi.

## Esito test (dopo prova)

| # | OK / KO | Nota breve di Renato |
|---|---------|----------------------|
| 1 | OK | Disco di rete / NAS `\MediaManager(sda1)` Online (non PC) |
| 2 | OK | Flusso Acquisisci stabile dopo Scegli cartella |
| 3 | OK | Riuso CIFS possibile (dopo entrare in TEST, non radice provider) |
