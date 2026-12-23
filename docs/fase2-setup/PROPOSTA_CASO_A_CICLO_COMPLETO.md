# Proposta anti-riciclo — Setup caso A, ciclo completo

**Data:** 23 dicembre 2026 (Europe/Rome)  
**PDF (lettura tablet):** `docs/fase2-setup/PROPOSTA_CASO_A_CICLO_COMPLETO.pdf` · `/opt/cursor/artifacts/PROPOSTA_CASO_A_CICLO_COMPLETO.pdf`  
**Anteprima pagine (caso A):** `docs/fase2-setup/PVM_Anteprima_Caso_A_Ciclo.pdf` · `/opt/cursor/artifacts/PVM_Anteprima_Caso_A_Ciclo.pdf`  
**LOCK bozza:** `docs/fase2-setup/LOCK_SETUP_CASO_A_CICLO.md`  
**Candidato esaminato:** APK `0.16.119-preview` / versionCode **160**  
**Codice:** **nessuna modifica** in questa consegna. Attesa OK Renato su pagine + LOCK.

---

## 0. Perché questa proposta

Renato (23/12): requisiti e regole ancora disattesi — messaggi inventati, fasi inesistenti, controlli non implementati. Scope ora: **solo caso A**, ciclo intero.

La valutazione del 16/12 su APK 160 aveva dichiarato **OK**. Quella dichiarazione era errata: confrontava quattro righe LOCK in modo sommario, non pagina per pagina.

Questa consegna:

1. elenca i documenti esaminati e quale testo prevale;
2. confronta **ogni pagina del ciclo A** con PPTX / anteprima / Registro / codice 160;
3. propone un metodo per non riciclare;
4. consegna anteprima pagine caso A + bozza LOCK. **Niente codice** finché Renato non conferma.

---

## 1. Documenti esaminati (pagine e contenuti)

| Priorità | Documento | Ruolo per le pagine |
|----------|-----------|---------------------|
| 1 | Nota Integrata v5.5 | Catalogo ≠ Archivio; sede scelta; Fonti ≠ sede automatica |
| 2 | PPTX `Revisione_Setup_Iniziale_integrata_V1.5` | Slide 7 ciclo F1–F7; **slide 8** struttura/contenuto «Setup prima acquisizione»; slide 9–20 pagine successive |
| 3 | V1.4 finale | F1–F7, sede poi Fonti, A/B, T15 |
| 4 | `DOCUMENTO_FUNZIONALE_TEMPLATE_PAGINE.md` | Schede P-IN, P-F7-SEAT-LOC, P-F7-SRC, P-SUM, exit A/B |
| 5 | Registro messaggi V1.5b **APPROVATO** | Unici testi di messaggio/errore ammessi |
| 6 | `TERMINOLOGIA_UI.md` | Fonte, Catalogo, Archivio, dispositivo |
| 7 | Anteprima 16/12 casi A/B + addendum A3 SAF | Contratto visivo già visto da Renato; A3 = solo SAF |
| 8 | Decisioni 15/12 D1–D7 | D6 = fac-simile non normativo — **superata il 16/12** per la pagina iniziale |
| 9 | REGOLE §4bis, §9, §11 | PDF prima del codice; LOCK; niente prova a vuoto |
| 10 | Codice APK 160 | `SetupPinStep`, `LocalActivateStep`, `SetupF7SourcesStep`, `SetupSummaryStep`, Acquisisci senza sede, chrome wizard |

**Conflitto documentale già deciso il 16/12:** la slide 8 del PPTX è la pagina da usare dopo il primo Acquisisci. Non va sostituita da P-IN «Inizia» + F1–F4 separate.

**Conflitto ancora aperto (una sola domanda, §6):** dopo **Conferma**, il caso A mostra subito Attiva sede (anteprima 16/12) oppure le pagine F1–F6 (slide 7/9–16)?

---

## 2. Ciclo caso A (intero)

Ingresso → esito, come REGOLE §4bis:

**A1** Primo Acquisisci (Catalogo non definito)  
→ **A2** Setup prima acquisizione  
→ **A3** Attiva sede Locale (SAF)  
→ **A4** Registra Fonte Locale (esplicita)  
→ **A5** Riepilogo + uscite A/B  
→ **A6** Acquisisci operativo  
→ **A7** Home con Catalogo definito  

Fuori da questa tranche: caso B, sede PC/NAS/Cloud, Fonte PC/NAS/Cloud, multi-PC.

F3 e F6 restano **checkpoint di salvataggio**, non pagine di raccolta (PPTX slide 13 e 16).

---

## 3. Confronto pagina per pagina — APK 160 vs documenti

### A1 — Primo Acquisisci

| Voce | Documento | APK 160 | Esito |
|------|-----------|---------|-------|
| Messaggio | Registro **MSG-IN-03** o **MSG-ACQ-SETUP-01** | `Prima di utilizzare questa funzione devi creare il Catalogo personale` | **KO** messaggio inventato / legacy |
| Azione | `Configura Catalogo` | `Crea` | **KO** controllo diverso |
| Anteprima 16/12 A1 | MSG-IN-02 + Configura Catalogo | non allineata | da riallineare al Registro |

### A2 — Setup prima acquisizione (PPTX slide 8)

| Voce PPTX / anteprima | APK 160 | Esito |
|----------------------|---------|-------|
| Titolo pagina `Setup prima acquisizione` | Presente **dentro** la pagina; in alto resta chrome `Setup Catalogo personale` | Parziale |
| Sottotitolo censimento + setup | Presente | OK parziale |
| Hint `L'intera guida può essere stampata qui [stampa]` | Assente | **KO** controllo |
| Descrizione procedura (testo slide 8) | Sostituita da **MSG-IN-02** (Registro: P-IN, azione Inizia) | **KO** messaggio fuori punto |
| Combo-box checklist dispositivi | Solo due checkbox; mancano NAS e Cloud | **KO** |
| Label cornice `Seleziona i dispositivi` | Testo libero, non cornice | Parziale |
| Sede: solo dispositivi selezionati, una scelta | Radio Locale; se PC: `PC Windows (fuori scope A/B)` | **KO** testo inventato |
| Nome Catalogo | Presente; sotto il campo compare **MSG-F4-01** anche se il nome è valido | **KO** messaggio usato come hint |
| Nome dispositivo | Label Registro `Nome di questo telefono o tablet` invece di `Come vuoi chiamare Questo dispositivo?` | **KO** vs PPTX |
| Default nome dispositivo | `MyDevice` | **KO** vs anteprima (modello reale) |
| Annulla · Conferma | Presenti | OK |
| Ripresa bozza | Solo Completa / Annulla; niente elenco risorse | **KO** vs slide 9 |

### A3 — Attiva sede Locale

| Voce | Documento | APK 160 | Esito |
|------|-----------|---------|-------|
| Titolo | Attivazione Catalogo | `Attivazione Catalogo` | OK parziale |
| Corpo | Anteprima A3: tocca Attiva → selettore Android → grant solo su quella cartella | `Il Catalogo verrà creato automaticamente su questo dispositivo in una cartella con lo stesso nome…` | **KO** testo legacy contrario a SAF |
| Hint nome | criteri già in UI | `hub_w1_name_hint` (non Registro) | **KO** |
| Attiva Catalogo | apre SAF | apre SAF | OK meccanismo |
| Dopo SAF | grant + verifica + attiva | attiva subito, senza schermata esito verifica | Parziale vs anteprima A3 punto 3 |
| All-files | vietato | rimosso da W1 | OK |
| Indietro | torna ad A2 con dati | `backFromLocalActivate` → P-IN | OK intento |
| Messaggi errore sede | MSG-LOC-04, MSG-PC-B1-03, MSG-F7-FINAL-KO-01 | `Scegli la cartella del Catalogo con il selettore Android.` / `Attiva Catalogo di nuovo…` | **KO** inventati |

### A4 — Registra Fonte Locale

| Voce | PPTX slide 18 / anteprima A4 | APK 160 | Esito |
|------|------------------------------|---------|-------|
| Titolo | `F7 — Aggiungi Fonti` | Uguale | OK parziale |
| Istanza | Questo dispositivo | Presente | OK |
| Istruzione | scegli cartella foto/video | MSG-LOC-02 + MSG-ACQ-NOAUTO-01 | Parziale (MSG-LOC-02 è per «nessuna Fonte», non istruzione pick) |
| Scegli cartella | sì | `Scegli cartella (Fonte locale)` | Parziale label |
| Anteprima cartella scelta | sì (anteprima A4) | Assente | **KO** controllo |
| **Registra Fonte** | sì (slide 18 + anteprima) | Assente: il pick registra subito | **KO** controllo |
| Esito | **MSG-SRC-01** `Fonte aggiunta.` | `Fonte registrata: …` | **KO** inventato |
| Errore | MSG-SRC-FAIL-01 / MSG-PC-B1-03 | `err.message` grezzo possibile | **KO** vs MSG-EXT-01 |
| Stesso path sede | MSG-SEATSRC-01 | non mostrato in F7 | **KO** |
| Vai al riepilogo | anteprima ha anche questa uscita | presente | OK |

### A5 — Riepilogo

| Voce | Slide 19 / template P-SUM / anteprima A5 | APK 160 | Esito |
|------|------------------------------------------|---------|-------|
| Titolo | `Riepilogo` | `Riepilogo Setup` | **KO** |
| Catalogo nome + attivo | sì | no | **KO** |
| Sede + stato | sì | solo `Sede: LOCAL_DEVICE` possibile (`kind.name`) | **KO** |
| Istanze e stato | sì | `Istanze pianificate: N` | **KO** |
| Fonti registrate | sì | assenti | **KO** |
| Incomplete | sì | assenti | **KO** |
| MSG-SUM-01 | sì | presente | OK |
| MSG-ACQ-NOAUTO-01 | opzionale in riepilogo | messo in F7, non in SUM | Parziale |
| Esci A / Chiudi B | sì | sì | OK |
| Completa ora | se pending | assente | **KO** |
| `Vai ad Acquisisci` / `Chiudi` | anteprima / extra | presenti (`Chiudi` non in slide 19) | Parziale / extra |

### A6–A7 — Acquisisci + Home

| Voce | Documento | APK 160 | Esito |
|------|-----------|---------|-------|
| Acquisisci elenca solo Fonti usabili | slide 20, T15 | dipende da register; ciclo non verificato su device in questa diagnosi | da collaudare dopo fix |
| Home Catalogo definito | anteprima A6 | non riverificato qui | da collaudare dopo fix |
| Nessuna acquisizione automatica | MSG-ACQ-NOAUTO-01 | policy già prevista | OK intento |

---

## 4. Inventario sintetico dei tre difetti segnalati

### 4.1 Messaggi inventati o fuori Registro (estratto APK 160)

- A1: `Prima di utilizzare questa funzione…` / `Crea`
- A2: MSG-IN-02 sulla pagina slide 8; MSG-F4-01 come hint permanente; `PC Windows (fuori scope A/B)`; `MyDevice`
- A3: corpo W1 «creato automaticamente»; hint nome; `Scegli la cartella del Catalogo con il selettore Android.`; `Attiva Catalogo di nuovo e scegli la cartella del Catalogo.`
- A4: `Fonte registrata: …`; eventuale `err.message` grezzo
- A5: `Riepilogo Setup`; `Istanze pianificate`; `Sede: LOCAL_DEVICE`; `Chiudi`
- Chrome: sottotitoli `F7 — Fonti`, `Attivazione Catalogo su questo dispositivo` non allineati 1:1 alle pagine anteprima

Testi **ammessi** senza nuovo ID: etichette PPTX slide 8; ID Registro; label già in `strings.xml` **solo se** coincidono col contratto pagina. Ogni altro testo utente = vietato.

### 4.2 Fasi inesistenti o fuori ciclo A

- Dopo Conferma, il codice salta F1–F6 (scelta anteprima 16/12) ma **lascia nel wizard** le pagine F1, F1-PC-ASK, F2, F3, F4, F5, F6 raggiungibili da `startV15bFromPin` / ripresa.
- Chrome USB/guida PC può comparire su passi non USB.
- W1 usa ancora copy «creazione automatica cartella» (fase All-files superata da A3).
- Titoli `F7 — Fonti` / `Riepilogo Setup` non sono i titoli delle pagine approvate.

### 4.3 Controlli non implementati (caso A)

- Hint stampa + azione stampa  
- Checklist a 4 dispositivi + combo-box  
- Descrizione slide 8  
- Anteprima cartella Fonte  
- Pulsante **Registra Fonte** distinto da Scegli cartella  
- Dialogo MSG-SEATSRC-01  
- Riepilogo con Catalogo / sede / Fonti / incomplete / Completa ora  
- A1 con messaggio e CTA del Registro  
- Ripresa: stato e risorse ancora da completare  

---

## 5. Perché si è riciclato (causa di metodo)

1. **Contratto troppo corto:** LOCK A/B con 4 righe sintetiche; non elencava controlli e testi pagina per pagina.  
2. **Anteprima incompleta come specifica di accettazione:** l’OK sulle figure non è stato trasformato in checklist misurabile (ogni label, ogni pulsante, ogni MSG-ID).  
3. **Conformità auto-dichiarata:** APK 160 marcata OK senza inventario stringhe né confronto slide 8 / slide 18 / slide 19.  
4. **Copy mista:** Registro + PPTX + `strings.xml` legacy + frasi scritte in ViewModel.  
5. **Macchina a stati ibrida:** pagina slide 8 innestata sul wizard F1–F7 e sul W1 All-files, invece di un ciclo A chiuso.

---

## 6. Proposta per evitare il prossimo riciclo

### Passo 1 — Un solo contratto pagina (questo PDF + anteprima)

Per ogni pagina A1–A7 una scheda fissa:

- titolo / sottotitolo / testi **letterali** (fonte: PPTX o Registro);
- elenco controlli (presenti / assenti);
- azione di ogni controllo e pagina di destinazione;
- MSG-ID ammessi in quella pagina;
- cosa **non** deve comparire.

Nessun codice finché Renato non scrive OK (o correzioni puntuali) su quelle schede.

### Passo 2 — LOCK con una riga per pagina

Bozza: `LOCK_SETUP_CASO_A_CICLO.md`.  
Fuori tabella = blocco. Guida test = stessi numeri.

### Passo 3 — Implementazione solo dopo OK

- Solo caso A, ciclo A1–A7.  
- Spegnere nel percorso A le pagine F1–F6 e il copy W1 legacy.  
- Vietato aggiungere stringhe in ViewModel.  
- Commit per riga LOCK.

### Passo 4 — Conformità pre-merge misurabile

Prima di qualsiasi APK:

1. tabella pagina × controllo × testo, esito OK/KO;  
2. grep delle stringhe utente nuove vs Registro+PPTX;  
3. unit + assemble;  
4. **solo allora** proposta prova telefono (REGOLE §9).

### Passo 5 — Una domanda sola, se serve

**D-A-CICLO:** dopo Conferma su A2, il caso A va **direttamente** ad A3 Attiva sede (come anteprima 16/12 già vista), con F3/F6 solo salvataggio interno?

- **Sì (proposta):** ciclo visibile = A1→A2→A3→A4→A5→A6→A7.  
- **No:** allora servono pagine F1–F6 anche per il solo telefono; l’anteprima 16/12 andrebbe rifatta prima del codice.

Senza questa conferma non si scrive codice.

---

## 7. Cosa non fare in questa tranche

- Non implementare caso B / PC / NAS / Cloud.  
- Non riusare MSG-LOC-01 («accesso ai file / Consenti») per la sede Locale: A3 è SAF, come da addendum 16/12.  
- Non dichiarare conformità OK senza la tabella pagina per pagina.  
- Non chiedere prova telefono in questa consegna (solo documenti).

---

## 8. Attesa

Renato: OK o correzioni su

1. anteprima pagine caso A (`PVM_Anteprima_Caso_A_Ciclo.pdf`);  
2. bozza LOCK;  
3. domanda **D-A-CICLO** (§6 passo 5).

Solo dopo: codice.
