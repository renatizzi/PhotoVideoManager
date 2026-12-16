# Guida test 0.16.104 — LOCK 103 W1 rename + disco PC

Build: `0.16.104-preview` (versionCode 145).  
LOCK: `docs/LOCK_TEST_0.16.103_W1_PC_DISK.md`  
Dispositivo: S25 Ultra · Catalogo tipico: **MyMedia**

| # | Passi | Atteso |
|---|-------|--------|
| 1 | Setup → Questo dispositivo; cambia nome (es. `MyMedias`); Attiva | Se chiede accesso a tutti i file: Consenti → attiva → riprova Attiva. Cartella `MyMedias/MediaManager` su root; **un solo** messaggio errore se fallisce; Attiva completa |
| 2 | Acquisisci con sede sul telefono; elenco con Pictures PC (CIFS) e NAS `MediaManager(sda1)`; + Drive se serve | Pictures = **PC Windows** + `C:\Users\…\Pictures` (niente NAS / niente `\Users\` senza lettera); NAS resta NAS; Drive in elenco; altre sorgenti non Offline solo per il + |
| 3 | (Chiarimento Nota, non fix) CONFERMA senza Importa | Le foto entrano in Catalogo alla **CONFERMA**; Importa copia nello **spazio gestito dall’app** — comportamento voluto |

## Nota (#1)

Su Android 11+ creare una cartella nuova sulla **root** della memoria (come `C:\Nome` sul PC) richiede «Accesso a tutti i file». `MyMedia` funzionava già se la cartella esisteva.

## Nota (#2)

Non serve ri-Attiva PC solo per vedere `C:`. Se aggiungi di nuovo dal menu **+ → PC**, la connessione CIFS viene ricordata come disco PC.

## APK

`/opt/cursor/artifacts/MediaManager-0.16.104-preview.apk`
