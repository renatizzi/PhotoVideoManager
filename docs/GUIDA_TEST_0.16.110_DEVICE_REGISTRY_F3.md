# Guida test 0.16.110 — Device Registry F3 (Setup Catalogo da dispositivo noto)

Build: `0.16.110-preview` (versionCode 151).  
LOCK: `docs/LOCK_MIGRAZIONE_DEVICE_REGISTRY_F3.md`.  
**Qui serve prova telefono** (Setup → PC/NAS già censito).

Prerequisito tipico S25: profilo PC e/o NAS già nel Device Registry (da Setup precedente o da Acquisisci CIFS, come in 0.16.109).

| # | Passi | Atteso |
|---|-------|--------|
| 1 | Organizza → riga Catalogo / Setup → Avvio con sede **PC** e Continua | Se PC già censito: passo **Catalogo su PC già censito**; primaria **Scegli cartella** (picker, idealmente sulla connessione nota); secondaria **Nuovo PC / procedura**. **Non** riparte da script USB/CIFS card. Dopo Scegli cartella → **Salva** → sede attiva. |
| 2 | Stesso flusso con sede **NAS** (se hai profilo NAS) | Stessa logica: **Catalogo su NAS già censito**; Scegli cartella primaria; **Nuovo NAS / procedura** secondaria. |
| 3 | Dopo Salva sede PC (o NAS) | Sede collegata al profilo (`deviceProfileId`); aggiungi di nuovo la stessa connessione in Acquisisci: **non** deve creare un secondo profilo. «Nuovo PC/NAS / procedura» apre ancora la guida lunga (flusso nuovo). |

## APK

`/opt/cursor/artifacts/MediaManager-0.16.110-preview.apk`

## Nota

Se non c’è alcun profilo PC/NAS, Setup resta sul flusso **nuovo** (PC → disponibilità/USB; NAS → guida): è corretto. Per validare F3 serve almeno un device già censito.

Promemoria (non in scope F3): in un prossimo test Setup locale, verificare che il default nome Catalogo resti **MyMedia** e sia editabile.
