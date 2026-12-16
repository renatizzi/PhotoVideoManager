# Analisi V1.5 — ripresa sviluppo Setup Catalogo e Sorgenti

**Tipo:** rapporto di analisi (nessun codice modificato)  
**Data:** 15 dicembre 2026 (Europe/Rome)  
**PDF (lettura tablet):** `docs/analisi-setup-v15/ANALISI_V1_5_RIPRESA_SVILUPPO.pdf` · `/opt/cursor/artifacts/Analisi_Setup_V1_5_tablet.pdf`  
**Fonti esaminate:**  
- `docs/reference/Richiesta_analisi_Cursor_ripresa_sviluppo_Setup_V1.5_1949.docx`  
- `docs/reference/Revisione_Setup_Iniziale_integrata_V1.5_336c.pptx` (21 slide)  
- Nota Integrata **v5.5** · Processo **V1.4** · Documento funzionale/template F1–F7 · Decisioni 13/12  
- Repository (branch analisi basato su `cursor/docs-censimento-v14-prep-dbff`; codice wizard su base lock / lab CIFS)  
- Esiti lab CIFS 13/12: `docs/RISULTATI_TEST_CIFS_SETTINGS_E_PROPOSTA_MM.md` (branch lab)

**Legenda:** **Fatto** = verificato nei documenti/codice · **Valutazione** = giudizio tecnico · **Decisione** = richiede Renato

---

## 1. Esito sintetico

| Criterio | Esito |
|----------|--------|
| **Maturità V1.5** | **Utilizzabile con riserve** |
| Congelabile come-is? | **No** — servono decisioni esplicite su doppio schema, ingressi e terminologia |
| Allineamento slide 7–21 ↔ V1.4 | **Alto** (F1–F7, L0/L1/L2, B1–B3, C1–C2, sospensione A/B) |
| Allineamento slide 2–6 ↔ V1.4 / Nota | **Parziale / tensioni** (template 4 fasi + RAPIDA/GUIDATA + ingresso Sorgenti da Acquisisci) |
| Fac-simile slide 8 | **Preparatorio** — comprime F1+F2+F4; utile come mood, non come specifica pagina unica |
| Codice attuale vs V1.4 | **Gap strutturale**: wizard sede W1–W4 / USB-Only, non sequenza F1–F7; DeviceRegistry ancora rootKey-centrico |
| Messaggi | **Esclusi** da questa fase (come richiesto) |

**Motivazione (Valutazione):** le slide 7–21 sono già un buon ponte verso l’implementazione se congelate *dopo* aver definito il ruolo delle slide 2–6 (sintesi UX vs flusso concorrente). Senza quella scelta, riprendere lo sviluppo rischia di implementare due wizard incompatibili.

---

## 2. Struttura della V1.5 (fatto)

| Blocco | Slide | Contenuto |
|--------|-------|-----------|
| A — Template 4 fasi | 2–6 | INDIVIDUA → DEFINISCI → RACCOGLI → FINALIZZA; RAPIDA/GUIDATA; ingressi Catalogo vs Sorgenti |
| B — Workflow V1.4 | 7–21 | F1…F7, P-IN, PC-ASK, sede poi Fonti, riepilogo A/B, Acquisisci, vincoli/test |
| Fac-simile | 8 | Pagina unica «Setup prima acquisizione» (checklist dispositivi + sede + nomi) |

**Valutazione relazione A↔B:** A descrive *come* si strutturano le procedure di accesso (soprattutto F7 e «Aggiungi Fonte»); B definisce *l’ordine* del primo setup. Sono **complementari solo se** A è subordinato a B. Se A viene letto come flusso alternativo (Setup Catalogo da Configura *e* Setup Sorgenti da Acquisisci *senza* F1–F7), diventano **contraddittori**.

---

## 3. Matrice di coerenza (estratto essenziale)

| Requisito | Nota v5.5 | V1.4 | Template F1–F7 | Slide V1.5 | Codice (stato) | Esito | Decisione |
|-----------|-----------|------|----------------|------------|----------------|-------|-----------|
| Acquisisci unitario (fonti → Importa); no menu concorrente «censimento» | §5 Acquisisci | Uscita F7 → solo Fonti usabili | Sì | Sl.6 ingresso Sorgenti da Acquisisci; sl.20 | Acquisisci + wizard sede separato | **Tensione** su «Setup Sorgenti» vs primo avvio | D1 |
| Lemma **Archivio** (no «Archivio personale») | v5.5 | Allineato | Allineato | Sl.7,15,18,20: ancora «Archivio personale» | Stringhe legacy possibili | **KO lessicale V1.5** | D2 |
| Local-first; no SMB nativo; CIFS esterno; SAF | Sì | Sì | Sì | Sl.17–18 OK | CIFS esterno + SAF; lab `.settings` OK | **OK** | — |
| H1 sede + Aggiorna esplicito | Sì | Sì | Sì | Implicito | Presente | **OK** | — |
| F1 istanze; Locale ≤1; PC ask esplicito | — | §1 T02/T08 | Sì | Sl.10–11 | DeviceRegistry `upsertByRootKey` crea profilo da rootKey | **Gap codice** | D3 (impl. post-freeze) |
| F2 una sede; non auto-Fonte | — | Sì | Sì | Sl.12 | Wizard sceglie kind sede, non censimento F1 | **Gap** | — |
| F3/F6 checkpoint | — | Sì | Sì | Sl.13,16 | Draft store parziale | **Gap** | — |
| F4 no password | — | Sì | Sì | Sl.14 OK; sl.2 «credenziali» generico | Bundle/Copia password in CIFS | **Attenzione** sl.2 | D4 |
| F7 sede poi Fonti; B1/B2/B3; C1/C2 | — | Sì | Sì | Sl.17–18 | USB-Only≈B3; B1/B2 parziali; NAS guida | **Parziale** | D5 |
| RAPIDA/GUIDATA | — | Rami B/C, non etichette | — | Sl.2–5 | Non modellato così | **Mappatura aperta** | D5 |
| Sospensione A / chiusura B | — | Sì | Sì | Sl.9,19 | Draft resume limitato | **Gap** | — |
| Sede=Fonte: un grant; no remove | — | D-SEATSRC2 | Sì | Sl.18,20–21 | Da verificare in SourceRegistry | **Da collaudare** | — |
| Template 4 fasi vs F1–F7 | — | Sequenza F | Template pagine F | Sl.2–6 vs 7–21 | N/A | **Criticità #1** | D1 |

---

## 4. Registro criticità (per gravità)

### C1 — Alta — Doppio schema 4 fasi vs F1–F7
- **Fonte:** sl.2–6 vs sl.7–21; richiesta §5.1  
- **Fatto:** due narrazioni nella stessa PPTX  
- **Impatto:** rischio di implementare wizard «Setup Catalogo/Sorgenti» parallelo al processo iniziale F1–F7  
- **Alternative:** (a) slide 2–6 = *solo* meta-template delle procedure in F7 / Aggiungi Fonte; (b) sostituire 2–6 con rimando a F1–F7; (c) fondere in un unico documento con priorità B  
- **Decisione:** **D1**

### C2 — Alta — Punti di ingresso
- **Fonte:** sl.6 (Catalogo da Configura; Sorgenti da Acquisisci) vs Nota Acquisisci unitario + V1.4 «prima sede poi Fonti»  
- **Impatto:** secondo ingresso «Setup Sorgenti» può saltare F1–F7 al primo uso  
- **Alternative:** (a) primo avvio *solo* F1–F7; «Aggiungi dispositivo/cartella» in Acquisisci *dopo* Catalogo attivo; (b) Acquisisci apre F1 se Catalogo assente (sl.8) e non un wizard sorgenti indipendente  
- **Decisione:** **D1** (stesso pacchetto)

### C3 — Media — Terminologia «Archivio personale»
- **Fonte:** sl.7, 15, 18, 20; Nota v5.5 / decisioni 13/12  
- **Impatto:** confusione Catalogo ≠ Archivio; incoerenza pacchetto  
- **Alternativa:** sostituzione meccanica → **Archivio** (o formulazione «non elencare l’Archivio come Fonte»)  
- **Decisione:** **D2** (correzione PPTX a carico workflow/template)

### C4 — Media — RAPIDA/GUIDATA vs B1/B2/B3 e C1/C2
- **Fonte:** sl.3–5 vs V1.4 / sl.17  
- **Valutazione mappatura plausibile (non ufficiale):** RAPIDA PC ≈ B1∪B2; GUIDATA PC ≈ B3; RAPIDA NAS ≈ C1; GUIDATA NAS ≈ C2  
- **Impatto:** se UI espone solo RAPIDA/GUIDATA senza rami B/C, si perdono checkpoint USB/script e stati `blocked_external`  
- **Decisione:** **D5**

### C5 — Media — Fac-simile slide 8
- **Fonte:** sl.8  
- **Fatto:** una pagina raccoglie checklist dispositivi (F1), sede (F2), nome Catalogo e nome dispositivo (F4)  
- **Impatto:** se implementata letteralmente, contraddice F3 checkpoint e modello istanze (+ Aggiungi PC / PC-ASK)  
- **Valutazione:** trattare come **wireframe di ingresso/orientamento**, non come sostituzione di F1–F4  
- **Decisione:** **D6**

### C6 — Media — «Credenziali» nello schema 4 fasi
- **Fonte:** sl.2 fase RACCOGLI «provider, accesso, credenziali e permessi»  
- **Contrasto:** V1.4 / sl.14–15: no password in bozza; password solo in CIFS  
- **Mitigazione:** in specifica congelata, fase 3 = «dati non segreti + permesso SAF / apertura CIFS»; password mai in WizardDraft  
- **Decisione:** **D4**

### C7 — Bassa/Media — Gap codice vs V1.4 (non blocca congelamento documentale)
- **Fonte:** ricognizione repo  
- **Fatto:** `CatalogSeatWizardViewModel.WizardStep` = S0/INTRO/W1/PC_*/W2_CIFS*/W3/W4; molti step `@Deprecated`; **nessun** F1–F7 Compose  
- **Fatto:** `DeviceRegistry.upsertByRootKey` — profilo da connessione; V1.4 vieta profilo autonomo da solo rootKey  
- **Fatto:** build corrente vista in tree lab/lock: `versionName 0.16.111-preview` / `versionCode 152`  
- **Impatto:** implementazione = nuova tranche su wizard, non «ritocco testi»  
- **Non è decisione di congelamento V1.5**, ma vincolo di piano Fase 5

### C8 — Informativa — Lab `.settings` CIFS (13/12)
- **Fatto:** import OK LabNas / LabPC_C / LabPC_D; share per volume; Home CIFS ≠ file browser  
- **Valutazione:** candidato tecnico per F7 B2/B3/C1 (genera `.settings` + Import Append) **dopo** freeze workflow; non parte della V1.5 PPTX  
- **Rif.:** `docs/RISULTATI_TEST_CIFS_SETTINGS_E_PROPOSTA_MM.md`

---

## 5. Mappa impatti codice (potenziali, post-autorizzazione)

| Area | Percorso | Stato attuale | Modifica potenziale (dopo gate) | Rischio |
|------|----------|---------------|----------------------------------|---------|
| Wizard sede | `ui/hub/CatalogSeatWizardScreen.kt`, `…ViewModel.kt` | Flusso W1–W4 / USB | Nuova macchina a stati F1–F7 o adapter verso F7 | **Alto** |
| Step chrome | `ui/hub/WizardStepChrome.kt` | Fasi USB | Allineare a F* | Medio |
| Draft | `data/hub/WizardDraftStore.kt` | Bozza step/name | Checkpoint F3/F6; clear ≠ wipe identità | **Alto** |
| Sede | `data/hub/CatalogSeatStore.kt`, `domain/hub/CatalogSeat*` | Sede attiva | Bind `deviceProfileId` / slot | Medio |
| Device registry | `data/device/DeviceRegistry*.kt` | upsertByRootKey | Bind L0 obbligatorio; PC-ASK | **Alto** (T08*) |
| Fonti | `application/SourceRegistry.kt` | SAF register | Sede=Fonte; blocco remove | Medio |
| Acquisisci | `ui/census/*`, `domain/device/AcquisisciKnownDevices.kt` | Elenco device/fonti | Solo Fonti usabili; ingresso condizionale | Medio |
| Script/CIFS | `data/hub/WindowsCatalogSetupScript.kt`, `SetupCifsBundle*` | Copia campi | Opz. generatore `.settings` (lab) | Medio |
| Lab (già fatto) | `tools/cifs-settings-lab/` | Separato da MM | Estrarre crypto in app solo se approvato | Basso |

**Rollback:** feature flag / branch per tranche; non migrare DeviceRegistry senza test T08; conservare USB-Only come B3 finché B2 non collaudato.

---

## 6. Ricognizione repository (Fase 0 — snapshot)

| Voce | Valore |
|------|--------|
| Branch analisi | `cursor/analisi-setup-v15-dbff` (da `docs-censimento-v14-prep-dbff`) |
| Pacchetto V1.4 | Presente su questo branch (`docs/processo-censimento-v14/`) |
| Nota | **v5.5** su questo branch |
| Branch lab CIFS | `cursor/cifs-settings-lab-dbff` (PR #62) — report test + regola PDF §10bis |
| Base lock storica | `cursor/lock-cifs-acquisisci-107-dbff` |
| Codice wizard | Presente; **non** implementa F1–F7 |
| Test automatici rilevanti (esistenza codice) | `DeviceRegistryTest`, `SetupKnownDeviceStepsTest`, `PcCatalogSeatGateTest`, `SourceRegistryPcSeatMatchTest`, `AcquisisciKnownDevicesTest`, … |
| Test V1.4 T02/T08/T15/T16/T20… | **Specificati in V1.4**; **non** risultano eseguiti come suite nominata in questa sessione |
| Lab CIFS telefono | **Eseguito** 13/12 (import `.settings`) — fuori wizard MM |

---

## 7. Piano operativo proposto (allineato a richiesta §10)

| Fase | Obiettivo | Input | Attività | Output / gate |
|------|-----------|-------|----------|---------------|
| **0** | Baseline | Repo + V1.5 | Questo rapporto | OK lettura Renato |
| **1** | Chiudere criticità documentali | D1–D6 | Decisioni sotto §8 | Verbale decisioni |
| **2** | Congelare workflow+template | PPTX rivisto | Una V1.5b senza doppio schema ambiguo; **senza messaggi** | Freeze firmato |
| **3** | Registro messaggi | Freeze | Competenza Renato+ChatGPT | Registro approvato |
| **4** | Specifica tecnica | Freeze+Registro | LOCK implementativo F1–F7 + mappa file | LOCK approvato |
| **5** | Implementazione a tranche | LOCK | Tranche: (5a) modello slot/L0, (5b) P-IN/F1–F6, (5c) F7 sede rami, (5d) Fonti+Acquisisci, (5e) opz. `.settings` | PR per tranche |
| **6** | Test | Suite V1.4 | Unitari + LOCK + prove telefono una sessione/tranche | Chiusura LOCK |

**Strategia zero regressioni:**  
- Baseline: build nota (`0.16.111-preview` o successiva dichiarata) + test esistenti verdi prima di ogni tranche.  
- Obbligatori V1.4: T02b–d, T04a–f, T08a–e, T15, T16a–f, T20–22 (come da sl.21 / V1.4).  
- Aggiuntivi: import `.settings` Append; Host IP DHCP; sede=Fonte no-remove.  
- Dispositivo: una sessione per tranche chiusa (REGOLE §5–§9).  
- Rollback: revert PR tranche; non clear DeviceRegistry in produzione senza backup bozza.

---

## 8. Decisioni richieste a Renato

| ID | Domanda | Se A | Se B |
|----|---------|------|------|
| **D1** | Le slide **2–6** sono (A) meta-template *dentro* F7/Aggiungi Fonte, con primo avvio = solo F1–F7, oppure (B) un secondo prodotto UX parallelo? | Congelabile con nota «2–6 subordinate» | Serve riscrittura V1.5 |
| **D2** | Confermì sostituzione «Archivio personale» → **Archivio** in tutto il PPTX V1.5? | Allinea Nota v5.5 | Riapre lessico |
| **D3** | Priorità implementativa post-freeze: (A) modello L0/PC-ASK prima dell’UI F7, o (B) UI F1–F2 su store temporaneo? | Meno debito DeviceRegistry | Più rischio T08 |
| **D4** | Nella fase RACCOGLI del template 4 fasi: escludere esplicitamente la password dalla bozza (solo CIFS)? | Coerente V1.4 | Conflitto sicurezza |
| **D5** | Esporre in UI le etichette RAPIDA/GUIDATA oppure direttamente i rami B1/B2/B3 e C1/C2? | Più semplice utente | Più fedele V1.4 |
| **D6** | Slide 8: (A) solo fac-simile di *ingresso* che poi apre F1, o (B) pagina unica che sostituisce F1–F4? | Consigliato | Non congelabile con V1.4 |
| **D7** | Il generatore `.settings` (lab 13/12) entra nel freeze F7 come primario al posto della Copia campi? | Unifica PC/NAS | Rimanda a tranche successiva |

---

## 9. Raccomandazione finale

1. **Non aprire lo sviluppo applicativo** finché D1, D2, D5, D6 non sono chiuse.  
2. Produrre una **V1.5b** (o errata corrige) che:  
   - dichiara slide 2–6 subordinate al processo F1–F7;  
   - corregge «Archivio personale»;  
   - chiarisce ingressi (primo avvio ≠ Setup Sorgenti autonomo);  
   - marca slide 8 come fac-simile non normativo *oppure* la spezza in P-IN + F1….  
3. Solo dopo freeze (+ Registro messaggi): LOCK implementativo e tranche 5a→5d.  
4. Trattare il lab CIFS come **abilitatore tecnico già dimostrato**, da inserire in F7 quando D7 lo consente — senza anticipare codice ora.

**Percorso minimo sicuro:** Decisioni D1/D2/D5/D6 → V1.5b congelata → messaggi → LOCK F1–F6 + DeviceRegistry L0 → F7 riusando USB-Only e CIFS esterno → Fonti/Acquisisci → (opz.) `.settings`.

---

## 10. Conformità incarico

| Vincolo richiesta | Rispetto |
|-------------------|----------|
| Solo ANALISI; no codice | **Sì** |
| No messaggi UI inventati | **Sì** (solo ID già citati in V1.5/V1.4) |
| No agenti multipli non dichiarati | **Sì** |
| Deliverable §9 | Sezioni 1–9 di questo file |
| Fermarsi e attendere istruzioni | **Sì** — nessuna implementazione avviata |

---

*Fine rapporto. In attesa delle decisioni D1–D7 (o sottoinsieme dichiarato vincolante).*