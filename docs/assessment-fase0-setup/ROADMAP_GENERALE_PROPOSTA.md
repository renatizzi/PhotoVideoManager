# Roadmap generale MediaManager — riferimento operativo (ex proposta)

**Stato:** **RIFERIMENTO OPERATIVO** — approvato Renato **R2** il 15/12/2026 (Europe/Rome)  
**Attenzione:** **non** sostituisce ancora il testo in Nota Integrata §7 / TABLE 1 finché non arriva un commit documentale **separato e autorizzato** (N7). Fino ad allora Nota §7 resta storicamente vigente in repo; **questo file** guida priorità e sequenza operative.  
**Data proposta:** 15 dicembre 2026 · **Aggiornamento allineamento P↔T:** 15 dicembre 2026  
**PDF (lettura tablet):** `docs/assessment-fase0-setup/ROADMAP_GENERALE_PROPOSTA.pdf` · `/opt/cursor/artifacts/ROADMAP_GENERALE_PROPOSTA.pdf`  
**Roadmap in Nota §7 (ancora non aggiornata):** stato §7.2 al **28/11/2026** (assessment `0.16.101`, versionCode 142)  
**Realtà codice attuale:** `0.16.111-preview` (versionCode **152**) + pacchetto V1.4/V1.5b documentale  
**Fonti:** Nota v5.5 · V1.4 · V1.5b freeze · `ASSESSMENT_FASE0_COMPLETO.md` · `FASE1_PROGETTO_TECNICO.md` · LOCK Device Registry F0–F3

**Puntatore 01/01/2027:** Nota Integrata corrente **v5.6**. Il testo sopra resta il verbale R2 del 15/12/2026. La v5.6 conserva §7 storico e aggiunge il delta in §7.1decies; non riscrive la roadmap operativa R2.

---

## 1. Perché aggiornare

La roadmap in Nota §7.2 è ferma al **28/11/2026** (~2 settimane di codice Device Registry / CIFS Acquisisci + ~2 mesi rispetto al ritmo dichiarato «indietro»).  
Non basta spostare date: serve riallineare **stato reale**, **priorità** (Setup V1.5b) e **dipendenze**.

---

## 2. Legenda stati

| Stato | Significato |
|-------|-------------|
| **COMPLETATO** | **Formalmente completato:** in codice + test eseguiti + conferma; non solo documentazione |
| **IN VERIFICA** | Implementato; prove campo/LOCK aperti o parziali (**testato** incompleto) |
| **IN CORSO DOC** | Specifica/freeze OK; codice non autorizzato o non partito (**documentato**) |
| **PARZIALE** | Slice v1 utile; perimetro Nota non chiuso |
| **SOSPESO** | Volutamente non avanzato |
| **DA AVVIARE** | Non iniziato |
| **SUPERATO** | Assorbito da altro filo; non pianificare di nuovo |

Distinzione obbligatoria in reportistica: **documentato** ≠ **implementato** ≠ **testato** ≠ **formalmente completato** (`FASE1_PROGETTO_TECNICO.md` §4).

---

## 3. Macro M01–M20 — stato operativo (vs ufficiale 28/11)

| Macro | Ufficiale 28/11 | Operativo 15/12 | Evidenza / nota |
|-------|-----------------|-----------------|-----------------|
| M01 Pianificazione | SPEC consol. | **IN CORSO DOC** | Freeze V1.5b + assessment; roadmap operativa R2; Nota §7 da aggiornare (N7) |
| M02 Architettura | SPEC + struttura | **COMPLETATO** (struttura) | Layer stabili; manutenzione continua |
| M03 Catalogo | SVILUPPO/VERIFICA | **PARZIALE** | Room + hub; FAMILY non chiuso |
| M04 Storage | SPEC + adapter | **PARZIALE** | SAF OK; CIFS esterno; Archivio Condiviso pieno no |
| M05 Censimento | slice | **PARZIALE** | Acquisisci; non F1 V1.4 |
| M06 Acquisisci | slice | **PARZIALE** | Importa OK; legame Setup incompleto |
| M07 Dedup | slice | **PARZIALE** | Solo esatti |
| M08 Organizzazione | DA AVVIARE | **DA AVVIARE** | Invariato |
| M09 Ricerca | iniziale | **PARZIALE** | Base presente |
| M10 Riconoscimento | DA AVVIARE | **DA AVVIARE** | Fuori H1 |
| M11 Componi | stub | **DA AVVIARE** / landing | No modello album |
| M12 Editing | DA AVVIARE | **DA AVVIARE** | |
| M13 Famiglia | DA AVVIARE | **DA AVVIARE** | |
| M14 Pubblica | stub | **DA AVVIARE** | |
| M15 Backup Archivio | DA AVVIARE | **DA AVVIARE** | |
| M16 Cestino | v1 Catalogo | **PARZIALE** | Non M16 pieno |
| M17 Privacy/security | parziale | **PARZIALE** | |
| M18 UI shell | VERIFICA layout | **COMPLETATO** struttura / **PARZIALE** help | Layout congelato v5.3 |
| M19–M20 | DA AVVIARE | **DA AVVIARE** | Dopo Setup+H1 |

---

## 4. Filo Setup / H1 / Device Registry (priorità)

| Filo | Stato operativo | Note |
|------|-----------------|------|
| BL-17 W2 USB-Only + CIFS pin | **IN VERIFICA** | Maturo in 0.16.75–111; non «COMPLETATO» senza chiusura multi-dispositivo formale |
| Device Registry F0–F3 | **PARZIALE** | In codice 0.16.106–111; **non** L0/PC-ASK V1.4 |
| Processo V1.4 + template F1–F7 | **IN CORSO DOC** | Congelati a livello processo; codice no |
| Workflow **V1.5b** | **IN CORSO DOC** | **Freeze autorizzato 15/12** |
| Registro messaggi Setup | **IN CORSO DOC** | Pacchetto Fase 2 DA APPROVARE (`docs/fase2-setup/`) |
| LOCK Setup T1–T8 | **IN CORSO DOC** | LOCK generale DA APPROVARE |
| Implementazione F1–F7 + Fonti | **DA AVVIARE** | Priorità #1 post approvazione Registro+LOCK (T1+) |
| Lab `.settings` | **EVIDENZA TECNICA** | D7 — non in freeze; tranche T7 |
| W3 Cloud / W4 NAS | **PARZIALE** | Honesty o completamento dopo sede PC/Locale |
| H1 Aggiorna Catalogo multi-device | **IN VERIFICA** | Motore presente; stress test aperto |
| BT setup | **SUPERATO** come primario | USB-Only ufficiale |
| G1 removeSource vs sede | **COMPLETATO** (T0/P0 formale 15/12) | Branch `cursor/t0-g1-seat-remove-dbff` @ `7f7abee`; grant OS device non eseguito (registrato) |

### Sequenza P0–P5 ↔ tranche T0–T8 (obbligatoria)

Dettaglio gate/test: `FASE1_PROGETTO_TECNICO.md` §3.  
**Nota:** questo è il riferimento **operativo** (R2). La roadmap in Nota Integrata §7 **non** è stata sostituita (serve N7).

| P | T | Obiettivo | Gate | Test V1.4 di accettazione | Stato |
|---|---|-----------|------|---------------------------|-------|
| **P0** | **T0** | Guard G1 sede | Mini-LOCK G1 (ML1) | **T04c, T04d** | **FORMALMENTE COMPLETATO** |
| **P1** | **T1** | L0 + PC-ASK | Registro + LOCK generale (R3) | **T08a–e, T02c–d** | Non autorizzato |
| **P1** | **T2** | F1–F6 + checkpoint | LOCK | **T02b** | Non autorizzato |
| **P1** | **T3** | F7-SEAT Locale/B1/B3 | LOCK | Probe sede; regressione B3 | Non autorizzato |
| **P1** | **T4** | F7-SEAT B2 + NAS C* | LOCK | Rami D5 | Non autorizzato |
| **P1** | **T5** | F7-SRC + Acquisisci + G1 completo | LOCK | **T04a–f, T20–22** | Non autorizzato |
| **P1** | **T6** | Sospensione A / chiusura B | LOCK | **T15, T16a–f** | Non autorizzato |
| **P1** opz. | **T7** | `.settings` | Auth D7 | Lab | Non autorizzato |
| **P1**/**P3** | **T8** | W3 honesty | LOCK | Honesty | Non autorizzato |
| **P2** | — | H1 multi-dispositivo | Dopo Setup stabile | Regressione H1 | Dopo P1 |
| **P3** | (T8) | W3/W4 minimo | — | — | Dopo P1 |
| **P4** | — | Organizza M05–M07 | — | Regressione | Dopo P1 |
| **P5** | — | Macro successive | Specifica | Per specifica | Dopo Setup |

**G1 / Registro / LOCK:** P0/T0 **chiusa**. T1+ **solo** dopo Registro approvato + LOCK Setup (R3).

---

## 5. Backlog BL — riallineamento sintetico

| BL | Stato operativo |
|----|-----------------|
| BL-01…06, 08, 10, 12, 14, 15 | Trattare come **COMPLETATO** o chiuso (come Nota) salvo regressione |
| BL-07, 11 | **CHIUSA** decisione A |
| BL-09 | **SUPERATO** → BL-17 |
| BL-13 | **SOSPESO** (feedback uso) |
| BL-16 | **SUPERATO** → H1 |
| BL-17 | **IN VERIFICA** → evoluzione in **Setup V1.5b** (non abbandonare W2 fino a F7-B3 riusato) |

---

## 6. Criteri di completamento (Setup iniziale)

Il Setup iniziale si considera **formalmente completato** solo se:

1. Primo avvio esegue F1–F7 (V1.5b).  
2. L0/PC-ASK e **T08*** verdi (eseguiti).  
3. Sede attivata con probe; Fonti registrate; Acquisisci senza incomplete (**T15**).  
4. G1 rispettato (**T04c** e suite T04*).  
5. A/B sospensione/chiusura con **T16*** verdi.  
6. Locale/Fonti: **T20–22** verdi.  
7. Nessuna regressione su Acquisisci/Importa/Pulisci/Cestino/H1 Aggiorna.  
8. APK telefono solo dopo gate REGOLE §9.

---

## 7. Decisioni roadmap ancora aperte

| # | Decisione | Stato |
|---|-----------|-------|
| R2 | Roadmap operativa | **Chiusa** — questo file |
| **N7** | Commit aggiornamento Nota §7 / TABLE 1 da questo riferimento | **Aperta** — richiede autorizzazione dedicata |
| ML1 / ML2 | Mini-LOCK G1 + copy T0 | Aperta |
| F1-OK → Fase 2 | Registro + LOCK generale | Aperta |

---

## 8. Cosa questo riferimento **non** fa

- Non modifica `docs/PVM_Nota_Integrata.md` senza autorizzazione **N7**.  
- Non dichiara COMPLETATO il Setup.  
- Non accelera M10–M15 saltando Setup.  
- Non integra `.settings` nel percorso ufficiale ora.  
- Non autorizza codice (restano ML1 e percorso R3).

---

*Roadmap operativa R2. Allineamento P↔T in Fase 1. Attende N7 per Nota §7.*
