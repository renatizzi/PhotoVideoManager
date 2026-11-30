# Guida test 0.16.109 — Catalogo senza MediaManager

Build: `0.16.109-preview` (versionCode 150).  
LOCK: `docs/LOCK_CATALOGO_SENZA_MEDIAMANAGER.md`.

| # | Passi | Atteso |
|---|-------|--------|
| 1 | Setup Catalogo PC (o locale) con nome es. `TEST2` → Attiva; apri Acquisisci | Sede mostra `PC Windows C:\TEST2` (o path locale `TEST2`) **senza** `\MediaManager` / `/MediaManager`. |
| — | (Promemoria Renato) All’apertura Setup / W1, nome default editabile | Valore iniziale **`MyMedia`** (editabile). |

## APK

`/opt/cursor/artifacts/MediaManager-0.16.109-preview.apk`

## Nota processo test (sorgente = vecchio Catalogo)

Flusso Renato: Catalogo PC già aperto (`TEST`) → nuovo Catalogo telefono (`TEST2`) → in Acquisisci riusa cartella `TEST` come **sorgente**.  
CIFS Documents Provider **non** viene cancellato da MediaManager: Host/User/Password della connessione restano nell’app CIFS.  
In MediaManager invece cambiano sede e permessi SAF: dopo nuovo Catalogo (o reinstall) può servire di nuovo **Scegli cartella** sulla connessione `TEST` per riavere Online.
