# PROPOSTA — Roadmap generale MediaManager (aggiornamento organico)

**Stato:** **PROPOSTA da approvare** — non sostituisce la roadmap ufficiale finché Renato non autorizza  
**Data proposta:** 15 dicembre 2026 (Europe/Rome)  
**PDF tablet:** `/opt/cursor/artifacts/ROADMAP_GENERALE_PROPOSTA.pdf`  
**Roadmap ufficiale vigente oggi:** Nota Integrata §7 / TABLE 1 + stato §7.2 al **28/11/2026** (assessment `0.16.101`, versionCode 142)  
**Realtà codice attuale:** `0.16.111-preview` (versionCode **152**) + pacchetto V1.4/V1.5b documentale  
**Fonti:** Nota v5.5 · V1.4 · V1.5b freeze · `ASSESSMENT_CODICE_0.16.101.md` · `ASSESSMENT_FASE0_COMPLETO.md` · LOCK Device Registry F0–F3

---

## 1. Perché aggiornare

La roadmap in Nota §7.2 è ferma al **28/11/2026** (~2 settimane di codice Device Registry / CIFS Acquisisci + ~2 mesi rispetto al ritmo dichiarato «indietro»).  
Non basta spostare date: serve riallineare **stato reale**, **priorità** (Setup V1.5b) e **dipendenze**.

---

## 2. Legenda stati (proposta)

| Stato | Significato |
|-------|-------------|
| **COMPLETATO** | In codice + prove ragionevoli; non solo documentazione |
| **IN VERIFICA** | In codice; prove campo/LOCK aperti o parziali |
| **IN CORSO DOC** | Specifica/freeze OK; codice non autorizzato o non partito |
| **PARZIALE** | Slice v1 utile; perimetro Nota non chiuso |
| **SOSPESO** | Volutamente non avanzato |
| **DA AVVIARE** | Non iniziato |
| **SUPERATO** | Assorbito da altro filo; non pianificare di nuovo |

---

## 3. Macro M01–M20 — stato proposto (vs ufficiale 28/11)

| Macro | Ufficiale 28/11 | Proposta 15/12 | Evidenza / nota |
|-------|-----------------|----------------|-----------------|
| M01 Pianificazione | SPEC consol. | **IN CORSO DOC** | Freeze V1.5b + assessment Fase 0; roadmap da approvare |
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

## 4. Filo Setup / H1 / Device Registry (priorità proposta)

| Filo | Stato proposto | Note |
|------|----------------|------|
| BL-17 W2 USB-Only + CIFS pin | **IN VERIFICA** | Maturo in 0.16.75–111; non «COMPLETATO» senza chiusura multi-dispositivo formale |
| Device Registry F0–F3 | **PARZIALE** | In codice 0.16.106–111; **non** L0/PC-ASK V1.4 |
| Processo V1.4 + template F1–F7 | **IN CORSO DOC** | Congelati a livello processo; codice no |
| Workflow **V1.5b** | **IN CORSO DOC** | **Freeze autorizzato 15/12** |
| Implementazione F1–F7 + Fonti | **DA AVVIARE** | Priorità #1 post Registro+LOCK |
| Lab `.settings` | **EVIDENZA TECNICA** | D7 — non in freeze; tranche T7 |
| W3 Cloud / W4 NAS | **PARZIALE** | Honesty o completamento dopo sede PC/Locale |
| H1 Aggiorna Catalogo multi-device | **IN VERIFICA** | Motore presente; stress test aperto |
| BT setup | **SUPERATO** come primario | USB-Only ufficiale |

### Sequenza proposta (allineata assessment T0–T8)

1. **P0 — Sicurezza sede:** guard removeSource (G1)  
2. **P1 — Setup V1.5b codice:** L0/PC-ASK → F1–F6 → F7 sede (B1/B3) → Fonti/Acquisisci → A/B → B2/C*  
3. **P2 — Chiudere H1 verifica** multi-dispositivo  
4. **P3 — W3/W4** minimo onesto  
5. **P4 — Organizza stabilizzazione** (M05–M07 regressione)  
6. **P5 — Macro successive** solo con specifica: M11 → M08/M09 → M15/M16 → M13/M14 → M12 → M19/M20  

---

## 5. Backlog BL — riallineamento sintetico

| BL | Proposta stato |
|----|----------------|
| BL-01…06, 08, 10, 12, 14, 15 | Trattare come **COMPLETATO** o chiuso (come Nota) salvo regressione |
| BL-07, 11 | **CHIUSA** decisione A |
| BL-09 | **SUPERATO** → BL-17 |
| BL-13 | **SOSPESO** (feedback uso) |
| BL-16 | **SUPERATO** → H1 |
| BL-17 | **IN VERIFICA** → evoluzione in **Setup V1.5b** (non abbandonare W2 fino a F7-B3 riusato) |

---

## 6. Criteri di completamento (Setup iniziale)

Il Setup iniziale si considera **chiuso** solo se:

1. Primo avvio esegue F1–F7 (V1.5b).  
2. L0/PC-ASK e T08* verdi.  
3. Sede attivata con probe; Fonti registrate; Acquisisci senza incomplete.  
4. G1 rispettato (no remove Fonte=sede).  
5. A/B sospensione/chiusura con T16*.  
6. Nessuna regressione su Acquisisci/Importa/Pulisci/Cestino/H1 Aggiorna.  
7. APK telefono solo dopo gate REGOLE §9.

---

## 7. Decisioni ancora necessarie (roadmap)

- Approvazione di **questa proposta** come roadmap ufficiale (o controproposta).  
- Se approvare: aggiornare Nota §7.2 / TABLE 1 stato operativo in commit dedicato **autorizzato**.  
- Timing Fase 2 messaggi vs mini-LOCK G1 (vedi assessment R4).

---

## 8. Cosa questa proposta **non** fa

- Non modifica `docs/PVM_Nota_Integrata.md` senza OK.  
- Non dichiara COMPLETATO il Setup.  
- Non accelera M10–M15 saltando Setup.  
- Non integra `.settings` nel percorso ufficiale ora.

---

*Fine proposta roadmap. Attende approvazione Renato (decisione R2 dell’assessment).*
