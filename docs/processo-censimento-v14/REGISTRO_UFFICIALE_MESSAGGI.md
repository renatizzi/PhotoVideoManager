# Registro ufficiale dei messaggi MediaManager — Processo censimento V1.4

**Stato del Registro:** **DA APPROVARE** — nessun messaggio di questo elenco è autorizzato in implementazione finché Renato non approva esplicitamente.  
**Data proposta:** 12/12/2026 · **Aggiornamento 15/12:** il candidato completo Setup V1.5b (Fase 2) è in `docs/fase2-setup/REGISTRO_MESSAGGI_SETUP_V15b_DA_APPROVARE.md` (include e completa questo elenco).  
**Ambito:** sole comunicazioni del processo F1–F7 / ripresa / exit / protezione sede (più riferimenti a messaggi già in `docs/MESSAGGI_UI.md` riusabili).  
**Regola:** Cursor non implementa, non altera e non aggiunge messaggi fuori da un Registro **approvato**.

### Legenda colonne

| Campo | Significato |
|---|---|
| ID | Identificativo univoco |
| Punto | Pagina/componente |
| Condizione | Quando appare |
| Tipo | errore / avviso / conferma / info / istruzione |
| Testo | Formulazione proposta **integrale** |
| Formato | dialogo / inline / snackbar / banner |
| Azioni | Pulsanti e conseguenze |
| Comportamento | Dopo visualizzazione / azione |
| Origine | V1.4 / Nota / TERMINOLOGIA / MESSAGGI_UI / **Proposta** |
| Stato | DA APPROVARE |

---

## A. Ingresso e ripresa

### MSG-IN-01
- **Punto:** P-IN  
- **Condizione:** Esiste bozza di sospensione A  
- **Tipo:** info  
- **Testo:** `Puoi riprendere la configurazione da dove l’avevi lasciata.`  
- **Formato:** testo inline sotto il pulsante  
- **Azioni:** nessuna  
- **Comportamento:** resta visibile finché esiste bozza A  
- **Origine:** Proposta  
- **Stato:** DA APPROVARE

### MSG-RESUME-01
- **Punto:** P-RESUME  
- **Condizione:** Apertura ripresa  
- **Tipo:** istruzione  
- **Testo:** `Continuiamo dalle risorse ancora da configurare. Quelle già completate non vanno rifatte.`  
- **Formato:** testo inline in cima pagina  
- **Azioni:** nessuna  
- **Comportamento:** guida alla prima risorsa incomplete  
- **Origine:** Proposta (allineata a V1.4 § ripresa)  
- **Stato:** DA APPROVARE

---

## B. F1 / identità PC

### MSG-F1-01
- **Punto:** P-F1  
- **Condizione:** Continua senza istanze  
- **Tipo:** errore  
- **Testo:** `Seleziona almeno un dispositivo.`  
- **Formato:** inline / snackbar  
- **Azioni:** chiusura snackbar  
- **Comportamento:** resta su P-F1  
- **Origine:** Proposta (coerente con errore wizard attuale «Seleziona un dispositivo»)  
- **Stato:** DA APPROVARE

### MSG-F1-02
- **Punto:** P-F1  
- **Condizione:** Due o più PC/NAS/Cloud senza etichetta  
- **Tipo:** errore  
- **Testo:** `Dai un nome a ogni dispositivo dello stesso tipo.`  
- **Formato:** inline  
- **Azioni:** —  
- **Comportamento:** blocca Continua  
- **Origine:** Proposta  
- **Stato:** DA APPROVARE

### MSG-F1-PC-ASK-01
- **Punto:** P-F1-PC-ASK  
- **Condizione:** Aggiungi PC e esiste già almeno un PC censito  
- **Tipo:** conferma / istruzione  
- **Testo:** `Questo PC è già tra quelli censiti, oppure è un PC fisicamente distinto?`  
- **Formato:** dialogo  
- **Azioni:** `PC già censito` (scegli dalla lista) · `PC distinto` (nuovo slot) · `Annulla` (torna a P-F1 senza creare)  
- **Comportamento:** nessun riconoscimento automatico; nuovo slot solo se «PC distinto»  
- **Origine:** V1.4 precisazione finale (obbligo esplicito)  
- **Stato:** DA APPROVARE

### MSG-PC-SLOT-01
- **Punto:** P-F7 PC (nuova connessione)  
- **Condizione:** Nuova connessione CIFS senza slot associato  
- **Tipo:** errore / istruzione  
- **Testo:** `Associa questa connessione a un PC già censito, oppure indica che è un PC distinto.`  
- **Formato:** dialogo  
- **Azioni:** come MSG-F1-PC-ASK-01  
- **Comportamento:** nessun profilo autonomo  
- **Origine:** V1.4 T08e  
- **Stato:** DA APPROVARE

---

## C. F2 / F4

### MSG-F2-01
- **Punto:** P-F2  
- **Condizione:** Continua senza sede  
- **Tipo:** errore  
- **Testo:** `Scegli su quale dispositivo tenere il Catalogo.`  
- **Formato:** inline  
- **Azioni:** —  
- **Comportamento:** resta su P-F2  
- **Origine:** Proposta (domanda processo)  
- **Stato:** DA APPROVARE

### MSG-F4-01
- **Punto:** P-F4  
- **Condizione:** Nome Catalogo non valido (regole share PC quando applicabili)  
- **Tipo:** errore  
- **Testo:** `Nome Catalogo non valido: 3–20 caratteri, inizia con una lettera, solo lettere, numeri, _ e - (niente spazi).`  
- **Formato:** inline  
- **Azioni:** —  
- **Comportamento:** resta su P-F4  
- **Origine:** Allineato a messaggi wizard PC già in codice/stringhe (da confermare 1:1 in approvazione)  
- **Stato:** DA APPROVARE

### MSG-F4-LABEL-01
- **Punto:** P-F4 campo modello  
- **Condizione:** Sempre (etichetta campo)  
- **Tipo:** istruzione (label)  
- **Testo:** `Nome di questo telefono o tablet`  
- **Formato:** label campo  
- **Azioni:** —  
- **Comportamento:** —  
- **Origine:** V1.4 D-MOD  
- **Stato:** DA APPROVARE

---

## D. Exit A / B

### MSG-EXIT-A-01
- **Punto:** P-EXIT-A  
- **Condizione:** Tocca «Esci e riprendi successivamente»  
- **Tipo:** conferma  
- **Testo:** `Esci e riprendi successivamente. Salviamo lo stato: potrai continuare senza rifare le parti già completate.`  
- **Formato:** dialogo  
- **Azioni:** `Esci e riprendi successivamente` (conferma) · `Annulla`  
- **Comportamento:** bozza A attiva; store persistenti intatti; torna a Home con CTA Completa  
- **Origine:** V1.4 label obbligatoria + proposta frase di supporto  
- **Stato:** DA APPROVARE

### MSG-EXIT-B-01
- **Punto:** P-EXIT-B  
- **Condizione:** Tocca «Chiudi definitivamente il censimento» con risorse incomplete  
- **Tipo:** conferma / avviso  
- **Testo:** `Chiudi definitivamente il censimento? Le risorse non ancora configurate non saranno disponibili in Acquisisci. Catalogo, dispositivi e cartelle già configurati restano.`  
- **Formato:** dialogo  
- **Azioni:** `Chiudi definitivamente il censimento` · `Annulla`  
- **Comportamento:** clear solo pianificazione incompleta; identità e collegamenti persistenti restano  
- **Origine:** V1.4  
- **Stato:** DA APPROVARE

### MSG-EXIT-B-02
- **Punto:** P-EXIT-B  
- **Condizione:** Come B-01 ma nessuna incomplete  
- **Tipo:** conferma  
- **Testo:** `Chiudi definitivamente il censimento? La configurazione risulta completa.`  
- **Formato:** dialogo  
- **Azioni:** `Chiudi definitivamente il censimento` · `Annulla`  
- **Comportamento:** clear bozza sessione; persistenti intatti  
- **Origine:** Proposta  
- **Stato:** DA APPROVARE

---

## E. Locale / Archivio

### MSG-LOC-01
- **Punto:** P-F7-SEAT-LOC  
- **Condizione:** Serve permesso accesso file  
- **Tipo:** istruzione / errore  
- **Testo:** `Per creare la cartella del Catalogo su questo dispositivo serve l’accesso ai file. Tocca Consenti, attiva l’opzione, poi riprova.`  
- **Formato:** inline + CTA Consenti  
- **Azioni:** `Consenti` · `Riprova`  
- **Comportamento:** apre impostazioni permesso; non registra Fonte  
- **Origine:** Allineato a copy wizard locale esistente (da confermare 1:1)  
- **Stato:** DA APPROVARE

### MSG-LOC-02
- **Punto:** P-SUM / P-F7-SRC-LOC  
- **Condizione:** Sede locale ok senza Fonti locali  
- **Tipo:** info  
- **Testo:** `Catalogo su questo dispositivo attivo. Nessuna cartella Fonte locale selezionata: puoi aggiungerla quando vuoi.`  
- **Formato:** inline riepilogo  
- **Azioni:** —  
- **Comportamento:** non blocca chiusura sede  
- **Origine:** Proposta (D-LOC1)  
- **Stato:** DA APPROVARE

### MSG-LOC-03
- **Punto:** documentazione / eventuale riga tecnica UI  
- **Condizione:** Riferimento all’Archivio (Nota Integrata v5.5)  
- **Tipo:** info  
- **Testo:** `Archivio`  
- **Formato:** label (mai «sorgente»)  
- **Azioni:** —  
- **Comportamento:** non compare come Fonte del censimento in Acquisisci; distinto da Catalogo personale  
- **Origine:** Nota Integrata v5.5 — lemma **Archivio**; vietati «Archivio personale» / «Archivio personale interno» / «Archivio dell’app»  
- **Stato:** DA APPROVARE (registro preliminare; allineamento lessicale solo)

---

## F. Sede = sorgente / removeSource

### MSG-SEATSRC-01
- **Punto:** P-F7-SRC quando path = sede  
- **Condizione:** Utente sceglie lo stesso percorso della sede  
- **Tipo:** avviso  
- **Testo:** `Stai usando la stessa cartella del Catalogo anche come Fonte. È consentito, ma i file del Catalogo e le foto da acquisire resteranno insieme.`  
- **Formato:** dialogo  
- **Azioni:** `Continua` · `Scegli un’altra cartella`  
- **Comportamento:** se Continua → registerSafFolder con dedup  
- **Origine:** Proposta (D-SEATSRC)  
- **Stato:** DA APPROVARE

### MSG-SEATSRC-BLOCK-01
- **Punto:** Acquisisci / removeSource  
- **Condizione:** Tentativo di togliere Fonte il cui URI = sede Catalogo  
- **Tipo:** errore  
- **Testo:** `Questa cartella è anche la sede del Catalogo. Non puoi toglierla dalle Fonti finché non cambi o rimuovi la sede del Catalogo.`  
- **Formato:** dialogo  
- **Azioni:** `Ho capito` (chiude; nessuna rimozione)  
- **Comportamento:** blocco funzionale; grant sede intatto  
- **Origine:** V1.4 D-SEATSRC2  
- **Stato:** DA APPROVARE

---

## G. B1 usabilità / NAS (categorie — testi proposti)

### MSG-PC-B1-01
- **Punto:** P-F7-SEAT-PC-B1  
- **Condizione:** URI presente ma availability non AVAILABLE  
- **Tipo:** errore  
- **Testo:** `Il PC non è raggiungibile in questo momento. Accendi il PC, controlla la rete Wi‑Fi, poi riprova. Non serve rifare la predisposizione Windows.`  
- **Formato:** inline  
- **Azioni:** `Riprova` · `Apri CIFS Documents Provider`  
- **Comportamento:** non avvia B3  
- **Origine:** Proposta  
- **Stato:** DA APPROVARE

### MSG-PC-B1-02
- **Punto:** P-F7-SEAT-PC-B1 sede  
- **Condizione:** Read ok, probeWritable fallisce  
- **Tipo:** errore  
- **Testo:** `La cartella è raggiungibile ma non consente di salvare il Catalogo. Scegli una cartella con permesso di scrittura.`  
- **Formato:** inline  
- **Azioni:** `Scegli cartella`  
- **Comportamento:** sede non done  
- **Origine:** Proposta (V1.4 D8)  
- **Stato:** DA APPROVARE

### MSG-NAS-C2-01
- **Punto:** P-F7-SEAT-NAS-C2  
- **Condizione:** Utente indica NAS non predisposto  
- **Tipo:** istruzione  
- **Testo:** `Prima configura la condivisione sul NAS con l’app o il pannello del produttore (attiva SMB, crea la cartella condivisa, utente e permessi). Poi torna qui.`  
- **Formato:** pagina guida  
- **Azioni:** `Ho configurato il NAS` (→ C1) · `Esci e riprendi successivamente`  
- **Comportamento:** stato blocked_external  
- **Origine:** Proposta  
- **Stato:** DA APPROVARE

### MSG-NAS-CHECK-01
- **Punto:** P-F7 NAS C1  
- **Condizione:** Prima di SAF, Check CIFS non confermato  
- **Tipo:** avviso  
- **Testo:** `Nel provider CIFS la connessione deve risultare attiva (verifica riuscita) prima di scegliere la cartella in MediaManager. Vedere una voce nell’elenco non basta.`  
- **Formato:** inline  
- **Azioni:** `Apri CIFS Documents Provider`  
- **Comportamento:** blocca SAF finché utente conferma / ripete  
- **Origine:** Proposta (V1.4)  
- **Stato:** DA APPROVARE

---

## H. Riuso messaggi già in `MESSAGGI_UI.md` (non riscrivere senza OK)

Per la filiera USB/CIFS già in produzione, **non** duplicare qui i testi: riusare le chiavi già presenti in `docs/MESSAGGI_UI.md` / `strings.xml` dopo verifica puntuale in fase di implementazione approvata.

Elenco di riferimento (non esaustivo): conferme Acquisisci remove, CIFS help «Se non vedi il PC», ecc.

Qualsiasi **modifica** a quei testi richiede riga dedicata in questo Registro + nuova approvazione.

---

## I. Messaggi tecnici di terze parti (CIFS provider, SAF sistema)

| ID | Condizione | Comportamento obbligatorio |
|---|---|---|
| MSG-EXT-01 | Errore grezzo da CIFS Documents Provider / sistema | **Non** mostrare il testo grezzo. Mostrare solo un messaggio approvato di questo Registro (es. MSG-NAS-CHECK-01 / MSG-PC-B1-01). Se manca un caso: **fermare** e chiedere nuovo ID a Renato |

---

## J. Criterio di chiusura Registro

Il Registro si considera **approvato** solo con dichiarazione esplicita di Renato (anche per sottoinsieme di ID).  
Fino ad allora: **Stato globale = DA APPROVARE**.
