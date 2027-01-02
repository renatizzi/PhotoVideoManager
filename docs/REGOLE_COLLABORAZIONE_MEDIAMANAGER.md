# Regole vincolanti di collaborazione e sviluppo — MediaManager

**Stato:** vincolanti e permanenti  
**Data adozione:** 23/10/2026 (aggiornamento §11 Protocollo LOCK: 3/11/2026; §4bis anteprima PDF pagine: 16/12/2026; §12 cancello inventario pagina: 23/12/2026; §13 lettura completa della documentazione di riferimento: 02/01/2027)  
**Applicazione:** tutte le sessioni presenti e future (Cursor Cloud / Composer / agenti).  
**Riferimento di avvio sessione:** anche `AGENTS.md` (radice del repository).  
**PDF (lettura tablet):** `docs/REGOLE_COLLABORAZIONE_MEDIAMANAGER.pdf` · `/opt/cursor/artifacts/REGOLE_COLLABORAZIONE_MEDIAMANAGER.pdf`

Queste disposizioni riducono ripetizioni, interpretazioni errate e consumo di lavoro inutile. Hanno carattere vincolante e vanno **applicate**, non solo dichiarate comprese.

---

## 1. Scopo e validità

Valgono per ogni attività sul progetto MediaManager (Photo&VideoManager).  
Obiettivo: sviluppo ordinato, coerente con requisiti e piano condiviso.

## 2. Comunicazione semplice e comprensibile

- Linguaggio semplice, diretto, comprensibile a chi non sviluppa.
- Evitare tecnicismi e dettagli di implementazione non necessari; se un termine tecnico è indispensabile, spiegarlo brevemente.
- Istruzioni operative: **cosa** fare, **dove**, **quale risultato** osservare.
- Non dare per scontato procedure o strumenti non spiegati.

## 3. Divieto di ricicli e chiarimenti preventivi

Vietato avviare implementazioni su interpretazioni incerte, incomplete o discordanti.

Prima di procedere:

1. Individuare il risultato concreto atteso dalla richiesta corrente.
2. Verificare coerenza con requisiti approvati, documentazione e decisioni consolidate.
3. Individuare ambiguità, contraddizioni, dipendenze o conseguenze non previste.
4. Se un dubbio può influire sul risultato: **fermarsi e chiedere chiarimento** prima di modificare il codice.

Non:

- riproporre analisi sullo stesso problema quando gli elementi bastano;
- ripetere verifiche già fatte senza motivo concreto;
- riaprire decisioni già approvate;
- trasformare una richiesta circoscritta in revisione generale;
- introdurre miglioramenti facoltativi o cambi di architettura non richiesti;
- chiedere di ripetere informazioni già in documentazione o conversazione.

Se la richiesta è chiara e coerente: procedere senza conferme superflue.

## 4. Controllo preliminare obbligatorio prima di ogni implementazione

Verifica interna (non una lunga conversazione) su: richiesta e risultato atteso; requisiti e decisioni; piano e posizione dell’attività; documentazione ufficiale e piattaforme/librerie; codice esistente e ciò che deve restare invariato; istruzioni contingenti; rischi di regressione.

Evidenziare a Renato solo i punti che richiedono una sua decisione. Altrimenti procedere.  
A fine implementazione: verifica in ambiente di sviluppo (coerenza requisiti, no regressioni ragionevoli) **e** analisi di conformità ai requisiti/vincoli forniti (anti-reinterpretazione).  
Per schermate, testi o sequenza operativa vale anche il **§12**: la conformità è l’inventario riga per riga, non un riassunto.

## 4bis. Anteprima PDF delle pagine (obbligatoria prima del codice UI/flusso) — 16/12/2026

Per evitare ricicli e disallineamenti UI, **ogni implementazione** che cambia schermate o sequenza operativa (Setup, Acquisisci ingresso, wizard, Home post-setup, ecc.) deve essere **preceduta** da un documento PDF che mostri, in modo più verosimile possibile, le **singole pagine del flusso** dal punto di ingresso fino all’esito (es. primo Acquisisci → Setup → ritorno Home con Catalogo definito e Acquisisci operativo).

1. PDF in `docs/` **e** copia in `/opt/cursor/artifacts/` (come §10bis).  
2. Il PDF è il contratto visivo della tranche: niente codice finché Renato non conferma le pagine (o corregge testi/ordine).  
3. Dopo OK: implementazione fedele al PDF + requisiti già approvati; niente reinterpretazioni.  
4. Scope ristretto ai casi esplicitamente autorizzati per quella tranche (es. Setup casi A/B); gli altri casi restano fuori finché Renato non li condivide.  
5. Prima e dopo il codice vale il **§12**: inventario letterale pagina × testo × controllo. Il PDF da solo non autorizza la consegna.

## 5. Sviluppo unitario — senza frammentare i test sul telefono

- Completare le attività del piano prima di chiedere verifiche manuali sul telefono.
- Evitare richieste frequenti di installazione/test intermedi.
- Usare al massimo controlli interni: codice, compilazione, test automatici.
- Accorpare i test manuali in **una sessione finale** per il gruppo di attività, salvo blocco tecnico reale.
- Test anticipato sul telefono solo se indispensabile; spiegare perché e limitare la prova al minimo.

## 6. Istruzioni obbligatorie per ogni test sul telefono

Ogni richiesta di test manuale deve contenere:

1. Obiettivo  
2. Preparazione  
3. Procedura numerata  
4. Risultato atteso  
5. Segnali di errore  
6. Riscontro da inviare  

Vietate istruzioni vaghe («prova il wizard», «verifica che funzioni»).  
In caso di fallimento: chiedere solo il riscontro necessario, senza chiedere a Renato di diagnosticare.

## 7. Prevenzione delle deviazioni dal piano

All’inizio di un’attività significativa: riepilogo breve (risultato, modifiche previste, cosa non alterare, verifiche interne, eventuale test finale).  
Se chiaro e senza conflitti: procedere senza approvazione aggiuntiva, salvo richiesta esplicita di fermarsi.  
Con contraddizione o requisito mancante: non implementare la parte interessata prima del chiarimento.  
Non modificare funzioni o interfacce estranee alla richiesta.

## 8. Continuità nelle sessioni future

- Consultare questo documento e `AGENTS.md` all’avvio.
- Verificare stato reale e decisioni già prese.
- Riprendere dal punto raggiunto, senza riaprire analisi concluse.
- Applicare gli stessi criteri di comunicazione, verifica e test.
- Prima di qualsiasi analisi, consiglio o prosecuzione vale anche il **§13**: lettura completa della documentazione di riferimento vigente.

## 9. Gate di consegna — niente prove telefono a vuoto (anti-spreco crediti)

Vietato chiedere a Renato installazione o prova sul telefono se manca anche uno solo di questi punti:

1. `versionCode` **univoco e più alto** di tutti i branch `cursor/*` (così `consegna-telefono.bat` prende questo codice).
2. Compilazione interna OK: unit test pertinenti **e** `:app:assembleDebug`.
3. APK pronto in `/opt/cursor/artifacts/` **oppure** artifact CI «Consegna APK».
4. Controlli/simulazioni possibili in ambiente agente (asset, script, parse/import, overwrite, rete se pertinente) **prima** del telefono; non chiedere «riprova e spera».
5. Conferma esplicita in chat che i gate 1–4 e, se applicabile, il gate 6 sono verdi.  
6. Per ogni tranche che tocca schermate, testi o sequenza: inventario **§12** tutto **OK**. Unit test e `assembleDebug` verdi, da soli, **non** autorizzano APK né prova telefono.

Se `consegna-telefono.bat` fallisce: chiedere **solo** il file `build-consegna.log` (o le righe `FAILED` / `e:`), non un nuovo ciclo di ipotesi senza log.

Dopo un KO telefono sullo **stesso** difetto: non rilasciare un’altra build «di speranza»; isolare la causa in ambiente agente, poi una sola build correttiva.

## 10. Documenti collegati

| Documento | Ruolo |
|---|---|
| `AGENTS.md` | Ingresso obbligatorio per agenti Cursor |
| `docs/PROMPT_CONTINUITA_AGENTE.md` | Handoff / piano; punta a queste regole |
| `docs/PROMPT_CONTINUITA_CANCELLO_INVENTARIO.md` | Primo messaggio della sessione nuova dopo il 23/12/2026 |
| `docs/PROMPT_CONTINUITA_TROVA_PC_V6.md` | Primo messaggio della sessione nuova dopo la prova Trova il PC |
| `docs/STATO_02_01_2027.md` | Verbale dei fatti del 02/01/2027 |
| `docs/PIANO_OPERATIVO_SETUP_V6_02_01_2027.md` | Piano operativo proposto dopo le prove del 02/01/2027 |
| `docs/PVM_Nota_Integrata.md` | Requisiti e decisioni di prodotto |
| `docs/BACKLOG_WIZARD_UX.md` | Backlog Setup Catalogo / Acquisisci |
| `docs/TERMINOLOGIA_UI.md` | Terminologia UI |
| `docs/LOCK_TEMPLATE.md` | Modello obbligatorio protocollo LOCK (§11) |
| `docs/INVENTARIO_PAGINA_TEMPLATE.md` | Modello obbligatorio inventario pagina (§12) |
| `docs/fase2-setup/ESAME_CAUSE_DISALLINEAMENTO_SISTEMATICO.md` | Causa confermata 23/12/2026: sintesi al posto della specifica; chiusura su build verde |
| §13 di questo documento | Lettura completa della documentazione di riferimento prima di analisi, consiglio o prosecuzione (02/01/2027) |
| `consegna-telefono.bat` | Unico percorso PC → APK di prova |

## 10bis. PDF per lettura su tablet (permanente)

Quando si consegna a Renato un documento in Markdown per studio o approvazione (specifiche, report, revisioni):

1. Generare **PDF** con WeasyPrint: stesso basename accanto al `.md` in `docs/` (es. `Report.md` → `Report.pdf`).
2. Impostazione tipografica: corpo ~**12pt**, A4, tabelle leggibili; diagrammi Mermaid non renderizzabili → equivalente testuale nel sorgente prima della conversione.
3. Copia del PDF in **`/opt/cursor/artifacts/`** (stesso nome). La lettura sul **tablet avviene da questa chat**: nella risposta finale citare il path assoluto `/opt/cursor/artifacts/….pdf` così Cursor lo mostra come allegato apribile. **Non** basarsi solo su link GitHub o percorsi `docs/` (sul tablet spesso non scaricabili).
4. Nel `.md`, in testa: riga **PDF (lettura tablet):** con `docs/…pdf` **e** `/opt/cursor/artifacts/…pdf`.

## 11. Protocollo LOCK → FIX → PROVA (anti-riciclo, adottato 3/11/2026)

Obiettivo: quando Renato dà un elenco chiaro di punti da sistemare, l’agente **non** amplia, non inventa UI/flussi e non apre un nuovo ciclo di «migliorie».

Decisione Renato 3/11/2026: **sì** a (1) LOCK obbligatorio prima del codice su elenco bug, (2) fuori tabella = blocco totale, (3) nuova APK solo a LOCK chiuso in test.

### 11.1 LOCK (obbligatorio prima del codice)

Se la richiesta contiene un elenco numerato di bug / disallineamenti / osservazioni da test (anche con screenshot):

1. L’agente crea o aggiorna un file `docs/LOCK_<argomento>.md` usando `docs/LOCK_TEMPLATE.md`.
2. Il LOCK è una tabella con **sole** colonne ammesse:
   - **#** — numero punto
   - **Osservazione** — testo di Renato (o parafrasi fedele + riferimento screenshot)
   - **Risultato atteso** — misurabile (conteggi, testi, elementi UI presenti/assenti)
   - **Fuori scope** — cosa non toccare in questo giro
3. Vietato aggiungere righe «idea agente», «nice to have», allineamenti estetici non chiesti.
4. Se manca un LOCK e la richiesta è un elenco di punti: l’agente prepara la bozza LOCK e **attende OK esplicito di Renato** prima di modificare codice (eccezione: typo / stringa letterale già indicata parola per parola).
5. Se il LOCK è già presente e approvato (o la richiesta indica di usare un LOCK esistente): si passa al FIX senza ripresentare analisi.

### 11.2 Ambito chiuso (fuori tabella = blocco totale)

- È **proibito** modificare UI, flussi, architettura o file non necessari a chiudere una riga `#N` del LOCK attivo.
- «Allineare», «migliorare», «di passaggio», filiera, refactor non richiesti = **vietati** finché Renato non aggiunge la riga al LOCK.
- In dubbio su una riga: **fermati e chiedi** (una domanda secca); non interpretare né patchare «per sicurezza».
- Questo §11 restringe il §7: «se chiaro, procedi» vale **solo entro le righe del LOCK**, non sul prodotto intero.

### 11.3 FIX (una riga = un intervento)

- Ogni `#N` ha causa in codice e fix mirato; preferire commit `fix(LOCK-N): …`.
- Diff che tocca aree estranee alla causa di `#N`: da scartare o non consegnare in questo giro.
- Non riaprire decisioni già in Nota / backlog / LOCK precedenti.

### 11.4 PROVA (una sola, contro il LOCK)

- Guida test = checkbox **1:1** sulle righe del LOCK (stessi numeri `#N`).
- Nuova versione APK (`versionName` / `versionCode`) **solo** se:
  1. compilazione e test automatici pertinenti OK;
  2. ogni riga del LOCK ha criterio OK/KO nella guida;
  3. la guida **non** introduce punti extra fuori LOCK.
- Vale anche il §9 (gate consegna) e, per UI/testi/flusso, il **§12** (inventario pagina). Dopo KO telefono sullo stesso `#N`: niente build di speranza; solo ripresa di `#N`.

### 11.5 Chiusura

Il LOCK si considera chiuso quando Renato conferma OK su tutte le righe (o indica esplicitamente quali restano aperte). Solo allora si possono aprire nuovi punti o un nuovo LOCK.

## 12. Cancello inventario pagina (condizione di consegna) — 23/12/2026

**Causa confermata da Renato il 23/12/2026:** l’agente sostituisce la specifica vincolante con una propria sintesi e dichiara «fatto» senza inventario pagina per pagina.  
Questo paragrafo rende quel controllo **obbligatorio**. Dichiararlo compreso non basta.

Vale per ogni tranche che cambia schermate, testi, controlli o sequenza operativa (Setup, Acquisisci, wizard, Home, guide in-app, messaggi).

### 12.1 Una sola specifica

Per la tranche esiste **una** specifica di pagina: PPTX o PDF già approvato da Renato, più Registro messaggi e terminologia già approvati.

- LOCK, markdown, riassunto in chat, codice già in app **non** sostituiscono quella specifica.
- Se due documenti non coincidono e la scelta cambia il risultato: **fermarsi e chiedere**. Vietato scegliere da soli.

### 12.2 Inventario prima del codice

Prima di modificare il codice, l’agente scrive `docs/INVENTARIO_<tranche>.md` dal modello `docs/INVENTARIO_PAGINA_TEMPLATE.md`.

Ogni riga contiene, in forma letterale:

- pagina;
- titolo, testo o controllo;
- fonte (slide / PDF / ID Registro);
- testo o controllo atteso, copiato dalla fonte.

Codice solo dopo **OK esplicito** di Renato su quell’inventario (insieme al PDF pagine del §4bis, se la tranche cambia UI).

### 12.3 Inventario dopo il codice

Dopo il codice, la **stessa** lista, riga per riga:

- cosa risulta in app (testo o controllo effettivamente presente);
- **OK** oppure **KO**.

Il confronto si fa anche senza telefono: si leggono stringhe, catalogo messaggi e schermate, e si mettono accanto alla fonte.

### 12.4 KO = consegna vietata

Se anche una sola riga è **KO**:

- vietato scrivere «pronta», «OK», «conforme», «allineata»;
- vietato consegnare APK da provare;
- vietato chiedere installazione o test sul telefono.

Si corregge e si rifà l’inventario. Poi, solo se tutte le righe sono OK, valgono anche i gate del §9.

### 12.5 Testi ammessi

Nessuna frase in UI, guida di prova o messaggio se non è nella specifica della tranche o nel Registro approvato.  
Vietato inventare, condensare o «migliorare» i testi.

### 12.6 Niente residui del flusso precedente

Nel percorso della tranche non restano pagine, titoli, pulsanti o testi del flusso precedente che la specifica ha sostituito.  
Se un residuo è visibile, la riga corrispondente è **KO**.

### 12.7 Build verde non è conformità

Unit test pertinenti e `:app:assembleDebug` restano obbligatori (§9).  
Da soli non dimostrano che titoli, testi e controlli coincidono con la specifica.  
Una valutazione di conformità senza inventario riga per riga è **non valida**.

### 12.8 Rapporto con LOCK e PDF

- §4bis resta: PDF pagine prima del codice UI.
- §11 resta: LOCK su elenco di bug; fuori tabella = blocco.
- §12 si aggiunge: anche con PDF approvato e LOCK chiuso sulla carta, la consegna UI richiede inventario tutto OK.
- §13 resta: nessuna analisi, consiglio o prosecuzione senza lettura completa della documentazione di riferimento vigente.

## 13. Lettura completa della documentazione di riferimento — 02/01/2027

**Causa confermata da Renato il 02/01/2027:** l’agente ha consigliato un percorso senza aver letto compiutamente la documentazione di riferimento. Renato è reduce da uno stallo di oltre due mesi per la stessa causa. Dichiarare di aver letto, dopo una lettura parziale, non basta.

Vale per ogni sessione, all’avvio e prima di ogni analisi, consiglio, proposta di percorso, domanda a Renato, modifica di documentazione o codice.

### 13.1 Cosa leggere per intero

Prima di rispondere sul merito, l’agente legge **per intero** i documenti vigenti della tranche, non solo titoli, indici, prompt di continuità o sintesi precedenti.

Minimo obbligatorio, sempre:

1. `AGENTS.md`
2. questo documento, compreso questo §13
3. `docs/PVM_Nota_Integrata.md` — testo vigente, oggi v6.0; il testo storico in coda non sostituisce la parte vigente
4. handoff corrente indicato in `AGENTS.md`
5. i documenti di riferimento confermati da Renato e ancora vigenti per la tranche
6. i fac-simile, inventari, LOCK, guide e prove già aperti, se la richiesta tocca Setup, pagine, test o stato raggiunto

Se la richiesta riguarda una decisione di prodotto (cambio di percorso, Setup, identificazione dei dispositivi, USB, Wi‑Fi, CIFS, SMB), leggere anche i paragrafi della Nota che registrano quella decisione e ciò che è stato revocato.

### 13.2 Vietato procedere a lettura incompleta

Finché il §13.1 non è compiuto:

- vietato consigliare un percorso;
- vietato chiedere a Renato di scegliere tra documenti, se la Nota vigente ha già deciso;
- vietato trattare una simulazione, una prova o un prompt di continuità come specifica di prodotto;
- vietato sostituire Nota, fac-simile o inventario con una sintesi dell’agente;
- vietato dichiarare di aver letto la documentazione.

Se manca un file citato, dirlo. Se due documenti vigenti contrastano e la scelta cambia il risultato, fermarsi e chiedere, dopo la lettura.

### 13.3 Cosa scrivere a Renato

Quando Renato chiede conferma di lettura, o quando si riprende dopo un cambio di piano:

- elencare i documenti letti per intero;
- citare la decisione vigente con il file di origine;
- distinguere testo vigente, fac-simile non approvati, prove e verbali storici.

Una risposta che ignora la decisione vigente, o che riapre come scelta aperta un punto già deciso in Nota, è **non valida**. Si rilegge e si corregge prima di continuare.
