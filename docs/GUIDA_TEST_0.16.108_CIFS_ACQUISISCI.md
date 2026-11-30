# Guida test 0.16.108 — CIFS Acquisisci (LOCK 107)

Build: `0.16.108-preview` (versionCode 149).  
LOCK: `docs/LOCK_TEST_0.16.107_CIFS_ACQUISISCI.md`.

Prerequisito tipico S25: Catalogo **Test** sede PC via CIFS; connessione CIFS `test3_SDA1` / share `MediaManager(sda1)` già creata in CIFS Documents Provider.

| # | Passi | Atteso |
|---|-------|--------|
| 1 | Organizza → Acquisisci: riga della cartella `MediaManager(sda1)` / connessione `test3_SDA1` | Etichetta **Disco di rete / NAS** (non PC Windows). Path con **`test3_SDA1`**. Sede Catalogo e Pictures restano **PC Windows**. |
| 2 | `+` → aggiungi una cartella CIFS nuova; torna in elenco **senza** toccare Aggiorna | La nuova riga compare subito in elenco. |
| 3 | `+` → **Disco di rete / NAS** (con CIFS già usata / sede PC già attiva) | Dialogo con messaggio che la connessione CIFS esiste già; primaria **Scegli cartella**; secondaria Apri/Nuovo CIFS. Non pagina CIFS vuota senza avviso. |

## APK

`/opt/cursor/artifacts/MediaManager-0.16.108-preview.apk`
