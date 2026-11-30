# Guida test 0.16.111 — Device Registry F3 (fix KO Setup PC noto)

Build: `0.16.111-preview` (versionCode 152).  
LOCK: `docs/LOCK_MIGRAZIONE_DEVICE_REGISTRY_F3.md`.  
Sostituisce la prova su 0.16.110 (KO `#1`: ripartiva da USB/script).

**Stato telefono atteso:** Catalogo **TEST** su `C:\TEST` (non spostare su S25). Installa con **AGGIORNA**.

## Dove aprire Setup

Non su Organizza (hub). Una di queste:

1. **Organizza → Acquisisci** → tocca in alto `Catalogo: TEST` / `PC Windows C:\TEST`
2. **Home** → stessa riga Catalogo
3. **Ingranaggio** → Setup Catalogo personale

## Checklist

| # | Passi | Atteso |
|---|-------|--------|
| 1 | Setup → lascia nome **TEST**, dispositivo **PC**, Continua (**non** «Riprendi bozza» se compare) | Schermata *Catalogo su PC già censito* con «PC già censito…», primaria **Scegli cartella**, secondaria **Nuovo PC / procedura**. **Non** checklist USB / script. Poi Scegli cartella → cartella TEST → Salva → sede ancora `C:\TEST`. |
| 2 | (Opzionale) Setup → sede NAS → Continua | *Catalogo su NAS già censito* + Scegli cartella; se non vuoi cambiare sede, Indietro senza Salva. |
| 3 | Con sede `C:\TEST`: Acquisisci → **+** → PC | Flusso PC già censito / Scegli cartella (niente CIFS vuota obbligatoria). |

## APK

`/opt/cursor/artifacts/MediaManager-0.16.111-preview.apk`
