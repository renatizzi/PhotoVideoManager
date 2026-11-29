# Guida test 0.16.106 — Device Registry F0 + F1

Build: `0.16.106-preview` (versionCode 147).  
LOCK: `docs/LOCK_MIGRAZIONE_DEVICE_REGISTRY_F0_F1.md` (approvato 29/11/2026).  
Scope: classificazione centralizzata + registry passivo. **Niente** menu Acquisisci nuovo (F2).

Dispositivo: S25 Ultra · Catalogo tipico MyMedia

| # | Passi | Atteso |
|---|-------|--------|
| 1 | Dopo install: Organizza → Acquisisci; apri Dettaglio su Pictures PC e su `MediaManager(sda1)` | Pictures → **PC Windows**; `MediaManager(sda1)` → **Disco di rete / NAS**. (Motivo classificazione è interno; etichette UI come oggi.) |
| 2 | Setup Catalogo → attiva/riassegna sede PC (o NAS) con CIFS; poi Acquisisci | App stabile; binding legacy PC ancora ok; nessuna nuova UI “device”. Seconda cartella sulla stessa connessione CIFS non deve far “esplodere” elenco. |
| 3 | Apri Acquisisci, Indietro senza CONFERMA; riapri | Nessun crash; elenco sorgenti leggibile; layout Acquisisci invariato |

## APK

`/opt/cursor/artifacts/MediaManager-0.16.106-preview.apk`

## Note

- F0/F1 sono infrastruttura: il beneficio UI completo arriva con F2 (menu + CIFS riusabile).
- Se #1 KO su etichette, annotare path/authority e chiudere riga LOCK residuale (non F2).
