# Setup iniziale Catalogo e Sorgenti — V1.5b (workflow)

**Versione:** V1.5b  
**Data:** 15 dicembre 2026 (Europe/Rome)  
**Stato:** **candidata al freeze** — in attesa conferma Renato sulla verifica di coerenza  
**PDF (lettura tablet):** `docs/analisi-setup-v15/V1_5b_WORKFLOW_SETUP.pdf` · `/opt/cursor/artifacts/V1_5b_WORKFLOW_SETUP.pdf`  
**Base:** PPTX V1.5 (21 slide) + decisioni Renato 15/12 (`DECISIONI_V1_5_RENATO_15_12_2026.md`)  
**Prevalenza:** Nota Integrata **v5.5** > Processo **V1.4** > Documento funzionale/template F1–F7 > **questa V1.5b**  
**Esclusi:** Registro messaggi · generatore `.settings` · codice/layout app · nuovi requisiti

---

## 0. Cosa cambia rispetto alla V1.5 PPTX

| Tema V1.5 | Trattamento in V1.5b |
|-----------|----------------------|
| Slide 2–6 (4 fasi, RAPIDA/GUIDATA, due ingressi) | Meta-template **subordinato**; RAPIDA/GUIDATA **non** normative |
| Slide 7–21 (F1–F7) | **Normative** (con lessico Archivio) |
| Slide 8 fac-simile | Solo ingresso/orientamento; **non** sostituisce F1–F4 |
| «Archivio personale» | → **Archivio** |
| `.settings` / lab CIFS | Fuori freeze (D7) |

Nessun nuovo requisito rispetto a Nota v5.5 e V1.4. I testi utente restano **ID Registro** o «testo da fornire dopo il freeze».

---

## 1. Principi vincolanti (già in Nota / V1.4 — non riaperti)

- Local-first; cloud opzionale; nessun backend obbligatorio.
- Nessun SMB/CIFS nativo in-app; accesso fisico via Port/StorageAdapter; CIFS Documents Provider esterno; SAF per grant.
- H1: copia di lavoro locale; sede scelta dall’utente; «Aggiorna Catalogo» solo esplicito.
- **Catalogo personale** ≠ **Archivio**.
- **Archivio** non è una Fonte del censimento / Acquisisci.
- Password/credenziali SMB: **non** in bozza Wizard; solo in procedura CIFS (D4 / V1.4).
- Acquisisci: processo unitario (elenco Fonti usabili → Importa); nessun menu concorrente «censimento».
- Primo avvio Setup: sequenza **F1→F7** (D1). Nessun secondo wizard autonomo da slide 2–6.

---

## 2. Meta-template a quattro fasi (subordinato — D1)

Usato **solo** per strutturare le procedure di accesso dentro **F7** (configurazione sede e registrazione Fonti) e, dopo Catalogo attivo, l’azione «Aggiungi dispositivo o cartella» da Acquisisci. **Non** sostituisce F1–F6.

| Fase | Nome | Contenuto ammesso | Vietato |
|------|------|-------------------|---------|
| 1 | INDIVIDUA | Dispositivo/istanza già in F1 (o scelta istanza per nuova Fonte) | Nuovo censimento parallelo a F1 |
| 2 | DEFINISCI | Cartella/percorso (SAF o selezione sotto share già collegata) | Dichiarare OK senza verifica |
| 3 | RACCOGLI | Dati non segreti: host, share, utente, permessi SAF, stato CIFS | Password in bozza; credenziali persistenti non autorizzate |
| 4 | FINALIZZA | Salva + verifica accesso (e scrittura se supportata); esito OK/KO/non verificabile | Acquisizione o cancellazione media |

**RAPIDA / GUIDATA (D5):** ritirate dal freeze come modalità autonome. Il flusso funzionale espone i **rami B1, B2, B3** (PC) e **C1, C2** (NAS) con tutti i passaggi e checkpoint V1.4. Eventuali etichette semplificate per l’utente: solo dopo verifica documentata di corrispondenza 1:1 con quei rami — fuori da questa V1.5b.

---

## 3. Punti di ingresso (D1)

| Situazione | Ingresso | Flusso |
|------------|----------|--------|
| Catalogo senza sede / primo setup | Configura → Setup Catalogo personale (P-IN) | **F1→F7** obbligatorio |
| Bozza sospensione A | P-IN → Completa configurazione | Ripresa senza rifare F1/F2/done (V1.4) |
| Catalogo già attivo; aggiungere Fonti | Acquisisci → Aggiungi dispositivo o cartella | Solo procedura Fonte (famiglia F7-SRC); **non** cambia la sede |
| Fac-simile slide 8 | Solo orientamento | Vedi §4 — non è una pagina F1–F4 |

---

## 4. Fac-simile ingresso (ex slide 8 — D6)

**Ruolo:** bozza grafica di **orientamento** dopo il primo «Acquisisci» se il Catalogo non è definito.  
**Non normativo** come schermata unica che raccoglie dispositivi + sede + nomi.

Comportamento atteso del prodotto (allineato a template P-IN / F1…):

1. Mostrare intento: censimento dispositivi e setup Catalogo personale.  
2. Avviare **P-F1** (istanze), non una sola checklist che chiude F1+F2+F4.  
3. Layout successivo secondo criteri UI condivisi; messaggi solo da Registro (dopo freeze).

Qualsiasi campo «nome Catalogo / nome dispositivo» resta in **F4**, non sul fac-simile.

---

## 5. Sequenza normativa F1–F7

Allineata a V1.4 e a `DOCUMENTO_FUNZIONALE_TEMPLATE_PAGINE.md`. Sintesi operativa (senza testi UI nuovi).

### P-IN / ripresa
- Stati: senza sede · configurazione in corso · sede già configurata.
- Azioni: Inizia · Completa configurazione (solo sospensione A).
- Non mostrare Completa dopo chiusura B.

### F1 — Censimento istanze
- Istanze effettive: Locale max 1; PC/NAS/Cloud zero o più.
- Etichetta obbligatoria se più istanze dello stesso tipo.
- PC: uno slot L0 per PC fisico; dischi/share/cartelle non creano profili.
- Se Aggiungi PC e esiste già ≥1 PC → **P-F1-PC-ASK** (già censito vs distinto); mai merge automatico su IP/hostname/rootKey.

### F2 — Scelta sede
- Solo tra istanze F1; una sola sede.
- La sede **non** diventa automaticamente Fonte.

### F3 — Checkpoint
- Persistenza F1+F2; non è pagina di raccolta dati.
- Non avanzare se il salvataggio fallisce.

### F4 — Dati comuni
- Nome Catalogo; nome/modello di questo telefono/tablet.
- **Nessuna password** (D4).

### F5 — Dettagli sede
- Campi per tipo (Locale / PC / NAS / Cloud).
- NAS: host, share, utente; password **non** in bozza.
- Nessuna procedura di accesso eseguita in F5.

### F6 — Checkpoint
- Persistenza F4+F5; Catalogo non ancora «attivo».

### F7 — Configurazione sede (prima) poi Fonti
**Sede — rami (tutti conservati, D5):**

| Ramo | Sintesi |
|------|---------|
| Locale | Permesso SAF → Attiva Catalogo (non registra Fonte locale automatica) |
| PC **B1** | URI/binding già usabile → SAF se serve → Attiva |
| PC **B2** | Share già pronta → CIFS (check utente) → SAF → Attiva; nessuno script |
| PC **B3** | Filiera USB Only documentata → script → CIFS → SAF → Attiva |
| NAS **C1** | Parametri → CIFS → check → SAF → Attiva |
| NAS **C2** | Predisposizione esterna → `blocked_external` → ripresa in C1 |
| Cloud | Account → SAF → probeWritable → Attiva |

Attivare solo dopo controlli previsti; non dichiarare OK ciò che non è verificato.  
Connessione PC sempre agganciata allo slot L0 (L1/L2 non creano profili).

**Fonti — dopo sede attiva:**
- Cartelle scelte esplicitamente (SAF); famiglie procedurali senza «Attiva Catalogo».
- PC: stesso slot L0; L1 = connessione CIFS; L2 = percorso.
- Sede = Fonte: una StorageLocation, grant riusato; rimozione Fonte bloccata finché coincide con sede.
- **Archivio** non è Fonte censita.

### Riepilogo / uscita
- Sospensione **A** vs chiusura definitiva **B** (effetti V1.4).
- Catalogo creato ≠ processo completato ≠ Fonti usabili (tre stati distinti).
- `WizardDraftStore.clear` non cancella identità/configurazioni materializzate.

### Uscita Acquisisci
- Solo Fonti registrate e usabili.
- Nessuna acquisizione automatica a fine setup.

---

## 6. Vincoli trasversali (da V1.4 / slide 21, lessico corretto)

- L0 = profilo PC; L1 = connessione CIFS; L2 = cartella.
- Sede locale ≠ sorgente locale automatica.
- **Archivio** ≠ Fonte.
- Sede = Fonte: un grant; no remove Fonte se coincide con sede.
- Test di accettazione da eseguire in implementazione (non in questa fase): T02b–d; T04a–f; T08a–e; T15; T16a–f; T20–22.

---

## 7. Fuori dal freeze V1.5b

| Voce | Motivo |
|------|--------|
| Registro messaggi / copy UI | Indicazione Renato; dopo freeze |
| Generatore `.settings` | D7 — tranche tecnica successiva |
| Integrazione lab CIFS in app | Evidenza acquisita; non autorizzazione |
| Etichette RAPIDA/GUIDATA in UI | D5 — solo dopo mapping verificato |
| PPTX grafico Albero_template3 | Competenza Renato + ChatGPT; questa V1.5b è il testo normativo di riferimento |

---

## 8. Criterio di freeze

La V1.5b si considera **congelabile** quando Renato conferma:

1. Questo documento (V1.5b).  
2. La `VERIFICA_COERENZA_V1_5b` senza criticità aperte bloccanti.  
3. Nessuna richiesta di riaprire Nota v5.5 / V1.4.

Dopo il freeze: Fase Registro messaggi → poi LOCK implementativo (priorità L0/PC-ASK per D3).

---

*Fine V1.5b workflow. Nessun messaggio UI inventato in questo file.*
