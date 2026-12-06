# Matrice sede × sorgenti — contratto ex novo (6/12/2026)

**Stato:** sostituisce il perimetro ristretto di `CONTRATTO_SEDE_CATALOGO_S0.md` (§3 solo casi 1–2) e **chiude** il percorso «AGGIORNA da sede PC già Offline» della 0.16.112.  
**Decisione Renato:** KO 112 (Catalogo `C:\TEST` Offline dopo AGGIORNA) → **non** riprendere dal punto di rottura; **installazione nuova** e accettazione sui **4 casi** sotto.  
**Device di prova:** Samsung **S25** (app in prova). Tablet = altro dispositivo mobile **come sorgente**, non come seconda sede in v1.

---

## 0. Regole di prova (vincolanti)

| Regola | Valore |
|---|---|
| Installazione | **Disinstallare** MediaManager → installare APK di tranche (dati sede/fonti azzerati) |
| AGGIORNA da build precedente | **Fuori prova** finché i 4 casi non sono verdi da install pulita |
| Una APK | Una versione per **un** caso chiuso (o sotto-tranche dichiarata); niente micro-bump «speranza» |
| Tablet come sorgente | **Non** peer Wi‑Fi diretto (LOCK test 101). Flusso: foto del Tablet su PC / Disco di rete / Cloud → su S25 `+` quella cartella. Vedi `docs/GUIDA_ALTRO_DISPOSITIVO_MOBILE.md` |
| Sede ≠ sorgente | La sede ospita il fascicolo; le foto arrivano dalle sorgenti in Acquisisci |

---

## 1. I quattro casi (accettazione)

### Caso 1 — Sede = Telefono (S25)

| | |
|---|---|
| **Sede** | Questo dispositivo (S25) |
| **Sorgenti da poter aggiungere con `+`** | PC disco **C:** · PC disco **esterno D:** · Disco di rete · Cloud · **Tablet** (via PC/NAS/Cloud) |
| **OK se** | Dopo Setup locale: riga Catalogo Online; ogni sorgente sopra si aggiunge e CONFERMA/Importa senza rifare Setup sede |
| **Tranche** | **T1** — sede telefono **OK** in 0.16.113; sorgenti PC/NAS/Tablet **KO** → blocco successivo = censimento a monte (`LOCK_CENSIMENTO_A_MONTE_DOPO_113.md`), non altra tip-APK |

### Caso 2 — Sede = PC (C:)

| | |
|---|---|
| **Sede** | PC Windows, disco **C:** (path `C:\NomeCatalogo`, senza `\MediaManager` obbligatorio) |
| **Sorgenti** | Telefono **S25** · PC disco **D:** · Disco di rete · Cloud · **Tablet** (via intermediario) |
| **OK se** | Dopo Setup PC (o ripresa cartella da install pulita): sede Online; `+` evidenzia S25 come sorgente; le altre cartelle si aggiungono |
| **Tranche** | **T2** — solo dopo T1 verde |

### Caso 3 — Sede = Disco di rete

| | |
|---|---|
| **Sede** | Cartella sul Disco di rete / NAS |
| **Sorgenti** | S25 · PC **C:** · PC **D:** · **altra cartella** dello stesso (o altro) Disco di rete · Cloud · Tablet (via intermediario) |
| **OK se** | Setup W4 → sede Online; `+` sulle sorgenti sopra |
| **Tranche** | **T3** — dopo T2; honesty se CIFS/NAS incompleto |

### Caso 4 — Sede = Cloud

| | |
|---|---|
| **Sede** | Cartella Google Drive (o cloud già sul telefono) |
| **Sorgenti** | S25 · PC **C:** · PC **D:** · Disco di rete · **altra cartella** rete · **altro Cloud** · Tablet (via intermediario) |
| **OK se** | Setup W3 → sede Online; `+` sulle sorgenti sopra |
| **Tranche** | **T4** — dopo T3 |

---

## 2. Esito 0.16.112 (chiuso)

| Voce | Esito |
|---|---|
| Obiettivo S1/S2 su sede già viva via AGGIORNA | **KO** — `C:\TEST` Offline in Acquisisci |
| Azione | **Abbandonare** il ripristino da quello stato come percorso di accettazione |
| Prossima prova | Solo **T1 / Caso 1** su **nuova installazione** (APK dedicata, scheda test strutturata) |

---

## 3. Ordine di lavoro agente

1. **T1 Caso 1 sede** — **chiusa OK** (0.16.113).  
2. **T1b Censimento a monte** — LOCK `docs/LOCK_CENSIMENTO_A_MONTE_DOPO_113.md`: fasi **1 sede → 2 sorgenti → 3 primo censimento OK → 4 Acquisisci**; nuovo device = stessa filiera fase 2; share **root disco**; identità ≠ IP. **Niente codice finché OK Renato.**  
3. **T1c** — ripeti solo i punti sorgente Caso 1 su wipe dopo T1b.  
4. **T2 Caso 2** — sede PC C: da zero.  
5. **T3 / T4** — NAS / Cloud come sede.

Fuori matrice finché T1b–T1c non verdi: H1 stress, peer Wi‑Fi Tablet, SMB nativo in-app.
