# Richiesta di test telefono — 0.16.113-preview · **Caso 1 (T1)**

**Data:** 6/12/2026 (Europe/Rome)  
**Versione:** `0.16.113-preview` (`versionCode` **154**)  
**Matrice:** `docs/MATRICE_CASI_SEDE_SORGENTE_2026-12-06.md` · Caso 1  
**APK:** `MediaManager-0.16.113-preview-vc154-debug.apk`

---

## Scheda richiesta

| Campo | Valore |
|---|---|
| **Disinstallare?** | **Sì.** Disinstalla MediaManager (azzera sede/fonti). Poi installa `0.16.113`. **Non** AGGIORNARE sopra la 112. |
| **Dispositivo app** | **S25** (unico telefono di prova) |
| **Altri device in campo** | PC (dischi **C:** e **D:** raggiungibili da CIFS), Disco di rete se già in CIFS, Cloud (Drive) sul S25, **Tablet** solo come foto già messe su PC/NAS/Drive |
| **Sessioni / ripetizioni** | **1** sessione. Ogni punto **1 volta**. KO → stop |
| **Cosa testare** | Solo **Caso 1**: sede sul S25 + aggiunta sorgenti sotto |
| **Fuori scope** | Sede PC/NAS/Cloud; AGGIORNA da 112; peer Wi‑Fi diretto Tablet; H1 Aggiorna Catalogo |

---

## Preparazione

1. Disinstalla MediaManager dal S25.  
2. Installa APK `0.16.113-preview` (vc 154).  
3. PC acceso, share/CIFS già usabili se vuoi aggiungere fonti PC/NAS nella stessa sessione.  
4. (Opzionale Tablet) Copia almeno 1 foto del Tablet in una cartella sul PC o Drive prima della prova.

---

## Punto 1 — Creare sede sul telefono (obbligatorio · 1×)

| | |
|---|---|
| **Obiettivo** | Catalogo con sede = S25, Online |
| **Procedura** | Setup Catalogo → nome (es. MyMedia) → **Questo dispositivo** → Attiva / completa → torna ad Acquisisci |
| **Atteso** | Riga Catalogo: sede su questo dispositivo + **Online** (o equivalente raggiungibile) |
| **KO** | Offline subito dopo creazione; crash; si apre procedura PC/USB |
| **Riscontro** | `1 OK` / `1 KO` — … |

---

## Punto 2 — Sorgente PC C: (obbligatorio · 1×)

| | |
|---|---|
| **Obiettivo** | Aggiungere cartella foto su disco **C:** del PC |
| **Procedura** | Acquisisci → `+` → Su un PC → Scegli cartella (connessione esistente o CIFS) → cartella su **C:** → conferma elenco |
| **Atteso** | Fonte in elenco; nessuna richiesta di rifare sede |
| **KO** | Setup USB obbligatorio; fonte assente; crash |
| **Riscontro** | `2 OK` / `2 KO` — … |

---

## Punto 3 — Sorgente PC D: (obbligatorio se hai disco esterno · 1×)

Stesso flusso del punto 2, cartella su **D:**. Se non hai D: → `3 N/D`.  
**Riscontro:** `3 OK` / `3 KO` / `3 N/D`.

---

## Punto 4 — Disco di rete (1× o N/D)

`+` → Disco di rete → Scegli cartella. **Riscontro:** `4 OK` / `4 KO` / `4 N/D`.

---

## Punto 5 — Cloud (1× o N/D)

`+` → Google Drive → Scegli cartella. **Riscontro:** `5 OK` / `5 KO` / `5 N/D`.

---

## Punto 6 — Tablet via intermediario (1× o N/D)

| | |
|---|---|
| **Obiettivo** | Foto del Tablet arrivano come sorgente **senza** peer diretto |
| **Procedura** | `+` → **Altro tablet o telefono** → leggi il tip → Scegli cartella sulla copia già su PC/NAS/Drive |
| **Atteso** | Tip spiega PC/NAS/Drive; dopo pick la fonte compare |
| **KO** | App chiede Wi‑Fi peer / pairing; tip assente e non si capisce il flusso |
| **Riscontro** | `6 OK` / `6 KO` / `6 N/D` |

---

## Punto 7 — CONFERMA (obbligatorio se hai ≥1 fonte · 1×)

Seleziona una fonte AVAILABLE → **CONFERMA**.  
**Atteso:** procede senza chiedere Setup sede.  
**Riscontro:** `7 OK` / `7 KO` / `7 N/D`.

---

## Risposta (copia-incolla)

```
113 Caso1 · S25
Install: DISINSTALLA + nuovo vc154
1 sede telefono: OK | KO — …
2 PC C:: OK | KO — …
3 PC D:: OK | KO | N/D — …
4 NAS: OK | KO | N/D — …
5 Cloud: OK | KO | N/D — …
6 Tablet via PC/NAS/Drive: OK | KO | N/D — …
7 CONFERMA: OK | KO | N/D — …
```
