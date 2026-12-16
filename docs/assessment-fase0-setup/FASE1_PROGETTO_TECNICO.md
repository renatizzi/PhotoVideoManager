# Fase 1 — Progetto tecnico Setup iniziale (consolidato)

**Stato:** consolidamento documentale post R1–R4 — **nessun codice autorizzato**  
**Data:** 15 dicembre 2026 (Europe/Rome)  
**PDF (lettura tablet):** `docs/assessment-fase0-setup/FASE1_PROGETTO_TECNICO.pdf` · `/opt/cursor/artifacts/FASE1_PROGETTO_TECNICO.pdf`  
**Fonti:** assessment Fase 0 · freeze V1.5b · roadmap operativa (R2) · decisioni Renato 15/12 (R1–R4) · mini-LOCK G1  
**Gerarchia:** Nota v5.5 > V1.4 > template F1–F7 > V1.5b > questo progetto (non altera requisiti)

---

## 1. Decisioni recepite (R1–R4)

| ID | Esito | Effetto operativo |
|----|-------|-------------------|
| **R1** | APPROVATO | Assessment + piano T0–T8 validi; **non** = autorizzazione implementazione |
| **R2** | APPROVATO | `ROADMAP_GENERALE_PROPOSTA.md` = **riferimento operativo**; aggiornamento Nota §7 = commit documentale **separato** e autorizzato |
| **R3** | APPROVATO CON CONDIZIONE | Prima del codice Setup generale: Registro messaggi → approvazione Renato → **LOCK implementativo definitivo**. Nessun codice da R3 |
| **R4** | APPROVATO CON PERIMETRO LIMITATO | Solo predisposizione **mini-LOCK G1**; codice T0 solo dopo approvazione esplicita del mini-LOCK |

Precisazioni obbligatorie (Renato):

1. Coerenza sequenza **P0–P5** ↔ **T0–T8** e rapporto G1 / Registro / LOCK.  
2. Test V1.4 **T02b–d, T04a–f, T08a–e, T15, T16a–f, T20–22** obbligatori come accettazione delle tranche indicate.  
3. Distinzione **documentato / implementato / testato / formalmente completato**.  
4. Nessuna modifica Nota / roadmap ufficiale Nota / codice senza autorizzazione specifica.

---

## 2. Architettura di soluzione (sintesi)

Obiettivo: chiudere Setup iniziale (F1–F7, Fonti, Acquisisci) riusando layer esistenti, senza secondo registry e senza SMB in-app.

| Pilastro | Scelta sostenibile | Alternative scartate |
|----------|-------------------|----------------------|
| Identità | Estendere DeviceRegistry con slot L0 + PC-ASK; rootKey = L1 | Nuovo registry parallelo; upsertByRootKey come L0 |
| Wizard | Macchina a stati F1–F7; B3 = ramo F7-SEAT-PC-B3 | Patch solo W1–W4 senza L0 |
| Sede/Fonti | Seat store + SourceRegistry; sede ≠ auto-Fonte | Fusione modelli |
| G1 | Guard su `removeSource` vs `CatalogSeat.treeUri` | Solo conferma UI; riuso `matchesCatalogSeatTree` |
| Credenziali | Mai in bozza | Persistenza password wizard |
| CIFS | Provider esterno + SAF; `.settings` = T7 / D7 | Client SMB nativo |
| Rollback | Branch per tranche + eventuale flag | Big-bang su `main` |

---

## 3. Allineamento P0–P5 ↔ T0–T8

Unica sequenza operativa. **P** = priorità roadmap; **T** = tranche implementativa.

| Roadmap | Tranche | Obiettivo | Gate autorizzativo | Test V1.4 **obbligatori** (done) | Dipende da |
|---------|---------|-----------|--------------------|----------------------------------|------------|
| **P0** | **T0** | Guard G1 `removeSource` vs sede | **Mini-LOCK G1** approvato (R4) | **T04c, T04d** | — |
| **P1** (inizio) | **T1** | L0 + PC-ASK + API registry | **Registro + LOCK generale** (R3) | **T08a–e**; **T02c–d** | Freeze V1.5b (già) + R3 |
| **P1** | **T2** | P-IN, F1–F6 UI + checkpoint | LOCK generale | **T02b**; clear bozza ≠ wipe | T1 |
| **P1** | **T3** | F7-SEAT Locale + B1 + B3 | LOCK generale | Probe/attiva sede; regressione B3 | T2 |
| **P1** | **T4** | F7-SEAT B2 + NAS C1/C2 honesty | LOCK generale | Rami D5 espliciti | T3 |
| **P1** | **T5** | F7-SRC + filtri Acquisisci + G1 «completo» | LOCK generale | **T04a–f** (pieno); **T20–22** | T3 (+ T0 già verde) |
| **P1** | **T6** | Sospensione A / chiusura B | LOCK generale | **T15**; **T16a–f** | T2–T5 |
| **P1** (opz.) | **T7** | `.settings` (D7) | Autorizzazione D7 dedicata | Lab parity | T4 |
| **P1** / **P3** | **T8** | W3 Cloud minimo o «non disponibile» | LOCK / honesty | Honesty Nota | T3 |
| **P2** | — | Chiudere verifica H1 multi-dispositivo | Dopo Setup stabile | Regressione H1 | P1 avanzato |
| **P3** | (T8 se non in P1) | W3/W4 minimo onesto | — | — | P1 sede |
| **P4** | — | Organizza stabilizzazione M05–M07 | — | Regressione census/dedup | P1 |
| **P5** | — | Macro successive (M11→…) | Specifica per macro | Per specifica | Setup chiuso |

### Rapporto G1 · Registro · LOCK

```
                    ┌─────────────────────────┐
  Criticità G1 ───► │ Mini-LOCK G1 (doc)       │── ML1 OK ──► T0 / P0 codice
                    └─────────────────────────┘              (solo guard)

  V1.5b freeze ───► Registro messaggi (Fase 2)
                           │
                           ▼ approvazione Renato
                    LOCK implementativo Setup
                           │
                           ▼
                    T1 → T2 → T3 → T4 → T5 → T6 (→ T7/T8)
                    = corpo P1 (+ pezzi P3)
```

- **G1** non aspetta il Registro per essere *specificata* (mini-LOCK); il **copy** MSG-SEATSRC-BLOCK-01 sì (vedi ML2 nel mini-LOCK).  
- **R1/R2** non aprono codice.  
- **R3** apre il percorso verso T1+, non T0.  
- **R4** apre solo la *redazione* del mini-LOCK; il codice T0 resta dietro **ML1**.

---

## 4. Stati di avanzamento (obbligatori in ogni tranche)

| Stato | Definizione |
|-------|-------------|
| **Documentato** | Specifica/LOCK/test plan scritti e allineati ai requisiti |
| **Implementato** | Codice presente sul branch autorizzato; build ok |
| **Testato** | Test obbligatori della tranche **eseguiti** con esito registrato (non eseguito ≠ superato) |
| **Formalmente completato** | Renato conferma chiusura tranche / criterio Setup |

Vietato riportare come completata un’attività solo documentata o parzialmente implementata.

Stato attuale (15/12, Europe/Rome):

| Elemento | Documentato | Implementato | Testato | Formalmente completato |
|----------|:-----------:|:------------:|:-------:|:----------------------:|
| Assessment Fase 0 | sì | n/a | n/a | sì (R1) |
| Roadmap operativa | sì | n/a | n/a | sì come riferimento (R2); Nota §7 **non** ancora sostituita |
| Freeze V1.5b | sì | n/a | n/a | sì |
| Mini-LOCK G1 / **T0≡P0** | sì | sì (`7f7abee`) | sì (unit + harness; OS device no) | **sì** (Renato 15/12) |
| T1…T8 codice | piano sì | no | no | no — **non autorizzati** |
| Registro messaggi Fase 2 | sì (`docs/fase2-setup/`) | — | — | **attende F2-R** |
| LOCK Setup generale | sì (`LOCK_IMPLEMENTATIVO_SETUP_V15b.md`) | — | — | **attende F2-L** |

---

## 5. Mappa componenti da modificare (per tranche)

| Tranche | Componenti principali | Non toccare senza analisi |
|---------|----------------------|---------------------------|
| T0 | `SourceRegistry.removeSource`; eventuale tipo errore; test unit | `matchesCatalogSeatTree` (salvo isolamento helper); DeviceRegistry; Room |
| T1 | `DeviceRegistry*`, modelli slot L0, API bind L1 | Wizard UI massiva |
| T2 | `CatalogSeatWizard*`, `WizardDraftStore`, checkpoint | Script Windows |
| T3–T4 | Wizard F7-SEAT, CIFS/SAF, `CatalogSeatStore` | Dedup/Trash |
| T5 | `SourceRegistry` register/list, Acquisisci filtri | Shell M18 |
| T6 | Exit A/B, draft clear | Persistenza sede/registry |
| T7 | Integrazione `.settings` (se autorizzata) | Freeze funzionale |
| T8 | Honesty Cloud / NAS guide | Scope creep M15 |

---

## 6. Piano test e regressione (vincolante)

### Matrice test V1.4 → tranche di accettazione

| Test | Tranche di accettazione | Note |
|------|-------------------------|------|
| T04c, T04d | **T0** | Mini-LOCK; ripetuti in regressione T5 |
| T08a–e, T02c–d | **T1** | Identità L0/PC-ASK |
| T02b | **T2** | Due istanze PC in F1 |
| T04a–f (suite piena) | **T5** | T04c/d già da T0 |
| T20–22 (incl. T21b/c se in V1.4) | **T5** | Locale / Fonti / grant |
| T15, T16a–f | **T6** | Incomplete + A/B |

### Regressione trasversale (ogni tranche che tocca hub/sources)

Acquisisci open · Importa · Pulisci/Cestino · Aggiorna Catalogo H1 · USB-Only B3 (lab) · clear bozza ≠ wipe registry/seat.

### Ambiente

1. Sviluppo / emulatore / lab agente prima del telefono personale.  
2. APK telefono solo dopo gate REGOLE §9.  
3. Rollback: branch per tranche; revert PR; evitare migration irreversible DeviceRegistry senza export.

---

## 7. Registro messaggi / controlli (solo ID — Fase 2)

Nessun testo nuovo inventato qui. Elenco da portare in Fase 2 (Registro):

| ID provvisorio / V1.4 | Condizione | Punto | Tipo | Tranche tipica |
|-----------------------|------------|-------|------|----------------|
| MSG-SEATSRC-BLOCK-01 | remove Fonte = sede | Acquisisci/Config | Blocco | T0 / T5 |
| MSG-SEATSRC-01 | Path Fonte = sede in registrazione | F7-SRC | Avviso | T5 |
| MSG-F1-01 / 02 | Validazioni F1 | F1 | Errore | T2 |
| MSG-F1-PC-ASK-01 | Aggiungi PC con PC già presenti | P-F1-PC-ASK | Domanda | T1–T2 |
| MSG-F2-01 | Nessuna sede scelta | F2 | Errore | T2 |
| MSG-F4-01 | Dati comuni invalidi | F4 | Errore | T2 |
| MSG-NAS-C2-BLOCKED | blocked_external | F7 NAS C2 | Avviso | T4 |
| MSG-EXIT-B-CONFIRM | Chiusura definitiva | Riepilogo | Conferma | T6 |

**Fase 2:** completare Registro → approvazione Renato → solo allora copy in app. Mini-LOCK G1: vedi ML2.

---

## 8. Impiego multi-agent (Fase 1+)

| Quando | Valore |
|--------|--------|
| Explore disgiunti (già fatto Fase 0) | Conferma assessment |
| Implementazione | Solo se file/tranche disgiunte; **un** coordinatore; no edit concorrenti sugli stessi file |
| Mini-LOCK G1 / T0 | Agente unico consigliato (file concentrati) |

---

## 9. Gate successivi

| Gate | Contenuto | Stato |
|------|-----------|-------|
| Fase 0 | Assessment + proposta roadmap | **Chiusa** (R1–R2) |
| Fase 1 doc + mini-LOCK | Progetto tecnico + ML1/ML2 | **Chiusa** (ML1/ML2 + T0) |
| **T0 / P0** | Guard G1 sede | **FORMALMENTE COMPLETATO** (15/12) |
| Fase 2 | Registro messaggi + LOCK Setup | **Consegnata / DA APPROVARE** (`docs/fase2-setup/`) |
| T1+ codice | Solo dopo Registro approvato + LOCK | **Non autorizzato** |
| Nota §7 | Sostituzione roadmap ufficiale | Commit dedicato **su autorizzazione N7** |
| APK telefono Setup | Dopo collaudo lab post-LOCK | Bloccato |

---

## 10. Decisioni ancora indispensabili (elenco corto)

| # | Decisione | Blocca |
|---|-----------|--------|
| **ML1 / ML2** | — | **Chiuse** (T0 chiusa) |
| **F1-OK / Fase 2** | Avviare completamento Registro messaggi + LOCK generale? | T1+ |
| **N7** | Quando autorizzare commit aggiornamento Nota §7 da roadmap operativa? | Allineamento doc ufficiale |

---

*T0/P0 chiusa. T1–T8 non autorizzate. Nessuna modifica a Nota Integrata in questo passo.*
