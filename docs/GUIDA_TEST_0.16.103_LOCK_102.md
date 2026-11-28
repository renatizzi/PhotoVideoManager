# Guida test 0.16.103 — LOCK 102 W1 + Acquisisci C:/Cloud

Build: `0.16.103-preview` (versionCode 144).  
LOCK: `docs/LOCK_TEST_0.16.102_W1_ACQUISISCI.md`  
Dispositivo: S25 Ultra · Catalogo tipico: **MyMedia**

| # | Passi | Atteso |
|---|-------|--------|
| 1 | Setup → Questo dispositivo | Testo letterale su creazione automatica + «Setup Catalogo Personale»; riquadro **nome editabile**; rifiuti spazi/speciali; Attiva usa il nome digitato |
| 2 | Attiva Catalogo (nome es. MyMedia) | Cartella `MyMedia/MediaManager` sulla **root** memoria (non Documenti); in Acquisisci/status niente `\Documenti\…` come sede |
| 3 | Con CIFS PC già configurato in passato: Apri Acquisisci; + Drive | Cartella PC (es. Pictures) = **PC Windows** + path con `C:\…`; Drive compare in elenco (anche se «già presente»); le altre sorgenti non vanno Offline solo per il + |

## Nota (#3)

Su 0.16.102 la sede PC non veniva ricordata dopo il passaggio a «Questo dispositivo».  
Per il check C:: una volta Setup → PC → **Attiva** (anche se Catalogo torna poi sul telefono); da 0.16.103 il passaggio successivo conserva etichetta/path.

## APK

`/opt/cursor/artifacts/MediaManager-0.16.103-preview.apk`
