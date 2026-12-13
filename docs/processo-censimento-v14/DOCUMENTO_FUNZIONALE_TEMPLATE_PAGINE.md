# Documento funzionale — Template pagine processo F1–F7

**Versione:** 1.0 (preparatoria) — 12/12/2026  
**Riferimenti:** Nota Integrata · V1.4 finale · `TERMINOLOGIA_UI.md` · template videate esistenti · Workflow PDF in `docs/reference/`  
**Asset mancanti:** PPTX Albero_template3 (slide 12–16) · DOCX Workflow_Catalogo_e_Sorgenti_v2 — vedi `INCONGRUENZE_NOTA_INTEGRATA.md`  
**Messaggi:** solo ID del Registro; testi in `REGISTRO_UFFICIALE_MESSAGGI.md` (**DA APPROVARE**)

---

## 0. Convenzioni

- **Titolo fisso Setup** (da template esistenti): «Setup Catalogo personale» — finché non approvata eventuale rinomina.  
- **Sorgente / Fonte:** solo cartelle registrate per Acquisisci (`TERMINOLOGIA_UI`).  
- **Archivio:** lemma Nota Integrata v5.5; distinto dal **Catalogo personale**; non è una Fonte del censimento. Vietati: «Archivio personale», «Archivio personale interno», «Archivio dell’app».  
- Ogni pagina elenca **MSG-*** = ID nel Registro.  
- Wireframe: testo strutturato (non grafica slide 12–16 finché PPTX assente).

### Mappa fasi → pagine

| Fase | Pagine |
|---|---|
| Ingresso | P-IN, P-RESUME |
| F1 | P-F1, P-F1-PC-ASK |
| F2 | P-F2 |
| F3 | (salvataggio; feedback minimo P-CK1) |
| F4 | P-F4 |
| F5 | P-F5-LOC, P-F5-PC, P-F5-NAS, P-F5-CLD |
| F6 | (salvataggio; P-CK2) |
| F7 sede | P-F7-SEAT-LOC, P-F7-SEAT-PC-B1/B2/B3*, P-F7-SEAT-NAS-C1/C2, P-F7-SEAT-CLD |
| F7 sorgenti | P-F7-SRC-* (stesse famiglie procedurali senza «Attiva Catalogo») |
| Chiusura | P-SUM, P-EXIT-A, P-EXIT-B |
| Post | Acquisisci (solo fonti registrate usabili) |

\* B3 riusa la filiera USB già documentata in `template-videate-wizard-pc.md` / guide USB (storico operativo).

---

## 1. Pagine — schede operative

### P-IN — Ingresso Setup Catalogo

| Campo | Contenuto |
|---|---|
| Funzione | Avviare censimento / Setup Catalogo |
| Fase | Pre-F1 |
| Accesso | Home / Organizza / riga Catalogo / Acquisisci senza sede |
| Uscita | → P-F1 (nuovo) · → P-RESUME se bozza sospensione A |
| Contenuti | Titolo Setup; azioni Crea / Completa configurazione (se bozza) |
| Azioni | `Inizia` · `Completa configurazione` (MSG-IN-01) |
| Completamento | Scelta azione |
| Errori | Nessuno specifico |
| Collegamenti | P-F1 · P-RESUME |

**Wireframe**
```
[ Setup Catalogo personale ]
  Catalogo senza sede / da configurare
  [ Inizia ]
  [ Completa configurazione ]   ← solo se bozza A attiva
```

---

### P-RESUME — Ripresa dopo sospensione A

| Campo | Contenuto |
|---|---|
| Funzione | Riprendere senza ripetere F1/F2/done |
| Fase | Post-A |
| Accesso | P-IN «Completa configurazione» |
| Uscita | Prima risorsa pending/failed/… |
| Contenuti | Elenco istanze con stato; sede; done vs da fare |
| Azioni | `Continua` sulla prima incomplete · `Esci e riprendi successivamente` |
| Completamento | Entra in F7 sulla risorsa scelta |
| Messaggi | MSG-RESUME-01, MSG-CK-REVAL-* |
| Collegamenti | P-F7-* · P-EXIT-A |

---

### P-F1 — Censimento istanze dispositivi

| Campo | Contenuto |
|---|---|
| Funzione | Censire istanze (non solo tipi): Locale≤1, PC 0..N, NAS 0..N, Cloud 0..N |
| Fase | F1 |
| Accesso | P-IN |
| Uscita | P-F1-PC-ASK (se Aggiungi PC e già esistono PC) · P-F2 se ≥1 istanza e Continua |
| Contenuti | Lista slot (etichetta + tipo + stato); pulsanti Aggiungi |
| Campi | Etichetta istanza (obbligatoria se N>1 stesso tipo) |
| Azioni | Aggiungi Questo dispositivo · Aggiungi PC · Aggiungi NAS · Aggiungi Cloud · Rimuovi slot non obbligatorio · `Continua` |
| Abilitazione Continua | Almeno un’istanza |
| Completamento | Checkpoint F3 dopo F2 (insieme) |
| Errori | MSG-F1-01 nessuna istanza; MSG-F1-02 etichetta vuota |
| Collegamenti | P-F1-PC-ASK · P-F2 |

**Wireframe**
```
[ Setup Catalogo personale ]
F1 — Quali dispositivi userai?
  □ Questo dispositivo   [già aggiunto: Telefono]
  + Aggiungi PC
  + Aggiungi NAS
  + Aggiungi Cloud
  Elenco: [PC-Casa] [NAS-Soggiorno] …
  [ Indietro ]  [ Continua ]
```

---

### P-F1-PC-ASK — PC già censito o distinto

| Campo | Contenuto |
|---|---|
| Funzione | **Obbligatorio** prima di nuovo slot PC se esiste già ≥1 PC |
| Fase | F1 |
| Accesso | «Aggiungi PC» con PC già in elenco/registry |
| Uscita | Associa a slot esistente → P-F1 · oppure Distinto → nuovo slot in P-F1 |
| Contenuti | Domanda esplicita; lista PC già censiti |
| Azioni | Seleziona PC esistente · `È un PC distinto` · Annulla |
| Completamento | Scelta utente esplicita (mai automatica) |
| Messaggi | MSG-F1-PC-ASK-01 (testo V1.4) |
| Collegamenti | P-F1 |

---

### P-F2 — Scelta sede Catalogo

| Campo | Contenuto |
|---|---|
| Funzione | «Su quale, tra quelli selezionati, tieni il Catalogo?» |
| Fase | F2 |
| Accesso | P-F1 Continua |
| Uscita | P-F4 (F3 = salvataggio tipi+sede) |
| Contenuti | Solo istanze F1; una selezione |
| Azioni | Scelta radio · `Continua` |
| Completamento | Una sede |
| Messaggi | MSG-F2-01 nessuna sede |
| Collegamenti | P-F4 · P-CK1 implicito |

---

### P-F4 — Dati comuni

| Campo | Contenuto |
|---|---|
| Funzione | Nome Catalogo + nome di questo telefono/tablet |
| Fase | F4 |
| Campi | Nome Catalogo; Modello/nome telefono MM (label chiara) |
| Azioni | `Continua` |
| Completamento | Nome valido (regole PC se sede/share PC) |
| Messaggi | MSG-F4-01 nome non valido |
| Collegamenti | P-F5-* |

---

### P-F5-LOC / P-F5-PC / P-F5-NAS / P-F5-CLD — Dettagli

| Pagina | Campi tipici | Note |
|---|---|---|
| P-F5-LOC | Memoria Principale/Secondaria se applicabile | Solo se Locale in F1 |
| P-F5-PC | Disco interno/esterno, lettera se serve | Per predisposizione B3; B1/B2 meno campi |
| P-F5-NAS | Host/IP, share, utente (no password in draft) | Guida; password solo in CIFS |
| P-F5-CLD | Etichetta account/servizio | SAF dopo |

Uscita → F6 save → P-F7-SEAT della sede.

---

### P-F7-SEAT-LOC — Attiva Catalogo su questo dispositivo

| Campo | Contenuto |
|---|---|
| Funzione | Creare/attivare sede locale |
| Fase | F7 sede |
| Riferimento UI | `W1_CONFIRM` / LocalActivateStep esistenti |
| Azioni | `Attiva Catalogo` · gestione permesso file |
| Completamento | Seat locale ok; **non** registra Fonte |
| Messaggi | MSG-LOC-* (permesso, spazio) |
| Poi | Se Locale anche sorgente → P-F7-SRC-LOC |

---

### P-F7-SEAT-PC-B1 / B2 / B3

| Codice | Pagine / passi | Completamento |
|---|---|---|
| B1 | Verifica usabilità URI/binding → SAF se serve → Attiva | availability (+ probeWritable) |
| B2 | Scheda Copia/guida → Apri CIFS → Check utente → SAF → Attiva | no script |
| B3 | Filiera USB Only (template videate PC esistenti) → DATI_CIFS → CIFS → SAF → Attiva | script 1× |

Messaggi: MSG-PC-B1-*, MSG-PC-B2-*, riuso testi USB già in `MESSAGGI_UI` / videate **solo se già approvati**; nuovi → Registro.

Associazione connessione: sempre a slot PC (MSG-PC-SLOT-01 se manca).

---

### P-F7-SEAT-NAS-C1 / C2

| Codice | Contenuto |
|---|---|
| C1 | Guida parametri → Apri CIFS → Check → SAF → Attiva se write ok |
| C2 | Guida predisposizione sul NAS (produttore) → stato blocked_external → ripresa C1 |

Messaggi diagnostici: MSG-NAS-D1… (DA APPROVARE; V1.4 elenca categorie, non testi finali senza OK).

---

### P-F7-SEAT-CLD — Cloud sede

Guida account → SAF Drive → probeWritable → Attiva.  
Messaggi: MSG-CLD-*.

---

### P-F7-SRC-* — Sorgenti (post sede)

Stesse famiglie LOC/PC/NAS/CLD **senza** Attiva Catalogo; esito = `registerSafFolder` / equivalente.  
Stesso path sede: avviso MSG-SEATSRC-01; una sola StorageLocation.  
PC: bind allo stesso slot (P-F1-PC-ASK se ambiguità).

---

### P-SUM — Riepilogo finale

| Campo | Contenuto |
|---|---|
| Funzione | Quadro effettivo configurazione |
| Contenuti | Nome Catalogo; sede; istanze F1; stato per istanza; cartelle Fonte; incomplete |
| Distinzioni | Creazione Catalogo · Completamento processo · Disponibilità Acquisisci |
| Azioni | `Esci e riprendi successivamente` · `Chiudi definitivamente il censimento` · `Completa ora` (pending) |
| Collegamenti | P-EXIT-A · P-EXIT-B · P-F7-SRC |

**Wireframe**
```
[ Setup Catalogo personale ]
Riepilogo
  Catalogo: MyMedia
  Sede: PC-Casa — Verificato
  Fonti: Telefono/DCIM · NAS/foto — Verificate
  Da configurare: Cloud — Pending
  [ Esci e riprendi successivamente ]
  [ Chiudi definitivamente il censimento ]
```

---

### P-EXIT-A — Sospensione

Dialogo conferma soft-close.  
Label obbligatoria: **Esci e riprendi successivamente**.  
Messaggio: MSG-EXIT-A-01.  
Effetto: bozza resta; store persistenti intatti; CTA Completa configurazione.

---

### P-EXIT-B — Chiusura definitiva

Dialogo con conseguenze.  
Label: **Chiudi definitivamente il censimento**.  
Messaggio: MSG-EXIT-B-01 (+ elenco incomplete).  
Effetto: clear solo pianificazione/ripresa incompleta; **non** perde `censusSlotId`↔`DeviceProfile.id` / sede / fonti / grant.

---

### Comportamenti trasversali (non pagine)

| Tema | Regola UI |
|---|---|
| removeSource URI=sede | Blocco; MSG-SEATSRC-BLOCK-01; non conferma generica |
| Acquisisci | Solo Fonti registrate usabili; incomplete assenti |
| Archivio | Non in elenco Fonti del censimento (≠ Catalogo personale) |

---

## 2. Coerenza V1.4 (checklist)

| Requisito | Copertura pagine |
|---|---|
| F1–F7 | P-F1…P-SUM |
| Sede ≠ sorgente | P-F7-SEAT vs P-F7-SRC; P-SUM |
| B1/B2/B3 · C1/C2 · Locale · Cloud | P-F7-* |
| Identità PC unica + ask | P-F1-PC-ASK · bind slot |
| Soft-close A/B | P-EXIT-A/B · P-RESUME |
| Acquisisci solo usabili | nota trasversale |

---

## 3. Template grafici — stato

| Origine | Uso |
|---|---|
| `template-videate-wizard-pc.md` | Layout titolo fisso, checklist, CIFS card (ramo B3) |
| LocalActivate / AnalogGuide esistenti | Riferimento LOC/NAS/Cloud attuali |
| PPTX slide 12–16 | **Mancante** — da integrare quando caricato |
| Questo documento | Schemi wireframe testuali ufficiali interim |

---

## 4. Prossimi passi documentali (non sviluppo)

1. Renato carica PPTX/DOCX in `docs/reference/`.  
2. Allineamento grafico slide ↔ pagine P-*.  
3. Approvazione Registro messaggi.  
4. Solo dopo: autorizzazione implementazione.
