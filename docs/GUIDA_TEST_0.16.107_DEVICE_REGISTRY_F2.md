# Guida test 0.16.107 — Device Registry F2 (Acquisisci da dispositivo)

Build: `0.16.107-preview` (versionCode 148).  
LOCK: `docs/LOCK_MIGRAZIONE_DEVICE_REGISTRY_F2.md`.  
**Qui serve prova telefono** (UI dialoghi Aggiungi).

Prerequisito tipico S25: Catalogo/PC già usato almeno una volta (così esiste un profilo PC nel registry), oppure una fonte CIFS già aggiunta.

| # | Passi | Atteso |
|---|-------|--------|
| 1 | Organizza → Acquisisci → **+** → **Su un PC o notebook** | Se PC già censito: dialogo «Foto dal PC» con testo *PC già censito*; primaria **Scegli cartella**; secondaria **Nuovo PC / Apri CIFS**. **Non** deve essere obbligatorio aprire CIFS prima di Scegli cartella. Scegli cartella apre il picker (idealmente già sulla connessione nota). |
| 2 | **+** → **Disco di rete / NAS** (se hai già aggiunto un NAS tipo `MediaManager(sda1)`) | Stessa logica: NAS censito → Scegli cartella primaria; **Nuovo NAS / Apri CIFS** secondaria. |
| 3 | Controlla elenco Acquisisci + CONFERMA | Layout invariato (azioni in alto, elenco, CONFERMA). Aggiungi una seconda cartella sullo stesso PC: non deve costringere a una pagina CIFS vuota come unico percorso. |

## APK

`/opt/cursor/artifacts/MediaManager-0.16.107-preview.apk`

## Nota

Se non c’è alcun profilo PC/NAS (installazione pulita senza CIFS mai usato), `#1`/`#2` mostrano il flusso **nuovo** (Apri CIFS + Scegli cartella): è corretto. Per validare F2 serve almeno un device già censito (sede PC Setup o cartella CIFS aggiunta in precedenza).
