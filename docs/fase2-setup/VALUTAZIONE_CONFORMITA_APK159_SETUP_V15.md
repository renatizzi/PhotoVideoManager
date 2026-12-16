# Valutazione di conformità — APK 159 (Setup iniziale V1.5 / V1.4)

**Data:** 16 dicembre 2026 (Europe/Rome)  
**Candidato:** `0.16.118-preview` · **versionCode 159** · branch `cursor/setup-blocco1-t1-t6-dbff` (@ `6df03da`)  
**Ambito:** diagnosi e proposta di correzione — **nessuna modifica codice** in questa consegna  
**Scenario di riferimento:** dispositivo censito = Questo dispositivo · sede Catalogo = Questo dispositivo · dati Catalogo/dispositivo · sede locale · Fonte locale esplicita · riepilogo → Acquisisci  

---

## 0. Verdetto

L’APK 159 **non è conforme** al template UI/funzionale del PPTX `Revisione_Setup_Iniziale_integrata_V1.5` (pagina «Setup prima acquisizione» + sequenza F1–F7) né allo scenario Locale richiesto, per **tre cause strutturali**:

1. **UI iniziale diversa dal template PPTX** (titolo, layout a quattro blocchi, controlli Annulla/Conferma assenti).  
2. **Macchina a stati che riporta a P-IN / Avvio** in punti dove l’utente percepisce un “ritorno all’inizio” a metà flusso.  
3. **F7 Fonti incompleto** (stub senza registrazione SAF della Fonte locale) → lo scenario «registrazione esplicita Fonte locale → Acquisisci» non è chiudibile nel wizard.

La conformità funzionale F1–F7 *a livello di nomi di passo* è solo **parziale** (sequenza multi-pagina P-IN→…→P-SUM esiste), ma **non** equivale a conformità al template PPTX né al completamento dello scenario Locale.

---

## 1. Riferimenti vincolanti usati

| # | Riferimento | Uso in questa valutazione |
|---|-------------|---------------------------|
| R1 | Nota Integrata vigente (`docs/PVM_Nota_Integrata.md` / v5.5) | Distinzione Catalogo / Archivio / Fonti; sede ≠ Fonte automatica |
| R2 | PPTX `docs/reference/Revisione_Setup_Iniziale_integrata_V1.5_336c.pptx` | Slide workflow F1–F7; **fac-simile «Setup prima acquisizione»** (nel file: slide 8, numerazione deck «7») |
| R3 | Registro messaggi (`REGISTRO_UFFICIALE_MESSAGGI.md` + `REGISTRO_MESSAGGI_SETUP_V15b_*`) | Copy autorizzata / gate messaggi |
| R4 | LOCK `docs/fase2-setup/LOCK_IMPLEMENTATIVO_SETUP_V15b.md` + decisioni 15/12 | Perimetro T1–T6; **D6** (trattamento slide 8) |
| R5 | Codice APK 159 | `CatalogSeatWizard*`, `SetupV15bSteps`, `WizardDraftStore`, `SetupMessageCatalog`, flag `SETUP_V15B` |

**Chiarimento di priorità (causa radice del disallineamento):**  
il 15/12 la decisione **D6=A** ha classificato la pagina «Setup prima acquisizione» come *fac-simile non normativo* e ha autorizzato P-IN + F1–F4 separati. L’implementazione T2 ha seguito **D6**, non il layout PPTX. La richiesta odierna riafferma il PPTX come **vincolo UI/funzionale** da rispettare senza reinterpretazione. La non conformità UI non è un “bug casuale”: è l’esito di una **reinterpretazione di priorità** (D6 vs template PPTX) oggi respinta.

---

## 2. Conformità per area (scenario Locale)

### 2.1 Pagina iniziale vs PPTX («Setup prima acquisizione»)

| Elemento PPTX (obbligatorio) | Atteso | APK 159 | Esito |
|------------------------------|--------|---------|-------|
| Titolo | `Setup prima acquisizione` | Chrome: `Setup Catalogo personale` (`hub_wizard_title` / `WizardStepChrome`) | **KO** |
| Sottotitolo | Censimento dispositivi + setup Catalogo | Assente / sostituito da MSG-IN-02 | **KO** |
| Hint stampa guida | «L'intera guida può essere stampata qui» | Assente | **KO** |
| Blocco 1 | «Dove hai le tue foto e i video» + checklist multipla (Questo dispositivo, PC, NAS, Cloud) | Pagina P-IN senza checklist; F1 successiva con bottoni `+ Locale/+ PC/+ NAS/+ Cloud` e titolo interno `F1 — Quali dispositivi userai?` | **KO** |
| Blocco 2 | «Dove vuoi tenere il Catalogo Personale?» (una scelta tra i selezionati) | Pagina F2 separata | **KO** (struttura) |
| Blocco 3 | «Come vuoi chiamare il Catalogo?» | Campo in F4, non in ingresso | **KO** (struttura) |
| Blocco 4 | «Come vuoi chiamare Questo dispositivo?» | Campo modello in F4, non in ingresso | **KO** (struttura) |
| Azioni | **Annulla** · **Conferma** | P-IN: **Inizia** / **Completa** / **Annulla** (nessun Conferma unico) | **KO** |

**Causa:** `SetupPinStep` implementa solo CTA di ingresso (MSG-IN-01/02); le stringhe «Setup prima acquisizione», «Dove hai le tue foto…», «Seleziona i dispositivi» **non esistono** in `strings.xml` né nel wizard. Il prodotto ha implementato la sequenza LOCK L2 (P-IN→F1→…→F4) invece del layout PPTX.

### 2.2 Sequenza F1–F7, stato e persistenza

| Passo PPTX / V1.4 | Ruolo | APK 159 | Esito |
|-------------------|-------|---------|-------|
| P-IN | Ingresso / ripresa | `WizardStep.P_IN` → `SetupPinStep` | Parziale (ingressoo sì, UI no) |
| F1 | Censimento istanze | `F1_INSTANCES` / `F1_PC_ASK` | Parziale (funzione sì; UI/label no) |
| F2 | Scelta sede | `F2_SEAT` | Parziale |
| F3 | Checkpoint persistenza | `F3_CK1` + `runCheckpoint1` | OK funzionale |
| F4 | Nome Catalogo + nome dispositivo | `F4_COMMON` | Parziale (posizionato dopo F3, non nel fac-simile) |
| F5 | Dettagli sede | `F5_DETAILS` (Locale: testo) | Parziale |
| F6 | Checkpoint dati | `F6_CK2` → `enterF7Seat` | OK funzionale |
| F7 sede Locale | Attiva sede (≠ Fonte auto) | `W1_CONFIRM` / `LocalActivateStep` → `confirmLocalSeat` | Parziale |
| F7 Fonti | Registrazione esplicita cartelle | `SetupF7SourcesStep` **stub**: MSG-LOC-02 + «Vai al riepilogo» — **nessun picker SAF / Registra Fonte** | **KO** |
| Riepilogo A/B | Sospensione / chiusura | `P_SUM` + Exit A/B | Parziale |
| Acquisisci | Solo Fonti usabili | Filtro incomplete presente a livello policy; senza Fonte locale registrata lo scenario non chiude | **KO scenario** |

**Coerenza stato/persistenza (positivo):**  
`WizardDraftStore.clear()` è documentato e usato per non wipe-are DeviceRegistry / sede / Fonti in Exit B — allineato a V1.4/T16. Checkpoint F3/F6 esistono.

**Coerenza stato (negativo — “ritorno all’inizio”):** vedi §3.

### 2.3 Registro messaggi

- In app: `SetupMessageCatalog` espone ID usati in P-IN/F1/F7/Exit.  
- Registro ufficiale V1.4 in repo risulta ancora etichettato **DA APPROVARE** in intestazione, mentre Blocco 1 dichiara Registro **APPROVATO** in chiusura T1–T6: **ambiguità documentale** da sanare in correzione (allineare stato del file Registro al LOCK, senza inventare copy).  
- Copy F1 hard-coded (`"F1 — Quali dispositivi userai?"`, `"+ Locale"`) **non** è nel Registro → violazione gate messaggi (LOCK L9).

---

## 3. Cause del ritorno al punto iniziale (mid-flow)

Sintomo utente: durante il wizard si ritrova alla schermata d’ingresso / Avvio invece che al passo precedente o al resume.

| # | Causa tecnica | Dove | Effetto percepito |
|---|---------------|------|-------------------|
| C1 | `loadEntryState()` con `SETUP_V15B`: se esiste bozza riprendibile **forza sempre `P_IN`**, non il `resumeStep` salvato | `CatalogSeatWizardViewModel.loadEntryState` | Riapertura Setup / recreate VM = di nuovo ingresso, non F4/F5/F7 |
| C2 | `goS0()` = `loadEntryState()` | Indietro da `LocalActivateStep` (F7 sede Locale) e altri rami | Da Attiva sede Locale → **P-IN** (sede ancora non configurata) |
| C3 | `backToPin()` da F1 Indietro | `SetupF1Step.onBack` | Torna a P-IN (ingressoo) — corretto solo se P-IN è l’unica pagina precedente; con template unificato cambia significato |
| C4 | `confirmExitA()` imposta `step = P_IN` | Exit A | Voluto da T6, ma UI P-IN non spiega bene lo stato “configurazione in corso” vs “da zero” |
| C5 | `annullaProceduraToAvvio()` → `S0_START` + `draftStore.clear()` | Percorsi PC USB / Annulla procedura | Con flag V15b ON si esce dal flusso V1.5b e si atterra sul **legacy Avvio** (`AvvioProceduraStep`) — **regressione di chrome/flusso** |

**Non causa:** salvataggio sede in v15b (`confirmSeat` → `F7_SOURCES`, draft non wipeata).  
**Non causa:** `LaunchedEffect` che resetta a P-IN (non trovato).

Per lo scenario Locale, la causa più frequente di “sono tornato all’inizio” dopo F6 è **C2** (Indietro su Attiva → `goS0` → P-IN).

---

## 4. Componenti coinvolti e impatti

| Componente | Ruolo oggi | Impatto correzione |
|------------|------------|-------------------|
| `SetupPinStep` / `WizardStep.P_IN` | Ingresso CTA | Da sostituire o far diventare la **pagina template PPTX** (raccolta F1∪F2∪F4) oppure pagina d’ingresso + pagina Conferma unica — **senza** reinventare requisiti |
| `SetupF1Step`, `SetupF2Step`, `SetupF4Step` | Pagine sequenziali | Da fondere/riordinare secondo PPTX; mantenere regole F1 (istanze) e F2 (una sede) |
| `WizardStepChrome` / `strings.xml` | Titoli | Introdurre titolo/sottotitoli PPTX **solo** da Registro/Nota approvati (niente copy inventata) |
| `CatalogSeatWizardViewModel` (`loadEntryState`, `goS0`, `backToPin`, `annullaProceduraToAvvio`, Exit A/B) | Navigazione / resume | Resume deve ripristinare lo **step bozza**; Indietro F7-sede non deve chiamare `goS0`; Annulla non deve forzare `S0_START` legacy sotto V15b |
| `WizardDraftStore` | Persistenza bozza | Conservare; allineare `stepName` al nuovo modello pagina |
| `SetupF7SourcesStep` + `SourceRegistry.registerSafFolder` | Fonti | Implementare registrazione Fonte locale esplicita (SAF) post-sede; vietare auto-Fonte da sede |
| `LocalActivateStep` / `confirmLocalSeat` | Attiva sede Locale | Indietro → passo F6/F5, non P-IN; sede OK ≠ Fonte |
| Acquisisci (`CensusViewModel` / filtri incomplete) | Uscita operativa | Verificare comparsa Fonte locale solo dopo F7-SRC |
| Feature flag `BuildConfig.SETUP_V15B` | Gate UI | Resta; correzione sotto flag |
| Test | Unit T02/T08/T15/T16… | Aggiornare accettazione UI+navigazione; collaudo device obbligatorio |

**Impatti fuori perimetro (non toccare senza LOCK):** SMB nativo, password in bozza, Acquisizione auto, merge auto PC, T7 `.settings`, Cloud honesty T8, shell M18.

---

## 5. Proposta di correzione (unica, da approvare prima del codice)

### Obiettivo
Piena conformità a Nota + PPTX + Registro + LOCK, sullo scenario Locale, **senza nuovi requisiti**.

### Pacchetto correttivo (ordine obbligatorio)

**P0 — Allineamento normativo (docs, zero codice)**  
1. Dichiarare esplicitamente che il **layout PPTX «Setup prima acquisizione»** è vincolante per l’UI di ingresso/conferma iniziale (superamento della lettura D6 che lo riduceva a fac-simile non normativo).  
2. Allineare lo **stato** del Registro messaggi (file ufficiale = APPROVATO come da chiusura Blocco 1, o elenco ID mancanti da approvare in un colpo solo: titolo, quattro sottotitoli, Conferma).  
3. Mini-LOCK correttivo con sole righe misurabili (UI template · resume · F7-SRC Locale · no legacy S0 sotto V15b).

**P1 — UI template (Conformità slide «Setup prima acquisizione»)**  
1. Una pagina (o equivalente UX fedele) con: titolo PPTX, sottotitolo, hint stampa se previsto dal Registro, quattro blocchi, **Annulla / Conferma**.  
2. Conferma valida solo se: ≥1 dispositivo; sede scelta tra i selezionati; nome Catalogo e nome «Questo dispositivo» valorizzati (regole F1/F2/F4 già approvate).  
3. Dopo Conferma: checkpoint equivalenti a F3/F6 e ingresso F7 sede (Locale → Attiva) — **senza** far ripartire da P-IN vuoto.

**P2 — Macchina a stati (anti “ritorno all’inizio”)**  
1. `loadEntryState`: con bozza V15b, **Completa configurazione** riprende `resumeStep`; non mostrare P-IN “da zero” come unico esito di recreate.  
2. Indietro da F7-sede Locale → F6/F5, **mai** `goS0()`→P-IN.  
3. Sotto `SETUP_V15B=true`, `annullaProceduraToAvvio` non deve impostare `S0_START` legacy; uscita consentita solo verso P-IN V15b o pop navigazione, con clear bozza esplicito e messaggi Registro.  
4. Exit A resta su ingresso con **Completa configurazione** + MSG-IN-01 (già previsto).

**P3 — Scenario Locale completo**  
1. F7-SRC: azione **Registra Fonte** con SAF sulla memoria locale; sede locale **non** crea Fonte automaticamente.  
2. Riepilogo mostra sede + Fonte registrata.  
3. Acquisisci elenca la Fonte locale usabile; nessuna acquisizione automatica.

**P4 — Gate qualità**  
1. Analisi di conformità pre-merge (obbligo processo da questa data).  
2. Unit navigazione/resume + assemble.  
3. **Prova telefono** obbligatoria sullo scenario di riferimento (unico collaudo che chiude UI PPTX + anti-reset + Fonte locale).

### Fuori proposta
- Non ripristinare il solo wizard legacy W1–W4 come “fix”.  
- Non fondere Acquisisci con Setup.  
- Non aprire T7/T8.  
- Non inventare messaggi: solo ID Registro (o approvazione batch degli ID PPTX mancanti).

---

## 6. Criteri di accettazione (misurabili, post-approvazione)

| # | Criterio | Verifica |
|---|----------|----------|
| A1 | Prima schermata Setup = struttura PPTX «Setup prima acquisizione» | Confronto 1:1 titolo/blocchi/bottoni |
| A2 | Conferma con Questo dispositivo + sede locale + nomi → prosegue a configurazione sede senza tornare a ingresso vuoto | Flusso manuale |
| A3 | Indietro da Attiva sede Locale non apre P-IN/Avvio legacy | Navigazione |
| A4 | Riapertura Setup con bozza → Completa porta al passo pending, non a F1 vuoto | Kill app / riapri |
| A5 | Dopo Attiva sede: registrazione esplicita Fonte locale; poi Acquisisci la mostra | Scenario riferimento |
| A6 | Nessuna stringa wizard fuori Registro | Diff copy |

---

## 7. Cosa non fare ora

- Nessun commit di codice fino ad **approvazione** di questa valutazione/proposta.  
- Nessuna reinterpretazione del PPTX.  
- Nessuna richiesta di decisioni già chiuse in Nota/V1.4 (L0, sede≠Fonte, no SMB nativo, no auto-acquisizione).

---

*Fine valutazione. Attendo approvazione del pacchetto P0–P4 (o rettifica puntuale delle sole righe da modificare) prima di qualsiasi implementazione.*
