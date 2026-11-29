# Guida test 0.16.105 — Acquisisci stabile (crash open)

Build: `0.16.105-preview` (versionCode 146).  
Contesto: crash all’apertura Acquisisci su 0.16.104; harden listSources + niente mutate prefs in lettura + refresh su IO.

Dispositivo: S25 Ultra · Catalogo tipico MyMedia

| # | Passi | Atteso |
|---|-------|--------|
| 1 | Organizza → Acquisisci | Schermata apre **senza crash**; elenco sorgenti visibile (anche se una riga CIFS è anomala) |
| 2 | Controlla riga Pictures PC (se presente) | **PC Windows** + `C:\Users\…\Pictures` (non NAS senza lettera) |
| 3 | Controlla `MediaManager(sda1)` | Resta **Disco di rete / NAS** |
| 4 | Indietro sistema senza CONFERMA | Nessuna nuova acquisizione; app resta stabile |

## APK

`/opt/cursor/artifacts/MediaManager-0.16.105-preview.apk`
